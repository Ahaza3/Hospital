package com.hospital.backend.service;

import com.hospital.backend.dto.AuthUser;
import com.hospital.backend.dto.LoginRequest;
import com.hospital.backend.dto.RegisterRequest;
import com.hospital.backend.util.PasswordUtil;
import java.sql.PreparedStatement;
import java.sql.Statement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final JdbcTemplate jdbcTemplate;

    public AuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public AuthUser login(LoginRequest request) {
        String username = trim(request.getUsername());
        String password = trim(request.getPassword());
        if (isBlank(username) || isBlank(password)) {
            throw new IllegalArgumentException("请输入账号和密码");
        }

        AuthUser user = jdbcTemplate.query(
                "SELECT id, username, password_hash, display_name, email FROM users WHERE username = ? AND status <> 'DELETED'",
                rs -> {
                    if (!rs.next()) {
                        return null;
                    }
                    String stored = rs.getString("password_hash");
                    if (!PasswordUtil.matches(username, password, stored)) {
                        return null;
                    }
                    Long id = rs.getLong("id");
                    if (!PasswordUtil.isHashed(stored)) {
                        String hashed = PasswordUtil.hash(username, password);
                        jdbcTemplate.update(
                                "UPDATE users SET password_hash = ? WHERE id = ?",
                                hashed,
                                id
                        );
                    }
                    String role = findRoleCode(id);
                    return new AuthUser(id, rs.getString("username"), rs.getString("display_name"), role, rs.getString("email"));
                },
                username
        );

        if (user == null) {
            return null;
        }

        return user;
    }

    public AuthUser register(RegisterRequest request) {
        String username = trim(request.getUsername());
        String password = trim(request.getPassword());
        String name = trim(request.getName());
        String email = trim(request.getEmail());
        String role = normalizeRole(request.getRole());

        if (isBlank(username) || isBlank(password) || isBlank(name)) {
            throw new IllegalArgumentException("请完整填写注册信息");
        }

        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM users WHERE username = ?",
                Integer.class,
                username
        );
        if (exists != null && exists > 0) {
            throw new IllegalArgumentException("账号已存在");
        }

        Long roleId = findRoleId(role);
        if (roleId == null) {
            throw new IllegalArgumentException("角色不存在");
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO users (username, password_hash, display_name, email, status) VALUES (?, ?, ?, ?, 'ACTIVE')",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(username, password));
            ps.setString(3, name);
            ps.setString(4, email);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("注册失败，请重试");
        }

        Long userId = key.longValue();
        jdbcTemplate.update(
                "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)",
                userId,
                roleId
        );

        return new AuthUser(userId, username, name, role, email);
    }

    private Long findRoleId(String roleCode) {
        return jdbcTemplate.query(
                "SELECT id FROM roles WHERE code = ?",
                rs -> rs.next() ? rs.getLong("id") : null,
                roleCode
        );
    }

    private String findRoleCode(Long userId) {
        return jdbcTemplate.query(
                "SELECT r.code FROM roles r JOIN user_roles ur ON r.id = ur.role_id WHERE ur.user_id = ? LIMIT 1",
                rs -> rs.next() ? rs.getString("code") : "student",
                userId
        );
    }

    private String normalizeRole(String role) {
        if ("teacher".equalsIgnoreCase(role) || "教师".equals(role)) {
            return "teacher";
        }
        if ("admin".equalsIgnoreCase(role) || "管理员".equals(role)) {
            return "admin";
        }
        return "student";
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
