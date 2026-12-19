package com.sutyaginev.tennis_scoreboard.dao;

import com.sutyaginev.tennis_scoreboard.model.Player;
import jakarta.transaction.Transactional;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PlayerDAO {

    // Нет интерфейса для этого класса.
        // Это нарушение Принципа инверсии зависимостей (Dependency Inversion Principle):
        // Принцип гласит, что модули верхних уровней не должны зависеть от модулей нижних уровней,
        // а также они должны зависеть от абстракций. В данном случае вышестоящие модули (сервисы)
        // напрямую зависят от конкретных реализаций репозиториев, что делает систему жёстко связанной.
        // В небольших проектах это не критично, но в крупных — предпочтительно использовать интерфейсы.

    // Лучше выносить тексты HQL запросов в `private static final` константы.
        // Это улучшает читаемость, позволяет переиспользовать запросы и уберегает от опечаток.

    // Текст HQL запроса удобнее читать, когда он логично разбит на строки, даже если он короткий.
        // Для визуального разделения запросов на строки лучше использовать текстовые блоки.

    // Название именованного параметра тоже можно вынести в константу с понятным названием.

    // В проекте на Spring лучше использовать @org.springframework.transaction.annotation.Transactional.
        // Это соответствует основному фреймворку приложения,
        // а также даёт возможность более гибкой настройки через аннотацию
        // (например, оптимизировать чтение через readOnly = true).

    // Управление транзакциями достаточно оставить только в слое сервисов.

    // Для единообразия кодовой базы в этом классе тоже можно использовать Criteria API (как в MatchDAO).

    // Можно использовать Spring Data JPA (spring-data-jpa).
        // Это позволит значительно сократить код и использовать удобные интерфейсы Page и Pageable.

    private final SessionFactory sessionFactory;

    // Если у класса есть ровно один конструктор,
        // Spring автоматически использует его для внедрения зависимостей даже без @Autowired.
    @Autowired
    public PlayerDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    // В БД ID игрока не может быть null, поэтому для аргумента лучше использовать примитив long вместо обёртки.
    // Можно использовать принятый в Spring глагол find: Optional<Player> find(long id).
    // Метод нигде не используется в проекте — его лучше удалить.
    @Transactional
    public Optional<Player> getPlayer(Long id) {
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(session.find(Player.class, id));
    }

    // Можно использовать принятый в Spring глагол find: Optional<Player> findByName(String name).
    @Transactional
    public Optional<Player> getPlayerByName(String name) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Player where name = :name", Player.class)
                .setParameter("name", name)
                .uniqueResultOptional();

    }

    // Можно просто save.
    @Transactional
    public void savePlayer(Player player) {
        Session session = sessionFactory.getCurrentSession();
        session.persist(player);
    }


}
