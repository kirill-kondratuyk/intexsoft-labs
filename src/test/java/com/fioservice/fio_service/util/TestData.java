package com.fioservice.fio_service.util;

public final class TestData {

    private TestData() {
    }

    public static final String NORMALIZE_ENDPOINT = "/names/normalize";

    public static final String RESPONSE_SCHEMA_PATH = "schemas/fio-response.json";

    public static final String MESSY_FULL_NAME = "  иванов    иван ИВАНОВИЧ  ";
    public static final String EXPECTED_NORMALIZED = "Иванов Иван Иванович";

    public static final String VALID_LATIN = "  dUPONT jEAN pierre  ";
    public static final String TWO_WORDS_INPUT = "иванов иван";
    public static final String FOUR_WORDS_INPUT = "иванов иван иванович младший";
    public static final String ONE_WORD_INPUT = "иванов";
    public static final String EMPTY_INPUT = "   ";

    public static final String EXPECTED_ERROR_MESSAGE_FRAGMENT = "expected exactly 3 words";
}
