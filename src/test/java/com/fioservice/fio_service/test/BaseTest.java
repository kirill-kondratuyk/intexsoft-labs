package com.fioservice.fio_service.test;

import com.fioservice.fio_service.api.FioApi;
import com.fioservice.fio_service.config.RestConfig;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class BaseTest {

    @LocalServerPort
    protected int port;

    protected FioApi fioApi;

    @BeforeEach
    void initRestAssured() {
        RestConfig.configure(RestConfig.DEFAULT_BASE_URI, port);
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        fioApi = new FioApi();
    }
}
