package com.optimizer.dto;

import java.util.List;

public class IndexRecommendation {

    private String table;
    private long estimatedRows;
    private List<String> columns;
    private String reason;
    private String estimatedImprovement; // LOW, MEDIUM, HIGH
    private String createIndexStatement;

    public IndexRecommendation() {}

    public IndexRecommendation(String table, long estimatedRows, List<String> columns,
                                String reason, String estimatedImprovement, String createIndexStatement) {
        this.table = table;
        this.estimatedRows = estimatedRows;
        this.columns = columns;
        this.reason = reason;
        this.estimatedImprovement = estimatedImprovement;
        this.createIndexStatement = createIndexStatement;
    }

    public String getTable() { return table; }
    public void setTable(String table) { this.table = table; }

    public long getEstimatedRows() { return estimatedRows; }
    public void setEstimatedRows(long estimatedRows) { this.estimatedRows = estimatedRows; }

    public List<String> getColumns() { return columns; }
    public void setColumns(List<String> columns) { this.columns = columns; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getEstimatedImprovement() { return estimatedImprovement; }
    public void setEstimatedImprovement(String estimatedImprovement) { this.estimatedImprovement = estimatedImprovement; }

    public String getCreateIndexStatement() { return createIndexStatement; }
    public void setCreateIndexStatement(String createIndexStatement) { this.createIndexStatement = createIndexStatement; }
}
