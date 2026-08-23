package com.optimizer.dto;

import jakarta.validation.constraints.NotBlank;

public class AnalyzeRequest {

    @NotBlank(message = "SQL query must not be empty")
    private String sql;

    public AnalyzeRequest() {}

    public AnalyzeRequest(String sql) { this.sql = sql; }

    public String getSql() { return sql; }
    public void setSql(String sql) { this.sql = sql; }
}
