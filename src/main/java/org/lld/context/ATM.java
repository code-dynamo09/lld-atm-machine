package org.lld.context;

import lombok.Getter;
import lombok.Setter;
import org.lld.api.BankApi;
import org.lld.models.Card;
import org.lld.models.TransactionType;
import org.lld.state.ATMState;
import org.lld.state.HasCardState;
import org.lld.state.IdleState;
import org.lld.state.OutOfServiceState;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;

@Getter
public class ATM {

    private final String atmId;
    @Setter
    private ATMState currentState;
    @Setter
    private Card currentCard;
    @Setter
    private String currentTransactionId;

    private int failedPinAttempts;
    private static final int MAX_PIN_ATTEMPTS = 3;

    private final TreeMap<Integer, Integer> noteInventory = new TreeMap<>(Collections.reverseOrder());
    private final BankApi bankService;
    private final ReentrantLock lock = new ReentrantLock();

    public ATM(String atmId, BankApi bankService, Card currentCard, Map<Integer, Integer> initialNotes) {
        this.atmId = atmId;
        this.bankService = bankService;
        this.failedPinAttempts = 0;
        this.currentCard = currentCard;
        this.noteInventory.putAll(initialNotes);

        this.currentState = getTotalCash() >= 0.0 ? new IdleState() : new OutOfServiceState();

    }

    private Double getTotalCash() {
        return this.noteInventory.entrySet().stream()
                .mapToDouble(entry -> entry.getKey() * entry.getValue())
                .sum();
    }


    public void resetSession() {
        this.currentCard = null;
        this.failedPinAttempts = 0;
        this.currentState = getTotalCash() >= 0.0 ? new IdleState() : new OutOfServiceState();
    }

    public void insertCard(Card card) {
        try {
            lock.lock();
            this.currentState.insertCard(this, card);
        } finally {
            lock.unlock();
        }
    }


    public void enterPin(String pin) {
        currentState.enterPin(this, pin);
    }

    public void selectOperation(TransactionType type) {
        currentState.selectOperation(this, type);
    }

    public void withdrawCash(int amount) {
        currentState.withdrawCash(this, amount);
    }

    public void cancelAndEjectCard() {
        currentState.cancelAndEjectCard(this);
    }



    public Map<Integer, Integer> calculateNotes(int amount) {
        Map<Integer, Integer> allocation = new LinkedHashMap<>();
        int remaining = amount;
        for (Map.Entry<Integer, Integer> entry : noteInventory.entrySet()) {
            int denom = entry.getKey();
            int available = entry.getValue();
            int needed = Math.min(remaining / denom, available);
            if (needed > 0) {
                allocation.put(denom, needed);
                remaining -= needed * denom;
            }
        }
        return remaining == 0 ? allocation : Collections.emptyMap();
    }

    public void deductNotes(Map<Integer, Integer> dispensed) {
        dispensed.forEach((denom, count) ->
                noteInventory.put(denom, noteInventory.get(denom) - count));
    }



    public void incrementFailedPinAttempts() {
        this.failedPinAttempts++;
    }

    public Integer getMaxRetryAttempts() {
        return ATM.MAX_PIN_ATTEMPTS;
    }
}
