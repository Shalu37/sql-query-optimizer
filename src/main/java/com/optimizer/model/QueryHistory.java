package com.optimizer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "query_history")
public class QueryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String sqlQuery;

    @Column(nullable = false)
    private LocalDateTime executedAt;

    private Double executionTimeMsBefore;
    private Double executionTimeMsAfter;

    @Column(columnDefinition = "TEXT")
    private String recommendationSummary;

    private String severity; // LOW, MEDIUM, HIGH, CRITICAL

    public QueryHistory() {}

    public QueryHistory(String sqlQuery, LocalDateTime executedAt, Double executionTimeMsBefore,
                         String recommendationSummary, String severity) {
        this.sqlQuery = sqlQuery;
        this.executedAt = executedAt;
        this.executionTimeMsBefore = executionTimeMsBefore;
        this.recommendationSummary = recommendationSummary;
        this.severity = severity;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSqlQuery() { return sqlQuery; }
    public void setSqlQuery(String sqlQuery) { this.sqlQuery = sqlQuery; }

    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }

    public Double getExecutionTimeMsBefore() { return executionTimeMsBefore; }
    public void setExecutionTimeMsBefore(Double executionTimeMsBefore) { this.executionTimeMsBefore = executionTimeMsBefore; }

    public Double getExecutionTimeMsAfter() { return executionTimeMsAfter; }
    public void setExecutionTimeMsAfter(Double executionTimeMsAfter) { this.executionTimeMsAfter = executionTimeMsAfter; }

    public String getRecommendationSummary() { return recommendationSummary; }
    public void setRecommendationSummary(String recommendationSummary) { this.recommendationSummary = recommendationSummary; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
}
