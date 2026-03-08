package ru.itk.objectmapper.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.itk.objectmapper.exception.enums.JsonDataErrorCodeEnum;
import ru.itk.objectmapper.exception.enums.JsonErrorCodeEnum;
import ru.itk.objectmapper.exception.enums.ProductErrorCodeEnum;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(JsonException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(JsonException exception) {

        log.error("handleInvalidJson -> ", exception);

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrorCode(JsonErrorCodeEnum.INVALID_JSON_FORMAT.getCode());
        errorResponse.setDescription(JsonErrorCodeEnum.INVALID_JSON_FORMAT.getDescription());
        errorResponse.setStatus(JsonErrorCodeEnum.INVALID_JSON_FORMAT.getHttpStatus());

        return  ResponseEntity.status(errorResponse.getStatus()).body(errorResponse);

    }

    @ExceptionHandler(JsonDataException.class)
    public ResponseEntity<ErrorResponse> handleInvalidData(JsonDataException exception) {

        log.error("handleInvalidData -> ", exception);

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrorCode(JsonDataErrorCodeEnum.INVALID_JSON_DATA.getCode());
        errorResponse.setDescription(JsonDataErrorCodeEnum.INVALID_JSON_DATA.getDescription());
        errorResponse.setStatus(JsonDataErrorCodeEnum.INVALID_JSON_DATA.getHttpStatus());

        return  ResponseEntity.status(errorResponse.getStatus()).body(errorResponse);

    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<ErrorResponse> handleException(Exception exception) {

        log.error("handleException -> ", exception);

        ErrorResponse errorResponse = new ErrorResponse(
                ProductErrorCodeEnum.INTERNAL_SERVER_ERROR.getDescription(),
                ProductErrorCodeEnum.INTERNAL_SERVER_ERROR.getCode(),
                ProductErrorCodeEnum.INTERNAL_SERVER_ERROR.getHttpStatus());

        return ResponseEntity.status(errorResponse.getStatus()).body(errorResponse);

    }

}
