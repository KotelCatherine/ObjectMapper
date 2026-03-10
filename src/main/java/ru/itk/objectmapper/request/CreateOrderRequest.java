package ru.itk.objectmapper.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Schema(description = "Запрос на создание нового заказа")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderRequest {

    @Schema(description = "Идентификатор покупателя")
    @JsonProperty("customerId")
    private UUID customerID;

    @Schema(description = "Список продуктов")
    @JsonProperty("products")
    private List<ProductInOrderRequest> products;

    @Schema(description = "Адрес доставки")
    @JsonProperty("shippingAddress")
    private String shippingAddress;

}
