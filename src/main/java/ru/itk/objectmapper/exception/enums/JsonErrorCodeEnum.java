package ru.itk.objectmapper.exception.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum JsonErrorCodeEnum {

    INVALID_JSON_FORMAT("00", "Невалидный формат", HttpStatus.BAD_REQUEST),
    ERROR_CONVERTING_TO_JSON("01", "Ошибка при конвертации продукта в JSON", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String description;
    private final HttpStatus httpStatus;

}
