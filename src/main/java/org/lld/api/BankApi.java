package org.lld.api;

import org.lld.dtos.CreateTransactionRequestDTO;
import org.lld.dtos.UpdateATMStateRequestDTO;
import org.lld.dtos.ValidatePinRequestDTO;
import org.lld.dtos.WithdrawAmountRequestDTO;

public interface BankApi {

    APIResponse<String> createTransaction(CreateTransactionRequestDTO createTransactionRequestDTO);
    APIResponse<Double> getAccountBalance(String accountNumber);
    APIResponse<Boolean> validatePin(ValidatePinRequestDTO validatePinDTO);
    APIResponse<Double> withdrawAmount(WithdrawAmountRequestDTO withdrawAmountRequestDTO);
    APIResponse<Boolean> updateAtmState(UpdateATMStateRequestDTO updateATMStateRequestDTO);



}
