-- AI模拟面试系统数据库初始化脚本

CREATE DATABASE IF NOT EXISTS ai_interview DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ai_interview;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `email` VARCHAR(100) NOT NULL COMMENT '邮箱',
  `password` VARCHAR(255) NOT NULL COMMENT '加密密码',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0-学生，1-管理员',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `login_fail_count` TINYINT NOT NULL DEFAULT 0 COMMENT '登录失败次数',
  `locked_until` DATETIME DEFAULT NULL COMMENT '锁定截止时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 岗位表
CREATE TABLE IF NOT EXISTS `position` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `name` VARCHAR(100) NOT NULL COMMENT '岗位名称',
  `description` TEXT COMMENT '岗位描述',
  `skill_requirements` TEXT COMMENT '技能要求',
  `difficulty_range` VARCHAR(20) DEFAULT '1,2,3' COMMENT '支持难度范围',
  `icon` VARCHAR(255) DEFAULT NULL COMMENT '岗位图标',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_sort` (`status`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

-- 题目表
CREATE TABLE IF NOT EXISTS `question` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '题目ID',
  `position_id` BIGINT NOT NULL COMMENT '所属岗位ID',
  `content` TEXT NOT NULL COMMENT '题目内容',
  `answer_reference` TEXT COMMENT '参考答案要点',
  `difficulty` TINYINT NOT NULL COMMENT '难度：1-初级,2-中级,3-高级',
  `type` TINYINT NOT NULL DEFAULT 1 COMMENT '题型',
  `tags` VARCHAR(255) DEFAULT NULL COMMENT '知识点标签',
  `score_standard` TEXT COMMENT '评分标准',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_position_difficulty` (`position_id`, `difficulty`),
  KEY `idx_type` (`type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- 面试记录表
CREATE TABLE IF NOT EXISTS `interview` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '面试ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `position_id` BIGINT NOT NULL COMMENT '岗位ID',
  `difficulty` TINYINT NOT NULL COMMENT '难度',
  `mode` TINYINT NOT NULL DEFAULT 1 COMMENT '模式：1-文字,2-语音',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
  `total_score` INT DEFAULT NULL COMMENT '综合得分',
  `question_count` INT NOT NULL DEFAULT 0 COMMENT '题目数量',
  `current_question_idx` INT NOT NULL DEFAULT 0 COMMENT '当前题目序号',
  `started_at` DATETIME DEFAULT NULL COMMENT '开始时间',
  `ended_at` DATETIME DEFAULT NULL COMMENT '结束时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试记录表';

-- 面试消息表
CREATE TABLE IF NOT EXISTS `interview_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `interview_id` BIGINT NOT NULL COMMENT '面试ID',
  `role` TINYINT NOT NULL COMMENT '角色：1-用户,2-AI面试官',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `message_type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型',
  `audio_url` VARCHAR(255) DEFAULT NULL COMMENT '语音文件URL',
  `audio_duration` INT DEFAULT NULL COMMENT '语音时长（秒）',
  `question_id` BIGINT DEFAULT NULL COMMENT '关联题目ID',
  `round_num` TINYINT NOT NULL DEFAULT 1 COMMENT '轮次',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_interview_id` (`interview_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试消息表';

-- 评估报告表
CREATE TABLE IF NOT EXISTS `report` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报告ID',
  `interview_id` BIGINT NOT NULL COMMENT '面试ID',
  `total_score` INT NOT NULL COMMENT '综合得分（0-100）',
  `tech_score` INT NOT NULL COMMENT '技术正确性得分',
  `logic_score` INT NOT NULL COMMENT '表达逻辑性得分',
  `confidence_score` INT NOT NULL COMMENT '回答自信度得分',
  `summary` TEXT COMMENT '综合评价摘要',
  `strengths` TEXT COMMENT '优势总结（JSON数组）',
  `weaknesses` TEXT COMMENT '薄弱点（JSON数组）',
  `suggestions` TEXT COMMENT '改进建议（JSON数组）',
  `radar_data` TEXT COMMENT '雷达图数据（JSON）',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-生成中,1-已完成',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_interview_id` (`interview_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评估报告表';

-- 知识库表
CREATE TABLE IF NOT EXISTS `knowledge` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '知识ID',
  `position_id` BIGINT DEFAULT NULL COMMENT '关联岗位ID',
  `title` VARCHAR(200) NOT NULL COMMENT '知识标题',
  `content` TEXT NOT NULL COMMENT '知识内容',
  `content_type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型',
  `tags` VARCHAR(255) DEFAULT NULL COMMENT '标签',
  `vector_id` VARCHAR(100) DEFAULT NULL COMMENT '向量数据库ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_position_id` (`position_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库表';

-- 学习资源表
CREATE TABLE IF NOT EXISTS `resource` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源ID',
  `title` VARCHAR(200) NOT NULL COMMENT '资源标题',
  `description` TEXT COMMENT '资源描述',
  `type` TINYINT NOT NULL DEFAULT 1 COMMENT '类型',
  `url` VARCHAR(500) NOT NULL COMMENT '资源链接',
  `tags` VARCHAR(255) DEFAULT NULL COMMENT '关联知识点标签',
  `duration` VARCHAR(50) DEFAULT NULL COMMENT '预计学习时长',
  `difficulty` TINYINT DEFAULT 1 COMMENT '难度',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_tags` (`tags`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习资源表';

-- 初始化数据
INSERT INTO `position` (`name`, `description`, `skill_requirements`, `difficulty_range`, `sort_order`) VALUES
('Java后端开发工程师', '负责服务端业务逻辑开发、数据库设计、API接口开发等工作', 'Java, Spring Boot, MySQL, Redis', '1,2,3', 1),
('Web前端开发工程师', '负责Web页面开发、用户交互实现、前端性能优化等工作', 'HTML, CSS, JavaScript, Vue/React', '1,2,3', 2);

INSERT INTO `question` (`position_id`, `content`, `answer_reference`, `difficulty`, `type`, `tags`, `score_standard`) VALUES
(1, '请介绍一下Java中的HashMap原理？', '基于哈希表实现，数组+链表/红黑树，JDK1.8链表长度超过8转红黑树', 2, 1, 'Java基础,集合框架', '说出底层结构30分，扩容机制30分，JDK1.8改进20分，线程安全问题20分'),
(1, '什么是线程安全？如何保证线程安全？', '多线程环境下数据一致性，synchronized、Lock、原子类、线程安全集合等', 2, 1, '并发编程,线程安全', '定义20分，synchronized30分，Lock20分，其他方式30分'),
(1, 'Spring Boot的自动配置原理是什么？', '@EnableAutoConfiguration，META-INF/spring.factories，条件注解', 2, 1, 'Spring框架,自动配置', '注解作用30分，加载机制40分，条件注解30分'),
(1, 'MySQL索引的原理是什么？', 'B+树，聚簇索引/非聚簇索引，最左前缀原则', 2, 1, '数据库,索引', 'B+树40分，索引类型30分，使用原则30分'),
(1, 'Redis有哪些数据类型？分别适用什么场景？', 'String, Hash, List, Set, ZSet，缓存、计数器、队列、去重、排行榜', 2, 1, 'Redis,缓存', '数据类型40分，应用场景60分');
