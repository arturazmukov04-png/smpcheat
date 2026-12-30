# Underov Client (Fabric, Minecraft 1.21.11)

## Сборка
Нужны JDK 21 и Gradle 9.2+ (Loom 1.14).

1. Один раз в папке проекта: `gradle wrapper --gradle-version 9.2.1`
2. `./gradlew build` (Windows: `gradlew.bat build`)
3. Мод: `build/libs/underovclient-1.0.0.jar` (не файл с `-sources`).
4. Положите его и Fabric API 0.141.4+1.21.11 в `.minecraft/mods`.

Без локального Gradle: залейте проект на GitHub, Actions соберёт jar и приложит его в Artifacts.

## Управление
Right Shift — меню; ЛКМ — вкл/выкл; СКМ или Shift+ЛКМ — бинд (ESC сбрасывает); H — HUD.
Бинды и включённые модули не сохраняются после перезапуска.
