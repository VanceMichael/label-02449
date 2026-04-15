-- 学生成绩管理系统数据库初始化脚本
-- Database: student_score_db

-- 设置客户端连接字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE DATABASE IF NOT EXISTS student_score_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_score_db;

-- 确保连接使用 UTF-8
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色:0-普通用户,1-管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 班级表
DROP TABLE IF EXISTS `tb_class`;
CREATE TABLE `tb_class` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `class_name` VARCHAR(50) NOT NULL COMMENT '班级名称',
    `grade` VARCHAR(20) DEFAULT NULL COMMENT '年级',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_name` (`class_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- 学生表
DROP TABLE IF EXISTS `tb_student`;
CREATE TABLE `tb_student` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `student_no` VARCHAR(20) NOT NULL COMMENT '学号',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender` TINYINT DEFAULT 1 COMMENT '性别:1-男,2-女',
    `class_id` BIGINT DEFAULT NULL COMMENT '班级ID',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_no` (`student_no`),
    KEY `idx_class_id` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 科目表
DROP TABLE IF EXISTS `tb_subject`;
CREATE TABLE `tb_subject` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `subject_name` VARCHAR(50) NOT NULL COMMENT '科目名称',
    `subject_code` VARCHAR(20) DEFAULT NULL COMMENT '科目代码',
    `credit` INT DEFAULT 0 COMMENT '学分',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_subject_name` (`subject_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目表';

-- 成绩表
DROP TABLE IF EXISTS `tb_score`;
CREATE TABLE `tb_score` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `student_id` BIGINT NOT NULL COMMENT '学生ID',
    `subject_id` BIGINT NOT NULL COMMENT '科目ID',
    `score` DECIMAL(5,2) DEFAULT NULL COMMENT '成绩(0-150)',
    `semester` VARCHAR(20) DEFAULT NULL COMMENT '学期',
    `exam_type` VARCHAR(20) DEFAULT NULL COMMENT '考试类型',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_subject_semester` (`student_id`, `subject_id`, `semester`, `exam_type`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_subject_id` (`subject_id`),
    CONSTRAINT `chk_score_range` CHECK (`score` IS NULL OR (`score` >= 0 AND `score` <= 150))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 学期表
DROP TABLE IF EXISTS `tb_semester`;
CREATE TABLE `tb_semester` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `semester_name` VARCHAR(20) NOT NULL COMMENT '学期名称，如2024-2025-1',
    `display_name` VARCHAR(50) DEFAULT NULL COMMENT '显示名称',
    `is_current` TINYINT NOT NULL DEFAULT 0 COMMENT '是否当前学期:0-否,1-是',
    `start_date` DATETIME DEFAULT NULL COMMENT '开始日期',
    `end_date` DATETIME DEFAULT NULL COMMENT '结束日期',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_semester_name` (`semester_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期表';

-- 菜单权限表
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `menu_code` VARCHAR(50) NOT NULL COMMENT '菜单编码',
    `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `menu_url` VARCHAR(100) DEFAULT NULL COMMENT '菜单URL',
    `menu_icon` VARCHAR(50) DEFAULT NULL COMMENT '菜单图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_menu_code` (`menu_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 用户菜单权限表
DROP TABLE IF EXISTS `sys_user_menu`;
CREATE TABLE `sys_user_menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_menu` (`user_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户菜单权限表';

-- 教师授课表（教师-班级-科目关联）
DROP TABLE IF EXISTS `tb_teacher_class_subject`;
CREATE TABLE `tb_teacher_class_subject` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '教师用户ID',
    `class_id` BIGINT NOT NULL COMMENT '班级ID',
    `subject_id` BIGINT NOT NULL COMMENT '科目ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_teacher_class_subject` (`user_id`, `class_id`, `subject_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_class_id` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师授课表';

-- 操作日志表
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `operation` VARCHAR(50) DEFAULT NULL COMMENT '操作类型',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
    `detail` VARCHAR(500) DEFAULT NULL COMMENT '操作详情',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化数据
-- 默认管理员账号: admin/123456, teacher/123456
-- 密码初始使用 MD5 格式，首次登录后自动升级为 PBKDF2+Salt 格式
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `status`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 1, 1),
('teacher', 'e10adc3949ba59abbe56e057f20f883e', '张老师', 0, 1);

-- 初始化班级
INSERT INTO `tb_class` (`class_name`, `grade`, `description`) VALUES
('计算机科学1班', '2024级', '计算机科学与技术专业'),
('计算机科学2班', '2024级', '计算机科学与技术专业'),
('软件工程1班', '2024级', '软件工程专业');

-- 初始化科目
INSERT INTO `tb_subject` (`subject_name`, `subject_code`, `credit`) VALUES
('高等数学', 'MATH001', 4),
('大学英语', 'ENG001', 3),
('程序设计基础', 'CS001', 4),
('数据结构', 'CS002', 4),
('数据库原理', 'CS003', 3);

-- 初始化学期
INSERT INTO `tb_semester` (`semester_name`, `display_name`, `is_current`, `start_date`, `end_date`) VALUES
('2023-2024-1', '2023-2024学年第一学期', 0, '2023-09-01 00:00:00', '2024-01-15 00:00:00'),
('2023-2024-2', '2023-2024学年第二学期', 0, '2024-02-26 00:00:00', '2024-07-10 00:00:00'),
('2024-2025-1', '2024-2025学年第一学期', 1, '2024-09-01 00:00:00', '2025-01-15 00:00:00'),
('2024-2025-2', '2024-2025学年第二学期', 0, '2025-02-24 00:00:00', '2025-07-10 00:00:00');

-- 初始化学生
INSERT INTO `tb_student` (`student_no`, `name`, `gender`, `class_id`, `phone`) VALUES
('2024001', '张三', 1, 1, '13800138001'),
('2024002', '李四', 1, 1, '13800138002'),
('2024003', '王五', 2, 1, '13800138003'),
('2024004', '赵六', 1, 2, '13800138004'),
('2024005', '钱七', 2, 2, '13800138005');

-- 初始化成绩
INSERT INTO `tb_score` (`student_id`, `subject_id`, `score`, `semester`, `exam_type`) VALUES
(1, 1, 85.5, '2024-2025-1', '期末考试'),
(1, 2, 78.0, '2024-2025-1', '期末考试'),
(1, 3, 92.0, '2024-2025-1', '期末考试'),
(2, 1, 76.0, '2024-2025-1', '期末考试'),
(2, 2, 82.5, '2024-2025-1', '期末考试'),
(2, 3, 88.0, '2024-2025-1', '期末考试'),
(3, 1, 90.0, '2024-2025-1', '期末考试'),
(3, 2, 85.0, '2024-2025-1', '期末考试'),
(3, 3, 95.0, '2024-2025-1', '期末考试'),
(4, 1, 72.0, '2024-2025-1', '期末考试'),
(4, 2, 68.5, '2024-2025-1', '期末考试'),
(5, 1, 88.0, '2024-2025-1', '期末考试'),
(5, 2, 91.0, '2024-2025-1', '期末考试');

-- 初始化菜单
INSERT INTO `sys_menu` (`menu_code`, `menu_name`, `menu_url`, `menu_icon`, `sort_order`, `parent_id`) VALUES
('dashboard', '数据概览', 'index.jsp', '📊', 1, 0),
('student', '学生管理', 'student.jsp', '👨‍🎓', 2, 0),
('class', '班级管理', 'class.jsp', '🏫', 3, 0),
('subject', '科目管理', 'subject.jsp', '📚', 4, 0),
('score', '成绩管理', 'score.jsp', '📝', 5, 0),
('semester', '学期管理', 'semester.jsp', '📅', 6, 0),
('user', '用户管理', 'user.jsp', '👤', 7, 0),
('permission', '权限管理', 'permission.jsp', '🔐', 8, 0),
('log', '操作日志', 'log.jsp', '📋', 9, 0);

-- 管理员拥有所有菜单权限
INSERT INTO `sys_user_menu` (`user_id`, `menu_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9);

-- 普通教师权限（数据概览、学生、成绩）
INSERT INTO `sys_user_menu` (`user_id`, `menu_id`) VALUES
(2, 1), (2, 2), (2, 5);

-- 教师授课关联（张老师教计算机1班和2班的高等数学）
INSERT INTO `tb_teacher_class_subject` (`user_id`, `class_id`, `subject_id`) VALUES
(2, 1, 1), (2, 2, 1);
