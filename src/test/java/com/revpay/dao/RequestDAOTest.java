package com.revpay.dao;

import com.revpay.util.DBConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

class RequestDAOTest {

    private RequestDAO requestDAO;
    private final int senderId = 1;
    private final int receiverId = 2;

    @BeforeEach
    void setUp() {
        requestDAO = new RequestDAO();
        resetRequests();
    }

    void resetRequests() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement("DELETE FROM money_requests")) {
            ps.executeUpdate();
        } catch (Exception e) {
            fail("Reset failed");
        }
    }

    @Test
    void testCreateMoneyRequest() {
        requestDAO.createRequest(senderId, receiverId, 200);

        assertEquals("PENDING", getStatus());
    }

    @Test
    void testDeclineRequestStatus() {
        requestDAO.createRequest(senderId, receiverId, 150);

        int requestId = getRequestId();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "UPDATE money_requests SET status='DECLINED' WHERE request_id=?")) {

            ps.setInt(1, requestId);
            ps.executeUpdate();
        } catch (Exception e) {
            fail();
        }

        assertEquals("DECLINED", getStatus());
    }

    int getRequestId() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT request_id FROM money_requests " +
                                     "ORDER BY request_id DESC FETCH FIRST 1 ROWS ONLY")) {

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (Exception e) {
            return -1;
        }
    }

    String getStatus() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT status FROM money_requests")) {

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getString(1);
        } catch (Exception e) {
            return null;
        }
    }
}
