package com.sutyaginev.tennis_scoreboard.domain;

import java.util.Objects;
import java.util.Optional;

public class TennisSet {

    // Даже полям, для которых дефолтные значения инициализации Java подходят по смыслу (как 0 для типа int),
        // лучше использовать явное присваивание. Это делает намерение разработчика явным
        // и исключает возможность толковать дефолтную инициализацию как просто забытое поле.

    // Все магические числа лучше вынести в `private static final` константы с понятными именами.
        // Даже если при разработке их значения кажутся очевидными.
        // Именованная константа делает код более семантически понятным,
        // а также позволяет при необходимости менять значение в одном месте.

    // Сейчас в классе есть поля со счётом для каждой стороны и отдельные поля для обычного гейма и тай-брейка.
        // Вместо этого можно иметь коллекцию геймов/тай-брейков (по общему интерфейсу) и наполнять её по ходу игры.
        // Это больше соответствовало бы реальному теннисному матчу.
        // А также позволило бы не хранить счёт в отдельных переменных, а вычислять его на лету
        // и соответствовало бы принципу Единого источника истины (см. файл "ssot-principle.md" в этом же пакете).

    private RegularGame currentGame = new RegularGame();
    private TieBreak tieBreak;
    private int firstSideGames;
    private int secondSideGames;

    // Можно просто getGames
    public int getSideGames(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        if (side == Side.FIRST) {
            return firstSideGames;
        }

        // В методе addGameToWinner есть проверка else if (Side.SECOND.equals(winner)), а здесь нет.
            // Для единообразия лучше придерживаться одного подхода.
        return secondSideGames;
    }

    public Optional<RegularGamePoint> getSideGamePoints(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        // При if (isTieBreak()) суть проверки читалась бы лучше.
        if (isTieBreakGoing() || isTieBreakFinished()) {
            return Optional.empty();
        }

        if (side == Side.FIRST) {
            return currentGame.getSidePoints(Side.FIRST);
        }

        // В методе addGameToWinner есть проверка else if (Side.SECOND.equals(winner)), а здесь нет.
            // Для единообразия лучше придерживаться одного подхода.
        return currentGame.getSidePoints(Side.SECOND);
    }

    public Optional<Integer> getSideTieBreakPoints(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        // При if (isRegularGame()) суть проверки читалась бы лучше.
        if (!isTieBreakGoing() && !isTieBreakFinished()) {
            return Optional.empty();
        }

        if (side == Side.FIRST) {
            return Optional.of(tieBreak.getSidePoints(Side.FIRST));
        }

        // В методе addGameToWinner есть проверка else if (Side.SECOND.equals(winner)), а здесь нет.
            // Для единообразия лучше придерживаться одного подхода.
        return Optional.of(tieBreak.getSidePoints(Side.SECOND));
    }

    // При переходе на хранение геймов/тай-брейков в коллекции по общему интерфейсу код метода упростится:
        // метод будет делегировать начисление очка текущему гейму/тай-брейку
        // и если гейм/тай-брейк завершён, увеличивать счёт в сете.
    // Можно просто addPointTo
    public void addPointToSide(Side side) {
        Objects.requireNonNull(side, "Side can't be null");
        checkIsFinished();

        if (!isTieBreakGoing()) {
            currentGame.addPointToSide(side);

            if (!currentGame.isFinished()) {
                return;
            }

            // Цепочки вызовов с передачей результата метода в другой метод ухудшают читаемость.
                // В таких случаях стоит вводить промежуточные переменные с понятными названиями.
            addGameToWinner(currentGame.getWinner().orElseThrow(() -> new IllegalStateException("Current game winner not found")));

            if (isFinished()) {
                return;
            }

            if (shouldStartTieBreak()) {
                tieBreak = new TieBreak();
                return;
            }

            currentGame = new RegularGame();
        } else {
            tieBreak.addPointToSide(side);

            if (!tieBreak.isFinished()) {
                return;
            }

            // Цепочки вызовов с передачей результата метода в другой метод ухудшают читаемость.
                // В таких случаях стоит вводить промежуточные переменные с понятными названиями.
            addGameToWinner(tieBreak.getWinner().orElseThrow(() -> new IllegalStateException("Tie break winner not found")));
        }
    }

    // Этот метод должен быть private — нет необходимости делать его частью публичного контракта класса.
        // За пределами этого класса он используется только для тестов — это недостаточная причина увеличения области видимости.
    public boolean isTieBreakGoing() {
        return tieBreak != null && !tieBreak.isFinished();
    }

    // Этот метод должен быть private — нет необходимости делать его частью публичного контракта класса.
    public boolean isTieBreakFinished() {
        return tieBreak != null && tieBreak.isFinished();
    }

    public boolean isFinished() {
        return getWinner().isPresent();
    }

    public Optional<Side> getWinner() {
        if (isTieBreakFinished()) {
            return tieBreak.getWinner();
        }

        int gamesDiff = gamesDiff(firstSideGames, secondSideGames);

        // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
            // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
        // Условие дублируется дважды (по сути) с разницей только в знаке — это нарушение принципа Не повторяйся (DRY).
            // Стоит вынести проверку во вспомогательный метод и переиспользовать.
        if (firstSideGames >= 6 && gamesDiff >= 2) {
            return Optional.of(Side.FIRST);
        }

        // Полагаться на знак — это хрупкий подход (особенно, когда значение не вынесено в константу
            // и есть вероятность просто опечататься в методе).
            // А также создаёт лишнюю когнитивную нагрузку — вынуждает догадываться, что означает знак.
            // Лучше из метода gamesDiff() возвращать абсолютное значение.
        if (secondSideGames >= 6 && gamesDiff <= -2) {
            return Optional.of(Side.SECOND);
        }

        return Optional.empty();
    }

    private boolean shouldStartTieBreak() {
        return firstSideGames == 6 && secondSideGames == 6;
    }

    private void checkIsFinished() {
        if (isFinished()) {
            throw new IllegalStateException("Set is already finished");
        }
    }

    // Значения enum можно сравнивать через == вместо equals (как в других методах этого класса).
    // Чуть точнее было бы addGamePointTo
    private void addGameToWinner(Side winner) {
        if (Side.FIRST.equals(winner)) {
            firstSideGames++;
        } else if (Side.SECOND.equals(winner)) {
            secondSideGames++;
        }
    }

    // В java методы принято называть глаголами или глагольными фразами.
        // Например, calculateGamesDiff.
    // TODO: Метод может вернуть отрицательное значение, а не абсолютное значение разницы в счёте (что можно предположить из его названия).
        // Это небольшое нарушение Принципа наименьшего удивления.
        // (см. файл "pola.md" в этом же пакете)
    private int gamesDiff(int playerGames, int opponentGames) {

        // Лучше так: return Math.abs(playerGames - opponentGames);
        return playerGames - opponentGames;
    }
}
