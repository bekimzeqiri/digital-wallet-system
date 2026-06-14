package edu.university.wallet;

import edu.university.wallet.model.UserAccount;
import edu.university.wallet.service.UserService;
import edu.university.wallet.service.WalletService;

import java.math.BigDecimal;

public class DigitalWalletApplication {
    public static void main(String[] args) {
        UserService userService = new UserService();
        WalletService walletService = new WalletService(userService);

        UserAccount alice = userService.createUser("Alice Johnson", "alice@example.com");
        UserAccount bob = userService.createUser("Bob Smith", "bob@example.com");

        walletService.deposit(alice.getId(), new BigDecimal("100.00"));
        walletService.transfer(alice.getId(), bob.getId(), new BigDecimal("25.50"));

        System.out.println(alice);
        System.out.println(bob);
    }
}
