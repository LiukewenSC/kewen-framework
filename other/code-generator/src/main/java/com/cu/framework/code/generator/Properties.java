package com.cu.framework.code.generator;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * @descrpition 配置类，代码生成的时候需要配置的信息
 * @author kewen
 * @since 2022-12-05 11:05
 */
public class Properties {
    /**
     * @param args 从这里执行也可以
     * @throws SQLException
     */
    public static void main(String[] args) throws SQLException {
        CodeGenerator.main(args);
    }

    /**
     * 数据库连接URL - 请替换为实际的数据库地址
     * 示例: jdbc:mysql://localhost:3306/your_database
     */
    private final String url = "jdbc:mysql://localhost:3306/your_database";
    /**
     * 数据库用户名 - 请替换为实际的用户名
     */
    private final String username = "your_username";
    /**
     * 数据库密码 - 请替换为实际的密码
     */
    private final String password = "your_password";
    /**
     * 工程绝对路径地址，指定到src上面一层;
     * 为空则表示用代码生成器在的路径
     * 示例: /path/to/your/project/sample/auth-rbac-boot-sample
     */
    private final String absolutePath = "";
    /**
     * 基础包名
     */
    private final String basePackage = "com.cu.framework.auth.sample";
    /**
     * 降序排序的属性名，注入 Velocity 模板后，生成的查询代码会按该属性 orderByDesc（默认 createTime）
     */
    private final String orderByDescProperty = "createTime";
    /**
     * 是否开启swagger
     */
    private final boolean enableSwagger = false;
    /**
     * 保留的表名前缀列表，非空时只生成以这些前缀开头的表
     */
    private final List<String> containsTablePrefix = Arrays.asList("sys_user");
    /**
     * 忽略的表名前缀列表，以这些前缀开头的表不生成
     */
    private final List<String> ignoreTablePrefix = Arrays.asList("bak_", "sys_log");
    /**
     * 作者
     */
    private final String author = "kewen";

    /**
     * 数据库连接URL - 请替换为实际的数据库地址
     * 示例: jdbc:mysql://localhost:3306/your_database
     */
    public String getUrl() {
        return this.url;
    }

    /**
     * 数据库用户名 - 请替换为实际的用户名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 数据库密码 - 请替换为实际的密码
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * 工程绝对路径地址，指定到src上面一层;
     * 为空则表示用代码生成器在的路径
     * 示例: /path/to/your/project/sample/auth-rbac-boot-sample
     */
    public String getAbsolutePath() {
        return this.absolutePath;
    }

    /**
     * 基础包名
     */
    public String getBasePackage() {
        return this.basePackage;
    }

    /**
     * 降序排序的属性名，注入 Velocity 模板后，生成的查询代码会按该属性 orderByDesc（默认 createTime）
     */
    public String getOrderByDescProperty() {
        return this.orderByDescProperty;
    }

    /**
     * 是否开启swagger
     */
    public boolean isEnableSwagger() {
        return this.enableSwagger;
    }

    /**
     * 保留的表名前缀列表，非空时只生成以这些前缀开头的表
     */
    public List<String> getContainsTablePrefix() {
        return this.containsTablePrefix;
    }

    /**
     * 忽略的表名前缀列表，以这些前缀开头的表不生成
     */
    public List<String> getIgnoreTablePrefix() {
        return this.ignoreTablePrefix;
    }

    /**
     * 作者
     */
    public String getAuthor() {
        return this.author;
    }
}
