package com.revpay.dao;

import com.revpay.util.DBConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

class NotificationDAOTest {

    private NotificationDAO notificationDAO;
    private final int userId = 1;

    @BeforeEach
    void setUp() {
        notificationDAO = new NotificationDAO();
        resetNotifications();
    }

    void resetNotifications() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement("DELETE FROM notifications")) {
            ps.executeUpdate();
        } catch (Exception e) {
            fail("DB reset failed");
        }
    }

    @Test
    void testNotifyCreatesNotification() {
        notificationDAO.notify(userId, "JUnit test notification");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT COUNT(*) FROM notifications WHERE user_id=?")) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            rs.next();

            assertEquals(1, rs.getInt(1));
        } catch (Exception e) {
            fail();
        }
    }

    @Test
    void testShowAndMarkMarksNotificationAsRead() {
        // insert notification
        notificationDAO.notify(userId, "Read test");

        // method under test
        notificationDAO.showAndMark(userId);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT is_read FROM notifications WHERE user_id=?")) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            rs.next();

            assertEquals("Y", rs.getString("is_read"));
        } catch (Exception e) {
            fail();
        }
    }
}
