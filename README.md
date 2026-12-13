# Каталог белков (Protein Catalog) — Compose Multiplatform

Кроссплатформенное приложение для просмотра и поиска информации о белках человека и модельных организмов на базе публичного REST API [UniProtKB](https://www.uniprot.org/).

Проект выполнен в рамках лабораторного курса по кроссплатформенной разработке на **Kotlin Multiplatform (Compose Multiplatform)**.

## Предметная область и возможности
- **Идентификация:** первичный доступ (`Accession`), мнемоническое имя записи (`Entry name`), ген (`Gene`).
- **Биологические свойства:** научное и общепринятое название организма-хозяина (`Organism`), рекомендованное полное название белка.
- **Структура:** первичная аминокислотная последовательность (`Sequence`).
- **Взаимодействия:** список перекрестно связанных белков (`Related proteins`, блок `INTERACTION`) с возможностью быстрого перехода к связанному белку.
- **Поиск:** фильтрация по API `/uniprotkb/search` с чтением общего количества найденных записей из HTTP-заголовка `x-total-results`.
- **Избранное и офлайн-режим:** отметка белков звёздочкой, фильтр «Только избранное», локальное кэширование просмотренных данных (до 100 записей с приоритетом избранного) и работа без сети с индикацией источника кэша.
- **Экспорт избранного:** выгрузка избранных белков в `favorite_proteins.csv` средствами текущей платформы.

## Архитектура и платформенный слой
- **Domain Layer:** чистые `@Immutable` модели (`Protein`, `RelatedProtein`, `ProteinSearchResult`) и контракт `ProteinRepository`.
- **Data Layer:**
  - Сетевой клиент на базе **Ktor** с платформенными движками через `expect`/`actual` (`HttpClientFactory`: Android — `OkHttp`, JVM — `CIO`, WasmJs / JS — `Js`).
  - Разбор JSON через `kotlinx.serialization` (`ignoreUnknownKeys = true`, `isLenient = true`) на `Dispatchers.Default`.
  - Платформенное хранилище ключ-строка `KeyValueStore` через `expect`/`actual` для всех таргетов:
    - **JVM (Desktop):** `FileKeyValueStore` поверх `java.util.Properties` в `~/.protein_catalog/protein_catalog.properties`.
    - **Android:** `SharedPreferencesKeyValueStore` через `ProteinApplication` и `AndroidStoreContext`.
    - **WasmJs / JS (Web):** `LocalStorageKeyValueStore` поверх `window.localStorage`.
  - Персистентные сторы: `FavoritesStore`, `SettingsStore` (сохранение темы и языка между запусками), `StoredProteinLocalDataSource` (с безопасной обработкой битого кэша без падения приложения).
- **Платформенные отличия (`expect`/`actual`):**
  - **Экспорт файла (`ExportText`):** на Desktop файл пишется в домашнюю папку (`user.home`), на Android — в личный каталог приложения (`context.filesDir`), в Web — отдаётся браузеру через `Blob` и `<a download>`.
  - **Адрес страницы (`BrowserNavigation`):** в Web выбранный белок синхронизируется с хэшем URL (`#/protein/<accession>`) и историей браузера (`popstate` / `hashchange`) без добавления deep links на Android.
  - **Локализация (`LocaleManager`):** на Desktop и Android используется `Locale.setDefault` (`LocaleList.setDefault` на Android API 24+), в Web переопределяются `navigator.language` и `navigator.languages`, чтобы `Compose Resources` переключал `values` / `values-en` в браузере на лету.
- **Presentation Layer и адаптив:**
  - Единый `AppScaffold` и `NavDisplay` (Compose Navigation 3) с адаптивной стратегией `rememberListDetailSceneStrategy` из `org.jetbrains.compose.material3.adaptive:adaptive-navigation3` (две панели на ширине от `840 dp` и одна колонка на узком экране).
  - Состояния `ProteinListState` и `ProteinDetailState` описаны через `@Immutable sealed class`, отдаются через `StateFlow`, `CancellationException` пробрасывается без превращения в ошибку сети.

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
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug
```

### Проверка сборки всех таргетов
```bash
./gradlew :shared:compileKotlinJvm :shared:compileAndroidMain :shared:compileKotlinWasmJs :shared:compileKotlinJs :androidApp:assembleDebug :desktopApp:compileKotlin :webApp:compileKotlinWasmJs
```
