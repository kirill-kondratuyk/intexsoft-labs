package com.fioservice.fio_service.fixtures;

import com.fioservice.fio_service.pojos.RequestPojo;

public final class FioFixture {

    private FioFixture() {
    }

    public static RequestPojo messyCyrillicRequest() {
        return RequestPojo.builder()
                .fullName("  иванов    иван ИВАНОВИЧ  ")
                .build();
    }

    public static RequestPojo validLatinRequest() {
        return RequestPojo.builder()
                .fullName("dUPONT jEAN pierre")
                .build();
    }

    public static RequestPojo twoWordsRequest() {
        return RequestPojo.builder()
                .fullName("иванов иван")
                .build();
    }

    public static RequestPojo fourWordsRequest() {
        return RequestPojo.builder()
                .fullName("иванов иван иванович младший")
                .build();
    }

    public static RequestPojo oneWordRequest() {
        return RequestPojo.builder()
                .fullName("иванов")
                .build();
    }

    public static RequestPojo blankRequest() {
        return RequestPojo.builder()
                .fullName("   ")
                .build();
    }

    public static RequestPojo request(String fullName) {
        return RequestPojo.builder()
                .fullName(fullName)
                .build();
    }
}
