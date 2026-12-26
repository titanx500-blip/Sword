# Colossal Fire Blade (Fabric 1.20.1)

Мод добавляет **Огромный огненный меч** (`colossalblade:colossal_fire_sword`), который при нажатии ПКМ выпускает вертикальный разрез из частиц огня (`FLAME` и `SOUL_FIRE_FLAME`), наносит урон и поджигает мобов на пути.

## Как собрать `.jar` файл

1. Убедитесь, что установлен **JDK 17** (`java -version`).
2. Запустите `setup-and-build.ps1` (на Windows через PowerShell) — скрипт скачает официальный шаблон Fabric Example Mod 1.20.1, скопирует в него все файлы из папки `src` и выполнит сборку через Gradle.
3. Готовый `.jar` файл появится в `colossal-blade-src/build/libs/`.
4. Скопируйте `.jar` (без суффиксов `-dev` и `-sources`) в папку `.minecraft/mods/`.

## Выдача в игре

```
/give @p colossalblade:colossal_fire_sword
```
