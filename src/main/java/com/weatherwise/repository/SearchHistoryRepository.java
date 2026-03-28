package com.weatherwise.repository;

import com.weatherwise.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findTop10BySessionIdOrderBySearchedAtDesc(String sessionId);

    List<SearchHistory> findTop10ByOrderBySearchedAtDesc();

    @Query("""
        SELECT s.cityName, COUNT(s) as searchCount
        FROM SearchHistory s
        GROUP BY s.cityName
        ORDER BY searchCount DESC
        LIMIT 5
    """)
    List<Object[]> findTop5MostSearchedCities();

    void deleteBySessionId(String sessionId);
}
