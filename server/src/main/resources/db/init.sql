-- ============================================================
-- 宠伴行平台 - 数据库初始化脚本
-- 版本: V1.0
-- 日期: 2026-05-26
-- 说明: 本脚本可重复执行（IF NOT EXISTS），不会因重复运行报错
--       包含所有MySQL表结构 + 初始管理员数据
-- ============================================================

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS `petcare` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `petcare`;

-- ============================================================
-- 1. 用户表 - 存储微信小程序用户基本信息
-- ============================================================
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `openid`      VARCHAR(64)  NOT NULL                COMMENT '微信小程序openid',
    `unionid`     VARCHAR(64)  DEFAULT NULL            COMMENT '微信开放平台unionid',
    `role`        TINYINT      NOT NULL DEFAULT 0      COMMENT '用户角色: 0-普通用户 1-伴宠师 2-管理员',
    `nickname`    VARCHAR(64)  DEFAULT NULL            COMMENT '用户昵称',
    `avatar`      VARCHAR(512) DEFAULT NULL            COMMENT '用户头像URL',
    `phone`       VARCHAR(32)  DEFAULT NULL            COMMENT '手机号',
    `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态: 1-正常 0-封禁',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 宠物表 - 存储用户的宠物档案信息
-- ============================================================
CREATE TABLE IF NOT EXISTS `pet` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`     BIGINT       NOT NULL                COMMENT '所属用户ID',
    `pet_name`    VARCHAR(64)  NOT NULL                COMMENT '宠物名称',
    `pet_type`    VARCHAR(32)  NOT NULL                COMMENT '宠物类型: 猫/狗/兔子等',
    `gender`      TINYINT      DEFAULT NULL            COMMENT '性别: 0-母 1-公',
    `age`         INT          DEFAULT NULL            COMMENT '年龄(岁)',
    `remark`      TEXT         DEFAULT NULL            COMMENT '备注(饮食偏好/特殊注意等)',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物表';

-- ============================================================
-- 3. 订单表 - 存储宠物服务订单信息
-- ============================================================
CREATE TABLE IF NOT EXISTS `orders` (
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no`     VARCHAR(64)   NOT NULL                COMMENT '订单编号(唯一)',
    `user_id`      BIGINT        NOT NULL                COMMENT '下单用户ID',
    `sitter_id`    BIGINT        DEFAULT NULL            COMMENT '伴宠师ID(接单后填入)',
    `pet_id`       BIGINT        NOT NULL                COMMENT '宠物ID',
    `service_type` TINYINT       NOT NULL                COMMENT '服务类型: 1-代喂猫 2-代遛狗 3-洗澡 4-寄养 5-看护',
    `service_time` DATETIME      DEFAULT NULL            COMMENT '预约服务时间',
    `address`      VARCHAR(255)  DEFAULT NULL            COMMENT '服务地址',
    `amount`       DECIMAL(10,2) NOT NULL DEFAULT 0.00   COMMENT '订单金额',
    `status`       TINYINT       NOT NULL DEFAULT 0      COMMENT '订单状态: 0-待支付 1-待接单 2-已接单 3-服务中 4-待评价 5-已完成 6-已取消',
    `create_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_sitter_id` (`sitter_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================================
-- 4. 伴宠师表 - 存储伴宠师资质和服务配置信息
-- ============================================================
CREATE TABLE IF NOT EXISTS `sitter` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`         BIGINT        NOT NULL                COMMENT '关联用户ID',
    `real_name`       VARCHAR(64)   NOT NULL                COMMENT '真实姓名',
    `id_card`         VARCHAR(18)   NOT NULL                COMMENT '身份证号',
    `service_area`    VARCHAR(128)  DEFAULT NULL            COMMENT '服务区域',
    `service_radius`  INT           DEFAULT NULL            COMMENT '服务半径(km)',
    `price_feed_cat`  DECIMAL(10,2) DEFAULT NULL            COMMENT '喂猫单价',
    `price_walk_dog`  DECIMAL(10,2) DEFAULT NULL            COMMENT '遛狗单价',
    `price_bath`      DECIMAL(10,2) DEFAULT NULL            COMMENT '洗澡单价',
    `status`          TINYINT       NOT NULL DEFAULT 0      COMMENT '审核状态: 0-待审核 1-已通过 2-已拒绝',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='伴宠师表';

-- ============================================================
-- 5. 视频记录表 - 存储服务过程中的录像信息
-- ============================================================
CREATE TABLE IF NOT EXISTS `video_record` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id`    BIGINT       NOT NULL                COMMENT '关联订单ID',
    `user_id`     BIGINT       NOT NULL                COMMENT '上传用户ID(伴宠师)',
    `video_url`   VARCHAR(512) NOT NULL                COMMENT '视频COS地址',
    `duration`    INT          DEFAULT NULL            COMMENT '视频时长(秒)',
    `size`        BIGINT       DEFAULT NULL            COMMENT '文件大小(字节)',
    `expire_time` DATETIME     DEFAULT NULL            COMMENT '过期时间(7天后自动删除)',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频记录表';

-- ============================================================
-- 6. 聊天消息表 - 存储订单关联的IM聊天消息
-- ============================================================
CREATE TABLE IF NOT EXISTS `chat_message` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id`    BIGINT   NOT NULL                COMMENT '关联订单ID',
    `sender_id`   BIGINT   NOT NULL                COMMENT '发送人ID',
    `content`     TEXT     NOT NULL                COMMENT '消息内容',
    `seq`         INT      NOT NULL DEFAULT 0      COMMENT '消息序号(同一订单内递增)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_seq` (`order_id`, `seq`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- ============================================================
-- 7. 后台管理员表 - 存储后台管理系统管理员账号
-- ============================================================
CREATE TABLE IF NOT EXISTS `admin_user` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`    VARCHAR(64) NOT NULL                COMMENT '管理员用户名',
    `password`    VARCHAR(128) NOT NULL               COMMENT '密码(BCrypt加密)',
    `role`        TINYINT     NOT NULL DEFAULT 2      COMMENT '角色: 1-客服 2-管理员 3-超级管理员',
    `status`      TINYINT     NOT NULL DEFAULT 1      COMMENT '状态: 1-正常 0-禁用',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台管理员表';

-- ============================================================
-- 初始数据: 插入默认管理员账号
-- 密码 admin123 的BCrypt加密值
-- 注意: 仅在表为空时插入，保证幂等
-- ============================================================
INSERT INTO `admin_user` (`username`, `password`, `role`, `status`)
SELECT 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 3, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `admin_user` WHERE `username` = 'admin');

-- ============================================================
-- 初始数据: 插入默认客服账号
-- ============================================================
INSERT INTO `admin_user` (`username`, `password`, `role`, `status`)
SELECT 'service', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 1, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `admin_user` WHERE `username` = 'service');

-- ============================================================
-- 脚本执行完毕
-- ============================================================
