package ru.itk.objectmapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Данные о продуктах")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {

    @Schema(description = "Идентификатор продукта")
    @JsonProperty("productId")
    private UUID productId;

    @Schema(description = "Название продукта")
    @JsonProperty("name")
    private String name;

    @Schema(description = "Описание продукта")
    @JsonProperty("description")
    private String description;

    @Schema(description = "Цена продукта")
    @JsonProperty("price")
    private BigDecimal price;

    @Schema(description = "Количество на складе")
    @JsonProperty("quantityInStock")
    private Integer quantityInStock;

}
