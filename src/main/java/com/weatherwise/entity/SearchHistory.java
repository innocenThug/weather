package com.weatherwise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "search_history", indexes = {
    @Index(name = "idx_city_name",   columnList = "city_name"),
    @Index(name = "idx_searched_at", columnList = "searched_at")
})
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "city_name", nullable = false, length = 100)
    private String cityName;

    @Column(name = "country", length = 10)
    private String country;

    @Column(name = "temperature")
    private Double temperature;

    @Column(name = "description", length = 100)
    private String description;

    @Column(name = "searched_at", nullable = false)
    private LocalDateTime searchedAt;

    @Column(name = "session_id", length = 100)
    private String sessionId;

    public static SearchHistory of(String city, String country,
                                   Double temp, String description,
                                   String sessionId) {
        return SearchHistory.builder()
            .cityName(city)
            .country(country)
            .temperature(temp)
            .description(description)
            .searchedAt(LocalDateTime.now())
            .sessionId(sessionId)
            .build();
    }
}
