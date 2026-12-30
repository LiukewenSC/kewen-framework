package com.cu.framework.sample.dict;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 独立数据字典示例工程启动类：不引入任何 auth 模块，只依赖 basic 与 dict starter。
 *
 * @author kewen
 * @since 2026-12-30
 */
@SpringBootApplication
public class DictBootSampleApp {

    public static void main(String[] args) {
        SpringApplication.run(DictBootSampleApp.class, args);
    }
}
