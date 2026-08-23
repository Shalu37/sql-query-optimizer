package com.optimizer.controller;

import com.optimizer.model.QueryHistory;
import com.optimizer.repository.QueryHistoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/history")
@CrossOrigin(origins = "*")
public class QueryHistoryController {

    private final QueryHistoryRepository historyRepository;

    public QueryHistoryController(QueryHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @GetMapping
    public ResponseEntity<List<QueryHistory>> getHistory() {
        return ResponseEntity.ok(historyRepository.findTop50ByOrderByExecutedAtDesc());
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        List<QueryHistory> all = historyRepository.findAll();
        long total = all.size();
        long withIssues = all.stream().filter(h -> h.getSeverity() != null && !h.getSeverity().equals("NONE")).count();
        double avgExecTime = all.stream()
                .filter(h -> h.getExecutionTimeMsBefore() != null)
                .mapToDouble(QueryHistory::getExecutionTimeMsBefore)
                .average().orElse(0);

        return ResponseEntity.ok(Map.of(
                "totalQueriesAnalyzed", total,
                "queriesWithIssues", withIssues,
                "averageExecutionTimeMs", Math.round(avgExecTime * 100.0) / 100.0
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEntry(@PathVariable Long id) {
        historyRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
