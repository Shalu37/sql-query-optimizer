package com.optimizer.service;

import com.optimizer.dto.IndexRecommendation;
import com.optimizer.util.SqlParser;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Core recommendation engine. Combines parsed query structure, live table
 * statistics and existing indexes to recommend composite indexes, in the
 * spirit of the "equality columns before range columns" indexing rule.
 */
@Service
public class IndexAdvisorService {

    private final MetadataService metadataService;

    // Below this row count, an index rarely matters — PostgreSQL will sequential scan anyway.
    private static final long SMALL_TABLE_THRESHOLD = 10_000;
    private static final long MEDIUM_TABLE_THRESHOLD = 200_000;

    public IndexAdvisorService(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    public List<IndexRecommendation> recommend(SqlParser.ParsedQuery parsed) {
        List<IndexRecommendation> recommendations = new ArrayList<>();

        for (String table : parsed.tables) {
            long rowCount = metadataService.getEstimatedRowCount(table);

            // Merge WHERE + JOIN columns relevant to this table; ORDER BY is a secondary signal.
            List<String> candidateColumns = new ArrayList<>();
            candidateColumns.addAll(parsed.whereColumns);
            candidateColumns.addAll(parsed.joinColumns);
            candidateColumns = new ArrayList<>(new LinkedHashSet<>(candidateColumns));

            if (candidateColumns.isEmpty()) continue;
            if (rowCount >= 0 && rowCount < SMALL_TABLE_THRESHOLD) continue; // not worth indexing

            List<List<String>> existingIndexes = metadataService.getExistingIndexColumns(table);
            if (isAlreadyCovered(candidateColumns, existingIndexes)) continue;

            String improvement = estimateImprovement(rowCount, candidateColumns.size());
            String reason = buildReason(candidateColumns, parsed);

            String indexName = "idx_" + stripSchema(table) + "_" + String.join("_", candidateColumns);
            String createStatement = String.format(
                    "CREATE INDEX %s ON %s (%s);",
                    indexName, table, String.join(", ", candidateColumns));

            recommendations.add(new IndexRecommendation(
                    table,
                    Math.max(rowCount, 0),
                    candidateColumns,
                    reason,
                    improvement,
                    createStatement
            ));
        }

        return recommendations;
    }

    private boolean isAlreadyCovered(List<String> candidateColumns, List<List<String>> existingIndexes) {
        for (List<String> existing : existingIndexes) {
            if (existing.size() >= candidateColumns.size()
                    && existing.subList(0, candidateColumns.size()).equals(candidateColumns)) {
                return true;
            }
        }
        return false;
    }

    private String estimateImprovement(long rowCount, int columnCount) {
        if (rowCount < 0) return "UNKNOWN";
        if (rowCount >= MEDIUM_TABLE_THRESHOLD) return "HIGH";
        if (rowCount >= SMALL_TABLE_THRESHOLD) return columnCount > 1 ? "HIGH" : "MEDIUM";
        return "LOW";
    }

    private String buildReason(List<String> columns, SqlParser.ParsedQuery parsed) {
        StringBuilder sb = new StringBuilder();
        if (columns.size() > 1) {
            sb.append("Columns ").append(String.join(", ", columns))
              .append(" are used together in filtering/join conditions. ")
              .append("A composite index ordered by selectivity avoids a full sequential scan.");
        } else {
            sb.append("Column '").append(columns.get(0))
              .append("' is used in a filter/join condition and has no matching index, ")
              .append("forcing a sequential scan on large tables.");
        }
        if (parsed.hasLeadingWildcardLike) {
            sb.append(" Note: a leading-wildcard LIKE ('%value') cannot use a standard B-tree index efficiently; ")
              .append("consider a trigram (pg_trgm) index instead.");
        }
        if (parsed.selectStar) {
            sb.append(" Also consider selecting only needed columns instead of SELECT * to reduce I/O.");
        }
        return sb.toString();
    }

    private String stripSchema(String table) {
        int dot = table.indexOf('.');
        return dot >= 0 ? table.substring(dot + 1) : table;
    }
}
