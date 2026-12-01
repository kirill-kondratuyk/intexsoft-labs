package com.fioservice.fio_service.pojos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponsePojo {
    private String original;
    private String normalized;
    private String lastName;
    private String firstName;
    private String patronymic;
    private Integer wordCount;
}
