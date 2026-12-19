package com.sutyaginev.tennis_scoreboard.domain;


import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class RegularGame {

    // В гейме всего две стороны — создавать Map для сопоставления их со счётом избыточно.
        // Можно просто хранить два поля для счёта каждой стороны.
    private final Map<Side, RegularGamePoint> points = new EnumMap<>(Map.of(
            Side.FIRST, RegularGamePoint.ZERO,
            Side.SECOND, RegularGamePoint.ZERO)
    );

    // Можно просто getPoints
    public Optional<RegularGamePoint> getSidePoints(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        if (isFinished()) {
            return Optional.empty();
        }

        return Optional.of(points.get(side));
    }

    // Можно просто addPointTo
    public void addPointToSide(Side side) {
        Objects.requireNonNull(side, "Side can't be null");
        checkIsFinished();

        Side opposite = side.opposite();
        RegularGamePoint sidePoint = points.get(side);
        RegularGamePoint oppositePoint = points.get(opposite);

        // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
            // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
        if (sidePoint == RegularGamePoint.FORTY && oppositePoint.isLessThanForty() ||
                sidePoint == RegularGamePoint.ADVANTAGE) {
            points.put(side, RegularGamePoint.WON);
            return;
        }

        // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
            // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
        if (sidePoint == RegularGamePoint.FORTY && oppositePoint == RegularGamePoint.FORTY) {
            points.put(side, RegularGamePoint.ADVANTAGE);
            return;
        }

        if (oppositePoint == RegularGamePoint.ADVANTAGE) {
            points.put(opposite, RegularGamePoint.FORTY);
            return;
        }

        points.put(side, sidePoint.next());
    }

    public Optional<Side> getWinner() {
        if (points.get(Side.FIRST) == RegularGamePoint.WON) {
            return Optional.of(Side.FIRST);
        }

        if (points.get(Side.SECOND) == RegularGamePoint.WON) {
            return Optional.of(Side.SECOND);
        }

        return Optional.empty();
    }

    public boolean isFinished() {
        return getWinner().isPresent();
    }

    private void checkIsFinished() {
        if (isFinished()) {
            throw new IllegalStateException("Game is already finished");
        }
    }
}
