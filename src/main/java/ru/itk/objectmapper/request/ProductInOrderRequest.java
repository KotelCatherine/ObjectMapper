package ru.itk.objectmapper.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Schema(description = "Запрос на добавление продуктов в заказ")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductInOrderRequest {

    @Schema(description = "Идентификатор продукта")
    @JsonProperty("productId")
    private UUID productId;

    @Schema(description = "Количество продуката")
    @JsonProperty("quantityProduct")
    @PositiveOrZero
    private Integer quantityProduct;

}
