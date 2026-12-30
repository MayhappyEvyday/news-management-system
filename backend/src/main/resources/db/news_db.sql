-- 创建数据库
CREATE DATABASE IF NOT EXISTS news_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE news_db;

-- 部门表
CREATE TABLE IF NOT EXISTS `department` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '部门名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '部门描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `login_account` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
  `user_name` VARCHAR(50) NOT NULL COMMENT '用户姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号码',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像路径',
  `role` VARCHAR(20) NOT NULL DEFAULT 'reporter' COMMENT '角色：admin-管理员，reporter-记者',
  `department_id` BIGINT(20) DEFAULT NULL COMMENT '部门ID',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `login_fail_count` INT(11) DEFAULT 0 COMMENT '登录失败次数',
  `lock_time` DATETIME DEFAULT NULL COMMENT '锁定时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_login_account` (`login_account`),
  KEY `idx_phone` (`phone`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 新闻表
CREATE TABLE IF NOT EXISTS `news` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL COMMENT '新闻标题',
  `category` VARCHAR(50) NOT NULL COMMENT '新闻栏目',
  `publisher_id` BIGINT(20) NOT NULL COMMENT '发布人ID',
  `publisher_name` VARCHAR(50) NOT NULL COMMENT '发布人姓名',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `content` TEXT COMMENT '新闻正文（富文本）',
  `image` VARCHAR(500) DEFAULT NULL COMMENT '新闻图片',
  `attachment` VARCHAR(500) DEFAULT NULL COMMENT '新闻附件',
  `status` VARCHAR(20) NOT NULL DEFAULT 'draft' COMMENT '状态：draft-草稿，submitted-已提交，published-已发布，rejected-已退回',
  `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '退回原因',
  `reviewer_id` BIGINT(20) DEFAULT NULL COMMENT '审核人ID',
  `review_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `view_count` INT(11) DEFAULT 0 COMMENT '浏览次数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`),
  KEY `idx_status` (`status`),
  KEY `idx_publisher_id` (`publisher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻表';

-- 插入初始数据
-- 插入部门
INSERT INTO `department` (`name`, `description`) VALUES
('编辑部', '负责新闻编辑工作'),
('技术部', '负责技术支持工作'),
('市场部', '负责市场推广工作');

-- 用户账号由本地开发者初始化，请参考项目 README。

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '操作用户ID',
  `user_name` VARCHAR(50) NOT NULL COMMENT '操作用户姓名',
  `user_role` VARCHAR(20) NOT NULL COMMENT '操作用户角色：admin-管理员，reporter-记者',
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型：login-登录，add-新增，update-更新，delete-删除，publish-发布，reject-退回，submit-提交等',
  `operation_module` VARCHAR(50) NOT NULL COMMENT '操作模块：user-用户管理，news-新闻管理，auth-认证等',
  `operation_desc` VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
  `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方法：GET、POST等',
  `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
  `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `status` VARCHAR(20) DEFAULT 'success' COMMENT '操作状态：success-成功，fail-失败',
  `error_message` TEXT DEFAULT NULL COMMENT '错误信息',
  `execute_time` BIGINT(20) DEFAULT NULL COMMENT '执行时间（毫秒）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_operation_type` (`operation_type`),
  KEY `idx_operation_module` (`operation_module`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

