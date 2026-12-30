-- 权限框架初始化脚本：MySQL 8 专用
-- 可重复执行：只创建缺失的表并替换视图，不删除已有表或数据

CREATE TABLE IF NOT EXISTS `sys_auth_data` (
    `id`                bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `business_function` varchar(64)  NOT NULL COMMENT '业务功能',
    `data_id`           bigint       NOT NULL COMMENT '数据ID 应用中业务的主键ID；列类型随业务主键，业务主键为字符串时此处用varchar，框架代码不假设类型',
    `operate`           varchar(64)  NOT NULL DEFAULT 'unified' COMMENT '操作类型 unified modify delete 等,应用可以自定义操作名称',
    `authority`         varchar(100) NOT NULL COMMENT '权限字符串',
    `description`       varchar(200) NOT NULL COMMENT '权限描述',
    `create_time`       datetime     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       datetime     NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_sys_auth_data_biz` (`business_function`, `operate`, `data_id`, `authority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '应用权限表';

CREATE TABLE IF NOT EXISTS `sys_auth_menu` (
    `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `api_id`      bigint       NOT NULL COMMENT '菜单id',
    `authority`   varchar(100) NOT NULL COMMENT '权限字符串',
    `description` varchar(200) NOT NULL COMMENT '权限描述',
    `create_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '菜单权限表';

CREATE TABLE IF NOT EXISTS `sys_dept` (
    `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '部门id',
    `name`        varchar(100) NOT NULL COMMENT '部门名',
    `parent_id`   bigint       NOT NULL COMMENT '部门，如果部门为0 则代表根部门',
    `create_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '部门表';

CREATE TABLE IF NOT EXISTS `sys_menu_api` (
    `id`          bigint       NOT NULL COMMENT '主键id',
    `path`        varchar(256) NOT NULL COMMENT '请求路径',
    `name`        varchar(255) NULL DEFAULT NULL COMMENT '请求名称',
    `parent_id`   bigint       NOT NULL DEFAULT 0 COMMENT '父id',
    `remark`      text         NULL COMMENT '备注',
    `auth_type`   tinyint      NOT NULL DEFAULT 1 COMMENT '权限类型 1-基于自身权限 2-基于父权限',
    `create_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `deleted`     tinyint      NULL DEFAULT 0 COMMENT '是否删除，默认0-未删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_menu_api_path` (`path`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '菜单表';

-- meta 使用 varchar 保存元信息原文，实体侧由 FastjsonTypeHandler 反序列化为 Map。
CREATE TABLE IF NOT EXISTS `sys_menu_route` (
    `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `name`        varchar(200) NULL DEFAULT NULL COMMENT '路由名',
    `parent_id`   bigint       NULL DEFAULT NULL COMMENT '父路由id',
    `path`        varchar(512) NULL DEFAULT NULL COMMENT '链接或路径',
    `redirect`    varchar(64)  NULL DEFAULT NULL COMMENT '重定向路由',
    `component`   varchar(64)  NULL DEFAULT NULL COMMENT '组件名',
    `meta`        varchar(512) NULL COMMENT '元信息',
    `icon`        varchar(512) NULL DEFAULT NULL COMMENT '图片地址',
    `hidden`      tinyint(1)   NULL DEFAULT 0 COMMENT '是否隐藏菜单，隐藏了则只有路由加载，不在菜单列表加载',
    `api_id`      bigint       NULL DEFAULT NULL COMMENT '请求地址id',
    `type`        tinyint      NOT NULL DEFAULT 1 COMMENT '类型： 1-菜单 2-按钮 3-外部链接',
    `description` text         NULL COMMENT '描述',
    `create_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `deleted`     tinyint      NULL DEFAULT 0 COMMENT '是否删除，默认0-未删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '菜单表';

CREATE TABLE IF NOT EXISTS `sys_role` (
    `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '角色id',
    `name`        varchar(100) NOT NULL COMMENT '角色名',
    `create_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '角色表';

CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`             bigint       NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `name`           varchar(100) NULL DEFAULT NULL COMMENT '姓名',
    `nick_name`      varchar(100) NULL DEFAULT NULL COMMENT '用户昵称',
    `username`       varchar(100) NOT NULL COMMENT '用户名',
    `phone`          varchar(20)  NULL DEFAULT NULL COMMENT '手机号',
    `email`          varchar(32)  NULL DEFAULT NULL COMMENT '邮箱',
    `avatar_file_id` bigint       NULL DEFAULT NULL COMMENT '头像',
    `gender`         tinyint      NOT NULL DEFAULT 1 COMMENT '1-男 2-女 3-..',
    `create_time`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    datetime     NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_user_username` (`username`),
    UNIQUE KEY `uk_sys_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '用户表';

CREATE TABLE IF NOT EXISTS `sys_user_credential` (
    `id`                     bigint       NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`                bigint       NOT NULL COMMENT '用户表的id',
    `password`               varchar(200) NULL DEFAULT NULL COMMENT '用户密码,可以为空，为拓展免密登录做准备',
    `remark`                 varchar(64)  NULL DEFAULT NULL COMMENT '备注',
    `password_expired_time`  datetime     NULL DEFAULT NULL COMMENT '凭证过期时间 每次修改密码应修改过期时间 ， 为空表示系统无过期时间设定',
    `account_locked_deadline` datetime    NULL DEFAULT NULL COMMENT '账号锁定截止时间，为空或早于当前时间则为不锁定',
    `enabled`                tinyint(1)   NOT NULL DEFAULT 1 COMMENT '账号是否启用',
    `create_time`            datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`            datetime     NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_user_credential_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '用户凭证表';

CREATE TABLE IF NOT EXISTS `sys_user_dept` (
    `id`          bigint   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     bigint   NOT NULL COMMENT '用户id',
    `dept_id`     bigint   NOT NULL COMMENT '部门id',
    `is_primary`  tinyint  NOT NULL DEFAULT 0 COMMENT '是否主要归属部门 0-非主要部门 1-主要部门',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_sys_user_dept_user` (`user_id`, `dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '用户部门关联表';

CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id`          bigint   NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`     bigint   NOT NULL COMMENT '用户id',
    `role_id`     bigint   NOT NULL COMMENT '角色id',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_sys_user_role_user` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_dict_define` (
    `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `type`          varchar(32)  NOT NULL COMMENT '字典类型 USER/DEPT/ROLE',
    `code`          varchar(64)  NOT NULL COMMENT '字典编码',
    `name`          varchar(100) NOT NULL COMMENT '字典名称',
    `value_type`    varchar(32)  NOT NULL DEFAULT 'TEXT' COMMENT '值类型 TEXT/NUMBER/LIST/BOOLEAN',
    `max_length`    int          NULL DEFAULT NULL COMMENT 'TEXT 最大明文长度',
    `max_value`     varchar(128) NULL DEFAULT NULL COMMENT 'NUMBER 最大十进制值（规范化字符串）',
    `list_options`  text         NULL COMMENT 'LIST 选项 JSON 数组 [{value,label}]',
    `storage_encrypted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否落库加密 0否 1是',
    `display_encrypted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否展示加密 0否 1是',
    `mask_config`   text         NULL COMMENT '展示脱敏规则 JSON {type,prefix,suffix}',
    `default_value` mediumtext   NULL COMMENT '默认值（存储加密定义存密文）',
    `remark`        varchar(255) NULL DEFAULT NULL COMMENT '备注',
    `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   datetime     NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_dict_define_type_code` (`type`, `code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '数据字典定义表';

CREATE TABLE IF NOT EXISTS `sys_dict_value` (
    `id`           bigint     NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `dict_id`      bigint     NOT NULL COMMENT '字典定义id',
    `target_id`    bigint     NOT NULL COMMENT '目标对象id',
    `target_value` mediumtext NULL COMMENT '文本值（加密定义存密文）',
    `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  datetime     NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_dict_value_dict_target` (`dict_id`, `target_id`),
    KEY `idx_sys_dict_value_target_dict` (`target_id`, `dict_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT = '数据字典值表';

-- 便于查看API菜单权限的视图，只查询以自身权限为主的
CREATE OR REPLACE VIEW `view_menu_api_auth` AS
SELECT i.`id`, i.`path`, i.`name`, i.`parent_id`, m.`authority`, m.`description`
FROM `sys_menu_api` i
         LEFT JOIN `sys_auth_menu` m ON i.`id` = m.`api_id`
WHERE i.`deleted` = 0 AND i.`auth_type` = 1
ORDER BY i.`path`, m.`authority`;
