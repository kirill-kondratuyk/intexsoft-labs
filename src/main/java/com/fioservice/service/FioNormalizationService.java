package com.fioservice.service;

import com.fioservice.dto.NormalizeResponseDto;
import com.fioservice.exception.FioNormalizationException;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class FioNormalizationService {

    private static final Pattern MULTI_SPACES = Pattern.compile("\\s+");
    private static final int EXPECTED_WORDS = 3;

    public NormalizeResponseDto normalize(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new FioNormalizationException(
                    "Field 'fullName' must not be empty");
        }

        String collapsed = MULTI_SPACES.matcher(fullName.trim()).replaceAll(" ");
        String[] words = collapsed.split(" ");

        if (words.length != EXPECTED_WORDS) {
            throw new FioNormalizationException(String.format(
                    "Invalid FIO format: expected exactly %d words (LastName FirstName Patronymic), but got %d",
                    EXPECTED_WORDS, words.length));
        }

        String lastName = capitalize(words[0]);
        String firstName = capitalize(words[1]);
        String patronymic = capitalize(words[2]);

        String normalized = String.join(" ", lastName, firstName, patronymic);

        return new NormalizeResponseDto(
                fullName,
                normalized,
                lastName,
                firstName,
                patronymic,
                EXPECTED_WORDS
        );
    }

    private String capitalize(String word) {
        if (word.isEmpty()) {
            return word;
        }
        String lower = word.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
