package com.sutyaginev.tennis_scoreboard.service;

import com.sutyaginev.tennis_scoreboard.dao.MatchDAO;
import com.sutyaginev.tennis_scoreboard.dto.MatchDTO;
import com.sutyaginev.tennis_scoreboard.dto.MatchesResponse;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchPageService {

    // Можно назвать FinishedMatchesService.

    // TODO: Класс совмещает несколько разных ответственностей:
        // - работает с завершёнными матчами
        // - занимается преобразованием в DTO
        //
        // Это нарушает принцип единой ответственности (SRP).
        // Стоит вынести логику преобразования в отдельный компонент — маппер.

    // В проекте на Spring лучше использовать @org.springframework.transaction.annotation.Transactional.
        // Это соответствует основному фреймворку приложения,
        // а также даёт возможность более гибкой настройки через аннотацию
        // (например, оптимизировать чтение через readOnly = true).

    // У полей отсутствует явный модификатор доступа (private) — это ослабляет инкапсуляцию класса.
    MatchDAO matchDAO;

    // У константы должен быть модификатор static.
    // Константы объявляются первыми (пишутся в самом верху) в классе.
    // Размер страницы по умолчанию более уместно хранить в контроллере,
        // так как в идеале он должен приходить с фронтенда.
        // А сервис должен принимать это значение в качестве аргумента в методы.
    private final int PAGE_SIZE = 10;

    // Конструктор нигде не используется в проекте — его лучше удалить.
    public MatchPageService() {
    }

    @Autowired
    public MatchPageService(MatchDAO matchDAO) {
        this.matchDAO = matchDAO;
    }

    @Transactional
    public MatchesResponse getMatchResponse(int pageNumber, String name) {
        List<MatchDTO> matches = getMatches(pageNumber, name);
        long totalMatches = getCount(name);
        long totalPages = (long) Math.ceil((double) totalMatches / PAGE_SIZE);

        // В контроллере нумерация страниц начинается с 1 (defaultValue = "1", page < 1 запрещён).
            // А здесь при пустой БД (totalPages == 0) возвращается 0 — это нарушает согласованность API:
            // клиент не может запросить 0-ую страницу, но получает её в ответе.
            // Лучше всегда возвращать запрошенный pageNumber (например, currentPage = 1 при totalPages = 0).
        // Стоит обработать случай, когда запрошена страница больше totalPages (при totalPages > 0):
            // сейчас вернётся пустой список с currentPage = 5 при totalPages = 1.
        return new MatchesResponse(matches, totalPages == 0 ? 0 : pageNumber, totalPages);
    }

    // В этот метод стоит перенести сюда логику определения какой из методов репозитория вызывать —
        // с фильтром по имени или без него.
    private List<MatchDTO> getMatches(int pageNumber, String name) {

        // Арифметические выражения с передачей результата метода в другой метод ухудшают читаемость.
            // В таких случаях стоит вводить промежуточные переменные с понятными названиями.
        return matchDAO.findMatchPage((pageNumber - 1) * PAGE_SIZE, PAGE_SIZE, name)
                .stream()

                // Преобразование JPA Entity —> DTO стоит вынести в отдельный метод, а ещё лучше в маппер.
                .map(match -> new MatchDTO(match.getFirstPlayer().getName(),
                        match.getSecondPlayer().getName(),
                        match.getWinner().getName()))
                .toList();
    }

    // В текущей реализации метод просто оборачивает вызов метода репозитория без добавления полезной логики.
        // Такие методы стоит упразднять, чтобы сокращать лишнюю навигацию по коду.
        // Но в этом проекте стоит перенести сюда логику определения какой из методов репозитория вызывать —
        // с фильтром по имени или без него.
    private long getCount(String name) {
        return matchDAO.findCount(name);
    }
}
