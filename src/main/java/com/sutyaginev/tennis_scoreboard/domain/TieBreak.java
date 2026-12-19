package com.sutyaginev.tennis_scoreboard.domain;

import java.util.Objects;
import java.util.Optional;

public class TieBreak {

    // Даже полям, для которых дефолтные значения инициализации Java подходят по смыслу (как 0 для типа int),
        // лучше использовать явное присваивание. Это делает намерение разработчика явным
        // и исключает возможность толковать дефолтную инициализацию как просто забытое поле.

    // Все магические числа лучше вынести в `private static final` константы с понятными именами.
        // Даже если при разработке их значения кажутся очевидными.
        // Именованная константа делает код более семантически понятным,
        // а также позволяет при необходимости менять значение в одном месте.

    private int firstSidePoints;
    private int secondSidePoints;

    // Можно просто getPoints
    public int getSidePoints(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        if (side == Side.FIRST) {
            return firstSidePoints;
        }

        // В методе addPointToSide есть проверка else if (side == Side.SECOND), а здесь нет.
            // Для единообразия лучше придерживаться одного подхода.
        return secondSidePoints;
    }

    // Можно просто addPointTo
    public void addPointToSide(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        // Как и в классе гейма эту проверку можно вынести в метод checkIsFinished().
        if (isFinished()) {
            throw new IllegalStateException("Tie break is already finished");
        }

        if (side == Side.FIRST) {
            firstSidePoints++;
        } else if (side == Side.SECOND) {
            secondSidePoints++;
        }
    }

    public Optional<Side> getWinner() {
        int pointsDiff = pointsDiff(firstSidePoints, secondSidePoints);

        // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
            // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
        // Условие дублируется дважды (по сути) с разницей только в знаке — это нарушение принципа Не повторяйся (DRY).
            // Стоит вынести проверку во вспомогательный метод и переиспользовать.
        if (firstSidePoints >= 7 && pointsDiff >= 2) {
            return Optional.of(Side.FIRST);
        }

        // Полагаться на знак — это хрупкий подход (особенно, когда значение не вынесено в константу
            // и есть вероятность просто опечататься в методе).
            // А также создаёт лишнюю когнитивную нагрузку — вынуждает догадываться, что означает знак.
            // Лучше из метода pointsDiff() возвращать абсолютное значение.
        if (secondSidePoints >= 7 && pointsDiff <= -2) {
            return Optional.of(Side.SECOND);
        }

        return Optional.empty();
    }

    public boolean isFinished() {
        return getWinner().isPresent();
    }

    // В java методы принято называть глаголами или глагольными фразами.
        // Например, calculatePointsDiff.
    // TODO: Метод может вернуть отрицательное значение, а не абсолютное значение разницы в счёте (что можно предположить из его названия).
        // Это небольшое нарушение Принципа наименьшего удивления.
        // (см. файл "pola.md" в этом же пакете)
    private int pointsDiff(int playerPoints, int opponentPoints) {

        // Лучше так: return Math.abs(playerPoints - opponentPoints);
        return playerPoints - opponentPoints;
    }
}
