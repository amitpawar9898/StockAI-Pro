package com.stockmarket.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * UserJdbcDao — direct JDBC layer for user management.
 *
 * Demonstrates raw JDBC (via JdbcTemplate) for all four
 * CRUD operations: Create, Read, Update, Delete.
 *
 * These methods complement the JPA-based UserRepository;
 * they can be called from admin pages or audit logging.
 */
@Repository
public class UserJdbcDao {

    private final JdbcTemplate jdbc;

    public UserJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbc = jdbcTemplate;
    }

    // ── RowMapper ─────────────────────────────────────────────────────────────

    private static final RowMapper<Map<String, Object>> USER_ROW_MAPPER =
        (rs, rowNum) -> Map.of(
            "id",        rs.getLong("id"),
            "username",  rs.getString("username"),
            "email",     rs.getString("email"),
            "fullName",  rs.getString("full_name") != null ? rs.getString("full_name") : "",
            "balance",   rs.getBigDecimal("balance"),
            "role",      rs.getString("role"),
            "createdAt", rs.getTimestamp("created_at") != null
                             ? rs.getTimestamp("created_at").toLocalDateTime().toString() : ""
        );

    // ── CREATE ────────────────────────────────────────────────────────────────

    /**
     * Insert a new user row directly via JDBC.
     * Password must already be BCrypt-encoded before calling this.
     */
    public int insertUser(String username, String email, String fullName,
                          String encodedPassword, String role) {
        String sql = """
            INSERT INTO users (username, email, full_name, password, balance, role, created_at)
            VALUES (?, ?, ?, ?, 100000.00, ?, NOW())
            """;
        return jdbc.update(sql, username, email, fullName, encodedPassword, role);
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /** Return all users (id, username, email, balance, role, createdAt). */
    public List<Map<String, Object>> findAllUsers() {
        String sql = """
            SELECT id, username, email, full_name, balance, role, created_at
            FROM users
            ORDER BY created_at DESC
            """;
        return jdbc.query(sql, USER_ROW_MAPPER);
    }

    /** Find a single user by username. Returns null if not found. */
    public Map<String, Object> findByUsername(String username) {
        String sql = """
            SELECT id, username, email, full_name, balance, role, created_at
            FROM users
            WHERE username = ?
            """;
        List<Map<String, Object>> rows = jdbc.query(sql, USER_ROW_MAPPER, username);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Total number of registered users. */
    public int countUsers() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        return count != null ? count : 0;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    /** Update the full_name and email for a given username. */
    public int updateUserProfile(String username, String newFullName, String newEmail) {
        String sql = """
            UPDATE users
            SET full_name = ?, email = ?, updated_at = NOW()
            WHERE username = ?
            """;
        return jdbc.update(sql, newFullName, newEmail, username);
    }

    /** Update a user's account balance (used after trades). */
    public int updateBalance(String username, java.math.BigDecimal newBalance) {
        String sql = """
            UPDATE users
            SET balance = ?, updated_at = NOW()
            WHERE username = ?
            """;
        return jdbc.update(sql, newBalance, username);
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    /** Permanently delete a user by username. */
    public int deleteByUsername(String username) {
        return jdbc.update("DELETE FROM users WHERE username = ?", username);
    }
}
