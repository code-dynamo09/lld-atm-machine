package org.lld.models;

import lombok.Getter;
@Getter
public class Card {

    private final String cardNumber;
    private final String cardHolderName;
    private String pin;
    private final CardType cardType;
//    private final String expiryDate;

    public Card(String cardNumber, String cardHolderName, String pin, CardType cardType) {
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.pin = pin;
        this.cardType = cardType;
//        this.expiryDate = expiryDate;
    }

}
