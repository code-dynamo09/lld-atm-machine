package org.lld.state;

import org.lld.api.APIResponse;
import org.lld.context.ATM;
import org.lld.dtos.ValidatePinRequestDTO;

public class HasCardState implements ATMState{
    @Override
    public void enterPin(ATM atm, String pin) {
        ValidatePinRequestDTO validatePinRequestDTO = new ValidatePinRequestDTO(atm.getCurrentCard().getCardNumber(), pin);
        APIResponse<Boolean> response = atm.getBankService().validatePin(validatePinRequestDTO);
        if (response.isSuccess() && Boolean.TRUE.equals(response.getData())) {
            atm.setCurrentState(new SelectionState());
        } else {
            atm.incrementFailedPinAttempts();
            int left = atm.getMaxRetryAttempts() - atm.getFailedPinAttempts();
            System.out.println("[ATM] Incorrect PIN. Attempts remaining: " + left);
            if (left <= 0) {
                System.out.println("[ATM] Max PIN attempts reached.");
                cancelAndEjectCard(atm);
            }
        }
    }
    @Override
    public void cancelAndEjectCard(ATM atm) {
        System.out.println("[ATM] Ejecting card...");
        atm.resetSession();
    }


    @Override
    public ATMState getState() {
        return this;
    }
}
