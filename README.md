# Gradle Sync Tool (isolated project)

Минимальный самостоятельный модуль с одним MCP-инструментом:
- `ide_gradle_sync`

## Что внутри

- `SyncGradleProjectsTool` — отдельный инструмент, который запускает action перезагрузки Gradle-проектов IDE.
- Минимальная MCP-обвязка:
  - `McpTool`
  - `AbstractMcpTool`
  - модели результата: `ToolCallResult`, `ContentBlock`
  - `ToolNames` с единственной константой `GRADLE_SYNC`

## Структура

```
gradle-sync-tool/
├─ build.gradle.kts
├─ settings.gradle.kts
├─ gradle.properties
├─ README.md
├─ src/main/resources/META-INF/plugin.xml
└─ src/main/kotlin/com/github/hechtcarmel/jetbrainsindexmcpplugin
   ├─ constants/ToolNames.kt
   ├─ server/models/ContentBlock.kt
   ├─ server/models/ToolCallResult.kt
   ├─ tools/McpTool.kt
   ├─ tools/AbstractMcpTool.kt
   └─ tools/project/SyncGradleProjectsTool.kt
```

## Сборка

```bash
cd /Users/deniszabozhanov/dev/tools/gradle-sync-tool
./gradlew :compileKotlin
```

Собрать плагин для установки в IDE:

```bash
./gradlew build -x test
```

В результате плагин-архив будет в:
`build/distributions/` после `buildPlugin` (если запускать `./gradlew buildPlugin`),  
или можно использовать `build/libs/gradle-sync-tool-1.0.0.jar` как промежуточный артефакт.

## Примечание

Проект ориентирован на IntelliJ Platform API и может быть включён как отдельный модуль/заимпорченный исходник в более широкий плагин.
