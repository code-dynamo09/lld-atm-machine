package org.lld.dtos;

import lombok.Getter;

@Getter
public class WithdrawAmountRequestDTO {

    private final String txnId;
    private final String cardNumber;
    private final double amount;

    public WithdrawAmountRequestDTO(String txnId, String cardNumber, double amount) {
        this.txnId = txnId;
        this.cardNumber = cardNumber;
        this.amount = amount;
    }
}
