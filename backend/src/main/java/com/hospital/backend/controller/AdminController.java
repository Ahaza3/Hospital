package com.hospital.backend.controller;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final JdbcTemplate jdbcTemplate;

    public AdminController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        Integer visitCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM submissions", Integer.class);

        List<Map<String, Object>> metrics = List.of(
                metric("注册用户数", userCount == null ? "0" : userCount.toString()),
                metric("今日访问量", visitCount == null ? "0" : visitCount.toString()),
                metric("系统健康", "正常")
        );

        List<Map<String, Object>> logs = jdbcTemplate.query(
                "SELECT s.submitted_at AS time, u.username, r.name AS role_name, a.title "
                        + "FROM submissions s "
                        + "JOIN users u ON s.student_id = u.id "
                        + "JOIN user_roles ur ON u.id = ur.user_id "
                        + "JOIN roles r ON ur.role_id = r.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "ORDER BY s.submitted_at DESC LIMIT 5",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("time", rs.getTimestamp("time") == null ? "" : rs.getTimestamp("time").toString());
                    item.put("user", rs.getString("username"));
                    item.put("role", rs.getString("role_name"));
                    item.put("action", "提交作业《" + rs.getString("title") + "》");
                    item.put("ip", "127.0.0.1");
                    return item;
                }
        );

        Map<String, Object> response = new HashMap<>();
        response.put("metrics", metrics);
        response.put("logs", logs);
        return response;
    }

    @GetMapping("/users")
    public List<Map<String, Object>> users() {
        return jdbcTemplate.query(
                "SELECT u.username, u.display_name, r.name AS role_name, u.status "
                        + "FROM users u "
                        + "LEFT JOIN user_roles ur ON u.id = ur.user_id "
                        + "LEFT JOIN roles r ON ur.role_id = r.id",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("account", rs.getString("username"));
                    item.put("name", rs.getString("display_name"));
                    item.put("role", rs.getString("role_name") == null ? "学生" : rs.getString("role_name"));
                    item.put("org", "-");
                    item.put("status", rs.getString("status"));
                    return item;
                }
        );
    }

    @GetMapping("/courses")
    public List<Map<String, Object>> courses() {
        return jdbcTemplate.query(
                "SELECT c.code, c.name, c.term, u.display_name "
                        + "FROM courses c LEFT JOIN users u ON c.teacher_id = u.id",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("code", rs.getString("code"));
                    item.put("name", rs.getString("name"));
                    item.put("classes", "01 班");
                    item.put("teacher", rs.getString("display_name"));
                    item.put("term", rs.getString("term"));
                    return item;
                }
        );
    }

    private Map<String, Object> metric(String label, String value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("value", value);
        return item;
    }
}
