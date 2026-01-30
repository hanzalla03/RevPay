package com.revpay.dao;

import com.revpay.util.DBConnection;
import java.sql.*;

public class WalletDAO {

    public void createWalletIfNotExists(int userId) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO wallet(user_id, balance) " +
                            "SELECT ?, 0 FROM dual WHERE NOT EXISTS " +
                            "(SELECT 1 FROM wallet WHERE user_id = ?)"
            );
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public double getBalance(int userId) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps =
                    con.prepareStatement("SELECT balance FROM wallet WHERE user_id=?");
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void addMoney(int userId, double amount) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps =
                    con.prepareStatement(
                            "UPDATE wallet SET balance = balance + ? WHERE user_id=?");
            ps.setDouble(1, amount);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean deductMoney(int userId, double amount) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps =
                    con.prepareStatement(
                            "UPDATE wallet SET balance = balance - ? " +
                                    "WHERE user_id=? AND balance >= ?");
            ps.setDouble(1, amount);
            ps.setInt(2, userId);
            ps.setDouble(3, amount);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
