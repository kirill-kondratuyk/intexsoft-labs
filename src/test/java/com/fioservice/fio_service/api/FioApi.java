package com.fioservice.fio_service.api;

import com.fioservice.fio_service.config.Specs;
import com.fioservice.fio_service.pojos.RequestPojo;
import com.fioservice.fio_service.pojos.ResponsePojo;
import com.fioservice.fio_service.util.TestData;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class FioApi {

    public Response normalize(RequestPojo request) {
        return given()
                .spec(Specs.jsonRequestSpec())
                .body(request)
        .when()
                .post(TestData.NORMALIZE_ENDPOINT)
        .then()
                .extract()
                .response();
    }

    public Response normalizeRaw(String rawJsonBody) {
        return given()
                .spec(Specs.jsonRequestSpec())
                .body(rawJsonBody)
        .when()
                .post(TestData.NORMALIZE_ENDPOINT)
        .then()
                .extract()
                .response();
    }

    public ResponsePojo normalizeAndGetPojo(RequestPojo request) {
        return normalize(request).as(ResponsePojo.class);
    }
}
