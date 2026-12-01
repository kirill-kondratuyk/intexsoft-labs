!\[CI/CD — FIO Normalizer](https://github.com/kirill-kondratuyk/intexsoft-labs/actions/workflows/ci-cd.yml/badge.svg?branch=main)

# Задача 16: Нормализатор ФИО

**Студент:** Кондратюк Кирилл Иванович

**Стек:** Java 17, Spring Boot 3, Maven, JUnit 5, REST Assured, GitHub Actions.

\---

## Постановка задачи (Вариант 16, из методички)

> \*\*Нормализатор ФИО.\*\* Реализовать REST-сервис, который принимает строку с фамилией,
> именем и отчеством в произвольном формате (лишние пробелы, любой регистр) и возвращает
> нормализованное написание: «Фамилия Имя Отчество» (по одной заглавной букве в начале
> каждого слова, одиночные пробелы между словами). Сервис обязан проверять, что входная
> строка содержит ровно три слова; в противном случае возвращать `HTTP 400` с понятным
> сообщением об ошибке. Требуется покрыть сервис API-тестами (REST Assured + JUnit 5),
> включая валидацию структуры ответа по JSON Schema, и настроить CI/CD пайплайн
> GitHub Actions со стадиями «тесты → деплой документации/артефакта».

\---

## Описание решения

### Эндпоинт

```
POST /api/v1/names/normalize
Content-Type: application/json

{ "fullName": "  иванов    иван ИВАНОВИЧ  " }
```

Успешный ответ (`200 OK`):

```json
{
  "original": "  иванов    иван ИВАНОВИЧ  ",
  "normalized": "Иванов Иван Иванович",
  "lastName": "Иванов",
  "firstName": "Иван",
  "patronymic": "Иванович",
  "wordCount": 3
}
```

Ошибка (`400 Bad Request`), например при двух словах:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid FIO format: expected exactly 3 words (LastName FirstName Patronymic), but got 2",
  "timestamp": "2026-12-01T12:00:00Z"
}
```

### Правила нормализации

1. **Пробелы:** `trim()` + сворачивание последовательностей пробельных символов в один.
2. **Валидация:** ровно три слова (Фамилия, Имя, Отчество). При другом количестве —
кастомное исключение `FioNormalizationException`, которое глобальным обработчиком
превращается в `HTTP 400` с человекочитаемым сообщением.
3. **Капитализация:** первая буква каждого слова — заглавная, остальные — строчные
(Unicode-safe: корректно работает и с кириллицей, и с латиницей).

### Структура проекта

```
src/main/java/com/fioservice/
 ├── FioServiceApplication.java      — точка входа Spring Boot
 ├── controller/FioController.java   — POST /api/v1/names/normalize
 ├── service/FioNormalizationService.java — бизнес-логика
 ├── dto/NormalizeRequestDto.java    — record запроса (+ @NotBlank)
 ├── dto/NormalizeResponseDto.java   — record ответа
 └── exception/                      — кастомное исключение + @RestControllerAdvice

src/test/java/com/fioservice/fio\_service/
 ├── api/FioApi.java                 — методы для RestAssured-запросов
 ├── config/RestConfig.java          — baseURI / порт / basePath
 ├── config/Specs.java               — Request/ResponseSpecification
 ├── fixtures/FioFixture.java        — генерация тестовых данных
 ├── pojos/RequestPojo.java          — POJO запроса (Lombok)
 ├── pojos/ResponsePojo.java         — POJO ответа (Lombok)
 ├── test/BaseTest.java              — @SpringBootTest(RANDOM\_PORT) + инициализация RA
 ├── test/FioControllerTest.java     — API-тесты (JUnit 5 + REST Assured)
 └── util/TestData.java              — константы и ожидаемые значения

src/test/resources/schemas/
 └── fio-response.json               — JSON Schema (draft-07) успешного ответа
```

\---

## Как устроен CI/CD

Пайплайн описан в [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml)
и запускается при `push` в ветку `lab-06-cicd` и при Pull Request в `main`.

|Стадия|Job|Когда выполняется|Что делает|
|-|-|-|-|
|1. Test|`test`|Всегда (push/PR)|Устанавливает JDK 17 (Temurin), кэширует Maven, запускает `mvn clean test`, загружает отчёты Surefire артефактом `test-reports`.|
|2. Deploy|`deploy`|Только `push` в `main` и только если job `test` прошёл успешно (`needs: test`)|Генерирует HTML-страницу с описанием правил нормализации ФИО и публикует её как Actions Artifact **`fio-api-docs`** (имитация выкладки документации).|
|2′. Deploy (preview)|`deploy-preview`|`push` в `lab-06-cicd`|Имитация/пропуск деплоя: печатает сообщение о том, что реальный деплой выполняется только в `main`.|

Схема:

```
push/PR ──► \[test: mvn clean test] ──► (успех?) ──► \[deploy: docs artifact fio-api-docs]  (только main)
                                            └────► \[deploy-preview: skip]                  (lab-06-cicd)
```

\---

## Как запустить тесты локально

Требования: JDK 17+, Maven 3.8+.

```bash
mvn clean test
```

Все интеграционные тесты поднимают приложение на случайном порту
(`@SpringBootTest(webEnvironment = RANDOM\_PORT)`), поэтому ничего заранее
запускать не нужно. Отчёты появятся в `target/surefire-reports/`.

Запуск самого сервиса вручную:

```bash
mvn spring-boot:run
curl -X POST http://localhost:8080/api/v1/names/normalize \\
     -H "Content-Type: application/json" \\
     -d '{"fullName": "  иванов    иван ИВАНОВИЧ  "}'
```

