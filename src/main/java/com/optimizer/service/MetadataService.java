package com.optimizer.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.*;

/**
 * Reads live table statistics (row count estimates) and existing indexes
 * from PostgreSQL's system catalogs (pg_stat_user_tables, pg_indexes).
 */
@Service
public class MetadataService {

    private final JdbcTemplate jdbcTemplate;

    public MetadataService(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    /** Estimated row count for a table using PostgreSQL's planner statistics (fast, no full scan). */
    public long getEstimatedRowCount(String table) {
        try {
            String sql = "SELECT reltuples::bigint AS estimate FROM pg_class WHERE relname = ?";
            Long estimate = jdbcTemplate.queryForObject(sql, Long.class, stripSchema(table));
            return estimate == null ? 0 : Math.max(estimate, 0);
        } catch (Exception e) {
            return -1; // unknown, e.g. table doesn't exist or no DB connectivity
        }
    }

    /** Existing index column sets for a table, e.g. [[customer_id], [order_date, status]]. */
    public List<List<String>> getExistingIndexColumns(String table) {
        List<List<String>> indexes = new ArrayList<>();
        try {
            String sql = "SELECT indexdef FROM pg_indexes WHERE tablename = ?";
            List<String> defs = jdbcTemplate.queryForList(sql, String.class, stripSchema(table));
            for (String def : defs) {
                int start = def.indexOf('(');
                int end = def.indexOf(')');
                if (start > 0 && end > start) {
                    String colsPart = def.substring(start + 1, end);
                    List<String> cols = new ArrayList<>();
                    for (String c : colsPart.split(",")) {
                        cols.add(c.trim().toLowerCase());
                    }
                    indexes.add(cols);
                }
            }
        } catch (Exception e) {
            // metadata unavailable — treat as no existing indexes
        }
        return indexes;
    }

    public boolean isDatabaseReachable() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String stripSchema(String table) {
        int dot = table.indexOf('.');
        return dot >= 0 ? table.substring(dot + 1) : table;
    }
}
