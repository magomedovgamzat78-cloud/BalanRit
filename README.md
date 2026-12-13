# BalanRit

Трекер привычек и воды для Android. Отмечаешь зарядку, витамины и стакан воды, получаешь напоминания и видишь, как идут дела за неделю и месяц. Норма воды считается по весу, а не фиксированные «2 литра».

Kotlin, Jetpack Compose, Material 3, SQLite, AlarmManager.

## Что умеет

- Отметки привычек на сегодня и серия дней подряд.
- Вода: стаканы по 250 мл, процент от нормы, пересчёт по весу.
- Расписание напоминаний с выбором дней и времени.
- Уведомления приходят при закрытом приложении, с кнопками «Выполнено» и «Отложить 15 мин».
- Статистика за 7 дней, календарь-теплокарта за месяц.
- Профиль: фото из галереи, вес, рост, ИМТ и норма воды.
- Светлая и тёмная темы, адаптив под планшет, анимации Material 3.

## Экраны

| Экран | Файл |
|---|---|
| Онбординг | `ui/screens/OnboardingScreen.kt` |
| Сегодня | `ui/screens/TodayScreen.kt` |
| Привычки | `ui/screens/HabitsScreen.kt` |
| Редактирование привычки | `ui/screens/HabitEditScreen.kt` |
| Напоминания | `ui/screens/RemindersScreen.kt` |
| Статистика | `ui/screens/StatsScreen.kt` |
| История | `ui/screens/HistoryScreen.kt` |
| Настройки | `ui/screens/SettingsScreen.kt` |
| Профиль здоровья | `ui/screens/ProfileScreen.kt` |


## Структура

```
ui/            Compose-экраны и компоненты
viewmodel/     состояние экранов, вызовы репозитория
data/          SQLite, настройки, модели
logic/         статистика, здоровье, валидация
notifications/ AlarmManager и приёмники
```

Экран не ходит в базу напрямую: ViewModel вызывает `HabitRepository`, расчёты лежат в `logic` и покрыты тестами. Зависимости собираются в `BalanRitApp`.

### База

```
habits(id, name, icon, color, time_minutes, days_mask, created_at)
habit_logs(habit_id, day, primary key(habit_id, day))
water(day primary key, ml)
```

`habit_logs` ссылается на `habits` с каскадным удалением. Настройки (имя, вес, рост, цель воды, тема, фото) хранятся в SharedPreferences.

## Напоминания

`ReminderScheduler` ставит точный alarm на ближайший выбранный день. `ReminderReceiver` показывает уведомление и планирует следующее, `BootReceiver` восстанавливает расписание после перезагрузки. В тихие часы уведомления не показываются.

## Тесты

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

Юнит-тесты проверяют проценты, серии, норму воды, ИМТ и валидацию. Инструментальный тест создаёт привычку, ставит отметку и проверяет воду в отдельной тестовой базе.

## Сборка

```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

Готовый APK: `app/build/outputs/apk/release/app-release.apk` или `BalanRit-1.0.apk` в корне.

## Планы

- Аккаунт и синхронизация между устройствами.
- Push-уведомления вместо локальных.
- Виджет на главный экран.
