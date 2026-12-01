package com.fioservice.dto;

import jakarta.validation.constraints.NotBlank;

public record NormalizeRequestDto(
        @NotBlank(message = "Field 'fullName' must not be blank")
        String fullName
) {
}
