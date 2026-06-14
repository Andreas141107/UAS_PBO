/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.dao;

/**
 *
 * @author Andreas
 */
import com.mycompany.smartproject.model.User;
import com.mycompany.smartproject.util.DatabaseConnection;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
public class userDAO {
      private static userDAO instance;

    private userDAO() {}

    public static userDAO getInstance() {
        if (instance == null) instance = new userDAO();
        return instance;
    }

    /**
     * Hash password menggunakan SHA-256 (sama dengan SHA2(...,256) di MySQL)
     */
    public static String hashPassword(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

   
    public User login(String username, String password) throws SQLException {
        String hashed = hashPassword(password);
        String sql = "SELECT id, username, nama_lengkap, role FROM users " +
                     "WHERE username = ? AND password = ? AND aktif = 1";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, hashed);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("nama_lengkap"),
                    rs.getString("role")
                );
            }
        }
        return null;
    }

    /**
     * Ganti password (hanya admin atau user sendiri)
     */
    public boolean gantiPassword(int userId, String passwordBaru) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashPassword(passwordBaru));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
