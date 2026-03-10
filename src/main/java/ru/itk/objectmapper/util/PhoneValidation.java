package ru.itk.objectmapper.util;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {PhoneValidator.class})
public @interface PhoneValidation {

    String message() default "Невалидный формат номера телефона";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
