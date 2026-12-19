package com.sutyaginev.tennis_scoreboard.domain;

public enum Side {

    // Можно назвать TennisSide.

    FIRST,
    SECOND;

    public Side opposite() {
        return this == FIRST ? SECOND : FIRST;
    }
}
