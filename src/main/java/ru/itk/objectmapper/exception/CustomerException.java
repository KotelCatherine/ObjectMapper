package ru.itk.objectmapper.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;
import ru.itk.objectmapper.exception.enums.UserErrorCodeEnum;

@EqualsAndHashCode(callSuper=false)
@Data
public class CustomerException extends Exception{

    private String code;
    private String description;
    private HttpStatus httpStatus;

    public CustomerException(UserErrorCodeEnum code) {

        super(code.getDescription());

        this.code = code.getCode();
        this.description = code.getDescription();
        this.httpStatus = code.getHttpStatus();

    }
}
