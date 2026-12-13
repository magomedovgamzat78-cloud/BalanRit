# Архитектура BalanRit

## Слои

| Слой | Пакет | Ответственность |
|------|-------|-----------------|
| UI | `ui/` | Compose-экраны, компоненты, тема, иконки привычек, аватар |
| Presentation | `viewmodel/` | `StateFlow`-состояния, обработка действий, вызовы репозитория |
| Domain | `logic/` | Чистые функции: `Stats`, `Health`, `Validation` |
| Data | `data/` | `HabitRepository`, `DbHelper` (SQLite), `Prefs` (SharedPreferences), модели |
| Infrastructure | `notifications/` | `ReminderScheduler`, приёмники, каналы |

Зависимости направлены сверху вниз: экран → ViewModel → репозиторий → SQLite.
`logic` не зависит от Android и полностью покрывается JUnit-тестами.

## Поток данных

1. Экран подписан на `StateFlow` ViewModel через `collectAsStateWithLifecycle`.
2. Пользователь нажимает «+ Стакан» → `TodayViewModel.addWater(250)`.
3. ViewModel вызывает `HabitRepository`, тот выполняет SQL в `Dispatchers.IO`.
4. ViewModel обновляет состояние, UI перерисовывается анимацией.

## Уведомления

```
HabitEditViewModel.save()
      │
      ├─ HabitRepository.save()      → SQLite
      └─ ReminderScheduler.schedule() → AlarmManager (точный alarm)
                                              │
                                    ReminderReceiver
                                      ├─ Notifications.show() (канал + действия)
                                      └─ schedule(next)
```

Действия уведомления обрабатывает `ReminderActionReceiver`: «Выполнено» пишет отметку в БД,
«Отложить» ставит новый alarm через 15 минут.

## Решения

- **SQLite без Room** — меньше зависимостей и kapt/ksp, проще собрать на чистой машине;
  схема описана явно в `DbHelper`.
- **Один репозиторий** — единая точка доступа к привычкам, отметкам, воде и настройкам.
- **Ручной DI** — `BalanRitApp` создаёт репозиторий и планировщик; ViewModel получает их из Application.
- **Material 3 + собственные токены** — светлая и тёмная схемы, аккуратные отступы и формы.
