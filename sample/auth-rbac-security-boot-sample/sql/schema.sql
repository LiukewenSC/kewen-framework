-- 示例自有业务表：MySQL 8 专用
-- 框架表（sys_*）的建表脚本为 relation/dict/dict.sql 与 relation/auth-rbac/auth-rbac.sql，本文件不重复定义。
-- 会话表由 relation/login-security/spring-session-mysql.sql 在外部初始化阶段创建。
-- 本示例库由 scripts/db-init.sh 幂等初始化：表只创建缺失的，不删除已有表与数据。

CREATE TABLE IF NOT EXISTS `security_sample_business`
(
    `id`          bigint NOT NULL AUTO_INCREMENT,
    `name`        varchar(255) NULL DEFAULT NULL,
    `description` varchar(255) NULL DEFAULT NULL,
    `create_time` datetime NULL DEFAULT NULL,
    `update_time` datetime NULL DEFAULT NULL,
    `is_deleted`  tinyint(1) NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 会议室：由 auth-rbac-boot-sample 的 meetingRoom / meetingRoomApprove 两组控制器移植而来，
-- MeetingRoomMpMapper 的 @AuthDataRange 与控制器上的 @AuthDataOperation 都作用在本表上。
CREATE TABLE IF NOT EXISTS `security_sample_meeting_room`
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
    UNIQUE KEY `uk_sec_sample_meeting_room_name` (`name`)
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
