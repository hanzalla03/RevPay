package com.revpay.dao;

import com.revpay.util.DBConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TransactionDAO {

    private static final Logger logger =
            LogManager.getLogger(TransactionDAO.class);

    public void save(int senderId, int receiverId, double amount, String type) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "INSERT INTO transactions(sender_id, receiver_id, amount, tx_type) VALUES (?,?,?,?)")) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setDouble(3, amount);
            ps.setString(4, type);
            ps.executeUpdate();

        } catch (Exception e) {
            logger.error("Error saving transaction", e);
        }
    }

    // Rs added, ₹ NOT used, amount kept as-is (1.0E9 allowed)
    public void printHistory(int userId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT sender_id, receiver_id, amount, tx_type " +
                                     "FROM transactions " +
                                     "WHERE sender_id=? OR receiver_id=? " +
                                     "ORDER BY tx_date DESC")) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- Transaction History ---");

            while (rs.next()) {

                int from = rs.getInt("sender_id");
                int to = rs.getInt("receiver_id");
                double amount = rs.getDouble("amount");
                String type = rs.getString("tx_type");

                // ✅ FINAL OUTPUT STYLE
                System.out.println(
                        "From: " + from +
                                " | To: " + to +
                                " | Rs " + amount +
                                " | Type: " + type
                );
            }

            logger.info("Transaction history fetched for user {}", userId);

        } catch (Exception e) {
            logger.error("Error fetching transaction history", e);
        }
    }
}
