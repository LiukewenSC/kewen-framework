package com.cu.framework.boot.auth.core.config;

import com.cu.framework.auth.core.AuthCurrentUserContextHolder;
import com.cu.framework.auth.core.entity.FlatteningAuthority;
import com.cu.framework.auth.core.entity.CurrentUser;
import com.cu.framework.auth.core.menu.AuthMenuHandler;
import com.cu.framework.boot.auth.core.AuthExceptionHandler;
import com.cu.framework.test.mysql.MySqlTestDatabase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 拒绝响应通道的自动装配契约。
 * <p>
 * {@code AuthExceptionHandler} 如果只带 {@code @RestControllerAdvice} 注解，既不进 spring.factories
 * 也不在任何使用方扫描路径里，历史版本里它实际无效：权限拒绝对外是 HTTP 500。
 * 本测试用真实 MySQL 测试库承载装配所需的 DataSource/JdbcTemplate，
 * 断言"随 starter 生效"与可被使用方替换，同时锁住依赖边界：使用方已声明同类型时让位、非 web 不装配。
 *
 * @author kewen
 * @since 2026-10-20
 */
class AuthExceptionHandlerAssemblyTest {

    private static final MySqlTestDatabase DATABASE = MySqlTestDatabase.create("auth_core_starter");

    @AfterAll
    static void closeDatabase() {
        DATABASE.close();
    }

    /** 装配契约测试所需的最小扩展点实现 */
    private static class StubHolder implements AuthCurrentUserContextHolder {
        @Override
        public CurrentUser getUser() {
            return new CurrentUser().setUsername("stub");
        }

        @Override
        public Collection<FlatteningAuthority> getAuths() {
            return Collections.emptyList();
        }
    }

    private WebApplicationContextRunner webRunner() {
        return new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(AuthCoreConfig.class))
                .withBean(DataSource.class, DATABASE::dataSource)
                .withBean(JdbcTemplate.class, () -> new JdbcTemplate(DATABASE.dataSource()))
                .withBean(RequestMappingHandlerMapping.class, RequestMappingHandlerMapping::new)
                .withBean(AuthCurrentUserContextHolder.class, StubHolder::new)
                .withBean(AuthMenuHandler.class, () -> (auths, path) -> true);
    }

    /**
     * web 环境下只声明 starter，拒绝通道必须自动装配，否则"统一拒绝语义"不成立
     */
    @Test
    void registersRejectionChannelWithoutAnyUserConfig() {
        webRunner().run(context ->
                assertEquals(1, context.getBeansOfType(AuthExceptionHandler.class).size(),
                        "框架的拒绝通道应自动装配且只有一个"));
    }

    /**
     * 使用方自己声明了同类型 bean，框架的默认出口让位，不注册第二个
     */
    @Test
    void backsOffWhenUserProvidedTheSameHandler() {
        webRunner()
                .withBean(AuthExceptionHandler.class, AuthExceptionHandler::new)
                .run(context -> assertEquals(1, context.getBeansOfType(AuthExceptionHandler.class).size(),
                        "使用方已有出口时框架不应再注册第二个"));
    }

    /**
     * 非 web 应用没有 MVC 异常出口可挂，不装配该 bean，也不因缺少它而失败
     */
    @Test
    void notRegisteredOutsideWebApplication() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(AuthCoreConfig.class))
                .withBean(DataSource.class, DATABASE::dataSource)
                .withBean(JdbcTemplate.class, () -> new JdbcTemplate(DATABASE.dataSource()))
                .withBean(RequestMappingHandlerMapping.class, RequestMappingHandlerMapping::new)
                .withBean(AuthCurrentUserContextHolder.class, StubHolder::new)
                .withBean(AuthMenuHandler.class, () -> (auths, path) -> true)
                .run(context -> assertEquals(0, context.getBeansOfType(AuthExceptionHandler.class).size(),
                        "非 web 容器不装配拒绝出口"));
    }
}
