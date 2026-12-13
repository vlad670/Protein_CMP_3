# Каталог белков (Protein Catalog) — Compose Multiplatform

Кроссплатформенное приложение для просмотра и поиска информации о белках человека и модельных организмов на базе публичного REST API [UniProtKB](https://www.uniprot.org/).

Проект выполнен в рамках лабораторного курса по кроссплатформенной разработке на **Kotlin Multiplatform (Compose Multiplatform)**.

## Предметная область
Приложение представляет собой справочник белков с загрузкой живых данных из UniProtKB:
- **Идентификация:** первичный доступ (`Accession`), мнемоническое имя записи (`Entry name`), ген (`Gene`).
- **Биологические свойства:** научное и общепринятое название организма-хозяина (`Organism`), рекомендованное полное название белка.
- **Структура:** первичная аминокислотная последовательность (`Sequence`).
- **Взаимодействия:** список перекрестно связанных белков (`Related proteins`, блок `INTERACTION`) с возможностью быстрого перехода к связанному белку.
- **Поиск:** фильтрация по API `/uniprotkb/search` с чтением общего количества найденных записей из HTTP-заголовка `x-total-results`.

## Архитектура
- **Domain Layer:** чистые `@Immutable` модели (`Protein`, `RelatedProtein`, `ProteinSearchResult`) и контракт `ProteinRepository`.
- **Data Layer:**
  - Сетевой клиент на базе **Ktor** с платформенными движками через `expect`/`actual` (`HttpClientFactory`):
    - **Android:** `OkHttp`
    - **JVM (Desktop):** `CIO`
    - **WasmJs / JS (Web):** `Js`
  - Сериализация `kotlinx.serialization` с `ignoreUnknownKeys = true` и `isLenient = true`.
  - Разделение сетевых DTO (`UniProtSearchResponseDto`, `UniProtEntryDto`) и доменных моделей через `UniProtMapper`.
  - Разбор JSON и маппинг вынесены с UI-потока на `Dispatchers.Default` (`withContext(computeDispatcher)`).
  - Реализация репозитория `UniProtProteinRepositoryImpl` и ленивый DI-контейнер `AppContainer`.
- **Presentation Layer:** экраны на Compose Multiplatform (`ProteinListScreen`, `ProteinDetailScreen`), `ViewModel` с `StateFlow` и типизированными `@Immutable sealed class` состояниями (`Loading`, `Loaded`, `Error`, `NotFound`), debounce-поиск с отменой предыдущего `Job` и корректным пробросом `CancellationException`.
- **Navigation:** Compose Navigation 3 (`NavDisplay`) со строго типизированными роутами (`Route.ProteinList`, `Route.ProteinDetail`) и настроенными анимациями прямого перехода и возврата.
- **Design & Theme:** дизайн-система Material 3, токены темы (светлая/тёмная), поддержка локализации (`strings.xml` для RU / EN) в памяти сессии.

## Настройка перед запуском

Базовый URL API не зашит в исходный код и подставляется при сборке через задачу Gradle `generateApiConfig` (генерирует `org.protein.project.config.ApiConfig`). Без настройки этого параметра приложение при создании `HttpClient` упадёт с `IllegalArgumentException` (`uniprot.baseUrl is not configured in local.properties`).

После клонирования репозитория добавьте в файл `local.properties` в корне проекта:
```properties
uniprot.baseUrl=https://rest.uniprot.org
```

Альтернативно адрес можно передать:
- как Gradle property: `-Puniprot.baseUrl=https://rest.uniprot.org`
- через переменную окружения: `UNIPROT_BASE_URL=https://rest.uniprot.org`

## Команды запуска

### Desktop (JVM)
```bash
./gradlew :desktopApp:run
```

### Web (Wasm / Compose)
```bash
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

### Android
```bash
./gradlew :androidApp:installDebug
```

### Проверка сборки библиотеки
```bash
./gradlew :shared:assemble
```
