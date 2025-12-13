package com.techinsight.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Database Utility Class
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
public class DatabaseUtil {

    private final DataSource dataSource;

    public DatabaseUtil(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 执行查询并返回结果列表
     */
    public List<Map<String, Object>> executeQuery(String sql) {
        log.debug("执行查询SQL: {}", sql);
        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            var metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnLabel(i), rs.getObject(i));
                }
                results.add(row);
            }

            log.debug("查询结果: {} 行", results.size());
        } catch (Exception e) {
            log.error("执行查询失败: {}", sql, e);
            throw new RuntimeException("执行查询失败", e);
        }

        return results;
    }

    /**
     * 执行更新语句（INSERT, UPDATE, DELETE）
     */
    public int executeUpdate(String sql) {
        log.debug("执行更新SQL: {}", sql);
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            int affectedRows = stmt.executeUpdate(sql);
            log.debug("影响行数: {}", affectedRows);
            return affectedRows;
        } catch (Exception e) {
            log.error("执行更新失败: {}", sql, e);
            throw new RuntimeException("执行更新失败", e);
        }
    }

    /**
     * 检查数据库连接
     */
    public boolean checkConnection() {
        log.debug("检查数据库连接");
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(3);
        } catch (Exception e) {
            log.error("数据库连接检查失败", e);
            return false;
        }
    }

    /**
     * 获取数据库版本信息
     */
    public String getDatabaseVersion() {
        String sql = "SELECT version()";
        List<Map<String, Object>> results = executeQuery(sql);
        if (!results.isEmpty()) {
            return results.get(0).get("version").toString();
        }
        return "Unknown";
    }

    /**
     * 获取表统计信息
     */
    public List<Map<String, Object>> getTableStats() {
        String sql = """
            SELECT
                schemaname,
                tablename,
                n_tup_ins AS inserts,
                n_tup_upd AS updates,
                n_tup_del AS deletes,
                n_live_tup AS live_rows,
                n_dead_tup AS dead_rows
            FROM pg_stat_user_tables
            ORDER BY n_live_tup DESC
            """;
        return executeQuery(sql);
    }

    /**
     * 优化表（VACUUM ANALYZE）
     */
    public void optimizeTable(String tableName) {
        log.info("优化表: {}", tableName);
        String sql = String.format("VACUUM ANALYZE %s", tableName);
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("表优化完成: {}", tableName);
        } catch (Exception e) {
            log.error("表优化失败: {}", tableName, e);
            throw new RuntimeException("表优化失败", e);
        }
    }

    /**
     * 重建表索引
     */
    public void reindexTable(String tableName) {
        log.info("重建表索引: {}", tableName);
        String sql = String.format("REINDEX TABLE %s", tableName);
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("索引重建完成: {}", tableName);
        } catch (Exception e) {
            log.error("索引重建失败: {}", tableName, e);
            throw new RuntimeException("索引重建失败", e);
        }
    }
}
