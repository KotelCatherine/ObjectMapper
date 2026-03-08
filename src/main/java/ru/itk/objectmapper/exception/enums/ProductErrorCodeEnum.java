package ru.itk.objectmapper.exception.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum ProductErrorCodeEnum {

    INTERNAL_SERVER_ERROR("00", "Ошибка сервиса управления данными", HttpStatus.INTERNAL_SERVER_ERROR),
    NOT_FOUND_PRODUCT_BY_ID("01", "Продукт не найден", HttpStatus.NOT_FOUND);

    private final String code;
    private final String description;
    private final HttpStatus httpStatus;


}
