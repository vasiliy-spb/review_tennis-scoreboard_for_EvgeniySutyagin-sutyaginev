package com.sutyaginev.tennis_scoreboard.utils;

import java.util.Objects;

public final class PlayerName {

    // Точнее назвать PlayerNameNormalizer.

    // Константа PlayerName.MAX_NAME_LENGTH находится в утилитном классе.
        // Лучше не хранить настраиваемые значения в утилитном классе —
        // это сделает его более универсальным и соответствующим своей роли.

    // TODO: Класс нарушает Принцип единой ответственности:
        // Он занимается одновременно и валидацией и нормализацией имени.
        // Стоит разнести эти ответственности на разные компоненты.
        // Валидацию лучше реализовать через аннотации над входным DTO.

    private PlayerName() {
    }

    // Константы в Java принято объявлять первыми (самыми верхними) в классе.
    public static final int MAX_NAME_LENGTH = 50;

    public static String normalize(String name) {

        // При передаче null выбросится NullPointerException, который в GlobalExceptionHandler не перехватывается
            // и приведёт к 500 Internal Server Error вместо 400 Bad Request.
        Objects.requireNonNull(name, "Player name can't be null");

        if (name.isBlank()) {
            throw new IllegalArgumentException("Names can't be empty");
        }

        // Лучше один раз сохранить результат name.trim() в переменную, чтобы не вызывать метод дважды.
        if (name.trim().length() > MAX_NAME_LENGTH) {

            // Здесь захардкожено значение 50, хотя в классе есть константа MAX_NAME_LENGTH.
            throw new IllegalArgumentException("Player name must not exceed 50 characters");
        }

        return name.trim();
    }
}
