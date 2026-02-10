package com.revpay.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final Logger logger =
            LogManager.getLogger(DBConnection.class);

    private static final String URL =
            "jdbc:oracle:thin:@localhost:1521/xepdb1";
    private static final String USER = "revpay";
    private static final String PASSWORD = "revpay123";

    private DBConnection() {
        // prevent object creation
    }

    public static Connection getConnection() {
        try {
            Connection connection =
                    DriverManager.getConnection(URL, USER, PASSWORD);

            // DEBUG only (no console spam)
            logger.debug("Database connection established");
            return connection;

        } catch (SQLException e) {
            logger.error("Database connection failed", e);
            return null;
        }
    }
}
