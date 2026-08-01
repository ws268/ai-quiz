-- AI智能答题系统 H2数据库初始化脚本

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(200) NOT NULL,
    `nickname` VARCHAR(50) DEFAULT NULL,
    `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    `avatar` VARCHAR(500) DEFAULT NULL,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_user_username ON `user`(`username`);

-- 题目表
CREATE TABLE IF NOT EXISTS `question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `type` VARCHAR(20) NOT NULL,
    `subject` VARCHAR(50) NOT NULL,
    `difficulty` INT NOT NULL DEFAULT 1,
    `content` TEXT NOT NULL,
    `options_json` TEXT,
    `answer` TEXT NOT NULL,
    `analysis` TEXT,
    `created_by` BIGINT DEFAULT NULL,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_question_subject ON `question`(`subject`);
CREATE INDEX IF NOT EXISTS idx_question_type ON `question`(`type`);

-- 试卷表
CREATE TABLE IF NOT EXISTS `exam` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `subject` VARCHAR(50) DEFAULT NULL,
    `total_score` INT NOT NULL DEFAULT 100,
    `duration` INT NOT NULL DEFAULT 60,
    `created_by` BIGINT DEFAULT NULL,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 试卷题目关联表
CREATE TABLE IF NOT EXISTS `exam_question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `score` INT NOT NULL DEFAULT 5,
    `sort_order` INT NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_eq_exam_id ON `exam_question`(`exam_id`);

-- 答题记录表
CREATE TABLE IF NOT EXISTS `exam_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `start_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `end_time` TIMESTAMP DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS'
);
CREATE INDEX IF NOT EXISTS idx_er_user_id ON `exam_record`(`user_id`);
CREATE INDEX IF NOT EXISTS idx_er_exam_id ON `exam_record`(`exam_id`);

-- 答题详情表
CREATE TABLE IF NOT EXISTS `answer_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `record_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `user_answer` TEXT,
    `is_correct` TINYINT DEFAULT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `ai_analysis` TEXT
);
CREATE INDEX IF NOT EXISTS idx_ar_record_id ON `answer_record`(`record_id`);

-- 搜题记录表
CREATE TABLE IF NOT EXISTS `search_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `input_text` TEXT,
    `image_base64` TEXT,
    `result_json` TEXT NOT NULL,
    `question_count` INT NOT NULL DEFAULT 0,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_sr_user_id ON `search_record`(`user_id`);

-- 插入默认管理员账号 (密码: 123456, BCrypt加密)
MERGE INTO `user` (`username`, `password`, `nickname`, `role`)
KEY(`username`)
VALUES ('wangshuang', '$2b$10$NwdsQdpvwMLoE2pCTPeMeO5I.4setw0SFBEpXOz0VmIGUyhKqLIs2', '管理员', 'ADMIN');

-- 插入示例题目
MERGE INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
KEY(`id`)
VALUES (1, 'SINGLE_CHOICE', '计算机网络', 1, 'OSI参考模型有几层？',
    '[{"label":"A","text":"5层"},{"label":"B","text":"7层"},{"label":"C","text":"4层"},{"label":"D","text":"6层"}]',
    'B', 'OSI模型共7层：物理层、数据链路层、网络层、传输层、会话层、表示层、应用层。', 1);

MERGE INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
KEY(`id`)
VALUES (2, 'TRUE_FALSE', '计算机网络', 1, 'TCP协议是面向连接的可靠传输协议。',
    NULL, 'TRUE', 'TCP是面向连接的可靠传输协议，提供三次握手建立连接。', 1);

MERGE INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
KEY(`id`)
VALUES (3, 'SINGLE_CHOICE', '数据结构', 2, '栈的特点是什么？',
    '[{"label":"A","text":"先进先出"},{"label":"B","text":"后进先出"},{"label":"C","text":"随机存取"},{"label":"D","text":"顺序存取"}]',
    'B', '栈是后进先出（LIFO）的线性表。', 1);

MERGE INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
KEY(`id`)
VALUES (4, 'SHORT_ANSWER', '数据库', 2, '请简述数据库事务的ACID特性。',
    NULL, '原子性(Atomicity)、一致性(Consistency)、隔离性(Isolation)、持久性(Durability)。',
    'ACID是数据库事务的四个基本特性。', 1);

MERGE INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
KEY(`id`)
VALUES (5, 'MULTI_CHOICE', '计算机网络', 2, '以下哪些是应用层协议？（多选）',
    '[{"label":"A","text":"HTTP"},{"label":"B","text":"TCP"},{"label":"C","text":"DNS"},{"label":"D","text":"FTP"}]',
    'A,C,D', 'TCP是传输层协议，HTTP/DNS/FTP都是应用层协议。', 1);

-- 插入示例试卷
MERGE INTO `exam` (`id`, `title`, `subject`, `total_score`, `duration`, `created_by`)
KEY(`id`)
VALUES (1, '计算机网络基础知识测试', '计算机网络', 100, 30, 1);

INSERT INTO `exam_question` (`exam_id`, `question_id`, `score`, `sort_order`)
SELECT 1, 1, 30, 0 WHERE NOT EXISTS (SELECT 1 FROM `exam_question` WHERE `exam_id`=1 AND `question_id`=1);
INSERT INTO `exam_question` (`exam_id`, `question_id`, `score`, `sort_order`)
SELECT 1, 2, 20, 1 WHERE NOT EXISTS (SELECT 1 FROM `exam_question` WHERE `exam_id`=1 AND `question_id`=2);
INSERT INTO `exam_question` (`exam_id`, `question_id`, `score`, `sort_order`)
SELECT 1, 5, 50, 2 WHERE NOT EXISTS (SELECT 1 FROM `exam_question` WHERE `exam_id`=1 AND `question_id`=5);

-- ============================================================
-- 班级表
-- ============================================================
CREATE TABLE IF NOT EXISTS `class_info` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `teacher_id` BIGINT NOT NULL,
    `class_name` VARCHAR(100) NOT NULL,
    `invite_code` VARCHAR(10) NOT NULL,
    `description` VARCHAR(500) DEFAULT NULL,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_class_invite_code ON `class_info`(`invite_code`);
CREATE INDEX IF NOT EXISTS idx_class_teacher_id ON `class_info`(`teacher_id`);

CREATE TABLE IF NOT EXISTS `class_student` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `class_id` BIGINT NOT NULL,
    `student_id` BIGINT NOT NULL,
    `join_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_cs_unique ON `class_student`(`class_id`, `student_id`);
CREATE INDEX IF NOT EXISTS idx_cs_student_id ON `class_student`(`student_id`);

CREATE TABLE IF NOT EXISTS `exam_assignment` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT NOT NULL,
    `class_id` BIGINT NOT NULL,
    `deadline` TIMESTAMP NULL,
    `assigned_by` BIGINT NOT NULL,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ea_exam_id ON `exam_assignment`(`exam_id`);
CREATE INDEX IF NOT EXISTS idx_ea_class_id ON `exam_assignment`(`class_id`);

CREATE TABLE IF NOT EXISTS `homework` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `class_id` BIGINT NOT NULL,
    `title` VARCHAR(200) NOT NULL,
    `subject` VARCHAR(50) DEFAULT NULL,
    `deadline` TIMESTAMP NOT NULL,
    `created_by` BIGINT NOT NULL,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_hw_class_id ON `homework`(`class_id`);
CREATE INDEX IF NOT EXISTS idx_hw_created_by ON `homework`(`created_by`);

CREATE TABLE IF NOT EXISTS `homework_question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `homework_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `score` INT NOT NULL DEFAULT 5,
    `sort_order` INT NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_hq_homework_id ON `homework_question`(`homework_id`);

CREATE TABLE IF NOT EXISTS `homework_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `homework_id` BIGINT NOT NULL,
    `student_id` BIGINT NOT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `start_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `submit_time` TIMESTAMP DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS'
);
CREATE INDEX IF NOT EXISTS idx_hr_homework_id ON `homework_record`(`homework_id`);
CREATE INDEX IF NOT EXISTS idx_hr_student_id ON `homework_record`(`student_id`);
CREATE UNIQUE INDEX IF NOT EXISTS idx_hr_unique ON `homework_record`(`homework_id`, `student_id`);

CREATE TABLE IF NOT EXISTS `homework_answer` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `record_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `user_answer` TEXT,
    `is_correct` TINYINT DEFAULT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `ai_analysis` TEXT
);
CREATE INDEX IF NOT EXISTS idx_ha_record_id ON `homework_answer`(`record_id`);

CREATE TABLE IF NOT EXISTS `knowledge_point` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `student_id` BIGINT NOT NULL,
    `point_name` VARCHAR(200) NOT NULL,
    `total_count` INT NOT NULL DEFAULT 0,
    `correct_count` INT NOT NULL DEFAULT 0,
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_kp_unique ON `knowledge_point`(`student_id`, `point_name`);
CREATE INDEX IF NOT EXISTS idx_kp_student_id ON `knowledge_point`(`student_id`);

-- 插入默认教师账号 (密码: 123456, BCrypt加密)
MERGE INTO `user` (`username`, `password`, `nickname`, `role`)
KEY(`username`)
VALUES ('teacher', '$2b$10$NwdsQdpvwMLoE2pCTPeMeO5I.4setw0SFBEpXOz0VmIGUyhKqLIs2', '默认教师', 'TEACHER');
