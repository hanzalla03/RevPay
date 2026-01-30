package com.revpay.dao;

import com.revpay.model.User;
import com.revpay.security.PasswordUtil;
import com.revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    // REGISTER USER (bcrypt password + pin)
    public boolean register(User user) {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO users " +
                    "(full_name, email, phone, password, pin) " +
                    "VALUES (?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, PasswordUtil.hash(user.getPassword()));
            ps.setString(5, PasswordUtil.hash(user.getPin()));

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // LOGIN USER (ALL SAFETY CHECKS)
    public User login(String email, String password) {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM users WHERE email = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String hashedPassword = rs.getString("password");

                // 🔐 SAFETY CHECK (legacy plain password protection)
                if (!hashedPassword.startsWith("$2a$")) {
                    System.out.println(
                            "Password not encrypted. Please re-register.");
                    return null;
                }

                // bcrypt verify
                if (PasswordUtil.verify(password, hashedPassword)) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setPin(rs.getString("pin"));
                    return user;
                }
            }
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
