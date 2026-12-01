package com.fioservice.controller;

import com.fioservice.dto.NormalizeRequestDto;
import com.fioservice.dto.NormalizeResponseDto;
import com.fioservice.service.FioNormalizationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/names")
public class FioController {

    private final FioNormalizationService service;

    public FioController(FioNormalizationService service) {
        this.service = service;
    }

    @PostMapping("/normalize")
    public ResponseEntity<NormalizeResponseDto> normalize(@Valid @RequestBody NormalizeRequestDto request) {
        NormalizeResponseDto response = service.normalize(request.fullName());
        return ResponseEntity.ok(response);
    }
}
