
INSERT INTO roles (code, name) VALUES
  ('student', '学生'),
  ('teacher', '教师'),
  ('admin', '管理员')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO users (username, password_hash, display_name, email, status)
VALUES
  ('admin', 'admin123', '系统管理员', 'admin@school.com', 'ACTIVE'),
  ('t_jiaoshi01', 'teacher123', '李老师', 'teacher@school.com', 'ACTIVE'),
  ('20250001', 'student123', '张三', 'student@school.com', 'ACTIVE')
ON DUPLICATE KEY UPDATE display_name = VALUES(display_name), email = VALUES(email), status = VALUES(status);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON (
  (u.username = 'admin' AND r.code = 'admin')
  OR (u.username = 't_jiaoshi01' AND r.code = 'teacher')
  OR (u.username = '20250001' AND r.code = 'student')
)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

INSERT INTO classes (name, department, grade_year)
VALUES ('软件工程 01 班', '计算机学院', '2025')
ON DUPLICATE KEY UPDATE department = VALUES(department), grade_year = VALUES(grade_year);

INSERT INTO student_classes (student_id, class_id)
SELECT u.id, c.id
FROM users u
JOIN classes c ON c.name = '软件工程 01 班'
WHERE u.username = '20250001'
ON DUPLICATE KEY UPDATE class_id = VALUES(class_id);

INSERT INTO courses (code, name, term, teacher_id)
SELECT 'CS3001', '软件工程', '2025-2026-1', u.id
FROM users u
WHERE u.username = 't_jiaoshi01'
ON DUPLICATE KEY UPDATE name = VALUES(name), term = VALUES(term), teacher_id = VALUES(teacher_id);

INSERT INTO course_classes (course_id, class_id)
SELECT c.id, cl.id
FROM courses c
JOIN classes cl ON c.code = 'CS3001' AND cl.name = '软件工程 01 班'
ON DUPLICATE KEY UPDATE class_id = VALUES(class_id);

INSERT INTO assignments (course_id, title, description, template_url, deadline, status)
SELECT c.id, '需求分析文档 V1.0', '完成需求分析文档，包含范围、用户需求、功能清单等内容。', NULL, '2025-10-12 23:59:00', 'OPEN'
FROM courses c
WHERE c.code = 'CS3001'
  AND NOT EXISTS (
    SELECT 1 FROM assignments a2
    WHERE a2.course_id = c.id AND a2.title = '需求分析文档 V1.0'
  )
ON DUPLICATE KEY UPDATE description = VALUES(description), deadline = VALUES(deadline), status = VALUES(status);

INSERT INTO assignments (course_id, title, description, template_url, deadline, status)
SELECT c.id, '数据库索引实验', '完成索引实验并提交性能对比报告。', NULL, '2025-10-08 20:00:00', 'CLOSED'
FROM courses c
WHERE c.code = 'CS3001'
  AND NOT EXISTS (
    SELECT 1 FROM assignments a2
    WHERE a2.course_id = c.id AND a2.title = '数据库索引实验'
  )
ON DUPLICATE KEY UPDATE description = VALUES(description), deadline = VALUES(deadline), status = VALUES(status);

INSERT INTO rubrics (assignment_id, title, description)
SELECT a.id, '默认评分标准', '按维度评价作业质量。'
FROM assignments a
WHERE a.title = '需求分析文档 V1.0'
ON DUPLICATE KEY UPDATE title = VALUES(title), description = VALUES(description);

INSERT INTO rubric_items (rubric_id, title, description, max_score, sort_order)
SELECT r.id, '需求完整性', '需求覆盖范围、用户角色、功能清单完整性。', 40, 1
FROM rubrics r
WHERE r.title = '默认评分标准'
ON DUPLICATE KEY UPDATE description = VALUES(description), max_score = VALUES(max_score), sort_order = VALUES(sort_order);

INSERT INTO rubric_items (rubric_id, title, description, max_score, sort_order)
SELECT r.id, '文档结构', '逻辑结构清晰，章节组织合理。', 30, 2
FROM rubrics r
WHERE r.title = '默认评分标准'
ON DUPLICATE KEY UPDATE description = VALUES(description), max_score = VALUES(max_score), sort_order = VALUES(sort_order);

INSERT INTO rubric_items (rubric_id, title, description, max_score, sort_order)
SELECT r.id, '表达与规范', '语言准确，格式规范，图表完整。', 30, 3
FROM rubrics r
WHERE r.title = '默认评分标准'
ON DUPLICATE KEY UPDATE description = VALUES(description), max_score = VALUES(max_score), sort_order = VALUES(sort_order);

INSERT INTO submissions (assignment_id, student_id, content, attachment_url, submitted_at, status)
SELECT a.id, u.id, '提交了需求分析文档 V1.0', NULL, '2025-10-10 10:00:00', 'SUBMITTED'
FROM assignments a
JOIN users u ON u.username = '20250001'
WHERE a.title = '需求分析文档 V1.0'
  AND NOT EXISTS (
    SELECT 1 FROM submissions s
    WHERE s.assignment_id = a.id AND s.student_id = u.id
  )
ON DUPLICATE KEY UPDATE content = VALUES(content), submitted_at = VALUES(submitted_at), status = VALUES(status);

INSERT INTO grades (submission_id, score, comment, graded_at, grader_id)
SELECT s.id, 92.0, '结构清晰，需求覆盖完整。', '2025-10-11 09:00:00', t.id
FROM submissions s
JOIN users t ON t.username = 't_jiaoshi01'
WHERE s.content LIKE '%需求分析文档%'
ON DUPLICATE KEY UPDATE score = VALUES(score), comment = VALUES(comment), graded_at = VALUES(graded_at), grader_id = VALUES(grader_id);

INSERT INTO notifications (user_id, title, detail, created_at)
SELECT u.id, '系统公告', '国庆假期作业截止时间顺延 2 天。', '2025-10-01 08:00:00'
FROM users u
WHERE u.username = '20250001'
ON DUPLICATE KEY UPDATE detail = VALUES(detail), created_at = VALUES(created_at);

INSERT INTO appeals (submission_id, student_id, reason, status, created_at)
SELECT s.id, u.id, '成绩与实际情况不符，请复核。', 'PENDING', '2025-10-12 10:30:00'
FROM submissions s
JOIN users u ON u.username = '20250001'
WHERE s.content LIKE '%需求分析文档%'
ON DUPLICATE KEY UPDATE reason = VALUES(reason), status = VALUES(status), created_at = VALUES(created_at);


