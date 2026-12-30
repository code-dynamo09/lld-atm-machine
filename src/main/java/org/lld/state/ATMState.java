package org.lld.state;

import org.lld.context.ATM;
import org.lld.models.Card;
import org.lld.models.TransactionType;

public interface ATMState {
    default void insertCard(ATM atm, Card card) {
        throw new IllegalStateException("Operation [insertCard] not allowed in " + this.getClass().getSimpleName());
    }

    default void enterPin(ATM atm, String pin) {
        throw new IllegalStateException("Operation [enterPin] not allowed in " + this.getClass().getSimpleName());
    }

    default void selectOperation(ATM atm, TransactionType type) {
        throw new IllegalStateException("Operation [selectOperation] not allowed in " + this.getClass().getSimpleName());
    }

    default void withdrawCash(ATM atm, double amount) {
        throw new IllegalStateException("Operation [withdrawCash] not allowed in " + this.getClass().getSimpleName());
    }

    default void cancelAndEjectCard(ATM atm) {
        throw new IllegalStateException("Operation [cancelAndEjectCard] not allowed in " + this.getClass().getSimpleName());
    }

    ATMState getState();
}
