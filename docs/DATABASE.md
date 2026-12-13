# База данных

Файл: `/data/data/com.balanrit/databases/balanrit.db`, версия 1, SQLiteOpenHelper.

## habits

| Поле | Тип | Описание |
|------|-----|----------|
| id | INTEGER PK AUTOINCREMENT | идентификатор |
| name | TEXT NOT NULL | название привычки |
| icon | TEXT NOT NULL | ключ иконки (`fitness`, `water`, …) |
| color | INTEGER NOT NULL | ARGB-цвет |
| time_minutes | INTEGER NULL | время напоминания в минутах от 00:00 |
| days_mask | INTEGER NOT NULL | битовая маска дней: бит 0 — понедельник … бит 6 — воскресенье |
| created_at | INTEGER NOT NULL | время создания (millis) |

## habit_logs

| Поле | Тип | Описание |
|------|-----|----------|
| habit_id | INTEGER NOT NULL | FK → habits.id, ON DELETE CASCADE |
| day | TEXT NOT NULL | дата `YYYY-MM-DD` |
| PK | (habit_id, day) | одна отметка на привычку в день |

Индекс `idx_logs_day` ускоряет выборку за период.

## water

| Поле | Тип | Описание |
|------|-----|----------|
| day | TEXT PRIMARY KEY | дата `YYYY-MM-DD` |
| ml | INTEGER NOT NULL | выпито миллилитров |

## Примеры запросов

```sql
-- выполнение за сегодня
SELECT h.name FROM habits h
JOIN habit_logs l ON l.habit_id = h.id
WHERE l.day = '2026-12-14';

-- вода за неделю
SELECT SUM(ml) FROM water WHERE day BETWEEN '2026-12-08' AND '2026-12-14';
```

## Миграции

Версия 1. При добавлении полей — `onUpgrade` с `ALTER TABLE` и повышением `VERSION`.
Отметки и вода удаляются каскадом вместе с привычкой.
