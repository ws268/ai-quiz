-- AI智能答题系统 MySQL数据库初始化脚本

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(200) NOT NULL,
    `nickname` VARCHAR(50) DEFAULT NULL,
    `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    `avatar` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `idx_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_question_subject` (`subject`),
    INDEX `idx_question_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 试卷表
CREATE TABLE IF NOT EXISTS `exam` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `subject` VARCHAR(50) DEFAULT NULL,
    `total_score` INT NOT NULL DEFAULT 100,
    `duration` INT NOT NULL DEFAULT 60,
    `created_by` BIGINT DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 试卷题目关联表
CREATE TABLE IF NOT EXISTS `exam_question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `score` INT NOT NULL DEFAULT 5,
    `sort_order` INT NOT NULL DEFAULT 0,
    INDEX `idx_eq_exam_id` (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 答题记录表
CREATE TABLE IF NOT EXISTS `exam_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `start_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `end_time` DATETIME DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    INDEX `idx_er_user_id` (`user_id`),
    INDEX `idx_er_exam_id` (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 答题详情表
CREATE TABLE IF NOT EXISTS `answer_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `record_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `user_answer` TEXT,
    `is_correct` TINYINT DEFAULT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `ai_analysis` TEXT COMMENT 'AI逐步骤分析（简答题）',
    INDEX `idx_ar_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 搜题记录表
CREATE TABLE IF NOT EXISTS `search_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `input_text` TEXT,
    `image_base64` LONGTEXT,
    `result_json` TEXT NOT NULL,
    `question_count` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_sr_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认管理员账号 (密码: 123456, BCrypt加密)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`)
VALUES ('wangshuang', '$2b$10$NwdsQdpvwMLoE2pCTPeMeO5I.4setw0SFBEpXOz0VmIGUyhKqLIs2', '管理员', 'ADMIN')
ON DUPLICATE KEY UPDATE `password`=VALUES(`password`);

-- 兼容已有数据库：给answer_record添加ai_analysis字段（如果不存在，continue-on-error会忽略重复列错误）
ALTER TABLE `answer_record` ADD COLUMN `ai_analysis` TEXT COMMENT 'AI逐步骤分析（简答题）';

-- 插入示例题目
INSERT INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
VALUES (1, 'SINGLE_CHOICE', '计算机网络', 1, 'OSI参考模型有几层？',
    '[{"label":"A","text":"5层"},{"label":"B","text":"7层"},{"label":"C","text":"4层"},{"label":"D","text":"6层"}]',
    'B', 'OSI模型共7层：物理层、数据链路层、网络层、传输层、会话层、表示层、应用层。', 1)
ON DUPLICATE KEY UPDATE `content`=VALUES(`content`);

INSERT INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
VALUES (2, 'TRUE_FALSE', '计算机网络', 1, 'TCP协议是面向连接的可靠传输协议。',
    NULL, 'TRUE', 'TCP是面向连接的可靠传输协议，提供三次握手建立连接。', 1)
ON DUPLICATE KEY UPDATE `content`=VALUES(`content`);

INSERT INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
VALUES (3, 'SINGLE_CHOICE', '数据结构', 2, '栈的特点是什么？',
    '[{"label":"A","text":"先进先出"},{"label":"B","text":"后进先出"},{"label":"C","text":"随机存取"},{"label":"D","text":"顺序存取"}]',
    'B', '栈是后进先出（LIFO）的线性表。', 1)
ON DUPLICATE KEY UPDATE `content`=VALUES(`content`);

INSERT INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
VALUES (4, 'SHORT_ANSWER', '数据库', 2, '请简述数据库事务的ACID特性。',
    NULL, '原子性(Atomicity)、一致性(Consistency)、隔离性(Isolation)、持久性(Durability)。',
    'ACID是数据库事务的四个基本特性。', 1)
ON DUPLICATE KEY UPDATE `content`=VALUES(`content`);

INSERT INTO `question` (`id`, `type`, `subject`, `difficulty`, `content`, `options_json`, `answer`, `analysis`, `created_by`)
VALUES (5, 'MULTI_CHOICE', '计算机网络', 2, '以下哪些是应用层协议？（多选）',
    '[{"label":"A","text":"HTTP"},{"label":"B","text":"TCP"},{"label":"C","text":"DNS"},{"label":"D","text":"FTP"}]',
    'A,C,D', 'TCP是传输层协议，HTTP/DNS/FTP都是应用层协议。', 1)
ON DUPLICATE KEY UPDATE `content`=VALUES(`content`);

-- 插入示例试卷
INSERT INTO `exam` (`id`, `title`, `subject`, `total_score`, `duration`, `created_by`)
VALUES (1, '计算机网络基础知识测试', '计算机网络', 100, 30, 1)
ON DUPLICATE KEY UPDATE `title`=VALUES(`title`);

INSERT IGNORE INTO `exam_question` (`exam_id`, `question_id`, `score`, `sort_order`)
VALUES (1, 1, 30, 0);
INSERT IGNORE INTO `exam_question` (`exam_id`, `question_id`, `score`, `sort_order`)
VALUES (1, 2, 20, 1);
INSERT IGNORE INTO `exam_question` (`exam_id`, `question_id`, `score`, `sort_order`)
VALUES (1, 5, 50, 2);

-- ============================================================
-- 班级表
-- ============================================================
CREATE TABLE IF NOT EXISTS `class_info` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `teacher_id` BIGINT NOT NULL COMMENT '教师用户ID',
    `class_name` VARCHAR(100) NOT NULL COMMENT '班级名称',
    `invite_code` VARCHAR(10) NOT NULL COMMENT '邀请码',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '班级描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `idx_class_invite_code` (`invite_code`),
    INDEX `idx_class_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 班级学生关联表
CREATE TABLE IF NOT EXISTS `class_student` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `class_id` BIGINT NOT NULL,
    `student_id` BIGINT NOT NULL,
    `join_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `idx_cs_unique` (`class_id`, `student_id`),
    INDEX `idx_cs_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 考试班级发布表
CREATE TABLE IF NOT EXISTS `exam_assignment` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `exam_id` BIGINT NOT NULL,
    `class_id` BIGINT NOT NULL,
    `deadline` DATETIME NULL COMMENT '截止时间，NULL表示无截止',
    `assigned_by` BIGINT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_ea_exam_id` (`exam_id`),
    INDEX `idx_ea_class_id` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 作业表
CREATE TABLE IF NOT EXISTS `homework` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `class_id` BIGINT NOT NULL,
    `title` VARCHAR(200) NOT NULL COMMENT '作业标题',
    `subject` VARCHAR(50) DEFAULT NULL COMMENT '科目',
    `deadline` DATETIME NOT NULL COMMENT '截止时间',
    `created_by` BIGINT NOT NULL COMMENT '教师ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_hw_class_id` (`class_id`),
    INDEX `idx_hw_created_by` (`created_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 作业题目关联表
CREATE TABLE IF NOT EXISTS `homework_question` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `homework_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `score` INT NOT NULL DEFAULT 5 COMMENT '每题分值',
    `sort_order` INT NOT NULL DEFAULT 0,
    INDEX `idx_hq_homework_id` (`homework_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 作业提交记录表
CREATE TABLE IF NOT EXISTS `homework_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `homework_id` BIGINT NOT NULL,
    `student_id` BIGINT NOT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `start_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `submit_time` DATETIME DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS' COMMENT 'IN_PROGRESS / SUBMITTED',
    INDEX `idx_hr_homework_id` (`homework_id`),
    INDEX `idx_hr_student_id` (`student_id`),
    UNIQUE KEY `idx_hr_unique` (`homework_id`, `student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 作业答题详情表
CREATE TABLE IF NOT EXISTS `homework_answer` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `record_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `user_answer` TEXT,
    `is_correct` TINYINT DEFAULT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `ai_analysis` TEXT COMMENT 'AI分析结果JSON',
    INDEX `idx_ha_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 知识点掌握度表
CREATE TABLE IF NOT EXISTS `knowledge_point` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `student_id` BIGINT NOT NULL,
    `point_name` VARCHAR(200) NOT NULL COMMENT '知识点名称',
    `total_count` INT NOT NULL DEFAULT 0 COMMENT '该知识点总做题数',
    `correct_count` INT NOT NULL DEFAULT 0 COMMENT '正确数',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `idx_kp_unique` (`student_id`, `point_name`),
    INDEX `idx_kp_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认教师账号 (密码: 123456, BCrypt加密)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`)
VALUES ('teacher', '$2b$10$NwdsQdpvwMLoE2pCTPeMeO5I.4setw0SFBEpXOz0VmIGUyhKqLIs2', '默认教师', 'TEACHER')
ON DUPLICATE KEY UPDATE `password`=VALUES(`password`);
