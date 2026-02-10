package com.revpay;

import com.revpay.dao.*;
import com.revpay.model.User;
import com.revpay.security.PasswordUtil;

import java.util.Scanner;

public class RevPayApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        UserDAO userDAO = new UserDAO();
        WalletDAO walletDAO = new WalletDAO();
        TransactionDAO txDAO = new TransactionDAO();
        RequestDAO reqDAO = new RequestDAO();
        NotificationDAO notifDAO = new NotificationDAO();

        System.out.println("=== Welcome to RevPay ===");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.print("Choose option: ");

        String input = sc.nextLine();
        if (!input.matches("\\d+")) {
            System.out.println("Invalid input");
            return;
        }

        int choice = Integer.parseInt(input);

        // ================= REGISTER =================
        if (choice == 1) {

            User user = new User();

            System.out.print("Full Name: ");
            user.setFullName(sc.nextLine());

            System.out.print("Email: ");
            user.setEmail(sc.nextLine());

            System.out.print("Phone: ");
            user.setPhone(sc.nextLine());

            System.out.print("Password: ");
            user.setPassword(sc.nextLine());

            System.out.print("Transaction PIN: ");
            user.setPin(sc.nextLine());

            if (userDAO.register(user)) {
                System.out.println("Registration successful");
            } else {
                System.out.println("Registration failed");
            }
        }

        // ================= LOGIN =================
        else if (choice == 2) {

            System.out.print("Email: ");
            String email = sc.nextLine();

            System.out.print("Password: ");
            String password = sc.nextLine();

            User user = userDAO.login(email, password);

            if (user == null) {
                System.out.println("Invalid Credentials");
                return;
            }

            System.out.println("Login Successful");
            System.out.println("Welcome " + user.getFullName());

            walletDAO.createWalletIfNotExists(user.getUserId());

            // ================= MAIN MENU =================
            while (true) {

                System.out.println("\n--- Main Menu ---");
                System.out.println("1. View Balance");
                System.out.println("2. Add Money");
                System.out.println("3. Send Money");
                System.out.println("4. Transaction History");
                System.out.println("5. Request Money");
                System.out.println("6. View Notifications");
                System.out.println("7. Handle Money Requests");
                System.out.println("8. Logout");
                System.out.print("Choose option: ");

                String optInput = sc.nextLine();
                if (!optInput.matches("\\d+")) {
                    System.out.println("Enter valid number");
                    continue;
                }

                int opt = Integer.parseInt(optInput);

                // -------- VIEW BALANCE --------
                if (opt == 1) {
                    double bal = walletDAO.getBalance(user.getUserId());
                    System.out.printf("Wallet Balance: Rs. %.2f%n", bal);
                }

                // -------- ADD MONEY --------
                else if (opt == 2) {
                    System.out.print("Enter amount: ");
                    double amt = Double.parseDouble(sc.nextLine());

                    walletDAO.addMoney(user.getUserId(), amt);
                    txDAO.save(user.getUserId(), user.getUserId(), amt, "ADD_MONEY");

                    System.out.println("Money added successfully");
                }

                // -------- SEND MONEY --------
                else if (opt == 3) {

                    System.out.print("Enter Receiver Email: ");
                    String receiverEmail = sc.nextLine();

                    int receiverId = userDAO.getUserIdByEmail(receiverEmail);
                    if (receiverId == -1) {
                        System.out.println("User not found");
                        continue;
                    }

                    System.out.print("Enter Amount: ");
                    double amt = Double.parseDouble(sc.nextLine());

                    System.out.print("Enter Transaction PIN: ");
                    String txPin = sc.nextLine();

                    if (!PasswordUtil.verify(txPin, user.getPin())) {
                        System.out.println("Invalid Transaction PIN");
                        continue;
                    }

                    if (walletDAO.deductMoney(user.getUserId(), amt)) {

                        walletDAO.addMoney(receiverId, amt);
                        txDAO.save(user.getUserId(), receiverId, amt, "SEND");

                        notifDAO.notify(
                                receiverId,
                                "You received Rs. " + String.format("%.2f", amt)
                                        + " from " + user.getFullName()
                        );

                        System.out.println("Money sent successfully");

                    } else {
                        System.out.println("Insufficient balance");
                    }
                }

                // -------- TRANSACTION HISTORY --------
                else if (opt == 4) {
                    txDAO.printHistory(user.getUserId());
                }

                // -------- REQUEST MONEY --------
                else if (opt == 5) {

                    System.out.print("Enter Receiver Email: ");
                    String emailReq = sc.nextLine();

                    int receiverId = userDAO.getUserIdByEmail(emailReq);
                    if (receiverId == -1) {
                        System.out.println("User not found");
                        continue;
                    }

                    System.out.print("Enter Amount: ");
                    double amt = Double.parseDouble(sc.nextLine());

                    reqDAO.createRequest(user.getUserId(), receiverId, amt);
                    notifDAO.notify(
                            receiverId,
                            "Money request of Rs. " + String.format("%.2f", amt) + " received"
                    );

                    System.out.println("Money request sent");
                }

                // -------- VIEW NOTIFICATIONS --------
                else if (opt == 6) {
                    notifDAO.showAndMark(user.getUserId());
                }

                // -------- HANDLE MONEY REQUESTS --------
                else if (opt == 7) {
                    reqDAO.handleRequests(
                            user.getUserId(),
                            user.getPin(),
                            walletDAO, txDAO, notifDAO
                    );
                }

                // -------- LOGOUT --------
                else if (opt == 8) {
                    System.out.println("Logged out successfully");
                    break;
                }
            }
        }

        sc.close();
    }
}
