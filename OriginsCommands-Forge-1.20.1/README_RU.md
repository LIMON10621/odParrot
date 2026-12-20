# OriginsCommands — Forge 1.20.1

Проект содержит Forge-мод с JSON-конфигом, серверным таймером (20 тиков/сек),
выполнением команд от имени консоли (permission level 4), плейсхолдерами и
отменой таймера при выходе игрока.

## ВАЖНО — интеграция с Origins пока не подключена

Метод `ForgeEvents.onOriginSelected(ServerPlayer player, String originId)`
уже реализует запуск таймера. Но автоматический вызов этого метода должен быть
подключён к API конкретного Origins Forge, установленного в твоей сборке.
У разных портов/версий отличаются внутренние API. Поэтому ZIP — компилируемая
основа проекта, но не готовый автоматический Origin-listener. Для завершения
интеграции нужен точный JAR Origins из папки `mods`.

## Сборка

Нужен JDK 17. Открой проект в IntelliJ IDEA как Gradle-проект.
Запусти `gradle wrapper --gradle-version 8.1.1`, затем:
- Windows: `gradlew.bat build`
- macOS/Linux: `./gradlew build`

Результат: `build/libs/originscommands-1.0.0.jar`.

## Конфигурация

После первого запуска появится `config/origins_commands.json`:

```json
{
  "enabled": true,
  "delaySeconds": 30,
  "origins": {
    "origins:human": {
      "commands": [
        "give {player} minecraft:bread 3",
        "say {player} selected human"
      ]
    }
  }
}
```

Плейсхолдеры: `{player}`, `{uuid}`, `{origin}`.
Команды выполняются от имени сервера с уровнем разрешений 4.
