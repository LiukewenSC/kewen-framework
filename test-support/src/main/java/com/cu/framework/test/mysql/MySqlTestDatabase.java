package com.cu.framework.test.mysql;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 本机 MySQL 测试库：按测试场景创建独立数据库 {@code kf_test_<scenario>_<随机后缀>}，
 * 执行传入的 classpath SQL 脚本，提供 DataSource 与连接信息，并在关闭或 JVM 退出时删除数据库。
 *
 * <p>默认连接 {@code 127.0.0.1:3306}、{@code root/root}，可用环境变量
 * {@code KEWEN_TEST_MYSQL_HOST}、{@code KEWEN_TEST_MYSQL_PORT}、
 * {@code KEWEN_TEST_MYSQL_USER}、{@code KEWEN_TEST_MYSQL_PASSWORD} 覆盖。
 * 不提供任何嵌入式数据库回退；连不上 MySQL 时直接抛出包含连接信息的异常。</p>
 *
 * @author kewen
 * @since 2026-12-28
 */
public final class MySqlTestDatabase implements AutoCloseable {

    /** MySQL 主机环境变量。 */
    public static final String HOST_ENV = "KEWEN_TEST_MYSQL_HOST";

    /** MySQL 端口环境变量。 */
    public static final String PORT_ENV = "KEWEN_TEST_MYSQL_PORT";

    /** MySQL 用户环境变量。 */
    public static final String USER_ENV = "KEWEN_TEST_MYSQL_USER";

    /** MySQL 密码环境变量。 */
    public static final String PASSWORD_ENV = "KEWEN_TEST_MYSQL_PASSWORD";

    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";
    private static final String CONNECTION_PARAMETERS =
            "useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
                    + "&allowPublicKeyRetrieval=true&useSSL=false";
    private static final Set<MySqlTestDatabase> ACTIVE = ConcurrentHashMap.newKeySet();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            for (MySqlTestDatabase database : ACTIVE) {
                database.dropQuietly();
            }
        }, "kf-mysql-test-database-cleanup"));
    }

    private final String host;
    private final String port;
    private final String username;
    private final String password;
    private final String databaseName;
    private final String jdbcUrl;
    private final DataSource dataSource;

    private MySqlTestDatabase(String host, String port, String username, String password,
                              String databaseName, String jdbcUrl, DataSource dataSource) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.databaseName = databaseName;
        this.jdbcUrl = jdbcUrl;
        this.dataSource = dataSource;
    }

    /**
     * 创建独立测试库并按顺序执行 classpath SQL 脚本。
     *
     * @param scenario 场景名，用于拼出可辨认的测试库名
     * @param scripts  classpath 下 SQL 脚本路径（如 {@code sql/basic-support.sql}）
     * @return 已初始化的测试库，使用完毕应 {@link #close()}；JVM 退出时也会兜底清理
     */
    public static MySqlTestDatabase create(String scenario, String... scripts) {
        String host = envOrDefault(HOST_ENV, DEFAULT_HOST);
        String port = envOrDefault(PORT_ENV, DEFAULT_PORT);
        String username = envOrDefault(USER_ENV, DEFAULT_USER);
        String password = envOrDefault(PASSWORD_ENV, DEFAULT_PASSWORD);
        String databaseName = databaseName(scenario);

        String adminUrl = jdbcUrl(host, port, null);
        try (Connection connection = DriverManager.getConnection(adminUrl, username, password);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE `" + databaseName
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException e) {
            throw new IllegalStateException("无法在 MySQL " + host + ":" + port
                    + " 创建测试库 " + databaseName + "（默认 127.0.0.1:3306 root/root；"
                    + "可用 KEWEN_TEST_MYSQL_HOST/PORT/USER/PASSWORD 覆盖）：" + e.getMessage(), e);
        }

        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        String url = jdbcUrl(host, port, databaseName);
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        MySqlTestDatabase database = new MySqlTestDatabase(
                host, port, username, password, databaseName, url, dataSource);
        ACTIVE.add(database);
        try {
            database.runScripts(scripts);
            return database;
        } catch (RuntimeException e) {
            database.close();
            throw new IllegalStateException("初始化 MySQL 测试库 " + databaseName
                    + " 失败：" + e.getMessage(), e);
        }
    }

    /** 返回指向测试库的数据源。 */
    public DataSource dataSource() {
        return dataSource;
    }

    /** 返回测试库 JDBC URL。 */
    public String jdbcUrl() {
        return jdbcUrl;
    }

    /** 返回测试库用户名。 */
    public String username() {
        return username;
    }

    /** 返回测试库密码。 */
    public String password() {
        return password;
    }

    /** 返回测试库名。 */
    public String databaseName() {
        return databaseName;
    }

    /**
     * 删除测试库；清理失败不掩盖测试断言，由 JVM 退出钩子兜底。
     */
    @Override
    public void close() {
        dropQuietly();
        ACTIVE.remove(this);
    }

    private void runScripts(String[] scripts) {
        if (scripts == null || scripts.length == 0) {
            return;
        }
        Resource[] resources = new Resource[scripts.length];
        for (int i = 0; i < scripts.length; i++) {
            resources[i] = new ClassPathResource(scripts[i]);
            if (!resources[i].exists()) {
                throw new IllegalStateException("classpath 中找不到测试 SQL 脚本: " + scripts[i]);
            }
        }
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(resources);
        populator.setSqlScriptEncoding(StandardCharsets.UTF_8.name());
        populator.setContinueOnError(false);
        populator.execute(dataSource);
    }

    private void dropQuietly() {
        String adminUrl = jdbcUrl(host, port, null);
        try (Connection connection = DriverManager.getConnection(adminUrl, username, password);
             Statement statement = connection.createStatement()) {
            statement.execute("DROP DATABASE IF EXISTS `" + databaseName + "`");
        } catch (SQLException ignored) {
            // 测试上下文可能仍持有连接，清理失败不覆盖真正的断言结果。
        }
    }

    private static String databaseName(String scenario) {
        String sanitized = scenario == null ? "scenario" : scenario.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9_]", "_");
        if (sanitized.isEmpty()) {
            sanitized = "scenario";
        }
        if (sanitized.length() > 30) {
            sanitized = sanitized.substring(0, 30);
        }
        return "kf_test_" + sanitized + "_" + randomHex(4);
    }

    private static String randomHex(int bytes) {
        byte[] buffer = new byte[bytes];
        new SecureRandom().nextBytes(buffer);
        StringBuilder builder = new StringBuilder(bytes * 2);
        for (byte value : buffer) {
            builder.append(String.format("%02x", value));
        }
        return builder.toString();
    }

    private static String jdbcUrl(String host, String port, String database) {
        String path = database == null ? "/" : "/" + database;
        return "jdbc:mysql://" + host + ":" + port + path + "?" + CONNECTION_PARAMETERS;
    }

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null ? fallback : value;
    }
}
