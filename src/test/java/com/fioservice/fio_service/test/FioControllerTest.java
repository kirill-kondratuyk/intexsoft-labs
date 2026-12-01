package com.fioservice.fio_service.test;

import com.fioservice.fio_service.config.Specs;
import com.fioservice.fio_service.fixtures.FioFixture;
import com.fioservice.fio_service.pojos.ResponsePojo;
import com.fioservice.fio_service.util.TestData;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("FIO Controller: POST /api/v1/names/normalize")
class FioControllerTest extends BaseTest {

    @Test
    @DisplayName("TC01: Успешная нормализация — убирает лишние пробелы и капитализирует ФИО")
    void shouldNormalizeMessyCyrillicFullName() {
        Response response = fioApi.normalize(FioFixture.messyCyrillicRequest());

        response.then()
                .spec(Specs.successResponseSpec())
                .body("normalized", equalTo(TestData.EXPECTED_NORMALIZED))
                .body("lastName", equalTo("Иванов"))
                .body("firstName", equalTo("Иван"))
                .body("patronymic", equalTo("Иванович"))
                .body("wordCount", equalTo(3));

        ResponsePojo dto = response.as(ResponsePojo.class);
        assertNotNull(dto.getNormalized());
        assertEquals("Иванов Иван Иванович", dto.getNormalized());
    }

    @Test
    @DisplayName("TC02: Успешная нормализация латиницы — формат 'Фамилия Имя Отчество'")
    void shouldCapitalizeEachWordProperly() {
        fioApi.normalize(FioFixture.validLatinRequest())
                .then()
                .spec(Specs.successResponseSpec())
                .body("normalized", matchesPattern("^[A-Z][a-z]* [A-Z][a-z]* [A-Z][a-z]*$"))
                .body("lastName", equalTo("Dupont"))
                .body("firstName", equalTo("Jean"))
                .body("patronymic", equalTo("Pierre"));
    }

    @Test
    @DisplayName("TC03: Ошибка — передано 2 слова, ожидаем HTTP 400 и понятное сообщение")
    void shouldReturnBadRequestWhenTwoWordsProvided() {
        fioApi.normalize(FioFixture.twoWordsRequest())
                .then()
                .spec(Specs.badRequestResponseSpec())
                .body("status", equalTo(400))
                .body("message", containsString(TestData.EXPECTED_ERROR_MESSAGE_FRAGMENT))
                .body("message", containsString("but got 2"));
    }

    @Test
    @DisplayName("TC04: Ошибка — передано 4 слова, ожидаем HTTP 400")
    void shouldReturnBadRequestWhenFourWordsProvided() {
        fioApi.normalize(FioFixture.fourWordsRequest())
                .then()
                .spec(Specs.badRequestResponseSpec())
                .body("message", containsString("but got 4"));
    }

    @Test
    @DisplayName("TC05: Ошибка — пустая строка fullName, ожидаем HTTP 400")
    void shouldReturnBadRequestWhenFullNameBlank() {
        fioApi.normalize(FioFixture.blankRequest())
                .then()
                .spec(Specs.badRequestResponseSpec())
                .body("status", equalTo(400));
    }

    @Test
    @DisplayName("TC06: Валидация структуры успешного ответа по JSON Schema fio-response.json")
    void shouldMatchResponseJsonSchema() {
        given()
                .spec(Specs.jsonRequestSpec())
                .body(FioFixture.messyCyrillicRequest())
        .when()
                .post(TestData.NORMALIZE_ENDPOINT)
        .then()
                .statusCode(200)
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(TestData.RESPONSE_SCHEMA_PATH));
    }

    @Test
    @DisplayName("TC07: Валидация структуры ответа по JSON Schema из файла (альтернативный способ)")
    void shouldMatchResponseJsonSchemaFromFile() {
        File schemaFile = new File("src/test/resources/" + TestData.RESPONSE_SCHEMA_PATH);

        given()
                .spec(Specs.jsonRequestSpec())
                .body(FioFixture.validLatinRequest())
        .when()
                .post(TestData.NORMALIZE_ENDPOINT)
        .then()
                .statusCode(200)
                .body(JsonSchemaValidator.matchesJsonSchema(schemaFile));
    }

    @Test
    @DisplayName("TC08: Невалидный JSON в теле запроса — ожидаем HTTP 400")
    void shouldReturnBadRequestForMalformedJson() {
        fioApi.normalizeRaw("{ this is not valid json ")
                .then()
                .statusCode(400)
                .body("message", containsString("Malformed JSON"));
    }
}
