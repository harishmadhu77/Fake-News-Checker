package com.example.fakenews.repository;

import com.example.fakenews.entity.PredictionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PredictionHistoryRepository extends JpaRepository<PredictionHistory, Long> {
    List<PredictionHistory> findTop10ByOrderByCheckedAtDesc();
}
