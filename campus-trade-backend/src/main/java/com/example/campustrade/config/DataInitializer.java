package com.example.campustrade.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 启动时初始化 SQLite：建表、基础数据、演示数据。
 * SQL 文件使用固定分隔符，以支持触发器等含分号的语句。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    /** 勿在 SQL 注释中出现此字符串 */
    private static final String STATEMENT_SEPARATOR = ";;__STMT_END__;;";

    private final DataSource dataSource;
    private final ProjectPathResolver projectPathResolver;

    @Value("${campus.trade.db.reset-on-startup:false}")
    private boolean resetOnStartup;

    @Value("${campus.trade.db.path}")
    private String databasePath;

    public DataInitializer(DataSource dataSource, ProjectPathResolver projectPathResolver) {
        this.dataSource = dataSource;
        this.projectPathResolver = projectPathResolver;
    }

    @Override
    public void run(String... args) throws Exception {
        ensureDataDirectory();
        if (resetOnStartup || isLegacySchema()) {
            deleteDatabaseFile();
        }
        try {
            initializeDatabase();
        } catch (Exception e) {
            if (!resetOnStartup && isSchemaCompatibilityError(e)) {
                logger.warn("检测到旧版数据库结构，正在重建数据库: {}", e.getMessage());
                deleteDatabaseFile();
                initializeDatabase();
                return;
            }
            throw e;
        }
    }

    private void initializeDatabase() throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            executeScript(conn, "schema.sql");
            if (!hasUsers(conn)) {
                executeScript(conn, "init_data.sql");
                executeScript(conn, "test_data.sql");
                logger.info("已加载 init_data.sql 与 test_data.sql");
            } else if (!hasProducts(conn)) {
                executeScript(conn, "test_data.sql");
                logger.info("已加载 test_data.sql");
            } else {
                logger.info("数据库已有数据，跳过数据脚本");
            }
            logger.info("数据库初始化完成");
        }
    }

    private void ensureDataDirectory() {
        File dbFile = resolveDatabaseFile();
        File parentDir = dbFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
            logger.info("创建数据目录: {}", parentDir.getAbsolutePath());
        }
    }

    private boolean isLegacySchema() {
        File dbFile = resolveDatabaseFile();
        if (!dbFile.exists()) {
            return false;
        }
        try (Connection conn = dataSource.getConnection()) {
            return hasColumn(conn, "user", "student_id")
                    || hasColumn(conn, "product", "title");
        } catch (Exception e) {
            logger.warn("检测旧版数据库结构失败: {}", e.getMessage());
            return false;
        }
    }

    private boolean hasColumn(Connection conn, String table, String column) throws Exception {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info('" + table + "')")) {
            while (rs.next()) {
                if (column.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
            return false;
        }
    }

    private void deleteDatabaseFile() {
        File dbFile = resolveDatabaseFile();
        if (dbFile.exists() && dbFile.delete()) {
            logger.info("已删除旧数据库文件: {}", dbFile.getAbsolutePath());
        }
    }

    private File resolveDatabaseFile() {
        Path path = projectPathResolver.resolveWithinProject(databasePath);
        return path.toFile();
    }

    private boolean isSchemaCompatibilityError(Throwable throwable) {
        Throwable cursor = throwable;
        while (cursor != null) {
            String message = cursor.getMessage();
            if (message != null) {
                String normalized = message.toLowerCase();
                if (normalized.contains("no such column") || normalized.contains("table") && normalized.contains("has no column")) {
                    return true;
                }
            }
            cursor = cursor.getCause();
        }
        return false;
    }

    private boolean hasUsers(Connection conn) throws Exception {
        if (!tableExists(conn, "user")) {
            return false;
        }
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM user")) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private boolean hasProducts(Connection conn) throws Exception {
        if (!tableExists(conn, "product")) {
            return false;
        }
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM product")) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private boolean tableExists(Connection conn, String table) throws Exception {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, table, new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    private void executeScript(Connection conn, String filename) throws Exception {
        String sql = readResource(filename);
        List<String> statements = splitStatements(sql);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
            for (String statement : statements) {
                if (statement.isEmpty()) {
                    continue;
                }
                stmt.execute(statement);
            }
        }
        logger.info("已执行 {}", filename);
    }

    private List<String> splitStatements(String sql) {
        List<String> statements = new ArrayList<>();
        String[] parts = sql.split(STATEMENT_SEPARATOR);
        for (String part : parts) {
            StringBuilder clean = new StringBuilder();
            for (String line : part.split("\n")) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                clean.append(line).append('\n');
            }
            String statement = clean.toString().trim();
            if (!statement.isEmpty()) {
                statements.add(statement);
            }
        }
        return statements;
    }

    private String readResource(String filename) throws Exception {
        ClassPathResource resource = new ClassPathResource(filename);
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }
}
