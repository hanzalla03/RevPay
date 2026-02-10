package com.revpay.dao;

import com.revpay.security.PasswordUtil;
import com.revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class RequestDAO {

    // ================= CREATE REQUEST =================
    public void createRequest(int senderId, int receiverId, double amount) {

        String sql =
                "INSERT INTO money_requests " +
                        "(sender_id, receiver_id, amount, status) " +
                        "VALUES (?,?,?, 'PENDING')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setDouble(3, amount);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= HANDLE REQUESTS (PAY WITH PIN) =================
    public void handleRequests(
            int userId,
            String userPin,
            WalletDAO walletDAO,
            TransactionDAO txDAO,
            NotificationDAO notifDAO) {

        String selectSql =
                "SELECT request_id, sender_id, amount " +
                        "FROM money_requests " +
                        "WHERE receiver_id=? AND status='PENDING'";

        String updateSql =
                "UPDATE money_requests SET status=? WHERE request_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement psSelect = con.prepareStatement(selectSql);
             PreparedStatement psUpdate = con.prepareStatement(updateSql)) {

            psSelect.setInt(1, userId);
            ResultSet rs = psSelect.executeQuery();

            Scanner sc = new Scanner(System.in);
            boolean found = false;

            while (rs.next()) {
                found = true;

                int requestId = rs.getInt("request_id");
                int senderId = rs.getInt("sender_id");
                double amount = rs.getDouble("amount");

                System.out.println("\nRequest ID: " + requestId +
                        " | Amount: ₹" + amount +
                        " | From User: " + senderId);

                System.out.print("1.Pay  2.Decline : ");
                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 1) {

                    System.out.print("Enter Transaction PIN: ");
                    String txPin = sc.nextLine();

                    if (!PasswordUtil.verify(txPin, userPin)) {
                        System.out.println("Invalid Transaction PIN");
                        continue;
                    }

                    if (walletDAO.deductMoney(userId, amount)) {

                        walletDAO.addMoney(senderId, amount);
                        txDAO.save(userId, senderId, amount, "REQUEST_PAY");

                        psUpdate.setString(1, "ACCEPTED");
                        psUpdate.setInt(2, requestId);
                        psUpdate.executeUpdate();

                        notifDAO.notify(senderId,
                                "Your request of ₹" + amount + " was paid");

                        System.out.println("Payment successful");

                    } else {
                        System.out.println("Insufficient balance");
                    }

                } else {

                    psUpdate.setString(1, "DECLINED");
                    psUpdate.setInt(2, requestId);
                    psUpdate.executeUpdate();

                    notifDAO.notify(senderId,
                            "Your request of ₹" + amount + " was declined");

                    System.out.println("Request declined");
                }
            }

            if (!found) {
                System.out.println("No pending requests");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
