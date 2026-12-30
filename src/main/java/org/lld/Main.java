package org.lld;

import org.lld.api.BankApi;
import org.lld.api.BankServiceImpl;
import org.lld.context.ATM;
import org.lld.models.Card;
import org.lld.models.CardType;
import org.lld.models.TransactionType;

import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        BankApi bankService = new BankServiceImpl();
        Map<Integer, Integer> initialCash = Map.of(
                2000, 5,
                500, 10,
                200, 10,
                100, 10
        );

        System.out.println("=== Initializing ATM ===");
        ATM atm = new ATM("ATM-GWL-01", bankService, null, initialCash);
        Card card = new Card("1234-5678-9012", "ABC","ACC-1001", CardType.DEBIT);

        System.out.println("\n=== Flow 1: Balance Inquiry ===");
        atm.insertCard(card);
        atm.enterPin("4321");
        atm.selectOperation(TransactionType.BALANCE_ENQUIRY);

        System.out.println("\n=== Flow 2: Cash Withdrawal (₹3,800) ===");
        atm.insertCard(card);
        atm.enterPin("9999"); // Wrong PIN attempt 1
        atm.enterPin("4321"); // Valid PIN
        atm.selectOperation(TransactionType.WITHDRAWAL);
        atm.withdrawCash(3800);
    }

}