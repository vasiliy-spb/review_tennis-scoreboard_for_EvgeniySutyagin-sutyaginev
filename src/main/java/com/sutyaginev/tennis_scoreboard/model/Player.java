package com.sutyaginev.tennis_scoreboard.model;

import com.sutyaginev.tennis_scoreboard.utils.PlayerName;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "players")
public class Player {

    // TODO: Нет индекса по имени для БД (должен быть по ТЗ).
        // Его можно задать или через @Column(unique = true) или через аннотацию над классом.
        // Можно задать индекс через аннотацию @Table(name = "players", indexes = @Index(..., unique = true)), чтобы у него было понятное имя.

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Константа PlayerName.MAX_NAME_LENGTH берётся из утилитного класса.
        // Если хранить значение длины имени в константе,
        // то делать это в отдельном классе констант (или в самой сущности Player).
    @Column(name = "name", length = PlayerName.MAX_NAME_LENGTH) // Стоит добавить nullable = false
    private String name;

    protected Player() {
    }

    public Player(String name) {
        this.name = PlayerName.normalize(name);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // При использовании ленивой загрузки (FetchType.LAZY) Hibernate оборачивает сущности в прокси-классы.
        // Из-за проверки getClass() != o.getClass() сравнение реального объекта Player и его прокси вернёт false.
        // Для JPA-сущностей в equals безопаснее использовать instanceof Player и обращаться к полям через геттеры
        // (чтобы Hibernate мог инициализировать прокси).
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(name, player.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
