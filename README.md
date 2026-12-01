# Задача 16: Фитнес-таймер тренировок

**Студент:** Кондратюк К.И

## Постановка задачи (Вариант 16)

Фитнес-таймер тренировок. REST-сервис для учета тренировок:

* Сущность `WorkoutSession` (id, startTime, endTime, totalDurationSeconds) и `Exercise` (id, name, durationSeconds, session\_id).
* Связь OneToMany: у сессии много упражнений.
* Эндпоинты:

  * `POST /api/v1/sessions` — создать новую сессию тренировки (сохраняет startTime).
  * `POST /api/v1/sessions/{id}/exercises` — добавить упражнение к сессии (name, duration).
  * `GET /api/v1/sessions/{id}` — получить сессию с упражнениями и общим временем (вычисляется на лету или при завершении).
  * `PATCH /api/v1/sessions/{id}/finish` — завершить сессию (установить endTime).

## Стек

Java 17, Spring Boot, Maven, PostgreSQL, Docker, Docker Compose.

## Структура проекта

```
.
├── Dockerfile          # multi-stage сборка (maven -> jre)
├── compose.yaml        # сервисы app + db
├── .env.example        # пример переменных окружения
├── pom.xml
└── src/main/java/com/fitness/timer
    ├── domain          # WorkoutSession, Exercise
    ├── repository      # JPA репозитории
    ├── service         # WorkoutService
    ├── controller      # WorkoutController, GlobalExceptionHandler
    └── dto             # запросы / ответы
```

## Запуск

Скопируйте `.env.example` в `.env` при необходимости и измените значения.

```bash
docker compose up --build -d
```

Проверка статуса контейнеров:

```bash
docker compose ps
```

Просмотр логов приложения:

```bash
docker compose logs -f app
```

Остановка:

```bash
docker compose down
```

Данные PostgreSQL сохраняются в именованном volume `fitness\_data`.

## Проверка (curl)

Создать сессию тренировки:

```bash
curl -X POST http://localhost:8080/api/v1/sessions
```

Ответ (пример):

```json
{"id":1,"startTime":"2026-12-01T10:00:00Z","endTime":null,"totalDurationSeconds":0,"exercises":\[]}
```

Добавить упражнение к сессии:

```bash
curl -X POST http://localhost:8080/api/v1/sessions/1/exercises \\
  -H "Content-Type: application/json" \\
  -d '{"name": "Приседания", "durationSeconds": 60}'
```

Получить сессию с упражнениями и общим временем:

```bash
curl http://localhost:8080/api/v1/sessions/1
```

Завершить сессию:

```bash
curl -X PATCH http://localhost:8080/api/v1/sessions/1/finish
```

## Переменные окружения

|Переменная|Назначение|Значение по умолчанию|
|-|-|-|
|`POSTGRES\_DB`|Имя базы данных|`fitness`|
|`POSTGRES\_USER`|Пользователь БД|`fitness`|
|`POSTGRES\_PASSWORD`|Пароль БД|`fitness`|
|`SPRING\_DATASOURCE\_URL`|JDBC URL|`jdbc:postgresql://db:5432/fitness`|
|`SPRING\_DATASOURCE\_USERNAME`|Пользователь для приложения|`fitness`|
|`SPRING\_DATASOURCE\_PASSWORD`|Пароль для приложения|`fitness`|



