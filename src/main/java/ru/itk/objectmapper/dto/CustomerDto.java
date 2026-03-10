package ru.itk.objectmapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Schema(description = "Данные о покупателе")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDto {

    @Schema(description = "Идентификатор покупателя")
    @JsonProperty("customerId")
    private UUID customerId;

    @Schema(description = "Имя покупателя")
    @JsonProperty("firstName")
    private String firstName;

    @Schema(description = "Фамилия покупателя")
    @JsonProperty("lastName")
    private String lastName;

    @Schema(description = "E-mail покупателя")
    @JsonProperty("email")
    private String email;

    @Schema(description = "Номер телефона покупателя")
    @JsonProperty("contactNumber")
    private String contactNumber;

}
