# OriginsCommands — Forge 1.20.1

Проект содержит Forge-мод с JSON-конфигом, серверным таймером (20 тиков/сек),
выполнением команд от имени консоли (permission level 4), плейсхолдерами и
отменой таймера при выходе игрока.

## Интеграция с Origins

Мод отслеживает изменения выбранных Origin через capability Origins Forge и
запускает настроенные команды после заданной задержки. Требуется Origins Forge
для Minecraft 1.20.1 версии 1.10.0.9 или новее.

## Распределение классов по расам

Слой выбора класса `origins:rpg_class` включён в ресурсы мода. Он использует
выбранную расу из слоя `origins:origin`, чтобы ограничить список доступных
классов. Отдельный Paxi-датапак для этой таблицы не требуется. Чтобы не было
двух источников настроек, удалите из Paxi-датапака файл
`data/origins/origin_layers/rpg_class.json`, если он там есть.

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
