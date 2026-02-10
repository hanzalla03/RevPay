package com.revpay.dao;

import com.revpay.util.DBConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class NotificationDAO {

    private static final Logger logger =
            LogManager.getLogger(NotificationDAO.class);

    // ================= CREATE NOTIFICATION =================
    public void notify(int userId, String message) {

        String sql =
                "INSERT INTO notifications (user_id, message, is_read) " +
                        "VALUES (?,?, 'N')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, message);
            ps.executeUpdate();

            logger.info("Notification sent to user {} : {}",
                    userId, message);

        } catch (Exception e) {
            logger.error("Error creating notification", e);
        }
    }

    // ================= SHOW & MARK READ =================
    public void showAndMark(int userId) {

        String selectSql =
                "SELECT notif_id, message " +
                        "FROM notifications " +
                        "WHERE user_id=? AND is_read='N'";

        String updateSql =
                "UPDATE notifications SET is_read='Y' WHERE notif_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement psSelect =
                     con.prepareStatement(selectSql);
             PreparedStatement psUpdate =
                     con.prepareStatement(updateSql)) {

            psSelect.setInt(1, userId);
            ResultSet rs = psSelect.executeQuery();

            System.out.println("\n--- Notifications ---");

            boolean hasAny = false;

            while (rs.next()) {
                hasAny = true;
                int notifId = rs.getInt("notif_id");
                String msg = rs.getString("message");

                System.out.println(msg);

                psUpdate.setInt(1, notifId);
                psUpdate.executeUpdate();
            }

            if (!hasAny) {
                System.out.println("No new notifications");
            }

            logger.info("Notifications fetched for user {}",
                    userId);

        } catch (Exception e) {
            logger.error("Error fetching notifications", e);
        }
    }
}
