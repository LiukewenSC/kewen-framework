-- 示例自有表建表脚本：MySQL 8 专用
-- 只放 auth-rbac-boot-sample 自己定义的表；框架表 DDL 在 relation/dict/dict.sql 与 relation/auth-rbac/auth-rbac.sql，此处不重复
-- 本示例未启用登录会话；如启用 JDBC 会话，另行执行 relation/login-security/spring-session-mysql.sql，此处不建
-- 本示例库由 scripts/db-init.sh 幂等初始化：表只创建缺失的，不删除已有表与数据

-- ----------------------------
-- Table structure for testauth_annotation_business
-- ----------------------------
CREATE TABLE IF NOT EXISTS `testauth_annotation_business`
(
    `id`          bigint NOT NULL AUTO_INCREMENT,
    `name`        varchar(255)  NULL DEFAULT NULL,
    `description` varchar(255)  NULL DEFAULT NULL,
    `create_time` datetime NULL DEFAULT NULL,
    `update_time` datetime NULL DEFAULT NULL,
    `is_deleted`  tinyint(1) NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `meeting_room`
(
    `id`           bigint       NOT NULL AUTO_INCREMENT,
    `name`         varchar(255) NOT NULL COMMENT '会议室名字',
    `user_count`   int          DEFAULT NULL COMMENT ' 会议室容纳人数',
    `place`        varchar(255) DEFAULT NULL COMMENT '位置',
    `remark`       varchar(255) DEFAULT NULL COMMENT '备注',
    `is_video`     tinyint      DEFAULT NULL COMMENT '是否有电视屏幕',
    `is_projector` tinyint      DEFAULT NULL COMMENT '是否有投影仪',
    `is_phone`     tinyint      DEFAULT NULL COMMENT '是否有座机电话',
    `create_time`  datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  datetime     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_meeting_room_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室';

-- 种子守卫表：每个种子组只在 seed_key 不存在时执行一次
CREATE TABLE IF NOT EXISTS `seed_state`
(
    `id`          bigint       NOT NULL COMMENT '种子组固定ID',
    `seed_key`    varchar(128) NOT NULL COMMENT '种子组唯一标识',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_seed_state_key` (`seed_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='示例种子执行状态表';
