package ru.itk.objectmapper.exception.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum OrderErrorCodeEnum {

    NOT_FOUND_ORDER_BY_ID("00", "Заказ не найден", HttpStatus.NOT_FOUND);

    private final String code;
    private final String description;
    private final HttpStatus httpStatus;

}
