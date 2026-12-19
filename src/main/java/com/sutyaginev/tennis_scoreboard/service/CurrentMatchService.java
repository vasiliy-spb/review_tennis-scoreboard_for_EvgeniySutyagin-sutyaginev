package com.sutyaginev.tennis_scoreboard.service;

import com.sutyaginev.tennis_scoreboard.dao.MatchDAO;
import com.sutyaginev.tennis_scoreboard.dao.PlayerDAO;
import com.sutyaginev.tennis_scoreboard.domain.CurrentMatch;
import com.sutyaginev.tennis_scoreboard.domain.Side;
import com.sutyaginev.tennis_scoreboard.dto.MatchScoreResponse;
import com.sutyaginev.tennis_scoreboard.exception.NotFoundException;
import com.sutyaginev.tennis_scoreboard.model.Match;
import com.sutyaginev.tennis_scoreboard.model.Player;
import com.sutyaginev.tennis_scoreboard.utils.MatchScoreMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CurrentMatchService {

    // TODO: Класс совмещает несколько разных ответственностей:
        // - работает с текущими матчами
        // - работает с завершёнными матчами
        // - управляет хранилищем активных матчей в памяти
        //
        // Это нарушает принцип единой ответственности (SRP).
        // Стоит разделить эти роли на несколько более специализированных классов.

    // В проекте на Spring лучше использовать @org.springframework.transaction.annotation.Transactional.
        // Это соответствует основному фреймворку приложения,
        // а также даёт возможность более гибкой настройки через аннотацию
        // (например, оптимизировать чтение через readOnly = true).

    // У полей отсутствует явный модификатор доступа (private) — это ослабляет инкапсуляцию класса.
    MatchDAO matchDAO;
    PlayerDAO playerDAO;
    private final Map<UUID, CurrentMatch> currentMatches = new ConcurrentHashMap<>();

    // Конструктор используется только в тестах — это недостаточная причина его существования в коде.
    public CurrentMatchService() {
    }

    @Autowired
    public CurrentMatchService(MatchDAO matchDAO, PlayerDAO playerDAO) {
        this.matchDAO = matchDAO;
        this.playerDAO = playerDAO;
    }

    // TODO: По ТЗ игроки должны сохраняться в БД при создании матча.
    public UUID createCurrentMatch(String firstSideName, String secondSideName) { // Точнее назвать аргументы *PlayerName
        CurrentMatch currentMatch = new CurrentMatch(firstSideName, secondSideName);

        // Лучше matchId
        UUID uuid = UUID.randomUUID();
        currentMatches.put(uuid, currentMatch);

        return uuid;
    }

    public CurrentMatch getCurrentMatch(UUID uuid) { // Лучше назвать аргумент matchId
        CurrentMatch currentMatch = currentMatches.get(uuid);

        if (currentMatch == null) {
            throw new NotFoundException("Match not found");
        }

        return currentMatch;
    }

    public MatchScoreResponse getCurrentMatchScore(UUID uuid) { // Лучше назвать аргумент matchId
        return MatchScoreMapper.toMatchScoreResponse(getCurrentMatch(uuid));
    }

    @Transactional
    public MatchScoreResponse addPointToPlayer(UUID uuid, String playerName) { // Лучше назвать аргумент matchId
        CurrentMatch currentMatch = getCurrentMatch(uuid);

        // При двух одновременных запросах на победное очко второй поток пройдёт getCurrentMatch(uuid)
            // (так как матч ещё не удалён из Map) и упадёт с MatchAlreadyFinishedException (409 Conflict)
            // внутри addPointToSide, пока первый поток сохраняет матч в БД. Через пару миллисекунд такой же запрос
            // упал бы уже с NotFoundException (404 Not Found).
            // Это делает поведение API недетерминированным: для одного и того же состояния ("матч уже завершён")
            // клиент получает разные HTTP-статусы в зависимости от времени коммита в БД.
            // Кроме того, удаление из currentMatches происходит до фактического коммита транзакции Spring:
            // при ошибке коммита в БД матч пропадёт и из памяти, и из базы.
            // Лучше вынести сохранение завершённого матча в отдельный @Transactional-метод (в другой бин)
            // и удалять матч из currentMatches уже после успешного выхода из транзакции.
            // И привести повторный запрос к уже завершённому матчу к единому предсказуемому ответу.
        boolean matchFinishedByThisPoint = currentMatch.addPointToPlayer(playerName);

        if (matchFinishedByThisPoint) {

            // Логика для каждого игрока дублируется — стоит вынести её во вспомогательный метод.
            Player firstPlayer = playerDAO.getPlayerByName(currentMatch.getFirstPlayerName())
                    .orElseGet(() -> new Player(currentMatch.getFirstPlayerName()));

            Player secondPlayer = playerDAO.getPlayerByName(currentMatch.getSecondPlayerName())
                    .orElseGet(() -> new Player(currentMatch.getSecondPlayerName()));

            // Лучше получать из currentMatch имя победителя и определять какой это из игроков по нему.
                // Так в сервисе не будет лишних деталей из слоя доменных моделей.
            Player winner = currentMatch.getWinner().get() == Side.FIRST ? firstPlayer : secondPlayer;

            // TODO: По ТЗ игроки должны сохраняться в БД при создании матча, а не при обработке первого очка.
            // Логика для каждого игрока дублируется — стоит вынести её во вспомогательный метод.
            if (firstPlayer.getId() == null) {
                playerDAO.savePlayer(firstPlayer);
            }

            if (secondPlayer.getId() == null) {
                playerDAO.savePlayer(secondPlayer);
            }

            matchDAO.saveMatch(new Match(firstPlayer, secondPlayer, winner));
            currentMatches.remove(uuid);
        }

        return MatchScoreMapper.toMatchScoreResponse(currentMatch);
    }
}
