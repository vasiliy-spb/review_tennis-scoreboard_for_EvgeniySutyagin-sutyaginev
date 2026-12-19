package com.sutyaginev.tennis_scoreboard.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "matches") // "matches" является зарезервированным словом в некоторых СУБД.
    // Здесь проблем не будет, но лучше не выбирать такие названия. (см. файл "sql-keywords.md" в этом же пакете)
public class Match {

    // Стоит добавить проверки, что игроки разные и победитель один из игроков.
        // Например, через аннотацию org.hibernate.annotations.Check над классом.
        // Сейчас они есть в create_tables.sql, но этот скрипт не выполняется при запуске.

    // Колонки игроков и победителя в `@JoinColumn` названы `player1`, `player2`, `winner`.
        // Для колонок, хранящих внешний ключ, уместно добавлять суффикс `_id`,
        // чтобы было очевидно, что в них хранится идентификатор, а не какая-то другая информация.

    // Связи `@ManyToOne` не имеют явного указания о стратегии загрузки.
        // По умолчанию для `@ManyToOne` используется `FetchType.EAGER`,
        // что приводит к немедленной загрузке связанных сущностей при загрузке `Match`.
        // Это может вызывать проблемы производительности (N+1 запросов) и излишнюю загрузку данных,
        // особенно если связанные объекты не всегда нужны.

    // Параметр referencedColumnName = "id" можно не указывать — по умолчанию @JoinColumn и так ссылается на @Id.

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "player1", referencedColumnName = "id", nullable = false)
    private Player firstPlayer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "player2", referencedColumnName = "id", nullable = false)
    private Player secondPlayer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "winner", referencedColumnName = "id", nullable = false)
    private Player winner;

    protected Match() {
    }

    // Проверки можно вынести во вспомогательный метод. Так код конструктора будет читаться лучше.
    public Match(Player firstPlayer, Player secondPlayer, Player winner) {
        Objects.requireNonNull(firstPlayer, "First player can't be null");
        Objects.requireNonNull(secondPlayer, "Second player can't be null");
        Objects.requireNonNull(winner, "Winner can't be null");

        if (firstPlayer.equals(secondPlayer)) {
            throw new IllegalArgumentException("First and Second player can't be the same");
        }

        this.firstPlayer = firstPlayer;
        this.secondPlayer = secondPlayer;

        if (winner.equals(firstPlayer)) {
            this.winner = firstPlayer;
        } else if (winner.equals(secondPlayer)) {
            this.winner = secondPlayer;
        } else {

            // Можно сначала выполнить все проверки, а уже после присваивать значения полям.
            throw new IllegalArgumentException("The winner must be one of the two players");
        }
    }

    public Long getId() {
        return id;
    }

    public Player getFirstPlayer() {
        return firstPlayer;
    }

    public Player getSecondPlayer() {
        return secondPlayer;
    }

    public Player getWinner() {
        return winner;
    }
}
