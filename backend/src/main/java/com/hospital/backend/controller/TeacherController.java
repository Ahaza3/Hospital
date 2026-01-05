package com.hospital.backend.controller;

import com.hospital.backend.dto.AppealResolveRequest;
import com.hospital.backend.dto.AssignmentCreateRequest;
import com.hospital.backend.dto.GradeRequest;
import com.hospital.backend.dto.RubricSaveRequest;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;
import java.util.Objects;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {
    private final JdbcTemplate jdbcTemplate;

    public TeacherController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        int pending = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM submissions s "
                        + "LEFT JOIN grades g ON s.id = g.submission_id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "WHERE g.id IS NULL AND c.teacher_id = ?",
                Integer.class,
                teacherId
        );
        int openAssignments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM assignments a JOIN courses c ON a.course_id = c.id "
                        + "WHERE a.status = 'OPEN' AND c.teacher_id = ?",
                Integer.class,
                teacherId
        );
        Double avgScore = jdbcTemplate.queryForObject(
                "SELECT AVG(g.score) FROM grades g "
                        + "JOIN submissions s ON g.submission_id = s.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "WHERE c.teacher_id = ?",
                Double.class,
                teacherId
        );

        int pendingAppeals = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM appeals ap "
                        + "JOIN submissions s ON ap.submission_id = s.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "WHERE ap.status = 'PENDING' AND c.teacher_id = ?",
                Integer.class,
                teacherId
        );

        List<Map<String, Object>> metrics = new ArrayList<>();
        metrics.add(metric("待批改作业", String.valueOf(pending)));
        metrics.add(metric("进行中作业", String.valueOf(openAssignments)));
        metrics.add(metric("平均得分", avgScore == null ? "-" : String.valueOf(Math.round(avgScore))));

        List<Map<String, Object>> recent = jdbcTemplate.query(
                "SELECT u.display_name, a.title, s.submitted_at "
                        + "FROM submissions s "
                        + "JOIN users u ON s.student_id = u.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "WHERE c.teacher_id = ? "
                        + "ORDER BY s.submitted_at DESC LIMIT 3",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("student", rs.getString("display_name"));
                    item.put("title", rs.getString("title"));
                    item.put("time", rs.getTimestamp("submitted_at") == null ? "" : rs.getTimestamp("submitted_at").toString());
                    return item;
                },
                teacherId
        );

        Map<String, Object> response = new HashMap<>();
        response.put("metrics", metrics);
        response.put("recentSubmissions", recent);
        response.put("todo", Map.of(
                "pendingGrades", pending,
                "openAssignments", openAssignments,
                "pendingAppeals", pendingAppeals
        ));
        return response;
    }

    @GetMapping("/assignments")
    public List<Map<String, Object>> assignments(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        return jdbcTemplate.query(
                "SELECT a.title, c.name AS course_name, a.status, "
                        + "(SELECT COUNT(*) FROM submissions s WHERE s.assignment_id = a.id) AS submissions "
                        + "FROM assignments a JOIN courses c ON a.course_id = c.id "
                        + "WHERE c.teacher_id = ?",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("title", rs.getString("title"));
                    item.put("course", rs.getString("course_name"));
                    item.put("submissions", rs.getInt("submissions") + "/" + rs.getInt("submissions"));
                    item.put("status", "OPEN".equalsIgnoreCase(rs.getString("status")) ? "进行中" : "已截止");
                    return item;
                },
                teacherId
        );
    }

    @GetMapping("/courses")
    public List<Map<String, Object>> courses(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        return jdbcTemplate.query(
                "SELECT id, code, name, term FROM courses WHERE teacher_id = ?",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getLong("id"));
                    item.put("code", rs.getString("code"));
                    item.put("name", rs.getString("name"));
                    item.put("term", rs.getString("term"));
                    return item;
                },
                teacherId
        );
    }

    @PostMapping("/assignments")
    public Map<String, Object> createAssignment(
            @RequestBody AssignmentCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        if (request == null || request.getCourseId() == null || isBlank(request.getTitle())
                || isBlank(request.getDeadline())) {
            return Map.of("success", false, "message", "请填写完整作业信息");
        }

        Integer allowed = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM courses WHERE id = ? AND teacher_id = ?",
                Integer.class,
                request.getCourseId(),
                teacherId
        );
        if (allowed == null || allowed == 0) {
            return Map.of("success", false, "message", "课程不存在或无权限");
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int updated = jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO assignments (course_id, title, description, template_url, deadline, status) VALUES (?, ?, ?, ?, ?, 'OPEN')",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setLong(1, request.getCourseId());
            statement.setString(2, request.getTitle());
            statement.setString(3, request.getDescription());
            statement.setString(4, request.getTemplateUrl());
            statement.setTimestamp(5, Timestamp.valueOf(request.getDeadline()));
            return statement;
        }, keyHolder);
        if (updated == 1) {
            Number key = keyHolder.getKey();
            Long assignmentId = key == null ? null : key.longValue();
            return Map.of(
                    "success", true,
                    "message", "发布成功",
                    "assignmentId", assignmentId
            );
        }
        return Map.of("success", false, "message", "发布失败");
    }

    @PostMapping("/upload")
    public Map<String, Object> uploadTemplate(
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

    @GetMapping("/assignment-options")
    public List<Map<String, Object>> assignmentOptions(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        return jdbcTemplate.query(
                "SELECT a.id, a.title, c.name AS course_name, a.deadline "
                        + "FROM assignments a JOIN courses c ON a.course_id = c.id "
                        + "WHERE c.teacher_id = ? ORDER BY a.deadline DESC",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getLong("id"));
                    item.put("label", rs.getString("course_name") + " · " + rs.getString("title"));
                    Timestamp deadline = rs.getTimestamp("deadline");
                    item.put("deadline", deadline == null ? "" : deadline.toString());
                    return item;
                },
                teacherId
        );
    }

    @GetMapping("/submission-status")
    public List<Map<String, Object>> submissionStatus(
            @RequestParam("assignmentId") Long assignmentId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        Timestamp deadline = jdbcTemplate.query(
                "SELECT a.deadline FROM assignments a JOIN courses c ON a.course_id = c.id "
                        + "WHERE a.id = ? AND c.teacher_id = ?",
                rs -> rs.next() ? rs.getTimestamp("deadline") : null,
                assignmentId,
                teacherId
        );

        return jdbcTemplate.query(
                "SELECT DISTINCT u.id AS student_id, u.username, u.display_name, s.id AS submission_id, "
                        + "s.submitted_at, g.score, ap.id AS appeal_id "
                        + "FROM assignments a "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "JOIN (SELECT DISTINCT sc.student_id, cc.course_id "
                        + "FROM course_classes cc "
                        + "JOIN student_classes sc ON sc.class_id = cc.class_id) roster "
                        + "ON roster.course_id = a.course_id "
                        + "JOIN users u ON u.id = roster.student_id "
                        + "LEFT JOIN submissions s ON s.id = ("
                        + "SELECT MAX(s2.id) FROM submissions s2 "
                        + "WHERE s2.assignment_id = a.id AND s2.student_id = u.id"
                        + ") "
                        + "LEFT JOIN grades g ON g.submission_id = s.id "
                        + "LEFT JOIN appeals ap ON ap.submission_id = s.id "
                        + "WHERE a.id = ? AND c.teacher_id = ?",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("studentId", rs.getLong("student_id"));
                    item.put("studentNo", rs.getString("username"));
                    item.put("name", rs.getString("display_name"));
                    item.put("submissionId", rs.getObject("submission_id") == null ? null : rs.getLong("submission_id"));
                    Timestamp submittedAt = rs.getTimestamp("submitted_at");
                    item.put("submittedAt", submittedAt == null ? "—" : submittedAt.toString());
                    Integer score = rs.getObject("score") == null ? null : rs.getInt("score");
                    item.put("score", score == null ? "—" : score);
                    boolean appealed = rs.getObject("appeal_id") != null;
                    item.put("appeal", appealed ? "有申诉" : "—");
                    String status = resolveSubmissionStatus(submittedAt, deadline, score);
                    item.put("status", status);
                    item.put("tag", toStatusTag(status));
                    return item;
                },
                assignmentId,
                teacherId
        );
    }

    @GetMapping("/submission-detail")
    public Map<String, Object> submissionDetail(
            @RequestParam(value = "submissionId", required = false) Long submissionId,
            @RequestParam(value = "assignmentId", required = false) Long assignmentId,
            @RequestParam(value = "studentId", required = false) Long studentId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        Map<String, Object> result = new LinkedHashMap<>();

        String sql = "SELECT s.id AS submission_id, s.content, s.attachment_url, s.submitted_at, "
                + "u.id AS student_id, u.username, u.display_name, "
                + "a.id AS assignment_id, a.title, c.name AS course_name, a.deadline, "
                + "g.score, g.comment "
                + "FROM submissions s "
                + "JOIN users u ON s.student_id = u.id "
                + "JOIN assignments a ON s.assignment_id = a.id "
                + "JOIN courses c ON a.course_id = c.id "
                + "LEFT JOIN grades g ON g.submission_id = s.id "
                + "WHERE c.teacher_id = ? ";

        if (submissionId != null) {
            sql += "AND s.id = ?";
        } else {
            sql += "AND s.assignment_id = ? AND s.student_id = ?";
        }

        return jdbcTemplate.query(
                sql,
                rs -> {
                    if (!rs.next()) {
                        return result;
                    }
                    result.put("submissionId", rs.getLong("submission_id"));
                    result.put("assignmentId", rs.getLong("assignment_id"));
                    result.put("studentId", rs.getLong("student_id"));
                    result.put("studentNo", rs.getString("username"));
                    result.put("studentName", rs.getString("display_name"));
                    result.put("course", rs.getString("course_name"));
                    result.put("title", rs.getString("title"));
                    result.put("submittedAt", rs.getTimestamp("submitted_at") == null ? "" : rs.getTimestamp("submitted_at").toString());
                    result.put("content", rs.getString("content"));
                    result.put("attachmentUrl", rs.getString("attachment_url"));
                    Integer score = rs.getObject("score") == null ? null : rs.getInt("score");
                    result.put("score", score == null ? "" : score.toString());
                    result.put("comment", rs.getString("comment"));
                    Timestamp deadline = rs.getTimestamp("deadline");
                    String status = resolveSubmissionStatus(rs.getTimestamp("submitted_at"), deadline, score);
                    result.put("status", status);
                    result.put("tag", toStatusTag(status));
                    return result;
                },
                submissionId != null ? new Object[]{teacherId, submissionId} : new Object[]{teacherId, assignmentId, studentId}
        );
    }

    @PostMapping("/grade")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, Object> saveGrade(
            @RequestBody GradeRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        if (request == null || request.getSubmissionId() == null || request.getScore() == null) {
            return Map.of("success", false, "message", "请填写评分信息");
        }

        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM submissions s JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id WHERE s.id = ? AND c.teacher_id = ?",
                Integer.class,
                request.getSubmissionId(),
                teacherId
        );
        if (exists == null || exists == 0) {
            return Map.of("success", false, "message", "无权限评分");
        }

        Integer gradeExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM grades WHERE submission_id = ?",
                Integer.class,
                request.getSubmissionId()
        );
        if (gradeExists != null && gradeExists > 0) {
            jdbcTemplate.update(
                    "UPDATE grades SET score = ?, comment = ?, graded_at = NOW(), grader_id = ? WHERE submission_id = ?",
                    request.getScore(),
                    request.getComment(),
                    teacherId,
                    request.getSubmissionId()
            );
        } else {
            jdbcTemplate.update(
                    "INSERT INTO grades (submission_id, score, comment, graded_at, grader_id) VALUES (?, ?, ?, NOW(), ?)",
                    request.getSubmissionId(),
                    request.getScore(),
                    request.getComment(),
                    teacherId
            );
        }
        if (request.getRubricScores() != null) {
            for (var item : request.getRubricScores()) {
                if (item == null || item.getItemId() == null || item.getScore() == null) {
                    continue;
                }
                Integer scoreExists = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM rubric_scores WHERE submission_id = ? AND rubric_item_id = ?",
                        Integer.class,
                        request.getSubmissionId(),
                        item.getItemId()
                );
                if (scoreExists != null && scoreExists > 0) {
                    jdbcTemplate.update(
                            "UPDATE rubric_scores SET score = ? WHERE submission_id = ? AND rubric_item_id = ?",
                            item.getScore(),
                            request.getSubmissionId(),
                            item.getItemId()
                    );
                } else {
                    jdbcTemplate.update(
                            "INSERT INTO rubric_scores (submission_id, rubric_item_id, score) VALUES (?, ?, ?)",
                            request.getSubmissionId(),
                            item.getItemId(),
                            item.getScore()
                    );
                }
            }
        }
        return Map.of("success", true, "message", "评分已保存");
    }

    @GetMapping("/rubric")
    public Map<String, Object> getRubric(
            @RequestParam("assignmentId") Long assignmentId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        Integer allowed = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM assignments a JOIN courses c ON a.course_id = c.id "
                        + "WHERE a.id = ? AND c.teacher_id = ?",
                Integer.class,
                assignmentId,
                teacherId
        );
        if (allowed == null || allowed == 0) {
            return Map.of("success", false, "message", "无权限查看评分标准");
        }

        Map<String, Object> rubric = jdbcTemplate.query(
                "SELECT id, title, description FROM rubrics WHERE assignment_id = ?",
                rs -> {
                    if (!rs.next()) return null;
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("title", rs.getString("title"));
                    row.put("description", rs.getString("description"));
                    return row;
                },
                assignmentId
        );

        if (rubric == null) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("id", null);
            response.put("title", "默认评分标准");
            response.put("description", "");
            response.put("items", List.of());
            return response;
        }

        List<Map<String, Object>> items = jdbcTemplate.query(
                "SELECT id, title, description, max_score, sort_order FROM rubric_items "
                        + "WHERE rubric_id = ? ORDER BY sort_order ASC",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getLong("id"));
                    item.put("title", rs.getString("title"));
                    item.put("description", rs.getString("description"));
                    item.put("maxScore", rs.getInt("max_score"));
                    item.put("sortOrder", rs.getInt("sort_order"));
                    return item;
                },
                rubric.get("id")
        );
        rubric.put("items", items);
        return rubric;
    }

    @GetMapping("/appeals")
    public List<Map<String, Object>> appeals(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        return jdbcTemplate.query(
                "SELECT ap.id AS appeal_id, ap.reason, ap.attachment_url, ap.status, ap.created_at, ap.response, "
                        + "s.id AS submission_id, "
                        + "u.id AS student_id, u.username, u.display_name, "
                        + "a.id AS assignment_id, a.title, c.name AS course_name, "
                        + "g.score, g.comment "
                        + "FROM appeals ap "
                        + "JOIN (SELECT MAX(id) AS id FROM appeals GROUP BY submission_id) latest "
                        + "ON latest.id = ap.id "
                        + "JOIN submissions s ON ap.submission_id = s.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "JOIN users u ON s.student_id = u.id "
                        + "LEFT JOIN grades g ON g.submission_id = s.id "
                        + "WHERE c.teacher_id = ? "
                        + "ORDER BY ap.created_at DESC",
                (rs, rowNum) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("appealId", rs.getLong("appeal_id"));
                    item.put("submissionId", rs.getLong("submission_id"));
                    item.put("studentId", rs.getLong("student_id"));
                    item.put("studentNo", rs.getString("username"));
                    item.put("studentName", rs.getString("display_name"));
                    item.put("assignmentId", rs.getLong("assignment_id"));
                    item.put("title", rs.getString("title"));
                    item.put("course", rs.getString("course_name"));
                    item.put("reason", rs.getString("reason"));
                    item.put("attachmentUrl", rs.getString("attachment_url"));
                    item.put("createdAt", rs.getTimestamp("created_at") == null ? "" : rs.getTimestamp("created_at").toString());
                    item.put("status", rs.getString("status"));
                    item.put("response", rs.getString("response"));
                    Integer score = rs.getObject("score") == null ? null : rs.getInt("score");
                    item.put("score", score == null ? "" : score);
                    item.put("comment", rs.getString("comment"));
                    return item;
                },
                teacherId
        );
    }

    @PostMapping("/appeals/resolve")
    public Map<String, Object> resolveAppeal(
            @RequestBody AppealResolveRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        if (request == null || request.getAppealId() == null || isBlank(request.getStatus())) {
            return Map.of("success", false, "message", "请选择处理结果");
        }
        Integer allowed = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM appeals ap "
                        + "JOIN submissions s ON ap.submission_id = s.id "
                        + "JOIN assignments a ON s.assignment_id = a.id "
                        + "JOIN courses c ON a.course_id = c.id "
                        + "WHERE ap.id = ? AND c.teacher_id = ?",
                Integer.class,
                request.getAppealId(),
                teacherId
        );
        if (allowed == null || allowed == 0) {
            return Map.of("success", false, "message", "无权处理该申诉");
        }
        int updated = jdbcTemplate.update(
                "UPDATE appeals SET status = ?, response = ?, resolved_at = NOW(), resolver_id = ? WHERE id = ?",
                request.getStatus(),
                request.getResponse(),
                teacherId,
                request.getAppealId()
        );
        if (updated == 1) {
            return Map.of("success", true, "message", "申诉已处理");
        }
        return Map.of("success", false, "message", "处理失败");
    }

    @PostMapping("/rubric")
    public Map<String, Object> saveRubric(
            @RequestBody RubricSaveRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-Username", required = false) String username
    ) {
        Long teacherId = resolveUserId(userId, username, "t_jiaoshi01");
        if (request == null || request.getAssignmentId() == null || isBlank(request.getTitle())) {
            return Map.of("success", false, "message", "请填写评分标准名称");
        }
        Integer allowed = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM assignments a JOIN courses c ON a.course_id = c.id "
                        + "WHERE a.id = ? AND c.teacher_id = ?",
                Integer.class,
                request.getAssignmentId(),
                teacherId
        );
        if (allowed == null || allowed == 0) {
            return Map.of("success", false, "message", "无权限保存评分标准");
        }

        Long rubricId = jdbcTemplate.query(
                "SELECT id FROM rubrics WHERE assignment_id = ?",
                rs -> rs.next() ? rs.getLong("id") : null,
                request.getAssignmentId()
        );
        if (rubricId == null) {
            jdbcTemplate.update(
                    "INSERT INTO rubrics (assignment_id, title, description) VALUES (?, ?, ?)",
                    request.getAssignmentId(),
                    request.getTitle(),
                    request.getDescription()
            );
            rubricId = jdbcTemplate.query(
                    "SELECT id FROM rubrics WHERE assignment_id = ?",
                    rs -> rs.next() ? rs.getLong("id") : null,
                    request.getAssignmentId()
            );
        } else {
            jdbcTemplate.update(
                    "UPDATE rubrics SET title = ?, description = ? WHERE id = ?",
                    request.getTitle(),
                    request.getDescription(),
                    rubricId
            );
            jdbcTemplate.update(
                    "DELETE FROM rubric_items WHERE rubric_id = ?",
                    rubricId
            );
        }

        if (rubricId == null) {
            return Map.of("success", false, "message", "保存失败");
        }

        if (request.getItems() != null) {
            int order = 1;
            for (var item : request.getItems()) {
                if (item == null || isBlank(item.getTitle()) || item.getMaxScore() == null) {
                    continue;
                }
                jdbcTemplate.update(
                        "INSERT INTO rubric_items (rubric_id, title, description, max_score, sort_order) "
                                + "VALUES (?, ?, ?, ?, ?)",
                        rubricId,
                        item.getTitle(),
                        item.getDescription(),
                        item.getMaxScore(),
                        Objects.requireNonNullElse(item.getSortOrder(), order)
                );
                order += 1;
            }
        }
        return Map.of("success", true, "message", "评分标准已保存");
    }

    private Map<String, Object> metric(String label, String value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("value", value);
        return item;
    }

    private String resolveSubmissionStatus(Timestamp submittedAt, Timestamp deadline, Integer score) {
        if (submittedAt == null) {
            return "未提交";
        }
        if (score != null) {
            return "已批改";
        }
        if (deadline != null && submittedAt.after(deadline)) {
            return "逾期提交";
        }
        return "已提交";
    }

    private String toStatusTag(String status) {
        if ("已批改".equals(status)) {
            return "status-graded";
        }
        if ("逾期提交".equals(status) || "未提交".equals(status)) {
            return "status-late";
        }
        return "status-open";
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
}


