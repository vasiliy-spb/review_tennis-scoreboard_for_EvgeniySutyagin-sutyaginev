package com.sutyaginev.tennis_scoreboard.domain;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CurrentMatchTest {

    private CurrentMatch currentMatch;

    @Test
    void newCurrentMatchHasZeroScoreForBothPlayers() {
        currentMatch = new CurrentMatch("Ilya", "Vera");

        assertEquals(Optional.of(RegularGamePoint.ZERO), currentMatch.getSideGamePoints("Ilya"));
        assertEquals(Optional.of(RegularGamePoint.ZERO), currentMatch.getSideGamePoints("Vera"));
        assertEquals(Optional.empty(), currentMatch.getSideTieBreakPoints("Ilya"));
        assertEquals(Optional.empty(), currentMatch.getSideTieBreakPoints("Vera"));
        assertEquals(0, currentMatch.getSideGames("Ilya"));
        assertEquals(0, currentMatch.getSideGames("Vera"));
        assertEquals(0, currentMatch.getSideSets("Ilya"));
        assertEquals(0, currentMatch.getSideSets("Vera"));
    }

    @Test
    void firstPlayerPointChangesOnlyFirstPlayerScore() {
        currentMatch = new CurrentMatch("Ilya", "Vera");

        currentMatch.addPointToPlayer("Ilya");
        assertEquals(Optional.of(RegularGamePoint.FIFTEEN), currentMatch.getSideGamePoints("Ilya"));
        assertEquals(Optional.of(RegularGamePoint.ZERO), currentMatch.getSideGamePoints("Vera"));
    }

    @Test
    void secondPlayerPointChangesOnlySecondPlayerScore() {
        currentMatch = new CurrentMatch("Ilya", "Vera");

        currentMatch.addPointToPlayer("Vera");
        assertEquals(Optional.of(RegularGamePoint.ZERO), currentMatch.getSideGamePoints("Ilya"));
        assertEquals(Optional.of(RegularGamePoint.FIFTEEN), currentMatch.getSideGamePoints("Vera"));
    }

    @Test
    void wonGameIsCreditedToCorrectPlayer() {
        currentMatch = new CurrentMatch("Ilya", "Vera");

        addGamesToPlayer("Ilya", 1);
        assertEquals(1, currentMatch.getSideGames("Ilya"));
        assertEquals(0, currentMatch.getSideGames("Vera"));
    }

    @Test
    void wonSetIsCreditedToCorrectPlayer() {
        currentMatch = new CurrentMatch("Ilya", "Vera");

        addSetsToPlayer("Vera", 1);
        assertEquals(0, currentMatch.getSideSets("Ilya"));
        assertEquals(1, currentMatch.getSideSets("Vera"));
    }

    @Test
    void tieBreakPointIsCreditedToCorrectPlayer() {
        currentMatch = new CurrentMatch("Ilya", "Vera");

        addGamesToPlayer("Ilya", 5);
        addGamesToPlayer("Vera", 5);
        addGamesToPlayer("Ilya", 1);
        addGamesToPlayer("Vera", 1);
        addPointsToPlayer("Ilya", 1);
        assertEquals(Optional.of(1), currentMatch.getSideTieBreakPoints("Ilya"));
        assertEquals(Optional.of(0), currentMatch.getSideTieBreakPoints("Vera"));
    }

    @Test
    void constructorRejectsNullPlayerNames() {
        assertThrows(NullPointerException.class, () -> currentMatch = new CurrentMatch(null, "Vera"));
        assertThrows(NullPointerException.class, () -> currentMatch = new CurrentMatch("Ilya", null));
        assertThrows(NullPointerException.class, () -> currentMatch = new CurrentMatch(null, null));
    }

    @Test
    void constructorRejectsBlankPlayerNames() {
        assertThrows(IllegalArgumentException.class, () -> new CurrentMatch(" ", "Vera"));
        assertThrows(IllegalArgumentException.class, () -> new CurrentMatch("Ilya", " "));
        assertThrows(IllegalArgumentException.class, () -> new CurrentMatch(" ", " "));
    }

    @Test
    void constructorRejectsNamesEqualAfterTrimming() {
        assertThrows(IllegalArgumentException.class, () -> new CurrentMatch("Ilya", "Ilya "));
    }

    @Test
    void constructorTrimsNamesUsedForLookup() {
        currentMatch = new CurrentMatch(" Ilya ", " Vera ");
        currentMatch.addPointToPlayer("Ilya");
        assertEquals(Optional.of(RegularGamePoint.FIFTEEN), currentMatch.getSideGamePoints("Ilya"));
        assertEquals(Optional.of(RegularGamePoint.ZERO), currentMatch.getSideGamePoints("Vera"));
    }

    @Test
    void unknownPlayerCannotReceivePointAndScoreDoesNotChange() {
        currentMatch = new CurrentMatch("Ilya", "Vera");
        currentMatch.addPointToPlayer("Ilya");
        assertEquals(Optional.of(RegularGamePoint.FIFTEEN), currentMatch.getSideGamePoints("Ilya"));
        assertEquals(Optional.of(RegularGamePoint.ZERO), currentMatch.getSideGamePoints("Vera"));
        assertThrows(IllegalArgumentException.class, () -> currentMatch.addPointToPlayer("John"));
        assertEquals(Optional.of(RegularGamePoint.FIFTEEN), currentMatch.getSideGamePoints("Ilya"));
        assertEquals(Optional.of(RegularGamePoint.ZERO), currentMatch.getSideGamePoints("Vera"));
    }

    @Test
    void scoreGettersRejectUnknownPlayerName() {
        currentMatch = new CurrentMatch("Ilya", "Vera");
        assertThrows(IllegalArgumentException.class, () -> currentMatch.getSideGamePoints("Juliet"));
        assertThrows(IllegalArgumentException.class, () -> currentMatch.getSideGames("John"));
        assertThrows(IllegalArgumentException.class, () -> currentMatch.getSideTieBreakPoints("Emma"));
        assertThrows(IllegalArgumentException.class, () -> currentMatch.getSideSets("Isaac"));
    }

    @Test
    void snapshotRemainsUnchangedAfterPointIsAdded() {
        currentMatch = new CurrentMatch("Ilya", "Vera");
        addPointsToPlayer("Ilya", 1);
        MatchState matchStateBefore = currentMatch.getMatchState();
        assertEquals(RegularGamePoint.FIFTEEN, matchStateBefore.getFirstSidePoints());
        addPointsToPlayer("Ilya", 1);
        MatchState matchStateAfter = currentMatch.getMatchState();
        assertEquals(RegularGamePoint.FIFTEEN, matchStateBefore.getFirstSidePoints());
        assertEquals(RegularGamePoint.THIRTY, matchStateAfter.getFirstSidePoints());
    }

    @Test
    void constructorAcceptsMaximumLengthNameAfterTrimming() {

        // В таком духе читалось бы лучше и было более устойчиво к опечаткам:
        /*
        private static final int MAX_PLAYER_NAME_LENGTH = 50;
        String maxLengthName = "a".repeat(MAX_PLAYER_NAME_LENGTH);
        // Дальше можно добавить пробелы по краям и передать имя в конструктор.
         */
        currentMatch = new CurrentMatch(" Aaaaaaaaaabbbbbbbbbbccccccccccddddddddddeeeeeeeeee ", "Vera");
    }

    @Test
    void constructorRejectsNameExceedingMaximumLengthAfterTrimming() {

        // По аналогии с предыдущим методом:
        /*
        private static final int MAX_PLAYER_NAME_LENGTH = 50;
        String maxLengthName = "a".repeat(MAX_PLAYER_NAME_LENGTH + 1);
        // Дальше можно добавить пробелы по краям и передать имя в конструктор.
         */
        assertThrows(IllegalArgumentException.class, () ->
                currentMatch = new CurrentMatch(" Aaaaaaaaaabbbbbbbbbbccccccccccddddddddddeeeeeeeeeef ", "Vera"));
    }

    private void addPointsToPlayer(String playerName, int points) {
        for (int i = 0; i < points; i++) {
            currentMatch.addPointToPlayer(playerName);
        }
    }

    private void addGamesToPlayer(String playerName, int games) {
        for (int i = 0; i < 4 * games; i++) {
            currentMatch.addPointToPlayer(playerName);
        }
    }

    private void addSetsToPlayer(String playerName, int sets) {
        for (int i = 0; i < sets; i++) {
            addGamesToPlayer(playerName, 6);
        }
    }
}