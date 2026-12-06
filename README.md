# Wavee 0.1 (Alpha) — Android

Нативный Android-проект на Kotlin + Jetpack Compose.

## Открыть проект
1. Установи Android Studio.
2. Выбери **Open** и укажи папку `WaveeAI`.
3. Дождись Gradle Sync.
4. Подключи Android-телефон с USB debugging или запусти эмулятор.
5. Нажми Run.

## Текущий статус
- Реализован тёмный океанический интерфейс Wavee.
- Есть анимированные частицы, волны и плавающий свет.
- Есть экран Create, поля промпта, формат и качество.
- Есть вкладки My videos и Profile.
- Кнопка генерации пока выполняет демонстрационную проверку интерфейса.

## Подключение настоящей AI-генерации
Приложению нужен backend-сервис, который:
1. Принимает prompt, aspect ratio и quality.
2. Передаёт задачу выбранному AI video provider.
3. Возвращает job ID.
4. Позволяет проверять статус задачи.
5. Возвращает безопасную ссылку на готовое видео.

API-ключ провайдера хранить только на сервере, не в Android-приложении.
Адрес backend следует добавить в конфигурацию приложения после выбора AI-провайдера.

## Сборка APK
В Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.


## Alpha release identity
- App name: **Wavee 0.1 (Alpha)**
- Version code: `1`
- Version name: `Wavee 0.1 (Alpha)`

## Важно про APK
В текущей рабочей среде нет Android SDK и Gradle, поэтому собрать и проверить установочный APK здесь невозможно. Исходный проект подготовлен для сборки в Android Studio. После Gradle Sync выбери **Build → Build APK(s)**.


## Сборка APK без Android Studio (через облако)
1. Создай пустой репозиторий на GitHub.
2. Загрузи в него всё содержимое этой папки (включая скрытую папку `.github`).
3. Открой вкладку **Actions** в репозитории.
4. Выбери **Build Wavee 0.1 Alpha APK** и нажми **Run workflow** (или дождись сборки после push).
5. Открой завершённый запуск и скачай artifact **Wavee-0.1-Alpha-APK**. Внутри будет `app-debug.apk`.

Для сборки на GitHub runner используются Java 17 и Gradle 8.9. Android Studio на устройстве не нужна.
