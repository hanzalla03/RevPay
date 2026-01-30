package com.revpay.dao;

import com.revpay.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class TransactionDAO {

    public void save(int senderId, int receiverId, double amount, String type) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps =
                    con.prepareStatement(
                            "INSERT INTO transactions(sender_id, receiver_id, amount, tx_type) " +
                                    "VALUES (?,?,?,?)");

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setDouble(3, amount);
            ps.setString(4, type);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
