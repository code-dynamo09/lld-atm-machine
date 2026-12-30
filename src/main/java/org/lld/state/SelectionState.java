package org.lld.state;

import org.lld.api.APIResponse;
import org.lld.context.ATM;
import org.lld.models.TransactionType;

public class SelectionState implements ATMState{
    @Override
    public void selectOperation(ATM atm, TransactionType type) {
        switch (type) {
            case WITHDRAWAL:
                System.out.println("[ATM] Withdrawal selected. Enter amount.");
                atm.setCurrentState(new WithdrawState());
                break;
            case BALANCE_ENQUIRY:
                APIResponse<Double> res = atm.getBankService()
                        .getAccountBalance(atm.getCurrentCard().getCardNumber());
                System.out.println(res.isSuccess()
                        ? "[ATM] Available Balance: ₹" + res.getData()
                        : "[ATM] Failed to fetch balance: " + res.getMessage());
                cancelAndEjectCard(atm);
                break;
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
