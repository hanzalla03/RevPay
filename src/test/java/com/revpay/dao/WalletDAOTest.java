package com.revpay.dao;

import com.revpay.util.DBConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

class WalletDAOTest {

    private WalletDAO walletDAO;
    private static final int USER_ID = 108;

    @BeforeEach
    void setUp() throws Exception {
        walletDAO = new WalletDAO();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "UPDATE wallet SET balance = 1000 WHERE user_id=?")) {
            ps.setInt(1, USER_ID);
            ps.executeUpdate();
        }
    }

    @Test
    void testAddMoney() throws Exception {
        walletDAO.addMoney(USER_ID, 500);
        assertEquals(1500, getBalance());
    }

    @Test
    void testDeductMoneySuccess() throws Exception {
        boolean result = walletDAO.deductMoney(USER_ID, 300);
        assertTrue(result);
        assertEquals(700, getBalance());
    }

    @Test
    void testDeductMoneyInsufficientBalance() throws Exception {
        boolean result = walletDAO.deductMoney(USER_ID, 2000);
        assertFalse(result);
        assertEquals(1000, getBalance());
    }

    double getBalance() throws Exception {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT balance FROM wallet WHERE user_id=?")) {
            ps.setInt(1, USER_ID);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getDouble("balance");
        }
    }
}
