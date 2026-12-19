package com.sutyaginev.tennis_scoreboard.dto;

import jakarta.validation.constraints.NotBlank;

public class AddPointRequest {

    // Этот класс может быть record-ом.

    // TODO: Неоднородные правила валидации: в БД есть ограничение на длину имени, а в DTO их нет.

    @NotBlank(message = "Player name can't be empty")
    private String name;

    public String getName() {
        return name;
    }

    // Сеттер не нужен для DTO.
    public void setName(String name) {
        this.name = name;
    }
}
