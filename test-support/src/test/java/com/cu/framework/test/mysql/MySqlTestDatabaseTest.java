package com.cu.framework.test.mysql;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试支持自测：确认按场景创建与删除 MySQL 测试库。
 *
 * @author kewen
 * @since 2026-12-28
 */
class MySqlTestDatabaseTest {

    @Test
    void createsAndDropsScenarioDatabase() throws Exception {
        String jdbcUrl;
        String username;
        String password;
        String databaseName;
        try (MySqlTestDatabase database = MySqlTestDatabase.create("self_check")) {
            databaseName = database.databaseName();
            jdbcUrl = database.jdbcUrl();
            username = database.username();
            password = database.password();
            assertTrue(databaseName.startsWith("kf_test_self_check_"), databaseName);
            try (Connection connection = database.dataSource().getConnection();
                 PreparedStatement statement = connection.prepareStatement("SELECT DATABASE()");
                 ResultSet rs = statement.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(databaseName, rs.getString(1));
            }
        }
        String adminUrl = jdbcUrl.replace("/" + databaseName + "?", "/?");
        try (Connection connection = DriverManager.getConnection(adminUrl, username, password);
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = ?")) {
            statement.setString(1, databaseName);
            try (ResultSet rs = statement.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt(1), "关闭后测试库应已删除");
            }
        }
    }
}
