package com.revpay.dao;

import com.revpay.util.DBConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class WalletDAO {

    private static final Logger logger =
            LogManager.getLogger(WalletDAO.class);

    // Create wallet if not exists
    public void createWalletIfNotExists(int userId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO wallet(user_id, balance) " +
                             "SELECT ?, 0 FROM dual WHERE NOT EXISTS " +
                             "(SELECT 1 FROM wallet WHERE user_id = ?)")) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.executeUpdate();

            logger.info("Wallet ensured for userId={}", userId);

        } catch (Exception e) {
            logger.error("Error creating wallet for userId=" + userId, e);
        }
    }

    // Get wallet balance
    public double getBalance(int userId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT balance FROM wallet WHERE user_id=?")) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                logger.info("Fetched balance userId={}, balance={}", userId, balance);
                return balance;
            }

        } catch (Exception e) {
            logger.error("Error fetching balance", e);
        }
        return 0;
    }

    // Add money to wallet
    public void addMoney(int userId, double amount) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "UPDATE wallet SET balance = balance + ? WHERE user_id=?")) {

            ps.setDouble(1, amount);
            ps.setInt(2, userId);
            ps.executeUpdate();

            logger.info("Money added userId={}, amount={}", userId, amount);

        } catch (Exception e) {
            logger.error("Error adding money", e);
        }
    }

    // Deduct money (with balance check)
    public boolean deductMoney(int userId, double amount) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "UPDATE wallet SET balance = balance - ? " +
                                     "WHERE user_id=? AND balance >= ?")) {

            ps.setDouble(1, amount);
            ps.setInt(2, userId);
            ps.setDouble(3, amount);

            boolean success = ps.executeUpdate() > 0;
            logger.info("Money deducted userId={}, amount={}, success={}",
                    userId, amount, success);

            return success;

        } catch (Exception e) {
            logger.error("Error deducting money", e);
            return false;
        }
    }

    // 🔥 ONLY FOR JUNIT TESTING (IMPORTANT)
    public void resetBalance(int userId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "UPDATE wallet SET balance = 0 WHERE user_id=?")) {

            ps.setInt(1, userId);
            ps.executeUpdate();

            logger.info("Wallet balance reset for userId={}", userId);

        } catch (Exception e) {
            logger.error("Error resetting wallet balance", e);
        }
    }
}
