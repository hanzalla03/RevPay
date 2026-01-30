package com.revpay.dao;

import com.revpay.util.DBConnection;
import java.sql.*;

public class RequestDAO {

    public void createRequest(int senderId, int receiverId, double amount) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO money_requests(sender_id, receiver_id, amount, status) VALUES (?,?,?,?)");
            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setDouble(3, amount);
            ps.setString(4, "PENDING");
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ResultSet getPendingForUser(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM money_requests WHERE receiver_id=? AND status='PENDING'");
        ps.setInt(1, userId);
        return ps.executeQuery();
    }

    public void updateStatus(int requestId, String status) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE money_requests SET status=? WHERE request_id=?");
            ps.setString(1, status);
            ps.setInt(2, requestId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
