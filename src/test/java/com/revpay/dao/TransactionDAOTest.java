package com.revpay.dao;

import com.revpay.util.DBConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

class TransactionDAOTest {

    private TransactionDAO transactionDAO;

    private static final int SENDER_ID = 108;
    private static final int RECEIVER_ID = 109;

    @BeforeEach
    void setUp() throws Exception {
        transactionDAO = new TransactionDAO();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement("DELETE FROM transactions")) {
            ps.executeUpdate();
        }
    }

    @Test
    void testSaveTransaction() throws Exception {

        transactionDAO.save(SENDER_ID, RECEIVER_ID, 2000, "TRANSFER");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT sender_id, receiver_id, amount, tx_type FROM transactions")) {

            ResultSet rs = ps.executeQuery();
            assertTrue(rs.next(), "Transaction not inserted");

            assertEquals(SENDER_ID, rs.getInt("sender_id"));
            assertEquals(RECEIVER_ID, rs.getInt("receiver_id"));
            assertEquals(2000, rs.getDouble("amount"));
            assertEquals("TRANSFER", rs.getString("tx_type"));
        }
    }
}
