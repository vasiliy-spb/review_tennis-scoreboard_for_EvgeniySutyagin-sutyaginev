package com.sutyaginev.tennis_scoreboard.utils;

import com.sutyaginev.tennis_scoreboard.domain.CurrentMatch;
import com.sutyaginev.tennis_scoreboard.domain.MatchState;
import com.sutyaginev.tennis_scoreboard.domain.RegularGamePoint;
import com.sutyaginev.tennis_scoreboard.domain.Side;
import com.sutyaginev.tennis_scoreboard.dto.MatchScoreResponse;
import com.sutyaginev.tennis_scoreboard.dto.PlayerScoreResponse;

public final class MatchScoreMapper {

    // В Spring-проекте маппер лучше сделать обычным бином (@Component) с нестатическими методами,
        // а не утилитным классом со static.
        // Статический вызов жёстко привязывает вызывающий класс к конкретной реализации маппера,
        // а бин позволяет при необходимости подменить реализацию через интерфейс.

    private MatchScoreMapper() {
    }

    public static MatchScoreResponse toMatchScoreResponse(CurrentMatch currentMatch) {
        // В публичном методе стоит добавить проверку Objects.requireNonNull(currentMatch).

        String firstPlayerName = currentMatch.getFirstPlayerName();
        String secondPlayerName = currentMatch.getSecondPlayerName();
        MatchState matchState = currentMatch.getMatchState();

        PlayerScoreResponse firstPlayerScoreResponse = new PlayerScoreResponse(
                firstPlayerName,
                formatGamePoint(matchState.getFirstSidePoints()),
                matchState.getFirstSideGames(),
                matchState.getFirstSideSets(),
                matchState.getFirstSideTieBreakPoints());

        PlayerScoreResponse secondPlayerScoreResponse = new PlayerScoreResponse(
                secondPlayerName,
                formatGamePoint(matchState.getSecondSidePoints()),
                matchState.getSecondSideGames(),
                matchState.getSecondSideSets(),
                matchState.getSecondSideTieBreakPoints());

        return new MatchScoreResponse(
                firstPlayerScoreResponse,
                secondPlayerScoreResponse,
                formatWinnerName(currentMatch, matchState.getWinner().orElse(null))
        );
    }

    private static String formatGamePoint(RegularGamePoint points) {
        if (points == null) {
            return null;
        }

        return switch (points) {
            case ZERO -> "0";
            case FIFTEEN -> "15";
            case THIRTY -> "30";
            case FORTY -> "40";
            case ADVANTAGE -> "AD";
            case WON -> throw new IllegalStateException("Unexpected value: " + points);
        };
    }

    // Если реализовать возврат имени победителя (Optional<String>) напрямую из CurrentMatch,
        // этот метод в маппере не понадобится.
    private static String formatWinnerName(CurrentMatch currentMatch, Side winner) {
        if (winner == null) {
            return null;
        }

        // Когда из блока if происходит return, то остальные ветки можно писать без else.
            // Для enum можно использовать switch-выражение, которое проверит все варианты на этапе компиляции
            // и избавит от недостижимой ветки else с выбросом исключения.
        if (winner == Side.FIRST) {
            return currentMatch.getFirstPlayerName();
        } else if (winner == Side.SECOND) {
            return currentMatch.getSecondPlayerName();
        } else {
            throw new IllegalArgumentException("Invalid winner " + winner);
        }
    }
}
