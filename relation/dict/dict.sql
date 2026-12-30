-- 数据字典模块初始化脚本：MySQL 8 专用
-- 可重复执行：只创建缺失的表，不删除已有表或数据

CREATE TABLE IF NOT EXISTS `sys_dict_define` (
    `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `type`          varchar(32)  NOT NULL COMMENT '字典类型（业务类型码）',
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
