package com.optimizer.repository;

import com.optimizer.model.QueryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QueryHistoryRepository extends JpaRepository<QueryHistory, Long> {
    List<QueryHistory> findTop50ByOrderByExecutedAtDesc();
}
