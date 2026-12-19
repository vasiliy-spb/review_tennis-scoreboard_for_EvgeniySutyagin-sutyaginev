package com.sutyaginev.tennis_scoreboard.controllers;

import com.sutyaginev.tennis_scoreboard.dto.*;
import com.sutyaginev.tennis_scoreboard.service.CurrentMatchService;
import com.sutyaginev.tennis_scoreboard.service.MatchPageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/matches")
public class MatchController {

    private final CurrentMatchService currentMatchService;
    private final MatchPageService matchPageService;

    // Если у класса есть ровно один конструктор,
        // Spring автоматически использует его для внедрения зависимостей даже без @Autowired.
    @Autowired
    public MatchController(CurrentMatchService currentMatchService, MatchPageService matchPageService) {
        this.currentMatchService = currentMatchService;
        this.matchPageService = matchPageService;
    }

    @GetMapping("/{id}") // TODO: По ТЗ параметр пути называется uuid
    public ResponseEntity<MatchScoreResponse> getMatchScore(@PathVariable("id") UUID uuid) {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(currentMatchService.getCurrentMatchScore(uuid));
    }

    @GetMapping
    public ResponseEntity<MatchesResponse> getAllMatches(
            @RequestParam(required = false, name = "page", defaultValue = "1") int page,
            @RequestParam(required = false, name = "player_name") String name
    ) {
        if (page < 1) {
            throw new IllegalArgumentException("Page number must be greater than zero");
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(matchPageService.getMatchResponse(page, name));
    }

    @PostMapping(consumes = "application/json") // Можно использовать MediaType.APPLICATION_JSON_VALUE
    public ResponseEntity<CreateMatchResponse> createMatch(@Valid @RequestBody CreateMatchRequest request) {
        UUID uuid = currentMatchService.createCurrentMatch(request.getFirstPlayerName(), request.getSecondPlayerName());

        return ResponseEntity
                .status(HttpStatus.CREATED)

                // Для других эндпоинтов DTO создаётся в сервисе, а для этого в контроллере.
                    // Для единообразия лучше и CreateMatchResponse возвращать из сервиса.
                .body(new CreateMatchResponse(uuid));
    }

    @PostMapping(path = "/{uuid}/point", consumes = "application/json") // Можно использовать MediaType.APPLICATION_JSON_VALUE
    public ResponseEntity<MatchScoreResponse> addPoint(@Valid @RequestBody AddPointRequest request,
                                                       @PathVariable("uuid") UUID uuid) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(currentMatchService.addPointToPlayer(uuid, request.getName()));
    }
}
