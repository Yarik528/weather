# Погода (Weather)

Android-приложение погоды на **Kotlin + Jetpack Compose** с **Material 3**.

Пакет: `com.weather.app` · минимальная версия Android: **10 (API 29)**.

## Возможности

- Текущая погода: температура, «ощущается как», влажность, ветер, давление
- Почасовой прогноз на 24 часа с вероятностью осадков
- Прогноз на 7 дней (мин/макс температура, иконка, осадки)
- Поиск городов с геокодингом Open-Meteo; выбранный город сохраняется между запусками
- «Жидкое стекло» (liquid glass): полупрозрачные карточки с бликом и рамкой; размытие фона
  под карточками через `RenderEffect.createBlurEffect()` на Android 12+ (на Android 10–11 —
  стекло без размытия, приложение работает)
- Material 3: динамические цвета на Android 12+, светлая и тёмная темы
- Русский интерфейс

## Стек

- Kotlin 1.9.22, Jetpack Compose (BOM 2024.02), Material 3
- Retrofit 2 + Gson, OkHttp 4, Coroutines
- Navigation Compose, ViewModel
- API: [Open-Meteo](https://open-meteo.com) — бесплатно, без ключа и регистрации

## Сборка

Требования: Android Studio Hedgehog (2023.1.1) или новее, JDK 17.

1. Склонируйте репозиторий и откройте папку в Android Studio (**File → Open**).
2. Дождитесь синхронизации Gradle (Gradle 8.2, AGP 8.2.2).
3. Запустите конфигурацию `app` на эмуляторе (API 29+) или устройстве.

Из командной строки:

```bash
./gradlew :app:assembleDebug
```

APK появится в `app/build/outputs/apk/debug/`.

> **Важно для Termux:** запускайте сборку только через `./gradlew` (wrapper Gradle 8.2).
> Системный `gradle` из пакета Termux имеет версию 9.x и несовместим с AGP 8.2 —
> будет ошибка «Cannot mutate the dependencies of configuration ...».
> Если `./gradlew` не запускается, сделайте `chmod +x gradlew`.

## Структура проекта

```
app/src/main/java/com/weather/app/
├── MainActivity.kt              # Activity, навигация между экранами
├── data/
│   ├── api/
│   │   ├── WeatherApi.kt        # Retrofit-интерфейсы GeoApi и ForecastApi
│   │   └── RetrofitClient.kt    # Клиенты Retrofit для Open-Meteo
│   ├── model/
│   │   ├── Models.kt            # DTO Open-Meteo, модели экрана, UiState
│   │   └── WeatherCodeMapper.kt # WMO-коды → описания и иконки
│   └── WeatherRepository.kt     # Загрузка и маппинг данных
├── ui/
│   ├── AppViewModel.kt          # Состояние погоды, поиск, сохранение города
│   ├── components/
│   │   ├── LiquidGlass.kt       # Жидкое стекло: RenderEffect-блюр, тинт, блик
│   │   └── WeatherIcon.kt       # Иконки погодных условий
│   ├── screens/
│   │   ├── WeatherScreen.kt     # Главный экран: сейчас / по часам / 7 дней
│   │   └── SearchScreen.kt      # Поиск города с debounce
│   └── theme/
│       ├── Color.kt             # Светлая и тёмная схемы Material 3
│       ├── Theme.kt             # Тема + динамические цвета Android 12+
│       └── Type.kt              # Типографика
└── util/
    └── Formatters.kt            # Даты, температура, давление (мм рт. ст.)
```

## API

- Прогноз: `https://api.open-meteo.com/v1/forecast` (текущая погода, 24 часа, 7 дней)
- Геокодинг: `https://geocoding-api.open-meteo.com/v1/search` (поиск городов)

Ключи API не требуются. Город по умолчанию — Москва; выбирается через экран поиска.
