package com.fioservice.dto;

public record NormalizeResponseDto(
        String original,
        String normalized,
        String lastName,
        String firstName,
        String patronymic,
        int wordCount
) {
}
