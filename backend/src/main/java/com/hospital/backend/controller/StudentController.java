package com.hospital.backend.controller;

import com.hospital.backend.dto.AppealCreateRequest;
import com.hospital.backend.dto.JoinCourseRequest;
import com.hospital.backend.dto.SubmissionCreateRequest;
import java.sql.Timestamp;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    private final JdbcTemplate jdbcTemplate;

    public StudentController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");

        int openAssignments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM assignments a "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "JOIN course_classes cc ON c.id = cc.course_id "
                        + "JOIN student_classes sc ON sc.class_id = cc.class_id "
                        + "WHERE sc.student_id = ? "
                        + "AND a.status = 'OPEN' "
                        + "AND (a.deadline IS NULL OR a.deadline >= NOW())",
                Integer.class,
                studentId
        );
        int pendingGrades = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM submissions s LEFT JOIN grades g ON s.id = g.submission_id "
                        + "WHERE s.student_id = ? AND g.id IS NULL",
                Integer.class,
                studentId
        );
        List<Map<String, Object>> metrics = new ArrayList<>();
        metrics.add(metric("进行中的作业", String.valueOf(openAssignments)));
        metrics.add(metric("待评分作业", String.valueOf(pendingGrades)));

        List<Map<String, Object>> timeline = jdbcTemplate.query(
                "SELECT a.title, a.deadline, c.name AS course_name "
                        + "FROM assignments a JOIN courses c ON a.course_id = c.id "
                        + "ORDER BY a.deadline ASC LIMIT 3",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("title", rs.getString("title"));
                    item.put("meta", rs.getTimestamp("deadline") + " · " + rs.getString("course_name"));
                    return item;
                }
        );

        List<Map<String, Object>> courses = jdbcTemplate.query(
                "SELECT c.name, COUNT(a.id) AS total_count, "
                        + "SUM(CASE WHEN s.id IS NOT NULL THEN 1 ELSE 0 END) AS submit_count "
                        + "FROM courses c "
                        + "LEFT JOIN assignments a ON a.course_id = c.id "
                        + "LEFT JOIN submissions s ON s.assignment_id = a.id AND s.student_id = ? "
                        + "GROUP BY c.name",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    int total = rs.getInt("total_count");
                    int submitted = rs.getInt("submit_count");
                    String progress = total == 0 ? "0%" : Math.round((submitted * 100.0) / total) + "%";
                    item.put("name", rs.getString("name"));
                    item.put("tasks", submitted + "/" + total);
                    item.put("progress", progress);
                    return item;
                },
                studentId
        );

        Map<String, Object> response = new HashMap<>();
        response.put("metrics", metrics);
        response.put("timeline", timeline);
        response.put("courses", courses);
        return response;
    }

    @GetMapping("/assignments")
    public List<Map<String, Object>> assignments(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");
        return jdbcTemplate.query(
                "SELECT DISTINCT a.id, a.title, a.course_id, a.description, a.template_url, c.name AS course_name, a.deadline, a.status, "
                        + "s.id AS submission_id, s.submitted_at, g.id AS grade_id "
                        + "FROM assignments a "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "LEFT JOIN submissions s ON s.id = ("
                        + "SELECT MAX(s2.id) FROM submissions s2 "
                        + "WHERE s2.assignment_id = a.id AND s2.student_id = ?"
                        + ") "
                        + "LEFT JOIN grades g ON g.submission_id = s.id "
                        + "WHERE EXISTS ("
                        + "SELECT 1 FROM course_classes cc "
                        + "JOIN student_classes sc ON sc.class_id = cc.class_id "
                        + "WHERE cc.course_id = c.id AND sc.student_id = ?"
                        + ")",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getLong("id"));
                    item.put("title", rs.getString("title"));
                    item.put("courseId", rs.getLong("course_id"));
                    item.put("description", rs.getString("description"));
                    item.put("templateUrl", rs.getString("template_url"));
                    item.put("course", rs.getString("course_name"));
                    Timestamp deadline = rs.getTimestamp("deadline");
                    item.put("deadline", deadline == null ? "" : deadline.toString());
                    Timestamp submittedAt = rs.getTimestamp("submitted_at");
                    boolean graded = rs.getObject("grade_id") != null;
                    String status = resolveStudentAssignmentStatus(submittedAt, deadline, graded, rs.getString("status"));
                    item.put("status", status);
                                        item.put("tag", "OPEN".equalsIgnoreCase(status) ? "status-open" : "status-late");
                    return item;
                },
                studentId,
                studentId
        );
    }

    @GetMapping("/courses")
    public List<Map<String, Object>> courses(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");
        return jdbcTemplate.query(
                "SELECT DISTINCT c.id, c.code, c.name, c.term "
                        + "FROM courses c "
                        + "JOIN course_classes cc ON c.id = cc.course_id "
                        + "JOIN student_classes sc ON sc.class_id = cc.class_id "
                        + "WHERE sc.student_id = ?",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getLong("id"));
                    item.put("code", rs.getString("code"));
                    item.put("name", rs.getString("name"));
                    item.put("term", rs.getString("term"));
                                        item.put("label", rs.getString("name") + "（" + rs.getString("term") + "）");
                    return item;
                },
                studentId
        );
    }

    @GetMapping("/assignments/{id}")
    public Map<String, Object> assignmentDetail(@PathVariable("id") Long id) {
        return jdbcTemplate.query(
                "SELECT a.id, a.title, c.name AS course_name, a.deadline, a.status, a.description, a.template_url "
                        + "FROM assignments a JOIN courses c ON a.course_id = c.id WHERE a.id = ?",
                rs -> {
                    if (!rs.next()) {
                        return new HashMap<>();
                    }
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getLong("id"));
                    item.put("title", rs.getString("title"));
                    item.put("course", rs.getString("course_name"));
                    Timestamp deadline = rs.getTimestamp("deadline");
                    item.put("deadline", deadline == null ? "" : deadline.toString());
                    String status = rs.getString("status");
                    String label = "OPEN".equalsIgnoreCase(status) ? "进行中" : "已截止";
                    item.put("status", label);
                    item.put("tag", "OPEN".equalsIgnoreCase(status) ? "status-open" : "status-late");
                    item.put("description", rs.getString("description"));
                    item.put("templateUrl", rs.getString("template_url"));
                    return item;
                },
                id
        );
    }

    @GetMapping("/grades")
    public List<Map<String, Object>> grades(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");
        return jdbcTemplate.query(
                "SELECT a.title, c.name AS course_name, g.score, g.comment "
                        + "FROM (SELECT MAX(id) AS id, submission_id FROM grades GROUP BY submission_id) g_latest "
                        + "JOIN grades g ON g.id = g_latest.id "
                        + "JOIN submissions s ON g.submission_id = s.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "WHERE s.student_id = ?",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("title", rs.getString("title"));
                    item.put("course", rs.getString("course_name"));
                    item.put("score", rs.getBigDecimal("score"));
                    item.put("comment", rs.getString("comment"));
                    return item;
                },
                studentId
        );
    }

    @GetMapping("/appeal-options")
    public List<Map<String, Object>> appealOptions(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");
        return jdbcTemplate.query(
                "SELECT s.id AS submission_id, a.id AS assignment_id, a.title, "
                        + "c.id AS course_id, c.name AS course_name, "
                        + "g.score, g.comment, ap.id AS appeal_id, ap.status AS appeal_status "
                        + "FROM (SELECT MAX(id) AS id FROM submissions WHERE student_id = ? GROUP BY assignment_id) s_latest "
                        + "JOIN submissions s ON s.id = s_latest.id "
                        + "JOIN (SELECT MAX(id) AS id, submission_id FROM grades GROUP BY submission_id) g_latest "
                        + "ON g_latest.submission_id = s.id "
                        + "JOIN grades g ON g.id = g_latest.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "LEFT JOIN (SELECT MAX(id) AS id, submission_id FROM appeals GROUP BY submission_id) ap_latest "
                        + "ON ap_latest.submission_id = s.id "
                        + "LEFT JOIN appeals ap ON ap.id = ap_latest.id "
                        + "ORDER BY s.submitted_at DESC",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("submissionId", rs.getLong("submission_id"));
                    item.put("assignmentId", rs.getLong("assignment_id"));
                    item.put("assignmentTitle", rs.getString("title"));
                    item.put("courseId", rs.getLong("course_id"));
                    item.put("courseName", rs.getString("course_name"));
                    item.put("score", rs.getObject("score") == null ? null : rs.getInt("score"));
                    item.put("comment", rs.getString("comment"));
                    item.put("appealId", rs.getObject("appeal_id") == null ? null : rs.getLong("appeal_id"));
                    item.put("appealStatus", rs.getString("appeal_status"));
                    return item;
                },
                studentId
        );
    }

        @PostMapping("/appeals")
    public Map<String, Object> createAppeal(
            @RequestBody AppealCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");
        if (request == null || request.getSubmissionId() == null || isBlank(request.getReason())) {
            return Map.of("success", false, "message", "请填写申诉原因");
        }
        Integer allowed = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM submissions s JOIN grades g ON g.submission_id = s.id "
                        + "WHERE s.id = ? AND s.student_id = ?",
                Integer.class,
                request.getSubmissionId(),
                studentId
        );
        if (allowed == null || allowed == 0) {
            return Map.of("success", false, "message", "无权申诉该作业");
        }
        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM appeals WHERE submission_id = ?",
                Integer.class,
                request.getSubmissionId()
        );
        if (exists != null && exists > 0) {
            return Map.of("success", false, "message", "该作业已提交过申诉");
        }
        int updated = jdbcTemplate.update(
                "INSERT INTO appeals (submission_id, student_id, reason, attachment_url, status, created_at) "
                        + "VALUES (?, ?, ?, ?, 'PENDING', NOW())",
                request.getSubmissionId(),
                studentId,
                request.getReason(),
                request.getAttachmentUrl()
        );
        if (updated == 1) {
            return Map.of("success", true, "message", "申诉已提交");
        }
        return Map.of("success", false, "message", "申诉提交失败");
    }

    @GetMapping("/notifications")
    public List<Map<String, Object>> notifications(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");
        return jdbcTemplate.query(
                "SELECT title, detail, MAX(created_at) AS created_at "
                        + "FROM notifications WHERE user_id = ? "
                        + "GROUP BY title, detail "
                        + "ORDER BY created_at DESC",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("title", rs.getString("title"));
                    item.put("detail", rs.getString("detail"));
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    item.put("time", createdAt == null ? "" : createdAt.toString());
                    return item;
                },
                studentId
        );
    }

    @PostMapping("/submissions")
    public Map<String, Object> submitAssignment(
            @RequestBody SubmissionCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");
        if (request == null || request.getAssignmentId() == null) {
            return Map.of("success", false, "message", "请选择作业");
        }
        Long existingId = jdbcTemplate.query(
                "SELECT id FROM submissions WHERE assignment_id = ? AND student_id = ?",
                rs -> rs.next() ? rs.getLong("id") : null,
                request.getAssignmentId(),
                studentId
        );
        int updated;
        if (existingId != null) {
            updated = jdbcTemplate.update(
                    "UPDATE submissions SET content = ?, attachment_url = ?, submitted_at = NOW(), status = 'SUBMITTED' "
                            + "WHERE id = ?",
                    request.getContent(),
                    request.getAttachmentUrl(),
                    existingId
            );
        } else {
            updated = jdbcTemplate.update(
                    "INSERT INTO submissions (assignment_id, student_id, content, attachment_url, submitted_at, status) "
                            + "VALUES (?, ?, ?, ?, NOW(), 'SUBMITTED')",
                    request.getAssignmentId(),
                    studentId,
                    request.getContent(),
                    request.getAttachmentUrl()
            );
        }
        if (updated == 1) {
            return Map.of("success", true, "message", existingId != null ? "已更新提交" : "提交成功");
        }
        return Map.of("success", false, "message", "提交失败");
    }

    @PostMapping("/upload")
    public Map<String, Object> upload(
            @RequestParam("file") MultipartFile file
    ) {
        if (file == null || file.isEmpty()) {
            return Map.of("success", false, "message", "请选择文件");
        }
        try {
            Path uploadDir = Paths.get("uploads");
            Files.createDirectories(uploadDir);
            String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
            String safeName = original.replaceAll("[^a-zA-Z0-9._-]", "_");
            String filename = System.currentTimeMillis() + "_" + safeName;
            Path target = uploadDir.resolve(filename);
            file.transferTo(target);
            return Map.of(
                    "success", true,
                    "url", "/uploads/" + filename,
                    "name", original
            );
        } catch (Exception ex) {
            return Map.of("success", false, "message", "上传失败");
        }
    }

    @PostMapping("/join")
    public Map<String, Object> joinCourse(
            @RequestBody JoinCourseRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long studentId = resolveUserId(userId, username, "20250001");
        if (request == null || isBlank(request.getCourseCode())) {
            return Map.of("success", false, "message", "请输入课程码");
        }
        Map<String, Object> course = jdbcTemplate.query(
                "SELECT id FROM courses WHERE code = ?",
                rs -> {
                    if (!rs.next()) return null;
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", rs.getLong("id"));
                    return row;
                },
                request.getCourseCode().trim()
        );
        if (course == null) {
            return Map.of("success", false, "message", "课程码无效");
        }
        Long courseId = (Long) course.get("id");
        Integer classId = jdbcTemplate.query(
                "SELECT class_id FROM course_classes WHERE course_id = ? LIMIT 1",
                rs -> rs.next() ? rs.getInt("class_id") : null,
                courseId
        );
        if (classId == null) {
            return Map.of("success", false, "message", "课程尚未绑定班级");
        }
        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM student_classes WHERE student_id = ? AND class_id = ?",
                Integer.class,
                studentId,
                classId
        );
        if (exists != null && exists > 0) {
            return Map.of("success", true, "message", "已加入课程");
        }
        jdbcTemplate.update(
                "INSERT INTO student_classes (student_id, class_id) VALUES (?, ?)",
                studentId,
                classId
        );
        return Map.of("success", true, "message", "加入成功");
    }

    private Long resolveUserId(Long userId, String username, String fallbackUsername) {
        if (userId != null && userId > 0) {
            return userId;
        }
        String queryName = isBlank(username) ? fallbackUsername : username;
        return jdbcTemplate.query(
                "SELECT id FROM users WHERE username = ?",
                rs -> rs.next() ? rs.getLong("id") : 0L,
                queryName
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

        private Map<String, Object> metric(String label, String value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("value", value);
        return item;
    }

    private String resolveStudentAssignmentStatus(Timestamp submittedAt, Timestamp deadline, boolean graded, String rawStatus) {
        if (graded) {
            return "已批改";
        }
        if (submittedAt != null) {
            return "已提交";
        }
        if (deadline != null && deadline.before(new Timestamp(System.currentTimeMillis()))) {
            return "已逾期";
        }
        if ("CLOSED".equalsIgnoreCase(rawStatus)) {
            return "已截止";
        }
        return "进行中";
    }

    private String toStatusTag(String status) {
        if ("已批改".equals(status)) {
            return "status-graded";
        }
        if ("已逾期".equals(status) || "已截止".equals(status)) {
            return "status-late";
        }
        if ("已提交".equals(status)) {
            return "tag-chip";
        }
        return "status-open";
    }
}










