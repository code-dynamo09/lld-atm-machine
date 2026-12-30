package org.lld.state;

import org.lld.api.APIResponse;
import org.lld.context.ATM;
import org.lld.dtos.CreateTransactionRequestDTO;
import org.lld.models.Card;

public class IdleState implements ATMState {
    @Override
    public void insertCard(ATM atm, Card card) {
        System.out.println("[ATM] Card inserted: " + card.getCardNumber());
        atm.setCurrentCard(card);
        CreateTransactionRequestDTO createTransactionRequestDTO = new CreateTransactionRequestDTO(atm.getAtmId());
        // create transactionApi call
        APIResponse<String> response = atm.getBankService().createTransaction(createTransactionRequestDTO);

        if (response.isSuccess()) {
            atm.setCurrentTransactionId(response.getData());
            atm.setCurrentState(new HasCardState());
            atm.setCurrentCard(card);
        } else {
            System.out.println("[ATM] Failed to create transaction: " + response.getMessage());
        }
    }

    @Override
    public ATMState getState() {
        return this;
    }
}
