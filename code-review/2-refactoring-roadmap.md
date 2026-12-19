# Роадмап рефакторинга по файлам

Это упорядоченный список файлов, которые следует исправлять в соответствии с замечаниями в комментариях. Рекомендую двигаться последовательно.

Файлы, не указанные в списке, можно исправлять в любом порядке.

### Шаг 1: Entity и слой доступа к данным

- `/model/Player.java`
- `/model/Match.java`
- `/dao/PlayerDAO.java`
- `/dao/MatchDAO.java`

### Шаг 2: Доменные модели

- `/domain/Side.java`
- `/domain/RegularGamePoint.java`
- `/domain/RegularGame.java`
- `/domain/TieBreak.java`
- `/domain/TennisSet.java`
- `/domain/TennisMatch.java`
- `/domain/CurrentMatch.java`
- `/domain/MatchState.java`

### Шаг 3: Сервисный слой

- `/service/CurrentMatchService.java`
- `/service/MatchPageService.java`

### Шаг 4: Контроллеры и DTO

- `/controllers/MatchController.java`
- `/dto/*`

### Шаг 5: Конфигурация, мапперы, валидаторы, обработка исключений

- `/config/*`
- `/utils/MatchScoreMapper.java`
- `/utils/PlayerName.java`
- `/exception/GlobalExceptionHandler.java`
