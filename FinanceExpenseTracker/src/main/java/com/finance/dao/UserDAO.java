
package com.finance.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

import com.finance.model.User;
import com.finance.util.DBConnection;

public class UserDAO {

    public boolean registerUser(String fullName, String email,
            String password) throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            // Serialize registrations so only the first user
            // receives the existing transactions.
            try (PreparedStatement lockStmt =
                    con.prepareStatement(
                    "SELECT GET_LOCK('finance_tracker_registration', 10)");
                 ResultSet lockRs = lockStmt.executeQuery()) {

                if (!lockRs.next() || lockRs.getInt(1) != 1) {
                    throw new SQLException(
                            "Could not obtain registration lock. Try again.");
                }
            }

            try {
                con.setAutoCommit(false);

                try {
                    int existingUsers = 0;

                    try (PreparedStatement countStmt =
                            con.prepareStatement(
                            "SELECT COUNT(*) FROM users");
                         ResultSet rs = countStmt.executeQuery()) {

                        if (rs.next()) {
                            existingUsers = rs.getInt(1);
                        }
                    }

                    String passwordHash = BCrypt.hashpw(
                            password, BCrypt.gensalt(12));

                    String sql = "INSERT INTO users "
                            + "(full_name, email, password_hash) "
                            + "VALUES (?, ?, ?)";

                    int userId;

                    try (PreparedStatement ps =
                            con.prepareStatement(
                            sql,
                            PreparedStatement.RETURN_GENERATED_KEYS)) {

                        ps.setString(1, fullName);
                        ps.setString(2, email);
                        ps.setString(3, passwordHash);

                        ps.executeUpdate();

                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException(
                                        "Could not obtain the new user ID.");
                            }
                            userId = keys.getInt(1);
                        }
                    }

                    // The first account inherits existing transactions.
                    if (existingUsers == 0) {
                        String updateSql =
                                "UPDATE transactions SET user_id = ? "
                                + "WHERE user_id IS NULL";

                        try (PreparedStatement ps =
                                con.prepareStatement(updateSql)) {
                            ps.setInt(1, userId);
                            ps.executeUpdate();
                        }
                    }

                    con.commit();
                    return true;

                } catch (SQLException | RuntimeException e) {
                    con.rollback();
                    throw e;
                } finally {
                    con.setAutoCommit(true);
                }

            } finally {
                try (PreparedStatement releaseStmt =
                        con.prepareStatement(
                        "SELECT RELEASE_LOCK("
                        + "'finance_tracker_registration')")) {
                    releaseStmt.executeQuery().close();
                }
            }
        }
    }

    public User loginUser(String email, String password)
            throws SQLException {

        String sql = "SELECT user_id, full_name, email, password_hash "
                + "FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");

                    if (BCrypt.checkpw(password, storedHash)) {
                        User user = new User();

                        user.setUserId(rs.getInt("user_id"));
                        user.setFullName(rs.getString("full_name"));
                        user.setEmail(rs.getString("email"));
                        user.setPasswordHash(storedHash);

                        return user;
                    }
                }
            }
        }

        return null;
    }
}
