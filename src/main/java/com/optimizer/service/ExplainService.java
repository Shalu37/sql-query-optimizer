package com.optimizer.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runs EXPLAIN ANALYZE against the live database and extracts the
 * plan text plus PostgreSQL's own reported "Execution Time" in ms.
 * Only SELECT statements are ever executed here to avoid mutating data.
 */
@Service
public class ExplainService {

    private final JdbcTemplate jdbcTemplate;
    private static final Pattern EXEC_TIME_PATTERN =
            Pattern.compile("Execution Time:\\s*([0-9.]+)\\s*ms", Pattern.CASE_INSENSITIVE);

    public ExplainService(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public static class ExplainResult {
        public String planText;
        public Double executionTimeMs;
        public boolean success;
        public String error;
    }

    public ExplainResult runExplainAnalyze(String sql) {
        ExplainResult result = new ExplainResult();
        String trimmed = sql.trim().replaceAll(";\\s*$", "");

        if (!trimmed.toUpperCase().startsWith("SELECT")) {
            result.success = false;
            result.error = "Only SELECT statements can be run through EXPLAIN ANALYZE for safety.";
            return result;
        }

        try {
            List<String> lines = jdbcTemplate.queryForList(
                    "EXPLAIN (ANALYZE, BUFFERS) " + trimmed, String.class);
            String planText = String.join("\n", lines);
            result.planText = planText;
            result.success = true;

            Matcher m = EXEC_TIME_PATTERN.matcher(planText);
            if (m.find()) {
                result.executionTimeMs = Double.parseDouble(m.group(1));
            }
        } catch (Exception e) {
            result.success = false;
            result.error = e.getMessage();
        }
        return result;
    }
}
