package org.lld.state;

import org.lld.api.APIResponse;
import org.lld.context.ATM;
import org.lld.dtos.WithdrawAmountRequestDTO;

import java.util.Map;

public class WithdrawState implements ATMState{
    @Override
    public void withdrawCash(ATM atm, double amount) {
        if (amount <= 0) {
            System.out.println("[ATM] Invalid amount.");
            cancelAndEjectCard(atm);
            return;
        }

        // Step 1: Check local note denominations BEFORE calling Bank API
        Map<Integer, Integer> notesToDispense = atm.calculateNotes((int) amount);
        if (notesToDispense.isEmpty()) {
            System.out.println("[ATM] Unable to dispense exact amount with available notes.");
            cancelAndEjectCard(atm);
           return;
        }

        // Step2: call bankAPI
        WithdrawAmountRequestDTO withdrawAmountRequestDTO = new WithdrawAmountRequestDTO(atm.getCurrentTransactionId(), atm.getCurrentCard().getCardNumber(), amount);
        APIResponse<Double> response = atm.getBankService().withdrawAmount(withdrawAmountRequestDTO);
        if(response.isSuccess()) {
            System.out.println("[ATM] Withdrawal successful. Dispensing cash... = "+ amount);
            atm.deductNotes(notesToDispense);
            System.out.println("[ATM] Please collect your cash. : "+ notesToDispense);
            atm.setCurrentState(new IdleState());
        } else {
            System.out.println("[ATM] Withdrawal failed: " + response.getMessage());
            cancelAndEjectCard(atm);
        }

    }

    public void cancelAndEjectCard(ATM atm) {
        System.out.println("[ATM] Transaction cancelled. Ejecting card...");
        atm.resetSession();
    }

    @Override
    public ATMState getState() {
        return this;
    }
}
