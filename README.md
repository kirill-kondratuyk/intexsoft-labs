# Лабораторная работа 1 — «Телефонная книга» (Вариант 16)

**Студент:** Кондратюк Кирилл
**Стек:** Java 17, Spring Boot 3.2, Spring Data JPA, Spring JDBC, PostgreSQL 16, Docker Compose

---

## 1. Постановка задачи

Реализовать **одну и ту же задачу — ведение телефонной книги — в двух стилях
программирования** в рамках одного приложения:

1. **Структурный (процедурный) стиль** — без ООП-абстракций с инкапсуляцией:
   набор функций, работающих с данными и базой через `JdbcTemplate`.
2. **ООП-стиль** — полноценные классы с инкапсуляцией: сущность, репозиторий,
   сервис, контроллер.

Оба подхода доступны через REST API и сохраняют данные в **PostgreSQL**.

### Функциональные требования
| Операция | Структурный API | ООП API |
|---|---|---|
| Добавить контакт | `POST /api/structural/contacts` | `POST /api/oop/contacts` |
| Удалить контакт | `DELETE /api/structural/contacts/{id}` | `DELETE /api/oop/contacts/{id}` |
| Поиск по имени | `GET /api/structural/contacts?name=...` | `GET /api/oop/contacts?name=...` |
| Поиск по фрагменту телефона | `GET /api/structural/contacts?phoneFragment=...` | `GET /api/oop/contacts?phoneFragment=...` |
| Список по алфавиту | `GET /api/structural/contacts` | `GET /api/oop/contacts` |

### Ограничение
Телефон строго в **белорусском формате**: `+375XXXXXXXXX`
(префикс `+375` + ровно 9 цифр, всего 12 символов).
При неверном формате сервер отвечает **HTTP 400** с описанием ошибки.

---

## 2. Как реализованы два подхода

### 2.1. Пакет `structural` (структурный стиль)

* `StructuralPhoneBookService` — **финальный класс-набор статических функций**
  (экземпляров не бывает, приватный конструктор). Функции принимают простые
  данные (`String`, `Map`) и `JdbcTemplate`:
  * `isValidBelarusPhone(phone)` — проверка регулярным выражением `^\+375\d{9}$`;
  * `validateContactForm(...)` — возвращает текст ошибки или `null`;
  * `addContact(jdbc, name, surname, patronymic, phone)` — `INSERT ... RETURNING id`;
  * `deleteContact(jdbc, id)`, `findByName(jdbc, name)`,
    `findByPhoneFragment(jdbc, fragment)`, `listAllSortedByName(jdbc)` —
    «сырые» SQL-запросы через `JdbcTemplate.queryForList/update`.
* `StructuralContactController` — тонкая обёртка над HTTP: разбирает запрос и
  вызывает соответствующую функцию. Сортировка по алфавиту выполняется SQL
  (`ORDER BY name ASC`), состояние в памяти отсутствует.
* Таблица `structural_contacts` создаётся скриптом `src/main/resources/schema.sql`.

### 2.2. Пакет `oop` (объектно-ориентированный стиль)

* `Contact` — JPA-**сущность** с инкапсулированными приватными полями
  (`id, name, surname, patronymic, phone`) и геттерами/сеттерами.
* `ContactRepository` — интерфейс Spring Data JPA (`JpaRepository<Contact, Long>`)
  с производными запросами `findByNameContainingIgnoreCase...`,
  `findByPhoneContains...`, `findAllByOrderBySurnameAscNameAsc`.
* `ContactService` — **сервис с приватным состоянием** (репозиторий и
  `Pattern` валидации скрыты внутри) и методами экземпляра. Вся бизнес-логика,
  включая проверку белорусских номеров (приватный метод `validatePhone`,
  бросает `InvalidPhoneException`), инкапсулирована здесь — контроллер ничего
  не знает ни о формате телефона, ни о способе хранения.
* `OopContactController` — только маршрутизация HTTP → вызов сервиса;
  `@ExceptionHandler` превращает доменные исключения в HTTP 400/404.
* Таблица `oop_contacts` управляется Hibernate (`ddl-auto=update`).

---

## 3. Инфраструктура (Docker)

* **Dockerfile** — multi-stage: сборка `maven:3.9-eclipse-temurin-17`,
  запуск на лёгком `eclipse-temurin:17-jre-alpine`. Один образ на всё приложение
  (оба стиля живут в одном JVM-процессе).
* **docker-compose.yml** — два сервиса в сети `phonebook-net`:
  * `db` — `postgres:16-alpine` с healthcheck и persistent-volume `phonebook-data`;
  * `app` — приложение на порту **8080**, стартует после готовности БД
    (`depends_on: condition: service_healthy`).

## 4. Запуск

```bash
docker compose up --build
```

Приложение будет доступно на `http://localhost:8080`.
Остановка и очистка: `docker compose down` (данные останутся в volume;
`docker compose down -v` — удалить и данные).

## 5. Примеры запросов (curl)

### Структурный API

```bash
# Добавить контакт (корректный белорусский номер) -> HTTP 201
curl -X POST http://localhost:8080/api/structural/contacts \
  -H 'Content-Type: application/json' \
  -d '{"name":"Ivan","surname":"Ivanov","patronymic":"Ivanovich","phone":"+375291234567"}'

# Добавить контакт с НЕверным номером -> HTTP 400
curl -X POST http://localhost:8080/api/structural/contacts \
  -H 'Content-Type: application/json' \
  -d '{"name":"Pyotr","surname":"Petrov","phone":"+79111111111"}'
# {"error":"Phone must match Belarusian format +375XXXXXXXXX (12 digits total)"}

# Поиск по имени
curl "http://localhost:8080/api/structural/contacts?name=iva"

# Поиск по фрагменту телефона
curl "http://localhost:8080/api/structural/contacts?phoneFragment=2912345"

# Список по алфавиту
curl http://localhost:8080/api/structural/contacts

# Удалить контакт
curl -X DELETE http://localhost:8080/api/structural/contacts/1
```

### ООП API

```bash
# Добавить контакт (корректный номер) -> HTTP 201
curl -X POST http://localhost:8080/api/oop/contacts \
  -H 'Content-Type: application/json' \
  -d '{"name":"Anna","surname":"Petrova","patronymic":"Sergeevna","phone":"+375336543210"}'

# Добавить контакт с НЕверным номером -> HTTP 400
curl -X POST http://localhost:8080/api/oop/contacts \
  -H 'Content-Type: application/json' \
  -d '{"name":"Maria","surname":"Sidorova","phone":"37529123456"}'
# {"error":"Phone '37529123456' must match Belarusian format +375XXXXXXXXX (12 digits total)"}

# Поиск по имени
curl "http://localhost:8080/api/oop/contacts?name=ann"

# Поиск по фрагменту телефона
curl "http://localhost:8080/api/oop/contacts?phoneFragment=6543"

# Список по алфавиту
curl http://localhost:8080/api/oop/contacts

# Удалить контакт
curl -X DELETE http://localhost:8080/api/oop/contacts/1
```

## 6. Сборка без Docker (локально)

Нужны JDK 17+, Maven и локальный PostgreSQL с БД `phonebook`
(`DB_URL` / `DB_USER` / `DB_PASSWORD` — переменные окружения):

```bash
mvn clean package
java -jar target/phonebook-1.0.0.jar
```
