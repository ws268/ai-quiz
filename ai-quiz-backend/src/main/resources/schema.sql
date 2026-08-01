-- AI智能答题系统 数据库初始化脚本
CREATE DATABASE IF NOT EXISTS ai_quiz DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE ai_quiz;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(200) NOT NULL,
    `nickname` VARCHAR(50) DEFAULT NULL,
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER',
    `avatar` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 题目表
CREATE TABLE IF NOT EXISTS `question` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `type` VARCHAR(20) NOT NULL COMMENT 'SINGLE_CHOICE/MULTI_CHOICE/TRUE_FALSE/SHORT_ANSWER',
    `subject` VARCHAR(50) NOT NULL COMMENT '科目',
    `difficulty` INT NOT NULL DEFAULT 1 COMMENT '1简单 2中等 3困难',
    `content` TEXT NOT NULL COMMENT '题目内容',
    `options_json` TEXT COMMENT '选项JSON',
    `answer` TEXT NOT NULL COMMENT '正确答案',
    `analysis` TEXT COMMENT '解析',
    `created_by` BIGINT DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_subject` (`subject`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 试卷表
CREATE TABLE IF NOT EXISTS `exam` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL,
    `subject` VARCHAR(50) DEFAULT NULL,
    `total_score` INT NOT NULL DEFAULT 100,
    `duration` INT NOT NULL DEFAULT 60 COMMENT '考试时长(分钟)',
    `created_by` BIGINT DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 试卷题目关联表
CREATE TABLE IF NOT EXISTS `exam_question` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `exam_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `score` INT NOT NULL DEFAULT 5,
    `sort_order` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_exam_id` (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 答题记录表
CREATE TABLE IF NOT EXISTS `exam_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `exam_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `start_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `end_time` DATETIME DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS' COMMENT 'IN_PROGRESS/SUBMITTED',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_exam_id` (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 答题详情表
CREATE TABLE IF NOT EXISTS `answer_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `record_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `user_answer` TEXT,
    `is_correct` TINYINT DEFAULT NULL,
    `score` DECIMAL(5,1) DEFAULT NULL,
    `ai_analysis` TEXT COMMENT 'AI逐步骤分析（简答题）',
    PRIMARY KEY (`id`),
    KEY `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 搜题记录表
CREATE TABLE IF NOT EXISTS `search_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `input_text` TEXT,
    `image_base64` TEXT,
    `result_json` TEXT NOT NULL,
    `question_count` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_sr_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认管理员账号 (密码: 123456, BCrypt加密)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`)
VALUES ('wangshuang', '$2b$10$NwdsQdpvwMLoE2pCTPeMeO5I.4setw0SFBEpXOz0VmIGUyhKqLIs2', '管理员', 'ADMIN')
ON DUPLICATE KEY UPDATE `username` = `username`;
