package com.optimizer.service;

import com.optimizer.dto.AnalysisResponse;
import com.optimizer.dto.IndexRecommendation;
import com.optimizer.model.QueryHistory;
import com.optimizer.repository.QueryHistoryRepository;
import com.optimizer.util.SqlParser;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class QueryAnalyzerService {

    private final MetadataService metadataService;
    private final ExplainService explainService;
    private final IndexAdvisorService indexAdvisorService;
    private final QueryHistoryRepository historyRepository;

    public QueryAnalyzerService(MetadataService metadataService,
                                 ExplainService explainService,
                                 IndexAdvisorService indexAdvisorService,
                                 QueryHistoryRepository historyRepository) {
        this.metadataService = metadataService;
        this.explainService = explainService;
        this.indexAdvisorService = indexAdvisorService;
        this.historyRepository = historyRepository;
    }

    public AnalysisResponse analyze(String sql) {
        AnalysisResponse response = new AnalysisResponse();
        response.setOriginalQuery(sql);

        List<String> warnings = new ArrayList<>();
        List<String> notes = new ArrayList<>();

        SqlParser.ParsedQuery parsed = SqlParser.parse(sql);
        response.setParsedTables(parsed.tables);

        List<String> allFilterColumns = new ArrayList<>(parsed.whereColumns);
        parsed.joinColumns.forEach(c -> { if (!allFilterColumns.contains(c)) allFilterColumns.add(c); });
        response.setFilterColumns(allFilterColumns);

        if (parsed.selectStar) warnings.add("Query uses SELECT * — consider selecting only required columns.");
        if (!parsed.hasLimit) notes.add("No LIMIT clause detected; large result sets increase I/O and network cost.");
        if (parsed.hasLeadingWildcardLike) warnings.add("Leading wildcard LIKE '%...' prevents standard B-tree index usage.");

        List<IndexRecommendation> recommendations = indexAdvisorService.recommend(parsed);
        response.setRecommendations(recommendations);
        response.setIssueDetected(!recommendations.isEmpty());
        response.setSeverity(computeSeverity(recommendations));

        Double execTimeBefore = null;
        if (metadataService.isDatabaseReachable()) {
            ExplainService.ExplainResult explainResult = explainService.runExplainAnalyze(sql);
            if (explainResult.success) {
                response.setExplainPlanBefore(explainResult.planText);
                response.setExecutionTimeMsBefore(explainResult.executionTimeMs);
                execTimeBefore = explainResult.executionTimeMs;
            } else {
                warnings.add("EXPLAIN ANALYZE could not run: " + explainResult.error);
            }
        } else {
            notes.add("Database not reachable — recommendations are based on static SQL analysis only " +
                    "(no live table statistics or EXPLAIN ANALYZE).");
        }

        response.setWarnings(warnings);
        response.setNotes(notes);

        saveHistory(sql, execTimeBefore, recommendations, response.getSeverity());

        return response;
    }

    private String computeSeverity(List<IndexRecommendation> recs) {
        if (recs.isEmpty()) return "NONE";
        boolean high = recs.stream().anyMatch(r -> "HIGH".equals(r.getEstimatedImprovement()));
        if (high) return "HIGH";
        boolean medium = recs.stream().anyMatch(r -> "MEDIUM".equals(r.getEstimatedImprovement()));
        return medium ? "MEDIUM" : "LOW";
    }

    private void saveHistory(String sql, Double execTimeBefore, List<IndexRecommendation> recs, String severity) {
        String summary = recs.isEmpty()
                ? "No index recommendations."
                : recs.size() + " recommendation(s): " +
                  recs.stream().map(r -> r.getTable() + "(" + String.join(",", r.getColumns()) + ")")
                          .reduce((a, b) -> a + "; " + b).orElse("");

        QueryHistory history = new QueryHistory(sql, LocalDateTime.now(), execTimeBefore, summary, severity);
        historyRepository.save(history);
    }
}
