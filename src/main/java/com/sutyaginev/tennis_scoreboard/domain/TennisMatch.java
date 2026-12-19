package com.sutyaginev.tennis_scoreboard.domain;

import com.sutyaginev.tennis_scoreboard.exception.MatchAlreadyFinishedException;

import java.util.Objects;
import java.util.Optional;

public class TennisMatch {

    // Даже полям, для которых дефолтные значения инициализации Java подходят по смыслу (как 0 для типа int),
        // лучше использовать явное присваивание. Это делает намерение разработчика явным
        // и исключает возможность толковать дефолтную инициализацию как просто забытое поле.

    // Все магические числа лучше вынести в `private static final` константы с понятными именами.
        // Даже если при разработке их значения кажутся очевидными.
        // Именованная константа делает код более семантически понятным,
        // а также позволяет при необходимости менять значение в одном месте.

    // Сейчас в классе есть поля со счётом для каждой стороны и отдельное поле для сета.
        // Вместо этого можно иметь коллекцию сетов и наполнять её по ходу игры.
        // Это больше соответствовало бы реальному теннисному матчу.
        // А также позволило бы не хранить счёт в отдельных переменных, а вычислять его на лету
        // и соответствовало бы принципу Единого источника истины (см. файл "ssot-principle.md" в этом же пакете).

    private TennisSet tennisSet = new TennisSet();
    private int firstSideSets;
    private int secondSideSets;

    public int getSideSets(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        if (side == Side.FIRST) {
            return firstSideSets;
        }

        // В методе addSetToWinner есть проверка else if (Side.SECOND.equals(winner)), а здесь нет.
            // Для единообразия лучше придерживаться одного подхода.
        return secondSideSets;
    }

    // Можно просто getGames
    public int getSideGames(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        if (side == Side.FIRST) {
            return tennisSet.getSideGames(Side.FIRST);
        }

        // В методе addSetToWinner есть проверка else if (Side.SECOND.equals(winner)), а здесь нет.
            // Для единообразия лучше придерживаться одного подхода.
        return tennisSet.getSideGames(Side.SECOND);
    }

    // Можно просто getGamePoints
    public Optional<RegularGamePoint> getSideGamePoints(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        if (side == Side.FIRST) {
            return tennisSet.getSideGamePoints(Side.FIRST);
        }

        // В методе addSetToWinner есть проверка else if (Side.SECOND.equals(winner)), а здесь нет.
            // Для единообразия лучше придерживаться одного подхода.
        return tennisSet.getSideGamePoints(Side.SECOND);
    }

    // Можно просто getTieBreakPoints
    public Optional<Integer> getSideTieBreakPoints(Side side) {
        Objects.requireNonNull(side, "Side can't be null");

        if (side == Side.FIRST) {
            return tennisSet.getSideTieBreakPoints(Side.FIRST);
        }

        // В методе addSetToWinner есть проверка else if (Side.SECOND.equals(winner)), а здесь нет.
            // Для единообразия лучше придерживаться одного подхода.
        return tennisSet.getSideTieBreakPoints(Side.SECOND);
    }

    // TODO: Метод нарушает Принцип разделения команд и запросов.
        // (см. файл "cqs-principle.md" в этом же пакете).
    // Можно просто addPointTo
    public synchronized boolean addPointToSide(Side side) {
        Objects.requireNonNull(side, "Side can't be null");
        checkIsFinished();

        tennisSet.addPointToSide(side);

        if (!tennisSet.isFinished()) {
            return false;
        }

        // Цепочки вызовов с передачей результата метода в другой метод ухудшают читаемость.
            // В таких случаях стоит вводить промежуточные переменные с понятными названиями.
        addSetToWinner(tennisSet.getWinner().orElseThrow(() -> new IllegalStateException("Set winner not found")));

        if (isFinished()) {
            return true;
        }

        tennisSet = new TennisSet();

        return false;
    }

    // Метод используется только в тестах — это недостаточная причина его существования в коде.
    public boolean isTieBreakGoing() {
        return tennisSet.isTieBreakGoing();
    }

    public boolean isFinished() {
        return getWinner().isPresent();
    }

    public Optional<Side> getWinner() {

        if (firstSideSets >= 2) {
            return Optional.of(Side.FIRST);
        }

        if (secondSideSets >= 2) {
            return Optional.of(Side.SECOND);
        }

        return Optional.empty();
    }

    // TODO: Снимок счёта матча (MatchState) создаётся прямо в классе модели.
        // Это нарушает Принцип единой ответственности (SRP).
        // Есть несколько подходов для получения счёта извне — или позволить мапперу
        // получать все объекты моделей и напрямую запрашивать у них счёт,
        // или в верхнем классе (CurrentMatch) создать все методы, возвращающие счёт на каждом этапе.
        // Оба решения компромиссные.
        // Третий вариант — создать классы, хранящие пары значений счёта (или полный снимок — MatchState)
        // и возвращать из верхнего уровня (CurrentMatch) их.
        // Этот вариант тоже имеет свои минусы, но его лучше реализовывать в самом верхнем классе CurrentMatch.
        // Так ответственность классов занимающихся логикой счёта будет более строгой.
    public synchronized MatchState getMatchState() {
        return new MatchState(tennisSet.getSideGamePoints(Side.FIRST).orElse(null),
                tennisSet.getSideGamePoints(Side.SECOND).orElse(null),
                tennisSet.getSideTieBreakPoints(Side.FIRST).orElse(null),
                tennisSet.getSideTieBreakPoints(Side.SECOND).orElse(null),
                tennisSet.getSideGames(Side.FIRST),
                tennisSet.getSideGames(Side.SECOND),
                firstSideSets,
                secondSideSets,
                getWinner().orElse(null));
    }

    private void checkIsFinished() {
        if (isFinished()) {
            throw new MatchAlreadyFinishedException("Match is already finished");
        }
    }

    // Значения enum можно сравнивать через == вместо equals (как в других методах этого класса).
    // Чуть точнее было бы addSetPointTo
    private void addSetToWinner(Side winner) {
        if (Side.FIRST.equals(winner)) {
            firstSideSets++;
        } else if (Side.SECOND.equals(winner)) {
            secondSideSets++;
        }
    }
}
