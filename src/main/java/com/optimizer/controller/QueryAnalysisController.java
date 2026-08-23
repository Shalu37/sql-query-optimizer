package com.optimizer.controller;

import com.optimizer.dto.AnalysisResponse;
import com.optimizer.dto.AnalyzeRequest;
import com.optimizer.service.QueryAnalyzerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/query")
@CrossOrigin(origins = "*")
public class QueryAnalysisController {

    private final QueryAnalyzerService analyzerService;

    public QueryAnalysisController(QueryAnalyzerService analyzerService) {
        this.analyzerService = analyzerService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponse> analyze(@Valid @RequestBody AnalyzeRequest request) {
        AnalysisResponse response = analyzerService.analyze(request.getSql());
        return ResponseEntity.ok(response);
    }
}
