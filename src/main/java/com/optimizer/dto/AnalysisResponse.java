package com.optimizer.dto;

import java.util.List;

public class AnalysisResponse {

    private String originalQuery;
    private boolean issueDetected;
    private String severity;
    private List<String> parsedTables;
    private List<String> filterColumns;
    private List<IndexRecommendation> recommendations;
    private String explainPlanBefore;
    private Double executionTimeMsBefore;
    private List<String> warnings;
    private List<String> notes;

    public AnalysisResponse() {}

    public String getOriginalQuery() { return originalQuery; }
    public void setOriginalQuery(String originalQuery) { this.originalQuery = originalQuery; }

    public boolean isIssueDetected() { return issueDetected; }
    public void setIssueDetected(boolean issueDetected) { this.issueDetected = issueDetected; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public List<String> getParsedTables() { return parsedTables; }
    public void setParsedTables(List<String> parsedTables) { this.parsedTables = parsedTables; }

    public List<String> getFilterColumns() { return filterColumns; }
    public void setFilterColumns(List<String> filterColumns) { this.filterColumns = filterColumns; }

    public List<IndexRecommendation> getRecommendations() { return recommendations; }
    public void setRecommendations(List<IndexRecommendation> recommendations) { this.recommendations = recommendations; }

    public String getExplainPlanBefore() { return explainPlanBefore; }
    public void setExplainPlanBefore(String explainPlanBefore) { this.explainPlanBefore = explainPlanBefore; }

    public Double getExecutionTimeMsBefore() { return executionTimeMsBefore; }
    public void setExecutionTimeMsBefore(Double executionTimeMsBefore) { this.executionTimeMsBefore = executionTimeMsBefore; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) { this.notes = notes; }
}
