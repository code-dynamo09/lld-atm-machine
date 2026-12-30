package org.lld.api;

import org.lld.dtos.CreateTransactionRequestDTO;
import org.lld.dtos.UpdateATMStateRequestDTO;
import org.lld.dtos.ValidatePinRequestDTO;
import org.lld.dtos.WithdrawAmountRequestDTO;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BankServiceImpl implements BankApi{
    private Map<String, Double> accountBalances;
    private Map<String, String> cardPins;
    /*
    * idempotencyStore maps a unique transaction ID (txnId) to its cached
    * ApiResponse<Double> result so that duplicate network retries
    * for the same withdrawal do not deduct money twice.
    * */
    private Map<String, APIResponse<Double>> idempotencyStore;
    public BankServiceImpl() {
        this.accountBalances = new ConcurrentHashMap<>();
        this.cardPins = new ConcurrentHashMap<>();
        this.idempotencyStore = new ConcurrentHashMap<>();
        
        initialiseDatastores();

    }

    // Here I am treating Card number mapped to account number
    // so just using card number every where in the code base instead of account number

    private void initialiseDatastores() {
        cardPins.put("1234-5678-9012", "4321");
        accountBalances.put("1234-5678-9012", 2500000.00);
//        idempotencyStore.put("txn-001",
//                new APIResponse<>(true, "Transaction Initiated", 1000.00));
    }

    private void simulateApiLatency(String endpoint) {
        try {
            System.out.println("[BankServer API] POST " + endpoint);
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    @Override
    public APIResponse<String> createTransaction(CreateTransactionRequestDTO createTransactionRequestDTO) {
        simulateApiLatency("/api/v1/transactions/");
        String txnId = UUID.randomUUID().toString();
        return new APIResponse<>(true, "Transaction Initiated", txnId);
    }

    @Override
    public APIResponse<Boolean> validatePin(ValidatePinRequestDTO validatePinDTO) {
        String pin = validatePinDTO.getPin();
        String cardNumber = validatePinDTO.getCardNumber();

        simulateApiLatency("/api/v1/validate-pin/");
        String storedPin = cardPins.get(cardNumber);
        if (storedPin != null && storedPin.equals(pin)) {
            return new APIResponse<>(true, "PIN validation successful", true);
        } else {
            return new APIResponse<>(false, "Invalid PIN", false);
        }
    }

    @Override
    public APIResponse<Double> getAccountBalance(String accountNumber) {
        simulateApiLatency("/api/v1/accounts/" + accountNumber + "/balance/");
        Double balance = accountBalances.get(accountNumber);
        if (balance != null) {
            return new APIResponse<>(true, "Account balance retrieved successfully", balance);
        } else {
            return new APIResponse<>(false, "Account not found", null);
        }
    }



    @Override
    public synchronized APIResponse<Double> withdrawAmount(WithdrawAmountRequestDTO withdrawAmountRequestDTO) {
        String txnId = withdrawAmountRequestDTO.getTxnId();
        if (idempotencyStore.containsKey(txnId)) {
            return idempotencyStore.get(txnId);
        }
        simulateApiLatency("/api/v1/accounts/" + withdrawAmountRequestDTO.getCardNumber() + "/withdraw/");

        String accountNumber = withdrawAmountRequestDTO.getCardNumber();
        Double currentBalance = accountBalances.get(accountNumber);
        if (currentBalance != null && currentBalance >= withdrawAmountRequestDTO.getAmount()) {
            Double newBalance = currentBalance - withdrawAmountRequestDTO.getAmount();
            accountBalances.put(accountNumber, newBalance);
            APIResponse<Double> response = new APIResponse<>(true, "Withdrawal successful", newBalance);
            idempotencyStore.put(txnId, response);
            return response;
        } else {
            APIResponse<Double> response = new APIResponse<>(false, "Insufficient balance", null);
            idempotencyStore.put(txnId, response);
            return response;
        }
    }

    @Override
    public APIResponse<Boolean> updateAtmState(UpdateATMStateRequestDTO updateATMStateRequestDTO) {
        simulateApiLatency("/api/v1/atm/state/");
        // For simplicity, we just return success without actual state management
        return new APIResponse<>(true, "ATM state updated successfully", true);
    }
}
