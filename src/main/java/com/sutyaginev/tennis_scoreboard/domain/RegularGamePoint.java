package com.sutyaginev.tennis_scoreboard.domain;

public enum RegularGamePoint {
    ZERO,
    FIFTEEN,
    THIRTY,
    FORTY,
    ADVANTAGE,
    WON; // TODO: Такого значения счёта не существует в теннисном гейме.
            // Классы модели могут опускать незначительные для логики приложения детали из предметной области,
            // но не должны добавлять несуществующих. Даже если это кажется удобным для разработки.

    public boolean isLessThanForty() {
        return this == ZERO || this == FIFTEEN || this == THIRTY;
    }

    // TODO: Набор кейсов не полный.
        // Класс счёта в гейме не должен отвечать за логику обработки счёта —
        // его задача в этом методе просто возвращать следующее значение enum-а.
    public RegularGamePoint next() {
        return switch (this) {
            case ZERO -> FIFTEEN;
            case FIFTEEN -> THIRTY;
            case THIRTY -> FORTY;
            default -> throw new IllegalStateException();
        };
    }
}
