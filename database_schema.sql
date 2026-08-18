-- ================================================================
-- 娱乐技能变现平台 数据库建表脚本
-- Database: yljn  |  MySQL 8.0
-- 字符集: utf8mb4  排序规则: utf8mb4_general_ci
-- 维护说明: 本文件为唯一权威建表脚本。历史增量脚本
--   (admin_user / refund_apply / announcement / risk_record 建表、
--    moment 增加 tags+location 列) 均已并入本文件，docs/sql/ 下仅保留
--    测试库数据修复脚本，不再单独维护增量建表 SQL。合并于 2026-08-14。
-- ================================================================

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS `yljn` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `yljn`;
SET FOREIGN_KEY_CHECKS = 0;

-- ================================================================
-- 一、用户与认证
-- ================================================================

-- 用户表
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `openid`          VARCHAR(64)  NOT NULL COMMENT '微信openid',
  `unionid`         VARCHAR(64)  DEFAULT NULL COMMENT '微信unionid',
  `phone`           VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `nickname`        VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
  `avatar`          VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `gender`          TINYINT      DEFAULT 0 COMMENT '性别 0未知 1男 2女',
  `birthday`        DATE         DEFAULT NULL COMMENT '生日',
  `member_level`    TINYINT      DEFAULT 0 COMMENT '会员等级 0普通 1白银 2黄金 3黑金',
  `member_expire`   DATETIME     DEFAULT NULL COMMENT '会员到期时间(黑金为永久NULL)',
  `real_name_auth`  TINYINT      DEFAULT 0 COMMENT '实名认证 0未认证 1已认证',
  `car_auth`        TINYINT      DEFAULT 0 COMMENT '车产认证 0未认证 1已认证',
  `house_auth`      TINYINT      DEFAULT 0 COMMENT '房产认证 0未认证 1已认证',
  `talent_auth`     TINYINT      DEFAULT 0 COMMENT '达人认证 0未认证 1已认证',
  `credit_score`    INT          DEFAULT 100 COMMENT '信用分',
  `violation_count` INT          DEFAULT 0 COMMENT '违约次数',
  `status`          TINYINT      DEFAULT 1 COMMENT '状态 0封禁 1正常',
  `invite_code`     VARCHAR(16)  DEFAULT NULL COMMENT '本人邀请码',
  `inviter_id`      BIGINT       DEFAULT NULL COMMENT '邀请人ID',
  `last_login_time` DATETIME     DEFAULT NULL COMMENT '最后登录时间',
  `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         TINYINT      DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`),
  UNIQUE KEY `uk_invite_code` (`invite_code`),
  KEY `idx_phone` (`phone`),
  KEY `idx_inviter` (`inviter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 实名认证信息表
DROP TABLE IF EXISTS `t_user_auth`;
CREATE TABLE `t_user_auth` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      BIGINT       NOT NULL COMMENT '用户ID',
  `auth_type`    TINYINT      NOT NULL COMMENT '认证类型 1实名 2车产 3房产 4达人',
  `real_name`    VARCHAR(64)  DEFAULT NULL COMMENT '真实姓名',
  `id_card`      VARCHAR(32)  DEFAULT NULL COMMENT '身份证号(加密存储)',
  `cert_images`  JSON         DEFAULT NULL COMMENT '认证图片列表',
  `audit_status` TINYINT      DEFAULT 0 COMMENT '审核状态 0待审 1通过 2驳回',
  `audit_remark` VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
  `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_auth_type` (`user_id`, `auth_type`),
  KEY `idx_user_type` (`user_id`, `auth_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户认证信息表';

-- 用户联系方式表
DROP TABLE IF EXISTS `t_user_contact`;
CREATE TABLE `t_user_contact` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      BIGINT       NOT NULL COMMENT '用户ID',
  `contact_type` TINYINT      NOT NULL COMMENT '类型 1微信 2QQ 3手机 4与你APP',
  `contact_value` VARCHAR(128) NOT NULL COMMENT '联系方式值',
  `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户联系方式表';

-- ================================================================
-- 二、权益与账户体系（资金安全核心）
-- ================================================================

-- 用户权益表（各类次数余额）
DROP TABLE IF EXISTS `t_user_rights`;
CREATE TABLE `t_user_rights` (
  `id`               BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`          BIGINT   NOT NULL COMMENT '用户ID',
  `publish_count`    INT      DEFAULT 0 COMMENT '剩余需求发布次数',
  `browse_count`     INT      DEFAULT 0 COMMENT '剩余主页浏览次数',
  `unlock_count`     INT      DEFAULT 0 COMMENT '剩余联系方式解锁次数',
  `general_count`    INT      DEFAULT 0 COMMENT '通用权益次数',
  `top_count`        INT      DEFAULT 0 COMMENT '剩余置顶次数(会员)',
  `browse_reset_date` DATE    DEFAULT NULL COMMENT '浏览次数刷新日期',
  `create_time`      DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `version`          INT      DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户权益表';

-- 权益变动流水表
DROP TABLE IF EXISTS `t_rights_log`;
CREATE TABLE `t_rights_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
  `rights_type` VARCHAR(32)  NOT NULL COMMENT '权益类型 publish/browse/unlock/general/top',
  `change_num`  INT          NOT NULL COMMENT '变动数量(正加负减)',
  `balance`     INT          NOT NULL COMMENT '变动后余额',
  `source`      VARCHAR(64)  NOT NULL COMMENT '来源 sign/task/member/consume/refund等',
  `ref_id`      BIGINT       DEFAULT NULL COMMENT '关联业务ID',
  `remark`      VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益变动流水表';

-- 用户权益流水表（当前业务使用）
DROP TABLE IF EXISTS `t_rights_flow`;
CREATE TABLE `t_rights_flow` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `flow_no` VARCHAR(64) NOT NULL COMMENT '流水号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `rights_type` TINYINT NOT NULL COMMENT '1发布机会 2浏览次数 3联系方式解锁 4通用权益 5置顶次数',
  `flow_type` TINYINT NOT NULL COMMENT '1增加 2扣减 3刷新',
  `amount` INT NOT NULL DEFAULT 0 COMMENT '变动数量',
  `balance` INT NOT NULL DEFAULT 0 COMMENT '变动后余额',
  `biz_type` VARCHAR(64) DEFAULT NULL COMMENT '业务类型',
  `ref_id` BIGINT DEFAULT NULL COMMENT '关联业务ID',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`, `create_time`),
  KEY `idx_user_type_time` (`user_id`, `rights_type`, `create_time`),
  KEY `idx_flow_no` (`flow_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户权益流水';

-- 资金账户表（现金账户+积分账户）
DROP TABLE IF EXISTS `t_account`;
CREATE TABLE `t_account` (
  `id`             BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`        BIGINT         NOT NULL COMMENT '用户ID',
  `cash_balance`   DECIMAL(12,2)  DEFAULT 0.00 COMMENT '现金账户余额(元)',
  `frozen_amount`  DECIMAL(12,2)  DEFAULT 0.00 COMMENT '冻结金额(元)',
  `point_balance`  DECIMAL(12,2)  DEFAULT 0.00 COMMENT '积分账户余额(1积分=1元)',
  `total_income`   DECIMAL(12,2)  DEFAULT 0.00 COMMENT '累计收入',
  `total_expense`  DECIMAL(12,2)  DEFAULT 0.00 COMMENT '累计支出',
  `create_time`    DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `version`        INT            DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资金账户表';

-- 账户流水表（所有资金变动记录）
DROP TABLE IF EXISTS `t_account_flow`;
CREATE TABLE `t_account_flow` (
  `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `flow_no`      VARCHAR(32)    NOT NULL COMMENT '流水号',
  `user_id`      BIGINT         NOT NULL COMMENT '用户ID',
  `account_type` TINYINT        NOT NULL COMMENT '账户类型 1现金 2积分 3冻结',
  `flow_type`    TINYINT        NOT NULL COMMENT '流水类型 1收入 2支出 3冻结 4解冻',
  `amount`       DECIMAL(12,2)  NOT NULL COMMENT '变动金额',
  `balance`      DECIMAL(12,2)  NOT NULL COMMENT '变动后余额',
  `biz_type`     VARCHAR(32)    NOT NULL COMMENT '业务类型 recharge/withdraw/reward/commission/refund/penalty',
  `ref_id`       BIGINT         DEFAULT NULL COMMENT '关联业务ID',
  `remark`       VARCHAR(255)   DEFAULT NULL COMMENT '备注',
  `create_time`  DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_flow_no` (`flow_no`),
  UNIQUE KEY `uk_account_flow_biz_once` (`user_id`, `account_type`, `flow_type`, `biz_type`, `ref_id`),
  KEY `idx_user_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户流水表';

-- 签到记录表
DROP TABLE IF EXISTS `t_sign_record`;
CREATE TABLE `t_sign_record` (
  `id`             BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`        BIGINT   NOT NULL COMMENT '用户ID',
  `sign_date`      DATE     NOT NULL COMMENT '签到日期',
  `continuous_days` INT     DEFAULT 1 COMMENT '连续签到天数',
  `reward_desc`    VARCHAR(255) DEFAULT NULL COMMENT '奖励说明',
  `create_time`    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `sign_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- 服务详情浏览记录表（普通用户同一服务每日仅消耗一次浏览权益）
DROP TABLE IF EXISTS `service_browse_record`;
CREATE TABLE `service_browse_record` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT   NOT NULL COMMENT '浏览用户ID',
  `service_id`  BIGINT   NOT NULL COMMENT '服务ID',
  `browse_date` DATE     NOT NULL COMMENT '浏览日期',
  `cost_rights` INT      NOT NULL DEFAULT 1 COMMENT '消耗浏览权益次数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_service_date` (`user_id`, `service_id`, `browse_date`),
  KEY `idx_service_date` (`service_id`, `browse_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务详情浏览记录表';

-- ============================================================
-- 三、需求与抢单模块
-- ============================================================

-- 需求表
DROP TABLE IF EXISTS `demand`;
CREATE TABLE `demand` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '需求ID',
  `demand_no` varchar(32) NOT NULL COMMENT '需求编号',
  `user_id` bigint NOT NULL COMMENT '发布用户ID',
  `title` varchar(100) NOT NULL COMMENT '需求标题',
  `category_id` bigint NOT NULL COMMENT '需求类别ID',
  `demand_type` tinyint NOT NULL DEFAULT '1' COMMENT '类型:1短期 2长期',
  `content` text COMMENT '需求描述',
  `service_time` datetime DEFAULT NULL COMMENT '服务时间',
  `service_address` varchar(255) DEFAULT NULL COMMENT '服务地址',
  `longitude` decimal(10,7) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,7) DEFAULT NULL COMMENT '纬度',
  `reward_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '悬赏金额',
  `interview_enabled` tinyint NOT NULL DEFAULT '0' COMMENT '是否开启面试福利:0否 1是',
  `interview_amount` decimal(10,2) DEFAULT '0.00' COMMENT '面试福利金额',
  `enroll_limit` int DEFAULT '0' COMMENT '报名人数限制,0不限',
  `enroll_count` int NOT NULL DEFAULT '0' COMMENT '已报名人数',
  `age_min` int DEFAULT NULL COMMENT '年龄下限',
  `age_max` int DEFAULT NULL COMMENT '年龄上限',
  `gender_limit` tinyint NOT NULL DEFAULT '0' COMMENT '性别限制:0不限 1男 2女',
  `skill_tags` varchar(500) DEFAULT NULL COMMENT '技能要求标签,逗号分隔',
  `images` varchar(2000) DEFAULT NULL COMMENT '图片URL,逗号分隔',
  `is_top` tinyint NOT NULL DEFAULT '0' COMMENT '是否置顶:0否 1是',
  `top_expire_time` datetime DEFAULT NULL COMMENT '置顶到期时间',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态:0下架 1招募中 2已满员 3已完成 4已取消',
  `frozen_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '平台暂扣悬赏金额',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '浏览次数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_demand_no` (`demand_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_interview` (`interview_enabled`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='需求表';

-- 需求收藏表
DROP TABLE IF EXISTS `demand_favorite`;
CREATE TABLE `demand_favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `demand_id` bigint NOT NULL COMMENT '需求ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_demand` (`user_id`,`demand_id`),
  KEY `idx_user_time` (`user_id`,`create_time`),
  KEY `idx_demand_id` (`demand_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='需求收藏表';

-- 需求类别表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '类别ID',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父级ID,0为顶级',
  `name` varchar(50) NOT NULL COMMENT '类别名称',
  `icon` varchar(255) DEFAULT NULL COMMENT '图标URL',
  `type` tinyint NOT NULL DEFAULT '1' COMMENT '适用类型:1需求 2服务 3通用',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态:0禁用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='需求/服务类别表';

-- 报名记录表
DROP TABLE IF EXISTS `enroll`;
CREATE TABLE `enroll` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名ID',
  `demand_id` bigint NOT NULL COMMENT '需求ID',
  `user_id` bigint NOT NULL COMMENT '报名用户ID',
  `video_url` varchar(500) DEFAULT NULL COMMENT '报名视频URL',
  `message` varchar(500) DEFAULT NULL COMMENT '报名留言',
  `interview_paid` tinyint NOT NULL DEFAULT '0' COMMENT '面试福利是否已发放:0否 1是',
  `interview_amount` decimal(10,2) DEFAULT '0.00' COMMENT '获得的面试福利金额',
  `contact_unlocked` tinyint NOT NULL DEFAULT '0' COMMENT '联系方式是否已被解锁:0否 1是',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态:0待审核 1已通过 2已拒绝 3已取消',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_demand_user` (`demand_id`,`user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='需求报名记录表';

SELECT 'OK: 需求与抢单模块已追加.' AS msg;

-- ============================================================
-- 四、服务广场模块
-- ============================================================

-- 服务表
DROP TABLE IF EXISTS `service`;
CREATE TABLE `service` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '服务ID',
  `service_no` varchar(32) NOT NULL COMMENT '服务编号',
  `user_id` bigint NOT NULL COMMENT '发布用户ID',
  `title` varchar(100) NOT NULL COMMENT '服务标题',
  `category_id` bigint NOT NULL COMMENT '服务类别ID',
  `content` text COMMENT '服务描述',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '服务价格',
  `price_unit` varchar(20) DEFAULT '次' COMMENT '计价单位:次/小时/天',
  `service_area` varchar(255) DEFAULT NULL COMMENT '服务区域',
  `longitude` decimal(10,7) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,7) DEFAULT NULL COMMENT '纬度',
  `images` varchar(2000) DEFAULT NULL COMMENT '服务图片,逗号分隔',
  `tags` varchar(500) DEFAULT NULL COMMENT '服务标签',
  `service_level` tinyint NOT NULL DEFAULT '0' COMMENT '服务分区:0普通 1官方认证 2名人服务',
  `is_top` tinyint NOT NULL DEFAULT '0' COMMENT '是否置顶:0否 1是',
  `top_expire_time` datetime DEFAULT NULL COMMENT '置顶到期时间',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态:0下架 1上架',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '浏览次数',
  `order_count` int NOT NULL DEFAULT '0' COMMENT '成交订单数',
  `rating` decimal(3,2) NOT NULL DEFAULT '5.00' COMMENT '综合评分',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除:0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_service_no` (`service_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务表';

-- ============================================================
-- 五、订单与交易模块
-- ============================================================

-- 订单表
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) NOT NULL COMMENT '订单编号',
  `order_type` tinyint NOT NULL COMMENT '订单类型:1需求订单 2服务订单',
  `source_id` bigint NOT NULL COMMENT '来源ID(需求ID或服务ID)',
  `demander_id` bigint NOT NULL COMMENT '需求方/买家用户ID',
  `provider_id` bigint NOT NULL COMMENT '服务方/卖家用户ID',
  `amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '订单金额',
  `commission` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '平台佣金(10%)',
  `provider_income` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '服务方实际收入',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态:0待打卡 1服务中 2待确认 3已完成 4已取消 5已违约',
  `demander_checkin` tinyint NOT NULL DEFAULT '0' COMMENT '需求方开始打卡:0否 1是',
  `provider_checkin` tinyint NOT NULL DEFAULT '0' COMMENT '服务方开始打卡:0否 1是',
  `demander_checkout` tinyint NOT NULL DEFAULT '0' COMMENT '需求方结束打卡:0否 1是',
  `provider_checkout` tinyint NOT NULL DEFAULT '0' COMMENT '服务方结束打卡:0否 1是',
  `settle_time` datetime DEFAULT NULL COMMENT '结算时间',
  `unfreeze_time` datetime DEFAULT NULL COMMENT '积分解冻时间(成交后7日)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_demander` (`demander_id`),
  KEY `idx_provider` (`provider_id`),
  KEY `idx_status` (`status`),
  KEY `idx_source` (`order_type`,`source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 打卡记录表
DROP TABLE IF EXISTS `checkin_record`;
CREATE TABLE `checkin_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '打卡ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '打卡用户ID',
  `checkin_type` tinyint NOT NULL COMMENT '打卡类型:1开始打卡 2结束打卡',
  `longitude` decimal(10,7) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,7) DEFAULT NULL COMMENT '纬度',
  `address` varchar(255) DEFAULT NULL COMMENT '打卡地址',
  `photo_url` varchar(500) DEFAULT NULL COMMENT '打卡照片URL',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '打卡时间',
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='安全打卡记录表';

SELECT 'OK: 服务与订单模块已追加.' AS msg;

-- ============================================================
-- 六、评价模块
-- ============================================================

-- 评价表(双向评价)
DROP TABLE IF EXISTS `evaluation`;
CREATE TABLE `evaluation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `from_user_id` bigint NOT NULL COMMENT '评价人ID',
  `to_user_id` bigint NOT NULL COMMENT '被评价人ID',
  `role` tinyint NOT NULL COMMENT '评价方角色:1需求方评服务方 2服务方评需求方',
  `score` tinyint NOT NULL DEFAULT '5' COMMENT '评分:1-5星',
  `content` varchar(500) DEFAULT NULL COMMENT '文字评价',
  `images` varchar(2000) DEFAULT NULL COMMENT '评价图片,逗号分隔',
  `anonymous` tinyint NOT NULL DEFAULT '0' COMMENT '是否匿名:0否 1是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_from` (`order_id`,`from_user_id`),
  KEY `idx_to_user` (`to_user_id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='双向评价表';

-- ============================================================
-- 七、社交互动模块(点赞/评论/打赏/动态)
-- ============================================================

-- 动态表
DROP TABLE IF EXISTS `moment`;
CREATE TABLE `moment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '动态ID',
  `user_id` bigint NOT NULL COMMENT '发布用户ID',
  `content` text COMMENT '动态内容',
  `images` varchar(2000) DEFAULT NULL COMMENT '图片,逗号分隔',
  `tags` varchar(500) DEFAULT NULL COMMENT '技能标签，逗号分隔，最多10个',
  `location` varchar(255) DEFAULT NULL COMMENT '位置信息（微信 chooseLocation 返回的地址）',
  `like_count` int NOT NULL DEFAULT '0' COMMENT '点赞数',
  `comment_count` int NOT NULL DEFAULT '0' COMMENT '评论数',
  `reward_count` int NOT NULL DEFAULT '0' COMMENT '打赏数',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态:0隐藏 1显示',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='动态表';

-- 点赞表
DROP TABLE IF EXISTS `like_record`;
CREATE TABLE `like_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `user_id` bigint NOT NULL COMMENT '点赞用户ID',
  `target_type` tinyint NOT NULL COMMENT '目标类型:1动态 2评论',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`,`target_type`,`target_id`),
  KEY `idx_target` (`target_type`,`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点赞记录表';

-- 评论表
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `user_id` bigint NOT NULL COMMENT '评论用户ID',
  `target_type` tinyint NOT NULL COMMENT '目标类型:1动态 2服务',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父评论ID,0为顶级',
  `content` varchar(500) NOT NULL COMMENT '评论内容',
  `like_count` int NOT NULL DEFAULT '0' COMMENT '点赞数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`,`target_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 打赏记录表
DROP TABLE IF EXISTS `reward_record`;
CREATE TABLE `reward_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '打赏ID',
  `from_user_id` bigint NOT NULL COMMENT '打赏人ID',
  `to_user_id` bigint NOT NULL COMMENT '被打赏人ID',
  `target_type` tinyint NOT NULL COMMENT '目标类型:1动态',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `amount` decimal(10,2) NOT NULL COMMENT '打赏金额',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_from` (`from_user_id`),
  KEY `idx_to` (`to_user_id`),
  KEY `idx_target` (`target_type`,`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='打赏记录表';

-- ============================================================
-- 八、邀请与拉新模块
-- ============================================================

-- 邀请记录表
DROP TABLE IF EXISTS `invite_record`;
CREATE TABLE `invite_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '邀请ID',
  `inviter_id` bigint NOT NULL COMMENT '邀请人ID',
  `invitee_id` bigint NOT NULL COMMENT '被邀请人ID',
  `invite_code` varchar(20) NOT NULL COMMENT '邀请码',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态:0已注册 1已实名 2已办会员',
  `reward_benefit` tinyint NOT NULL DEFAULT '0' COMMENT '是否已发放权益奖励:0否 1是',
  `reward_member` tinyint NOT NULL DEFAULT '0' COMMENT '是否已发放会员奖励:0否 1是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invitee` (`invitee_id`),
  KEY `idx_inviter` (`inviter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='邀请拉新记录表';

-- ============================================================
-- 九、消息模块
-- ============================================================

-- 消息表
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `type` tinyint NOT NULL COMMENT '消息类型:1系统 2订单 3报名 4评价 5互动',
  `title` varchar(100) NOT NULL COMMENT '消息标题',
  `content` varchar(1000) DEFAULT NULL COMMENT '消息内容',
  `link` varchar(255) DEFAULT NULL COMMENT '跳转链接',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '是否已读:0否 1是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`,`is_read`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

-- 私信消息表
DROP TABLE IF EXISTS `private_message`;
CREATE TABLE `private_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '私信ID',
  `sender_id` bigint NOT NULL COMMENT '发送用户ID',
  `receiver_id` bigint NOT NULL COMMENT '接收用户ID',
  `message_type` tinyint NOT NULL DEFAULT '1' COMMENT '消息类型:1文本 2图片',
  `content` varchar(1000) NOT NULL COMMENT '消息内容',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '是否已读:0否 1是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_sender_receiver_time` (`sender_id`,`receiver_id`,`create_time`),
  KEY `idx_receiver_read_time` (`receiver_id`,`is_read`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='私信消息表';

SELECT 'OK: 评价/社交/邀请/消息模块已追加.' AS msg;

-- ============================================================
-- 十、支付与资金流转模块
-- ============================================================

DROP TABLE IF EXISTS `pay_order`;
CREATE TABLE `pay_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '支付订单ID',
  `pay_no` varchar(32) NOT NULL COMMENT '商户支付单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `biz_type` tinyint NOT NULL COMMENT '业务类型:1充值 2会员 3权益包',
  `biz_id` bigint DEFAULT NULL COMMENT '关联业务ID',
  `amount` decimal(10,2) NOT NULL COMMENT '支付金额',
  `pay_channel` tinyint NOT NULL DEFAULT '1' COMMENT '支付渠道:1微信 2支付宝',
  `transaction_id` varchar(64) DEFAULT NULL COMMENT '第三方交易号',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态:0待支付 1已支付 2已退款 3已关闭',
  `pay_time` datetime DEFAULT NULL COMMENT '支付完成时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pay_no` (`pay_no`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付订单表';

DROP TABLE IF EXISTS `withdraw`;
CREATE TABLE `withdraw` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `withdraw_no` varchar(32) NOT NULL,
  `user_id` bigint NOT NULL,
  `real_name` varchar(50) DEFAULT NULL COMMENT '收款人姓名',
  `account_no` varchar(100) DEFAULT NULL COMMENT '收款账号',
  `account_type` tinyint NOT NULL COMMENT '账户类型:1现金 2积分',
  `amount` decimal(10,2) NOT NULL,
  `fee` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '手续费',
  `actual_amount` decimal(10,2) NOT NULL COMMENT '实际到账',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待审 1通过 2完成 3驳回',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_no` (`withdraw_no`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提现申请表';

DROP TABLE IF EXISTS `unlock_record`;
CREATE TABLE `unlock_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '解锁人',
  `target_user_id` bigint NOT NULL COMMENT '被解锁人',
  `scene` tinyint NOT NULL COMMENT '1主页 2需求报名 3服务',
  `ref_id` bigint DEFAULT NULL,
  `cost_rights` int NOT NULL DEFAULT '0',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='联系方式解锁记录';

DROP TABLE IF EXISTS `report`;
CREATE TABLE `report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `reporter_id` bigint NOT NULL,
  `reported_id` bigint NOT NULL,
  `target_type` tinyint NOT NULL DEFAULT '1' COMMENT '目标类型:1用户 2服务 3订单',
  `target_id` bigint DEFAULT NULL COMMENT '目标ID',
  `type` tinyint NOT NULL COMMENT '1虚假联系方式 2中介 3违规 4订单争议',
  `content` varchar(1000) DEFAULT NULL COMMENT '说明',
  `images` varchar(2000) DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待审 1成立 2不成立',
  `audit_remark` varchar(255) DEFAULT NULL COMMENT '处理备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_reporter` (`reporter_id`),
  KEY `idx_target` (`target_type`,`target_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报表';

DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '关注人ID',
  `followed_id` bigint NOT NULL COMMENT '被关注人ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_followed` (`user_id`,`followed_id`),
  KEY `idx_followed` (`followed_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关注关系';

DROP TABLE IF EXISTS `user_block`;
CREATE TABLE `user_block` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `blocked_id` bigint NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_blocked` (`user_id`,`blocked_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拉黑表';

DROP TABLE IF EXISTS `admin_operation_log`;
CREATE TABLE `admin_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `admin_id` bigint NOT NULL DEFAULT 0 COMMENT '管理员ID',
  `module` varchar(50) NOT NULL COMMENT '模块',
  `action` varchar(50) NOT NULL COMMENT '动作',
  `target_type` varchar(50) DEFAULT NULL COMMENT '对象类型',
  `target_id` bigint DEFAULT NULL COMMENT '对象ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_admin_time` (`admin_id`, `create_time`),
  KEY `idx_module_action` (`module`, `action`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理端操作日志';

DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `config_key` varchar(64) NOT NULL,
  `config_value` varchar(500) NOT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'BannerID',
  `title`       VARCHAR(100) NOT NULL DEFAULT '' COMMENT '标题',
  `image_url`   VARCHAR(500) NOT NULL COMMENT '图片URL',
  `link_url`    VARCHAR(255) DEFAULT NULL COMMENT '跳转链接(小程序页面路径)',
  `sort`        INT          NOT NULL DEFAULT 0 COMMENT '排序(越小越前)',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0禁用 1启用',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='首页轮播Banner';

-- 退款申请表（管理端退款管理模块）
-- 由需求方/买家发起（或管理台代发起），经超管审核后执行资金退回，并将关联订单置为已退款(6)
DROP TABLE IF EXISTS `refund_apply`;
CREATE TABLE `refund_apply` (
  `id`             BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `refund_no`      VARCHAR(32)    NOT NULL COMMENT '退款单号',
  `order_id`       BIGINT         NOT NULL COMMENT '关联订单ID',
  `order_no`       VARCHAR(32)    NOT NULL COMMENT '关联订单编号（冗余）',
  `user_id`        BIGINT         NOT NULL COMMENT '退款申请人（需求方/买家）用户ID',
  `refund_amount`  DECIMAL(10,2)  NOT NULL DEFAULT '0.00' COMMENT '退款金额（下单时订单金额快照）',
  `refund_reason`  VARCHAR(255)   DEFAULT NULL COMMENT '退款原因',
  `status`         TINYINT        NOT NULL DEFAULT 0 COMMENT '状态:0待审核 1已退款 2已驳回',
  `admin_id`       BIGINT         DEFAULT NULL COMMENT '处理管理员ID',
  `audit_remark`   VARCHAR(255)   DEFAULT NULL COMMENT '审核备注',
  `create_time`    DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_refund_no` (`refund_no`),
  KEY `idx_order` (`order_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款申请表';

-- 管理端管理员账号表（多管理员 + 角色权限）
-- 注：首次部署后端会在该表为空时，自动播种配置文件中的默认账号
-- （yljn.admin.username / yljn.admin.password，默认 admin / admin123456）。
DROP TABLE IF EXISTS `t_admin_user`;
CREATE TABLE `t_admin_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(64)  NOT NULL COMMENT '登录账号',
  `password`    VARCHAR(128) NOT NULL COMMENT '登录密码（明文，与历史配置兼容）',
  `role`        TINYINT      NOT NULL DEFAULT 2 COMMENT '角色 1超级管理员 2普通管理员',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1启用',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理端管理员账号表';

-- 系统公告表（管理台创建并发布，发布时按范围扇出到用户消息箱 message, type=6）
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title`        VARCHAR(100) NOT NULL COMMENT '公告标题',
  `content`      VARCHAR(2000) NOT NULL COMMENT '公告正文',
  `category`     TINYINT      NOT NULL DEFAULT 1 COMMENT '分类 1平台公告 2活动 3维护通知',
  `target`       TINYINT      NOT NULL DEFAULT 1 COMMENT '推送范围 1全部 2需求方 3服务方',
  `link`         VARCHAR(255) DEFAULT NULL COMMENT '跳转链接（小程序页面路径）',
  `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0草稿 1已发布 2已撤回',
  `push_count`   INT          NOT NULL DEFAULT 0 COMMENT '实际送达人数',
  `admin_id`     BIGINT       DEFAULT NULL COMMENT '发布/操作管理员ID',
  `publish_time` DATETIME     DEFAULT NULL COMMENT '发布时间',
  `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- 风控记录表（刷单/作弊检测命中）
CREATE TABLE `risk_record` (
  `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `rule_code`        VARCHAR(20)   NOT NULL COMMENT '规则编码 R001 自买自卖 R002 高频接单',
  `rule_name`        VARCHAR(50)   NOT NULL COMMENT '规则名称',
  `risk_level`       TINYINT       NOT NULL DEFAULT 2 COMMENT '风险等级 1低 2中 3高',
  `biz_type`         TINYINT       NOT NULL DEFAULT 1 COMMENT '业务类型 1订单 2用户',
  `biz_id`           BIGINT        NOT NULL COMMENT '业务ID(订单ID或用户ID)',
  `main_user_id`     BIGINT        DEFAULT NULL COMMENT '主责用户ID',
  `related_user_ids` VARCHAR(255)  DEFAULT NULL COMMENT '关联用户ID(逗号分隔)',
  `evidence`         VARCHAR(1000) DEFAULT NULL COMMENT '证据描述',
  `status`           TINYINT       NOT NULL DEFAULT 0 COMMENT '状态 0待处理 1已处理 2已忽略',
  `admin_id`         BIGINT        DEFAULT NULL COMMENT '处理管理员ID',
  `handle_remark`    VARCHAR(255)  DEFAULT NULL COMMENT '处理备注',
  `handle_time`      DATETIME      DEFAULT NULL COMMENT '处理时间',
  `create_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_rule_code` (`rule_code`),
  KEY `idx_status` (`status`),
  KEY `idx_biz` (`biz_type`, `biz_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风控记录表';

-- ============================================================
-- 十一、初始化基础数据
-- ============================================================

INSERT INTO `sys_config` (`config_key`, `config_value`, `remark`) VALUES
('business.commission-rate', '0.10', '平台佣金比例'),
('business.reward-min-amount', '10', '悬赏最低金额'),
('business.interview-min', '5', '面试福利最低金额'),
('business.interview-max', '20', '面试福利最高金额'),
('business.daily-browse-count', '20', '每日浏览次数');

INSERT INTO `category` (`id`, `parent_id`, `name`, `icon`, `type`, `sort`, `status`) VALUES
(1, 0, '活动主持', '🎤', 3, 10, 1),
(2, 0, '摄影摄像', '📸', 3, 20, 1),
(3, 0, '歌舞演艺', '💃', 3, 30, 1),
(4, 0, '妆造造型', '💄', 3, 40, 1),
(5, 0, '游戏陪练', '🎮', 3, 50, 1),
(6, 0, '临时协助', '🤝', 1, 60, 1),
(7, 0, '才艺教学', '🎓', 2, 70, 1),
(8, 0, '礼仪模特', '👗', 3, 15, 1),
(9, 0, '音乐演奏', '🎵', 3, 25, 1),
(10, 0, '运动健身', '⚽', 3, 35, 1);

INSERT INTO `banner` (`title`, `image_url`, `link_url`, `sort`, `status`) VALUES
('平台上线福利', '/uploads/banner/benefit.svg', '/pages/member/member', 1, 1),
('热门技能服务', '/uploads/banner/hot-service.svg', '/pages/service/list', 2, 1),
('发布需求攻略', '/uploads/banner/demand-guide.svg', '/pages/demand/demand', 3, 1);

SET FOREIGN_KEY_CHECKS = 1;
