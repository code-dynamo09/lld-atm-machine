package org.lld.dtos;

import lombok.Getter;

@Getter
public class ValidatePinRequestDTO {
    private final String cardNumber;
    private final String pin;

    public ValidatePinRequestDTO(String cardNumber, String pin) {
        this.cardNumber = cardNumber;
        this.pin = pin;
    }
}
