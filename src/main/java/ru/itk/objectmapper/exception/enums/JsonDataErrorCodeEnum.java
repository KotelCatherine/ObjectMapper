package ru.itk.objectmapper.exception.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum JsonDataErrorCodeEnum {

    INVALID_JSON_DATA("00", "Невалидные данные", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String description;
    private final HttpStatus httpStatus;

}
