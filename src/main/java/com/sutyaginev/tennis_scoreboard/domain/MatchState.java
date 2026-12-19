package com.sutyaginev.tennis_scoreboard.domain;

import java.util.Optional;

public class MatchState {

    // Этот класс может быть record-ом.

    private final RegularGamePoint firstSidePoints;
    private final RegularGamePoint secondSidePoints;
    private final Integer firstSideTieBreakPoints;
    private final Integer secondSideTieBreakPoints;
    private final int firstSideGames;
    private final int secondSideGames;
    private final int firstSideSets;
    private final int secondSideSets;
    private final Side winner;

    public MatchState(RegularGamePoint firstSidePoints,
                      RegularGamePoint secondSidePoints,
                      Integer firstSideTieBreakPoints,
                      Integer secondSideTieBreakPoints,
                      int firstSideGames,
                      int secondSideGames,
                      int firstSideSets,
                      int secondSideSets,
                      Side winner) {
        this.firstSidePoints = firstSidePoints;
        this.secondSidePoints = secondSidePoints;
        this.firstSideTieBreakPoints = firstSideTieBreakPoints;
        this.secondSideTieBreakPoints = secondSideTieBreakPoints;
        this.firstSideGames = firstSideGames;
        this.secondSideGames = secondSideGames;
        this.firstSideSets = firstSideSets;
        this.secondSideSets = secondSideSets;
        this.winner = winner;
    }

    public RegularGamePoint getFirstSidePoints() {
        return firstSidePoints;
    }

    public RegularGamePoint getSecondSidePoints() {
        return secondSidePoints;
    }

    public Integer getFirstSideTieBreakPoints() {
        return firstSideTieBreakPoints;
    }

    public Integer getSecondSideTieBreakPoints() {
        return secondSideTieBreakPoints;
    }

    public int getFirstSideGames() {
        return firstSideGames;
    }

    public int getSecondSideGames() {
        return secondSideGames;
    }

    public int getFirstSideSets() {
        return firstSideSets;
    }

    public int getSecondSideSets() {
        return secondSideSets;
    }

    public Optional<Side> getWinner() {
        return Optional.ofNullable(winner);
    }
}
