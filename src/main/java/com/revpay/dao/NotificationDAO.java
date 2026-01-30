package com.revpay.dao;

import com.revpay.util.DBConnection;
import java.sql.*;

public class NotificationDAO {

    public void notify(int userId, String message) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO notifications(user_id, message) VALUES (?,?)");
            ps.setInt(1, userId);
            ps.setString(2, message);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ResultSet getUnread(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM notifications WHERE user_id=? AND is_read='N'");
        ps.setInt(1, userId);
        return ps.executeQuery();
    }

    public void markRead(int notifId) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE notifications SET is_read='Y' WHERE notif_id=?");
            ps.setInt(1, notifId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
