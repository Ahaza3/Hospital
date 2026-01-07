package com.hospital.backend.controller;

import com.hospital.backend.dto.AdminCourseCreateRequest;
import com.hospital.backend.dto.AdminUserCreateRequest;
import com.hospital.backend.util.PasswordUtil;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
                "SELECT time, username, role_name, action, ip, type FROM ("
                        + "SELECT s.submitted_at AS time, u.username, r.name AS role_name, "
                        + "CONCAT('提交作业《', a.title, '》') AS action, "
                        + "'127.0.0.1' AS ip, 'submission' AS type "
                        + "FROM submissions s "
                        + "JOIN users u ON s.student_id = u.id "
                        + "JOIN user_roles ur ON u.id = ur.user_id "
                        + "JOIN roles r ON ur.role_id = r.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "UNION ALL "
                        + "SELECT g.graded_at AS time, t.username, r2.name AS role_name, "
                        + "CONCAT('批改作业并给分：学生 ', s2.username, '，得分 ', g.score) AS action, "
                        + "'127.0.0.1' AS ip, 'grading' AS type "
                        + "FROM grades g "
                        + "JOIN submissions s ON g.submission_id = s.id "
                        + "JOIN users t ON g.grader_id = t.id "
                        + "JOIN user_roles ur2 ON t.id = ur2.user_id "
                        + "JOIN roles r2 ON ur2.role_id = r2.id "
                        + "JOIN users s2 ON s.student_id = s2.id "
                        + ") logs ORDER BY time DESC LIMIT 5",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("time", rs.getTimestamp("time") == null ? "" : rs.getTimestamp("time").toString());
                    item.put("user", rs.getString("username"));
                    item.put("role", rs.getString("role_name"));
                    item.put("action", rs.getString("action"));
                    item.put("ip", rs.getString("ip"));
                    item.put("type", rs.getString("type"));
                    return item;
                }
        );

        Map<String, Object> response = new HashMap<>();
        response.put("metrics", metrics);
        response.put("logs", logs);
        return response;
    }

    @GetMapping("/logs")
    public List<Map<String, Object>> logs() {
        return jdbcTemplate.query(
                "SELECT time, username, role_name, action, ip, type FROM ("
                        + "SELECT s.submitted_at AS time, u.username, r.name AS role_name, "
                        + "CONCAT('提交作业《', a.title, '》') AS action, "
                        + "'127.0.0.1' AS ip, 'submission' AS type "
                        + "FROM submissions s "
                        + "JOIN users u ON s.student_id = u.id "
                        + "JOIN user_roles ur ON u.id = ur.user_id "
                        + "JOIN roles r ON ur.role_id = r.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "UNION ALL "
                        + "SELECT g.graded_at AS time, t.username, r2.name AS role_name, "
                        + "CONCAT('批改作业并给分：学生 ', s2.username, '，得分 ', g.score) AS action, "
                        + "'127.0.0.1' AS ip, 'grading' AS type "
                        + "FROM grades g "
                        + "JOIN submissions s ON g.submission_id = s.id "
                        + "JOIN users t ON g.grader_id = t.id "
                        + "JOIN user_roles ur2 ON t.id = ur2.user_id "
                        + "JOIN roles r2 ON ur2.role_id = r2.id "
                        + "JOIN users s2 ON s.student_id = s2.id "
                        + ") logs ORDER BY time DESC LIMIT 200",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("time", rs.getTimestamp("time") == null ? "" : rs.getTimestamp("time").toString());
                    item.put("user", rs.getString("username"));
                    item.put("role", rs.getString("role_name"));
                    item.put("action", rs.getString("action"));
                    item.put("ip", rs.getString("ip"));
                    item.put("type", rs.getString("type"));
                    return item;
                }
        );
    }

    @GetMapping("/users")
    public List<Map<String, Object>> users() {
        return jdbcTemplate.query(
                "SELECT u.username, u.display_name, r.name AS role_name, r.code AS role_code, u.status, "
                        + "CASE COALESCE(r.code, 'student') "
                        + "WHEN 'teacher' THEN ("
                        + "SELECT GROUP_CONCAT(DISTINCT c.name ORDER BY c.name SEPARATOR ', ') "
                        + "FROM courses c WHERE c.teacher_id = u.id"
                        + ") "
                        + "WHEN 'student' THEN ("
                        + "SELECT GROUP_CONCAT(DISTINCT c.name ORDER BY c.name SEPARATOR ', ') "
                        + "FROM courses c "
                        + "JOIN course_classes cc ON c.id = cc.course_id "
                        + "JOIN student_classes sc ON sc.class_id = cc.class_id "
                        + "WHERE sc.student_id = u.id"
                        + ") "
                        + "ELSE NULL END AS course_names "
                        + "FROM users u "
                        + "LEFT JOIN user_roles ur ON u.id = ur.user_id "
                        + "LEFT JOIN roles r ON ur.role_id = r.id "
                        + "WHERE u.status IS NULL OR u.status <> 'DELETED'",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("account", rs.getString("username"));
                    item.put("name", rs.getString("display_name"));
                    item.put("role", rs.getString("role_name") == null ? "学生" : rs.getString("role_name"));
                    String courseNames = rs.getString("course_names");
                    item.put("course", courseNames == null || courseNames.isBlank() ? "-" : courseNames);
                    item.put("status", rs.getString("status"));
                    return item;
                }
        );
    }

    @PostMapping("/users")
    @Transactional
    public Map<String, Object> createUser(@RequestBody AdminUserCreateRequest request) {
        String username = safeTrim(request.getUsername());
        String displayName = safeTrim(request.getDisplayName());
        String password = safeTrim(request.getPassword());
        String roleCode = normalizeRoleCode(request.getRole());

        if (username.isEmpty() || password.isEmpty() || displayName.isEmpty()) {
            return Map.of("success", false, "message", "请输入完整的用户名、姓名与密码");
        }
        if (roleCode.isEmpty()) {
            return Map.of("success", false, "message", "请选择有效角色");
        }

        Integer existing = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?",
                Integer.class,
                username
        );
        if (existing != null && existing > 0) {
            return Map.of("success", false, "message", "用户名已存在");
        }

        List<String> courseCodes = request.getCourseCodes() == null
                ? List.of()
                : request.getCourseCodes().stream().map(this::safeTrim).filter(s -> !s.isEmpty()).toList();

        List<Long> classIds = List.of();
        if ("teacher".equals(roleCode) && !courseCodes.isEmpty()) {
            List<Long> courseIds = queryCourseIds(courseCodes);
            if (courseIds.isEmpty()) {
                return Map.of("success", false, "message", "课程不存在");
            }
        } else if ("student".equals(roleCode) && !courseCodes.isEmpty()) {
            classIds = queryClassIds(courseCodes);
            if (classIds.isEmpty()) {
                return Map.of("success", false, "message", "课程尚未绑定班级");
            }
        }

        Long roleId = ensureRole(roleCode);
        if (roleId == null) {
            return Map.of("success", false, "message", "角色不可用");
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (username, password_hash, display_name, status) VALUES (?, ?, ?, 'ACTIVE')",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, username);
            statement.setString(2, PasswordUtil.hash(username, password));
            statement.setString(3, displayName);
            return statement;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            return Map.of("success", false, "message", "创建用户失败");
        }
        long userId = key.longValue();

        jdbcTemplate.update(
                "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?) "
                        + "ON DUPLICATE KEY UPDATE role_id = VALUES(role_id)",
                userId,
                roleId
        );

        if ("teacher".equals(roleCode)) {
            for (String code : courseCodes) {
                jdbcTemplate.update("UPDATE courses SET teacher_id = ? WHERE code = ?", userId, code);
            }
        } else if ("student".equals(roleCode) && !courseCodes.isEmpty()) {
            for (Long classId : classIds) {
                jdbcTemplate.update(
                        "INSERT INTO student_classes (student_id, class_id) VALUES (?, ?) "
                                + "ON DUPLICATE KEY UPDATE class_id = VALUES(class_id)",
                        userId,
                        classId
                );
            }
        }

        return Map.of("success", true, "message", "用户已创建");
    }

    @DeleteMapping("/users/{username}")
    @Transactional
    public Map<String, Object> deleteUser(@PathVariable String username) {
        Long userId = jdbcTemplate.query(
                "SELECT id FROM users WHERE username = ?",
                ps -> ps.setString(1, username),
                rs -> rs.next() ? rs.getLong("id") : null
        );
        if (userId == null) {
            return Map.of("success", false, "message", "用户不存在");
        }

        String roleCode = jdbcTemplate.query(
                "SELECT r.code FROM roles r JOIN user_roles ur ON r.id = ur.role_id WHERE ur.user_id = ? LIMIT 1",
                ps -> ps.setLong(1, userId),
                rs -> rs.next() ? rs.getString("code") : "student"
        );

        if (!"student".equals(roleCode)) {
            return Map.of("success", false, "message", "仅支持删除学生账号");
        }

        jdbcTemplate.update(
                "DELETE FROM rubric_scores WHERE submission_id IN (SELECT id FROM submissions WHERE student_id = ?)",
                userId
        );
        jdbcTemplate.update(
                "DELETE FROM grades WHERE submission_id IN (SELECT id FROM submissions WHERE student_id = ?)",
                userId
        );
        jdbcTemplate.update(
                "DELETE FROM appeals WHERE submission_id IN (SELECT id FROM submissions WHERE student_id = ?)",
                userId
        );
        jdbcTemplate.update("DELETE FROM appeals WHERE student_id = ?", userId);
        jdbcTemplate.update("DELETE FROM submissions WHERE student_id = ?", userId);
        jdbcTemplate.update("DELETE FROM notifications WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM student_classes WHERE student_id = ?", userId);
        jdbcTemplate.update("DELETE FROM user_roles WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", userId);

        return Map.of("success", true, "message", "用户已删除");
    }

    @GetMapping("/courses")
    public List<Map<String, Object>> courses() {
        return jdbcTemplate.query(
                "SELECT c.code, c.name, c.term, u.display_name, "
                        + "GROUP_CONCAT(DISTINCT cl.name ORDER BY cl.name SEPARATOR ', ') AS class_names "
                        + "FROM courses c "
                        + "LEFT JOIN users u ON c.teacher_id = u.id "
                        + "LEFT JOIN course_classes cc ON c.id = cc.course_id "
                        + "LEFT JOIN classes cl ON cc.class_id = cl.id "
                        + "GROUP BY c.id, c.code, c.name, c.term, u.display_name",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("code", rs.getString("code"));
                    item.put("name", rs.getString("name"));
                    String classNames = rs.getString("class_names");
                    item.put("classes", classNames == null || classNames.isBlank() ? "-" : classNames);
                    item.put("teacher", rs.getString("display_name"));
                    item.put("term", rs.getString("term"));
                    return item;
                }
        );
    }

    @GetMapping("/teachers")
    public List<Map<String, Object>> teachers() {
        return jdbcTemplate.query(
                "SELECT u.id, u.username, u.display_name "
                        + "FROM users u "
                        + "JOIN user_roles ur ON u.id = ur.user_id "
                        + "JOIN roles r ON ur.role_id = r.id "
                        + "WHERE r.code = 'teacher' AND (u.status IS NULL OR u.status <> 'DELETED')",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getLong("id"));
                    item.put("username", rs.getString("username"));
                    item.put("name", rs.getString("display_name"));
                    return item;
                }
        );
    }

    @PostMapping("/courses")
    @Transactional
    public Map<String, Object> createCourse(@RequestBody AdminCourseCreateRequest request) {
        String code = safeTrim(request.getCode());
        String name = safeTrim(request.getName());
        String term = safeTrim(request.getTerm());
        String teacherUsername = safeTrim(request.getTeacherUsername());
        String className = safeTrim(request.getClassName());

        if (code.isEmpty() || name.isEmpty()) {
            return Map.of("success", false, "message", "请输入课程代码与课程名称");
        }
        if (teacherUsername.isEmpty()) {
            return Map.of("success", false, "message", "请选择任课教师");
        }
        if (className.isEmpty()) {
            return Map.of("success", false, "message", "请输入教学班级");
        }

        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM courses WHERE code = ?",
                Integer.class,
                code
        );
        if (exists != null && exists > 0) {
            return Map.of("success", false, "message", "课程代码已存在");
        }

        Long teacherId = jdbcTemplate.query(
                "SELECT u.id FROM users u "
                        + "JOIN user_roles ur ON u.id = ur.user_id "
                        + "JOIN roles r ON ur.role_id = r.id "
                        + "WHERE r.code = 'teacher' AND u.username = ?",
                ps -> ps.setString(1, teacherUsername),
                rs -> rs.next() ? rs.getLong("id") : null
        );
        if (teacherId == null) {
            return Map.of("success", false, "message", "教师不存在");
        }

        jdbcTemplate.update(
                "INSERT INTO courses (code, name, term, teacher_id) VALUES (?, ?, ?, ?)",
                code,
                name,
                term.isEmpty() ? "未设置" : term,
                teacherId
        );

        Long courseId = jdbcTemplate.query(
                "SELECT id FROM courses WHERE code = ?",
                ps -> ps.setString(1, code),
                rs -> rs.next() ? rs.getLong("id") : null
        );
        if (courseId == null) {
            return Map.of("success", false, "message", "课程创建失败");
        }

        Long classId = jdbcTemplate.query(
                "SELECT id FROM classes WHERE name = ?",
                ps -> ps.setString(1, className),
                rs -> rs.next() ? rs.getLong("id") : null
        );
        if (classId == null) {
            jdbcTemplate.update(
                    "INSERT INTO classes (name) VALUES (?)",
                    className
            );
            classId = jdbcTemplate.query(
                    "SELECT id FROM classes WHERE name = ?",
                    ps -> ps.setString(1, className),
                    rs -> rs.next() ? rs.getLong("id") : null
            );
        }
        if (classId == null) {
            return Map.of("success", false, "message", "班级创建失败");
        }

        jdbcTemplate.update(
                "INSERT INTO course_classes (course_id, class_id) VALUES (?, ?) "
                        + "ON DUPLICATE KEY UPDATE class_id = VALUES(class_id)",
                courseId,
                classId
        );

        return Map.of("success", true, "message", "课程已创建");
    }

    private Map<String, Object> metric(String label, String value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("value", value);
        return item;
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeRoleCode(String role) {
        String normalized = safeTrim(role).toLowerCase();
        if ("教师".equals(role)) return "teacher";
        if ("学生".equals(role)) return "student";
        if ("管理员".equals(role)) return "admin";
        if (normalized.equals("teacher") || normalized.equals("student") || normalized.equals("admin")) {
            return normalized;
        }
        return "";
    }

    private Long ensureRole(String roleCode) {
        Long roleId = jdbcTemplate.query(
                "SELECT id FROM roles WHERE code = ?",
                ps -> ps.setString(1, roleCode),
                rs -> rs.next() ? rs.getLong("id") : null
        );
        if (roleId != null) return roleId;
        String roleName = switch (roleCode) {
            case "teacher" -> "教师";
            case "admin" -> "管理员";
            default -> "学生";
        };
        jdbcTemplate.update(
                "INSERT INTO roles (code, name) VALUES (?, ?) ON DUPLICATE KEY UPDATE name = VALUES(name)",
                roleCode,
                roleName
        );
        return jdbcTemplate.query(
                "SELECT id FROM roles WHERE code = ?",
                ps -> ps.setString(1, roleCode),
                rs -> rs.next() ? rs.getLong("id") : null
        );
    }

    private List<Long> queryCourseIds(List<String> courseCodes) {
        if (courseCodes.isEmpty()) return List.of();
        String placeholders = String.join(",", Collections.nCopies(courseCodes.size(), "?"));
        return jdbcTemplate.queryForList(
                "SELECT id FROM courses WHERE code IN (" + placeholders + ")",
                Long.class,
                courseCodes.toArray()
        );
    }

    private List<Long> queryClassIds(List<String> courseCodes) {
        if (courseCodes.isEmpty()) return List.of();
        String placeholders = String.join(",", Collections.nCopies(courseCodes.size(), "?"));
        return jdbcTemplate.queryForList(
                "SELECT DISTINCT cc.class_id "
                        + "FROM course_classes cc "
                        + "JOIN courses c ON c.id = cc.course_id "
                        + "WHERE c.code IN (" + placeholders + ")",
                Long.class,
                courseCodes.toArray()
        );
    }
}
