package com.sutyaginev.tennis_scoreboard.dao;

import com.sutyaginev.tennis_scoreboard.model.Match;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MatchDAO {

    // Нет интерфейса для этого класса.
        // Это нарушение Принципа инверсии зависимостей (Dependency Inversion Principle):
        // Принцип гласит, что модули верхних уровней не должны зависеть от модулей нижних уровней,
        // а также они должны зависеть от абстракций. В данном случае вышестоящие модули (сервисы)
        // напрямую зависят от конкретных реализаций репозиториев, что делает систему жёстко связанной.
        // В небольших проектах это не критично, но в крупных — предпочтительно использовать интерфейсы.

    // В методе findMatchPage используется сортировка по возрастанию — CriteriaBuilder.asc().
        // При таком подходе последний сыгранный матч окажется последним в списке и
        // пользователю придётся листать до последней страницы, чтобы найти его в списке завершённых матчей.
        // Лучше использовать сортировку по убыванию — CriteriaBuilder.desc().
        // Это улучшит пользовательский опыт.

    // В проекте на Spring лучше использовать @org.springframework.transaction.annotation.Transactional.
        // Это соответствует основному фреймворку приложения,
        // а также даёт возможность более гибкой настройки через аннотацию
        // (например, оптимизировать чтение через readOnly = true).

    // В PlayerDAO есть @Transactional над методами поиска, а здесь — нет.
        // Управление транзакциями достаточно оставить только в слое сервисов.

    // Можно использовать Spring Data JPA (spring-data-jpa).
        // Это позволит значительно сократить код и использовать удобные интерфейсы Page и Pageable.

    private final SessionFactory sessionFactory;

    // Если у класса есть ровно один конструктор,
        // Spring автоматически использует его для внедрения зависимостей даже без @Autowired.
    @Autowired
    public MatchDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    // Можно просто save.
    @Transactional
    public void saveMatch(Match match) {
        Session session = sessionFactory.getCurrentSession();
        session.persist(match);
    }

    // Код этого метода был бы проще и читался бы лучше без использования Criteria API.
        // Но если оставлять Criteria API, стоит использовать JPA Static Metamodel вместо строковых имён полей.
    // Можно findAll.
    // Лучше иметь разные методы для получения выборки матчей с фильтром по имени и без него,
        // чем собирать эту логику в одном методе. Если правила фильтрации поменяются,
        // то нужно будет изменить/дописать только некоторые методы, оставив логику выборки без фильтра без изменений.
    public List<Match> findMatchPage(int offset, int limit, String name) {
        Session session = sessionFactory.getCurrentSession();
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Match> query = cb.createQuery(Match.class);
        Root<Match> root = query.from(Match.class);

        root.fetch("firstPlayer");
        root.fetch("secondPlayer");
        root.fetch("winner");
        buildPlayerNamePredicate(cb, root, name).ifPresent(query::where);
        query.orderBy(cb.asc(root.get("id")));

        return session.createQuery(query)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    // Код этого метода был бы проще и читался бы лучше без использования Criteria API.
    // Можно просто сount.
    // Лучше иметь разные методы для подсчёта количества матчей с фильтром по имени и без него,
        // чем собирать эту логику в одном методе. Если правила фильтрации поменяются,
        // то нужно будет изменить/дописать только некоторые методы, оставив логику выборки без фильтра без изменений.
    public long findCount(String name) {
        Session session = sessionFactory.getCurrentSession();
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Match> root = query.from(Match.class);

        query.select(cb.count(root));
        buildPlayerNamePredicate(cb, root, name).ifPresent(query::where);

        return session.createQuery(query)
                .uniqueResult();
    }

    private Optional<Predicate> buildPlayerNamePredicate(CriteriaBuilder cb, Root<Match> root, String name) {
        if (name != null && !name.isBlank()) {

            // При поиске через LIKE спецсимволы '%' и '_' в имени игрока сработают как SQL-шаблоны
                // (что создаёт вектор для Wildcard-инъекции и может привести к лишней нагрузке на БД),
                // их тоже стоит экранировать.
            String pattern = "%" + name.trim().toLowerCase() + "%";

            Predicate or = cb.or(
                    cb.like(cb.lower(root.get("firstPlayer").get("name")), pattern),
                    cb.like(cb.lower(root.get("secondPlayer").get("name")), pattern)
            );

            return Optional.of(or);
        }

        return Optional.empty();
    }
}
