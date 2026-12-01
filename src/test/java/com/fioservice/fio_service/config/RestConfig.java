package com.fioservice.fio_service.config;

import io.restassured.RestAssured;

public final class RestConfig {

    public static final String DEFAULT_BASE_URI = "http://localhost";
    public static final int DEFAULT_PORT = 8080;
    public static final String BASE_PATH = "/api/v1";

    private RestConfig() {
    }

    public static void configure(String baseUri, int port) {
        RestAssured.baseURI = (baseUri != null && !baseUri.isBlank()) ? baseUri : DEFAULT_BASE_URI;
        RestAssured.port = port > 0 ? port : DEFAULT_PORT;
        RestAssured.basePath = BASE_PATH;
    }

    public static void reset() {
        RestAssured.reset();
    }
}
