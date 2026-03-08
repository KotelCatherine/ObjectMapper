package ru.itk.objectmapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.itk.objectmapper.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Schema(description = "Данные о заказе")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto {

    @Schema(description = "Идентификатор заказа")
    @JsonProperty("orderId")
    private UUID orderId;

    @Schema(description = "Покупатель")
    @JsonProperty("customer")
    private CustomerDto customer;

    @Schema(description = "Список продуктов")
    @JsonProperty("products")
    private List<ProductDto> products;

    @Schema(description = "Дата заказа")
    @JsonProperty("orderDate")
    private LocalDateTime orderDate;

    @Schema(description = "Адрес доставки")
    @JsonProperty("shippingAddress")
    private String shippingAddress;

    @Schema(description = "Итоговая цена")
    @JsonProperty("totalPrice")
    private BigDecimal totalPrice;

    @Schema(description = "Статус заказа")
    @JsonProperty("orderStatus")
    private OrderStatus orderStatus;

}
