package com.cu.framework.sample.authcore.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 启动横幅：打印页面地址与当前 MySQL 数据源，便于确认连接的是哪一个示例库。
 *
 * @author kewen
 * @since 2026-10-21
 */
@Component
public class DemoStartupReporter implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoStartupReporter.class);

    private final Environment environment;

    public DemoStartupReporter(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        String url = environment.getProperty("spring.datasource.url", "");
        log.info("示例已就绪：页面 http://localhost:{}{}/　数据源 {}",
                environment.getProperty("server.port", "8082"),
                environment.getProperty("server.servlet.context-path", ""),
                url);
    }
}
