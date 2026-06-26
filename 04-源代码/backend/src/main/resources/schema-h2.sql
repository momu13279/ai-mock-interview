-- H2 Database Schema for AI Interview System

CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `email` VARCHAR(100) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `avatar` VARCHAR(255),
  `role` TINYINT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `login_fail_count` TINYINT DEFAULT 0,
  `locked_until` TIMESTAMP,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `position` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `description` TEXT,
  `skill_requirements` TEXT,
  `difficulty_range` VARCHAR(20) DEFAULT '1,2,3',
  `icon` VARCHAR(255),
  `status` TINYINT DEFAULT 1,
  `sort_order` INT DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `question` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `position_id` BIGINT NOT NULL,
  `content` TEXT NOT NULL,
  `answer_reference` TEXT,
  `difficulty` TINYINT NOT NULL,
  `type` TINYINT DEFAULT 1,
  `tags` VARCHAR(255),
  `score_standard` TEXT,
  `status` TINYINT DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `interview` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `position_id` BIGINT NOT NULL,
  `difficulty` TINYINT NOT NULL,
  `mode` TINYINT DEFAULT 1,
  `status` TINYINT DEFAULT 0,
  `total_score` INT,
  `question_count` INT DEFAULT 0,
  `current_question_idx` INT DEFAULT 0,
  `extra` VARCHAR(500),
  `started_at` TIMESTAMP,
  `ended_at` TIMESTAMP,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `interview_message` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `interview_id` BIGINT NOT NULL,
  `role` TINYINT NOT NULL,
  `content` TEXT NOT NULL,
  `message_type` TINYINT DEFAULT 1,
  `audio_url` VARCHAR(255),
  `audio_duration` INT,
  `question_id` BIGINT,
  `round_num` TINYINT DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `report` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `interview_id` BIGINT NOT NULL UNIQUE,
  `total_score` INT NOT NULL,
  `tech_score` INT NOT NULL,
  `logic_score` INT NOT NULL,
  `confidence_score` INT NOT NULL,
  `summary` TEXT,
  `strengths` TEXT,
  `weaknesses` TEXT,
  `suggestions` TEXT,
  `radar_data` TEXT,
  `status` TINYINT DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `question_bank` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `position_id` BIGINT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `description` TEXT,
  `is_default` TINYINT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `question_bank_item` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `bank_id` BIGINT NOT NULL,
  `content` TEXT NOT NULL,
  `difficulty` TINYINT NOT NULL DEFAULT 2,
  `sort_order` INT DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `knowledge` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `position_id` BIGINT,
  `title` VARCHAR(200) NOT NULL,
  `content` TEXT NOT NULL,
  `content_type` TINYINT DEFAULT 1,
  `tags` VARCHAR(255),
  `vector_id` VARCHAR(100),
  `status` TINYINT DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `resource` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `title` VARCHAR(200) NOT NULL,
  `description` TEXT,
  `type` TINYINT DEFAULT 1,
  `url` VARCHAR(500) NOT NULL,
  `tags` VARCHAR(255),
  `duration` VARCHAR(50),
  `difficulty` TINYINT DEFAULT 1,
  `status` TINYINT DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert initial data
INSERT INTO `position` (`name`, `description`, `skill_requirements`, `difficulty_range`, `sort_order`) VALUES
('Java后端开发工程师', '负责服务端业务逻辑开发、数据库设计、API接口开发等工作', 'Java, Spring Boot, MySQL, Redis', '1,2,3', 1),
('Web前端开发工程师', '负责Web页面开发、用户交互实现、前端性能优化等工作', 'HTML, CSS, JavaScript, Vue/React', '1,2,3', 2);

-- 默认题库：Java后端
INSERT INTO `question_bank` (`user_id`, `position_id`, `name`, `description`, `is_default`, `status`) VALUES
(0, 1, 'Java后端默认题库', '系统预设的Java后端面试题库，覆盖初中高级难度', 1, 1),
(0, 2, 'Web前端默认题库', '系统预设的Web前端面试题库，覆盖初中高级难度', 1, 1);

-- Java后端题库题目
INSERT INTO `question_bank_item` (`bank_id`, `content`, `difficulty`, `sort_order`) VALUES
(1, '什么是Java中的封装？请举例说明。', 1, 0),
(1, 'Java中String和StringBuilder有什么区别？', 1, 1),
(1, '什么是接口？接口和抽象类有什么区别？', 1, 2),
(1, 'Java中的异常处理机制是什么？', 1, 3),
(1, '什么是泛型？泛型有什么作用？', 1, 4),
(1, '请解释一下Java中的继承和多态。', 1, 5),
(1, '== 和 equals() 有什么区别？', 1, 6),
(1, '什么是final关键字？可以用于哪些地方？', 1, 7),
(1, '请介绍一下Java中的HashMap原理？', 2, 8),
(1, '什么是线程安全？如何保证线程安全？', 2, 9),
(1, 'Spring Boot的自动配置原理是什么？', 2, 10),
(1, 'MySQL索引的原理是什么？', 2, 11),
(1, 'Redis有哪些数据类型？分别适用什么场景？', 2, 12),
(1, '请介绍一下Spring中IOC和AOP的理解？', 2, 13),
(1, '什么是微服务架构？它有哪些优缺点？', 2, 14),
(1, '请解释一下TCP三次握手的过程？', 2, 15),
(1, '请详细讲解JVM内存模型，包括各区域的作用和垃圾回收机制。', 3, 16),
(1, '如何设计一个高并发、高可用的分布式系统？', 3, 17),
(1, '请深入分析Java并发包中的AQS框架原理。', 3, 18),
(1, 'MySQL的InnoDB存储引擎的事务隔离级别是如何实现的？', 3, 19),
(1, 'Redis集群模式下数据一致性如何保证？', 3, 20),
(1, 'Spring Cloud Gateway的限流和熔断是如何实现的？', 3, 21),
(1, 'Netty的线程模型和内存池机制是怎样的？', 3, 22),
(1, '如何排查和解决Java应用的内存泄漏问题？', 3, 23);

-- Web前端题库题目
INSERT INTO `question_bank_item` (`bank_id`, `content`, `difficulty`, `sort_order`) VALUES
(2, 'HTML5有哪些新特性？', 1, 0),
(2, 'CSS中display:none和visibility:hidden有什么区别？', 1, 1),
(2, '什么是盒模型？标准盒模型和怪异盒模型有什么区别？', 1, 2),
(2, 'JavaScript中let、const和var有什么区别？', 1, 3),
(2, '什么是DOM？如何操作DOM元素？', 1, 4),
(2, '请解释一下CSS的浮动和清除浮动。', 1, 5),
(2, '什么是响应式布局？如何实现？', 1, 6),
(2, 'JavaScript中的事件冒泡和事件捕获是什么？', 1, 7),
(2, '请详细讲解Vue的响应式原理？', 2, 8),
(2, '什么是跨域？如何解决跨域问题？', 2, 9),
(2, 'Webpack的loader和plugin有什么区别？', 2, 10),
(2, '请解释一下浏览器渲染页面的过程？', 2, 11),
(2, '什么是Promise？async/await的原理是什么？', 2, 12),
(2, 'CSS中的BFC是什么？如何触发BFC？', 2, 13),
(2, '前端性能优化有哪些常用手段？', 2, 14),
(2, '请介绍一下TypeScript的类型系统？', 2, 15),
(2, '请深入分析Vue3的Composition API和响应式系统源码。', 3, 16),
(2, '如何设计一个前端微前端架构？', 3, 17),
(2, '请讲解Vite的预构建（pre-bundle）机制和热更新原理。', 3, 18),
(2, '浏览器的事件循环（Event Loop）机制是怎样的？', 3, 19),
(2, '前端安全方面，XSS和CSRF攻击的原理及防御措施？', 3, 20),
(2, '如何实现一个虚拟DOM和Diff算法？', 3, 21),
(2, 'Service Worker和PWA的工作原理是什么？', 3, 22),
(2, '前端代码分割（Code Splitting）和懒加载的实现原理？', 3, 23);
