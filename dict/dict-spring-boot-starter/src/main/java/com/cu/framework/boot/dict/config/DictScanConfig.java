package com.cu.framework.boot.dict.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 数据字典持久层扫描配置：只扫描字典 Mapper 与 MyBatis-Plus 服务实现，不扫描任何 Controller
 *
 * @author kewen
 * @since 2026-12-30
 */
@AutoConfiguration
@MapperScan("com.cu.framework.dict.mp.mapper")
@ComponentScan("com.cu.framework.dict.mp.service.impl")
public class DictScanConfig {
}
