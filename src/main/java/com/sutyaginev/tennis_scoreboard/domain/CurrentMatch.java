package com.sutyaginev.tennis_scoreboard.domain;

import com.sutyaginev.tennis_scoreboard.utils.PlayerName;

import java.util.Objects;
import java.util.Optional;

public class CurrentMatch {

    // Возможно, лучше подошло бы название OngoingMatch.

    private final TennisMatch currentMatch;
    private final String firstPlayerName;
    private final String secondPlayerName;

    public CurrentMatch(String firstPlayerName, String secondPlayerName) {

        // Нормализацию имён игроков можно выполнять на входе этих данных в приложение, после валидации.
        String normalFirstPlayerName = PlayerName.normalize(firstPlayerName);
        String normalSecondPlayerName = PlayerName.normalize(secondPlayerName);

        // Валидацию имён игроков стоит выполнять на входе этих данных в приложение.
        if (Objects.equals(normalFirstPlayerName, normalSecondPlayerName)) {
            throw new IllegalArgumentException("Names can't be the same");
        }

        this.firstPlayerName = normalFirstPlayerName;
        this.secondPlayerName = normalSecondPlayerName;
        currentMatch = new TennisMatch();
    }

    public String getFirstPlayerName() {
        return firstPlayerName;
    }

    public String getSecondPlayerName() {
        return secondPlayerName;
    }

    public boolean isFinished() {
        return getWinner().isPresent();
    }

    // В этом классе можно возвращать из метода получения победителя его имя,
        // так enum Side не будет выходить за пределы слоя модели, что усилит её инкапсуляцию.
    public Optional<Side> getWinner() {
        return currentMatch.getWinner();
    }

    // Метод называется "получить сеты стороны", а принимает имя игрока, а не его сторону.
        // Лучше назвать, например, getSets.
    // Метод используется только в тестах — это недостаточная причина его существования в коде.
    public int getSideSets(String playerName) {
        return currentMatch.getSideSets(playerNameToSide(playerName));
    }

    // Метод называется "получить геймы стороны", а принимает имя игрока, а не его сторону.
        // Лучше назвать, например, getGames.
    // Метод используется только в тестах — это недостаточная причина его существования в коде.
    public int getSideGames(String playerName) {
        return currentMatch.getSideGames(playerNameToSide(playerName));
    }

    // Метод называется "получить очки гейма стороны", а принимает имя игрока, а не его сторону.
        // Лучше назвать, например, getGamePoints.
    // Метод используется только в тестах — это недостаточная причина его существования в коде.
    public Optional<RegularGamePoint> getSideGamePoints(String playerName) {
        return currentMatch.getSideGamePoints(playerNameToSide(playerName));
    }

    // Метод называется "получить очки тай-брейка стороны", а принимает имя игрока, а не его сторону.
        // Лучше назвать, например, getGamePoints.
    // Метод используется только в тестах — это недостаточная причина его существования в коде.
    public Optional<Integer> getSideTieBreakPoints(String playerName) {
        return currentMatch.getSideTieBreakPoints(playerNameToSide(playerName));
    }

    // Если модель сама собирает снимок счёта, то лучше это делать именно в этом классе, а не делегировать TennisMatch.
    public MatchState getMatchState() {
        return currentMatch.getMatchState();
    }

    // Можно просто addPointTo
    public boolean addPointToPlayer(String playerName) {
        return currentMatch.addPointToSide(playerNameToSide(playerName));
    }

    // Можно назвать getSideByName
    private Side playerNameToSide(String playerName) {

        // Нормализацию имени игрока можно выполнять на входе этих данных в приложение, после валидации.
        String normalPlayerName = PlayerName.normalize(playerName);

        // Когда из блока if происходит return, то остальные ветки можно писать без else.
        if (normalPlayerName.equals(firstPlayerName)) {
            return Side.FIRST;
        } else if (normalPlayerName.equals(secondPlayerName)) {
            return Side.SECOND;
        } else {

            // Проверку на участие игрока в матче можно сделать более явной, вынести во вспомогательный метод
                // и выполнять в самом начале этого метода, а не в остаточном else.
            throw new IllegalArgumentException("Player name " + normalPlayerName + " not found");
        }
    }
}
