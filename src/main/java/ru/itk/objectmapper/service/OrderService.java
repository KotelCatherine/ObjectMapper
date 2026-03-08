package ru.itk.objectmapper.service;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itk.objectmapper.dto.OrderDto;
import ru.itk.objectmapper.enums.OrderStatus;
import ru.itk.objectmapper.exception.*;
import ru.itk.objectmapper.exception.enums.*;
import ru.itk.objectmapper.mapper.OrderMapper;
import ru.itk.objectmapper.model.Customer;
import ru.itk.objectmapper.model.Order;
import ru.itk.objectmapper.model.Product;
import ru.itk.objectmapper.repository.CustomerRepository;
import ru.itk.objectmapper.repository.OrderRepository;
import ru.itk.objectmapper.repository.ProductRepository;
import ru.itk.objectmapper.request.CreateOrderRequest;
import ru.itk.objectmapper.request.ProductInOrderRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    private final ObjectMapper objectMapper;
    private final OrderMapper orderMapper;

    @Transactional(rollbackFor = Exception.class)
    public String createOrder(String jsonOrder) throws CustomerException, JsonException, JsonDataException, ProductException {

        try {

            CreateOrderRequest orderRequest = objectMapper.readValue(jsonOrder, CreateOrderRequest.class);

            Customer customer = customerRepository.findById(orderRequest.getCustomerID())
                    .orElseThrow(() -> new CustomerException(UserErrorCodeEnum.USER_NOT_FOUND_BY_ID));

            List<ProductInOrderRequest> productsRequest = orderRequest.getProducts();
            List<Product> products = new ArrayList<>();
            BigDecimal totalPrice = BigDecimal.ZERO;

            for (ProductInOrderRequest request : productsRequest) {

                Product product = productRepository.findById(request.getProductId())
                        .orElseThrow(() -> new ProductException(ProductErrorCodeEnum.NOT_FOUND_PRODUCT_BY_ID));

                if (product.getQuantityInStock() >= request.getQuantityProduct()) {

                    products.add(product);
                    product.setQuantityInStock(product.getQuantityInStock() - request.getQuantityProduct());

                    productRepository.saveAndFlush(product);

                    totalPrice = totalPrice.add(product.getPrice());

                }

            }

            Order order = new Order();
            order.setCustomer(customer);
            order.setProducts(products);
            order.setTotalPrice(totalPrice);
            order.setShippingAddress(orderRequest.getShippingAddress());
            order.setOrderDate(LocalDateTime.now());
            order.setOrderStatus(OrderStatus.NEW);

            orderRepository.saveAndFlush(order);

            OrderDto orderDto = orderMapper.toOrderDto(order);

            return objectMapper.writeValueAsString(orderDto);

        } catch (JsonParseException exception) {

            log.error("JsonParseException", exception);
            throw new JsonException(JsonErrorCodeEnum.INVALID_JSON_FORMAT);

        } catch (JsonMappingException exception) {

            log.error("JsonMappingException", exception);
            throw new JsonDataException(JsonDataErrorCodeEnum.INVALID_JSON_DATA);

        } catch (JsonProcessingException exception) {

            log.error("JsonProcessingException", exception);
            throw new JsonDataException(JsonDataErrorCodeEnum.INVALID_JSON_DATA);

        }

    }

    public String getOrder(String id) throws OrderException, JsonException {

        try {
            Order order = orderRepository.findById(UUID.fromString(id))
                    .orElseThrow(() -> new OrderException(OrderErrorCodeEnum.NOT_FOUND_ORDER_BY_ID));

            OrderDto orderDto = orderMapper.toOrderDto(order);

            return objectMapper.writeValueAsString(orderDto);
        } catch (JsonProcessingException exception) {

            log.error("JsonProcessingException", exception);
            throw new JsonException(JsonErrorCodeEnum.ERROR_CONVERTING_TO_JSON);

        }

    }
}
