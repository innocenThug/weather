package com.weatherwise.service;

import com.weatherwise.entity.SearchHistory;
import com.weatherwise.model.WeatherData;
import com.weatherwise.repository.SearchHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchHistoryService {

    private final SearchHistoryRepository repository;

    @Transactional
    public void saveSearch(WeatherData weather, String sessionId) {
        try {
            SearchHistory history = SearchHistory.of(
                weather.getCityName(),
                weather.getCountry(),
                weather.getTemperature(),
                weather.getDescription(),
                sessionId
            );
            repository.save(history);
            log.debug("Saved search: {} for session: {}", weather.getCityName(), sessionId);
        } catch (Exception e) {
            log.warn("Failed to save search history: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<SearchHistory> getSessionHistory(String sessionId) {
        return repository.findTop10BySessionIdOrderBySearchedAtDesc(sessionId);
    }

    @Transactional(readOnly = true)
    public List<SearchHistory> getRecentSearches() {
        return repository.findTop10ByOrderBySearchedAtDesc();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getTrendingCities() {
        Map<String, Long> trending = new LinkedHashMap<>();
        List<Object[]> results = repository.findTop5MostSearchedCities();
        for (Object[] row : results) {
            trending.put((String) row[0], (Long) row[1]);
        }
        return trending;
    }

    @Transactional
    public void clearSessionHistory(String sessionId) {
        repository.deleteBySessionId(sessionId);
        log.info("Cleared history for session: {}", sessionId);
    }
}
