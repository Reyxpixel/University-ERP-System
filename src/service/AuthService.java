package service;

import db.AuthDB;
import model.User;
import util.PasswordUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import java.util.Map;
import java.util.HashMap;



public class AuthService {
    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCKOUT_DURATION_MS = 3 * 60 * 1000; // 3 minutes

    private static final Map<String, Integer> failedAttempts = new HashMap<>();
    private static final Map<String, Long> lockoutUntil = new HashMap<>();

    public static User login(String username, String password) {
        if (lockoutUntil.containsKey(username)) {
            long expiry = lockoutUntil.get(username);
            if (System.currentTimeMillis() < expiry) {
                long remaining = (expiry - System.currentTimeMillis()) / 1000;
                JOptionPane.showMessageDialog(null,
                        "Account locked. Try again in " + remaining + " seconds.",
                        "Locked Out",
                        JOptionPane.ERROR_MESSAGE);
                return null;
            } else {
                lockoutUntil.remove(username);
                failedAttempts.put(username, 0);
            }
        }
        String sql = "SELECT username, password_hash, role FROM users WHERE username=?";
        try (Connection conn = AuthDB.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    String role = rs.getString("role");
                    if (storedHash.equals(PasswordUtils.hashPassword(password))){
                        failedAttempts.remove(username);
                        lockoutUntil.remove(username);
                        return new User(username, storedHash, role);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Register failed attempt
        failedAttempts.put(username, failedAttempts.getOrDefault(username, 0) + 1);
        int attemptsLeft = MAX_ATTEMPTS - failedAttempts.get(username);
        if (attemptsLeft <= 0) {
            lockoutUntil.put(username, System.currentTimeMillis() + LOCKOUT_DURATION_MS);
            failedAttempts.put(username, 0);
            JOptionPane.showMessageDialog(null,
                    "Too many incorrect attempts.\nAccount locked for 3 minutes.",
                    "Locked Out", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null,
                    "Invalid username or password.\nAttempts left: " + attemptsLeft,
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
        return null; // login failed
    }

    public static boolean register(String username, String password, String role) {
        try {
            if (AuthDB.userExists(username)) {
                System.out.println("User already exists: " + username);
                return false;
            }
            String hash = PasswordUtils.hashPassword(password);
            AuthDB.addUser(username, hash, role);
            System.out.println("User registered: " + username);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean changePassword(String username, String currentPassword, String newPassword) {
        User existing = login(username, currentPassword);
        if (existing == null) {
            return false;
        }
        String newHash = PasswordUtils.hashPassword(newPassword);
        return AuthDB.updatePassword(username, newHash);
    }

    public static boolean deleteUser(String username) {
        return AuthDB.deleteUser(username);
    }

}
