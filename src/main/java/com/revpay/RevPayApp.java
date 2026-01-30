package com.revpay;

import com.revpay.dao.*;
import com.revpay.model.User;
import com.revpay.security.PasswordUtil;
import com.revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class RevPayApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UserDAO userDAO = new UserDAO();

        System.out.println("=== Welcome to RevPay ===");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.print("Choose option: ");

        int choice = Integer.parseInt(sc.nextLine());

        // ===================== REGISTER =====================
        if (choice == 1) {

            User user = new User();

            System.out.print("Enter Full Name: ");
            user.setFullName(sc.nextLine());

            System.out.print("Enter Email: ");
            user.setEmail(sc.nextLine());

            System.out.print("Enter Phone: ");
            user.setPhone(sc.nextLine());

            System.out.print("Enter Password: ");
            user.setPassword(sc.nextLine());

            System.out.print("Enter Transaction PIN: ");
            user.setPin(sc.nextLine());

            if (userDAO.register(user)) {
                System.out.println("User Registered Successfully");
            } else {
                System.out.println("Registration Failed");
            }
        }

        // ===================== LOGIN =====================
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

            System.out.print("Enter Transaction PIN: ");
            String pin = sc.nextLine();

            if (!PasswordUtil.verify(pin, user.getPin())) {
                System.out.println("Invalid PIN");
                return;
            }

            System.out.println("PIN Verified");

            // ===================== DAO OBJECTS =====================
            WalletDAO walletDAO = new WalletDAO();
            TransactionDAO txDAO = new TransactionDAO();
            RequestDAO reqDAO = new RequestDAO();
            NotificationDAO notifDAO = new NotificationDAO();

            // create wallet if not exists
            walletDAO.createWalletIfNotExists(user.getUserId());

            // ===================== WALLET MENU =====================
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

                int opt = Integer.parseInt(sc.nextLine());

                // -------- VIEW BALANCE --------
                if (opt == 1) {
                    double bal = walletDAO.getBalance(user.getUserId());
                    System.out.println("Current Balance: ₹" + bal);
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
                    System.out.print("Enter Receiver User ID: ");
                    int receiverId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter Amount: ");
                    double amt = Double.parseDouble(sc.nextLine());

                    boolean success =
                            walletDAO.deductMoney(user.getUserId(), amt);

                    if (success) {
                        walletDAO.addMoney(receiverId, amt);
                        txDAO.save(user.getUserId(), receiverId, amt, "SEND");
                        notifDAO.notify(receiverId,
                                "You received ₹" + amt + " from " + user.getFullName());

                        System.out.println("Money sent successfully");
                    } else {
                        System.out.println("Insufficient balance");
                    }
                }

                // -------- TRANSACTION HISTORY --------
                else if (opt == 4) {
                    try {
                        Connection con = DBConnection.getConnection();
                        PreparedStatement ps = con.prepareStatement(
                                "SELECT * FROM transactions WHERE sender_id=? OR receiver_id=? ORDER BY tx_date DESC");
                        ps.setInt(1, user.getUserId());
                        ps.setInt(2, user.getUserId());

                        ResultSet rs = ps.executeQuery();
                        System.out.println("---- Transaction History ----");
                        while (rs.next()) {
                            System.out.println(
                                    rs.getInt("tx_id") + " | " +
                                            rs.getString("tx_type") + " | ₹" +
                                            rs.getDouble("amount") + " | " +
                                            rs.getTimestamp("tx_date"));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // -------- REQUEST MONEY --------
                else if (opt == 5) {
                    System.out.print("Enter User ID to request from: ");
                    int fromId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter Amount: ");
                    double amt = Double.parseDouble(sc.nextLine());

                    reqDAO.createRequest(user.getUserId(), fromId, amt);
                    notifDAO.notify(fromId,
                            "Money request of ₹" + amt + " received");

                    System.out.println("Money request sent");
                }

                // -------- VIEW NOTIFICATIONS --------
                else if (opt == 6) {
                    try {
                        ResultSet rs = notifDAO.getUnread(user.getUserId());
                        System.out.println("---- Notifications ----");
                        while (rs.next()) {
                            int nid = rs.getInt("notif_id");
                            System.out.println(rs.getString("message"));
                            notifDAO.markRead(nid);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // -------- HANDLE MONEY REQUESTS --------
                else if (opt == 7) {
                    try {
                        ResultSet rs = reqDAO.getPendingForUser(user.getUserId());
                        while (rs.next()) {
                            int rid = rs.getInt("request_id");
                            int senderId = rs.getInt("sender_id");
                            double amt = rs.getDouble("amount");

                            System.out.println("Request #" + rid +
                                    " ₹" + amt + " from User " + senderId);
                            System.out.print("1.Accept  2.Decline: ");
                            int c = Integer.parseInt(sc.nextLine());

                            if (c == 1) {
                                if (walletDAO.deductMoney(user.getUserId(), amt)) {
                                    walletDAO.addMoney(senderId, amt);
                                    txDAO.save(user.getUserId(), senderId, amt, "REQUEST_PAY");
                                    reqDAO.updateStatus(rid, "ACCEPTED");
                                    notifDAO.notify(senderId,
                                            "Your request of ₹" + amt + " was accepted");
                                    System.out.println("Request accepted");
                                } else {
                                    System.out.println("Insufficient balance");
                                }
                            } else {
                                reqDAO.updateStatus(rid, "DECLINED");
                                notifDAO.notify(senderId,
                                        "Your request of ₹" + amt + " was declined");
                                System.out.println("Request declined");
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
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
