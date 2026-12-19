package com.sutyaginev.tennis_scoreboard.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

// В DTO без наследования, где поля в коде уже записаны в логичном порядке, @JsonPropertyOrder можно не использовать.
@JsonPropertyOrder({"name", "points", "games", "sets", "tieBreakPoints"})
public class PlayerScoreResponse {

    // Этот класс может быть record-ом.

    private final String name;
    private final String points;
    private final int games;
    private final int sets;
    private final Integer tieBreakPoints;

    public PlayerScoreResponse(String name, String points, int games, int sets, Integer tieBreakPoints) {
        this.name = name;
        this.points = points;
        this.games = games;
        this.sets = sets;
        this.tieBreakPoints = tieBreakPoints;
    }

    public String getName() {
        return name;
    }

    public String getPoints() {
        return points;
    }

    public int getGames() {
        return games;
    }

    public int getSets() {
        return sets;
    }

    public Integer getTieBreakPoints() {
        return tieBreakPoints;
    }
}
