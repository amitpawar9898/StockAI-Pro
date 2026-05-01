package com.stockmarket.service;

import com.stockmarket.jdbc.UserJdbcDao;
import com.stockmarket.model.User;
import com.stockmarket.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserJdbcDao userJdbcDao;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       UserJdbcDao userJdbcDao) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userJdbcDao = userJdbcDao;
    }

    // ── Spring Security ───────────────────────────────────────────────────────
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return new org.springframework.security.core.userdetails.User(
            user.getUsername(), user.getPassword(),
            List.of(new SimpleGrantedAuthority(user.getRole()))
        );
    }

    // ── CREATE ────────────────────────────────────────────────────────────────
    @Transactional
    public User registerUser(String username, String email, String fullName, String rawPassword) {
        if (userRepository.existsByUsername(username))
            throw new IllegalArgumentException("Username already taken: " + username);
        if (userRepository.existsByEmail(email))
            throw new IllegalArgumentException("Email already registered: " + email);

        User user = User.builder()
            .username(username).email(email).fullName(fullName)
            .password(passwordEncoder.encode(rawPassword))
            .balance(new BigDecimal("100000.00")).role("ROLE_USER").build();
        return userRepository.save(user);
    }

    // ── READ ──────────────────────────────────────────────────────────────────
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    /** JDBC READ — returns all users via raw JdbcTemplate SELECT */
    public List<Map<String, Object>> getAllUsersJdbc() {
        return userJdbcDao.findAllUsers();
    }

    public int getTotalUserCount() {
        return userJdbcDao.countUsers();
    }

    // ── UPDATE — profile ──────────────────────────────────────────────────────
    @Transactional
    public void updateProfile(String username, String newFullName, String newEmail) {
        userRepository.findByEmail(newEmail).ifPresent(existing -> {
            if (!existing.getUsername().equals(username))
                throw new IllegalArgumentException("Email already in use by another account.");
        });
        // JDBC UPDATE via UserJdbcDao
        int rows = userJdbcDao.updateUserProfile(username, newFullName, newEmail);
        if (rows == 0) throw new IllegalArgumentException("User not found: " + username);
    }

    // ── UPDATE — password ─────────────────────────────────────────────────────
    @Transactional
    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = findByUsername(username);
        if (!passwordEncoder.matches(currentPassword, user.getPassword()))
            throw new IllegalArgumentException("Current password is incorrect.");
        if (newPassword == null || newPassword.length() < 6)
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // ── UPDATE — add funds ────────────────────────────────────────────────────
    @Transactional
    public void addFunds(String username, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");
        if (amount.compareTo(new BigDecimal("1000000")) > 0)
            throw new IllegalArgumentException("Maximum deposit is $1,000,000 at a time.");
        User user = findByUsername(username);
        user.setBalance(user.getBalance().add(amount));
        userRepository.save(user);
    }

    // ── DELETE — account ──────────────────────────────────────────────────────
    @Transactional
    public void deleteUser(String username, String confirmPassword) {
        User user = findByUsername(username);
        if (!passwordEncoder.matches(confirmPassword, user.getPassword()))
            throw new IllegalArgumentException("Password confirmation is incorrect. Account not deleted.");
        userRepository.delete(user);
    }
}
