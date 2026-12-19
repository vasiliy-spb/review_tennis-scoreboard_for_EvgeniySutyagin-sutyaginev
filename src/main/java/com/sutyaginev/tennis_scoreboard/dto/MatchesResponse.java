package com.sutyaginev.tennis_scoreboard.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;

// В DTO без наследования, где поля в коде уже записаны в логичном порядке, @JsonPropertyOrder можно не использовать.
@JsonPropertyOrder({"matches", "currentPage", "totalPages"})
public class MatchesResponse {

    // Этот класс может быть record-ом.

    private final List<MatchDTO> matches;
    private final int currentPage;
    private final long totalPages;

    public MatchesResponse(List<MatchDTO> matches, int currentPage, long totalPages) {
        this.matches = matches;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    public List<MatchDTO> getMatches() {
        return matches;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public long getTotalPages() {
        return totalPages;
    }
}
