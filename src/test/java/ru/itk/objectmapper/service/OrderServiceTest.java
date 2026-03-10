package ru.itk.objectmapper.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itk.objectmapper.dto.CustomerDto;
import ru.itk.objectmapper.dto.OrderDto;
import ru.itk.objectmapper.dto.ProductDto;
import ru.itk.objectmapper.enums.OrderStatus;
import ru.itk.objectmapper.exception.*;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;


    @Test
    @DisplayName("Создание заказа с валидными данными")
    void createOrder_whenValidRequest_thenCreate() throws Exception {

        ObjectMapper realMapper = new ObjectMapper();
        Customer customer = createCustomer();
        CustomerDto customerDto = createCustomerDto(customer);


        Product product1 = createProduct("ProductName1", "ProductDescription1",BigDecimal.valueOf(100.00), 12);
        Product product2 = createProduct("ProductName2", "ProductDescription2",BigDecimal.valueOf(200.00), 12);

        ProductDto productDto1 = createProductDto(product1);
        ProductDto productDto2 = createProductDto(product2);

        ProductInOrderRequest productInOrderRequest1 = createProductInOrderRequest(product1.getProductId());
        ProductInOrderRequest productInOrderRequest2 = createProductInOrderRequest(product2.getProductId());

        CreateOrderRequest request = createOrderRequest(customer.getCustomerId(),List.of(productInOrderRequest1, productInOrderRequest2));

        Order order = new Order();
        order.setOrderId(UUID.randomUUID());
        order.setCustomer(customer);
        order.setProducts(List.of(product1, product2));
        order.setTotalPrice(new BigDecimal("300.00"));
        order.setShippingAddress(request.getShippingAddress());
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.NEW);

        OrderDto orderDto = new OrderDto();
        orderDto.setOrderId(order.getOrderId());
        orderDto.setCustomer(customerDto);
        orderDto.setProducts(List.of(productDto1,productDto2));

        orderDto.setTotalPrice(order.getTotalPrice());

        String jsonRequest = realMapper.writeValueAsString(request);
        String expectedJson = realMapper.writeValueAsString(orderDto);

        when(objectMapper.readValue(jsonRequest, CreateOrderRequest.class)).thenReturn(request);
        when(customerRepository.findById(customer.getCustomerId())).thenReturn(Optional.of(customer));
        when(productRepository.findById(product1.getProductId())).thenReturn(Optional.of(product1));
        when(productRepository.findById(product2.getProductId())).thenReturn(Optional.of(product2));
        when(orderMapper.toOrderDto(any(Order.class))).thenReturn(orderDto);
        when((objectMapper.writeValueAsString(any(OrderDto.class)))).thenReturn(expectedJson);

        String result = orderService.createOrder(jsonRequest);

        assertNotNull(result);
        assertEquals(expectedJson, result);

        verify(orderRepository).saveAndFlush(any(Order.class));

    }

    @Test
    @DisplayName("Ошибка при создании, если покупатель не найден")
    void createOrder_whenCustomerNotFound_thenThrowsException() throws Exception {

        Customer customer = createCustomer();
        Product product = createProduct("Product", "Description", BigDecimal.valueOf(100.00), 10);

        ProductInOrderRequest productRequest = createProductInOrderRequest(product.getProductId());
        productRequest.setQuantityProduct(2);

        CreateOrderRequest request = createOrderRequest(customer.getCustomerId(), List.of(productRequest));

        ObjectMapper realMapper = new ObjectMapper();
        String jsonRequest = realMapper.writeValueAsString(request);

        when(objectMapper.readValue(jsonRequest, CreateOrderRequest.class)).thenReturn(request);
        when(customerRepository.findById(customer.getCustomerId())).thenReturn(Optional.empty());

        assertThrows(CustomerException.class, () -> orderService.createOrder(jsonRequest));

    }

    @Test
    @DisplayName("Ошибка при создании заказа, если продукт не найден")
    void createOrder_whenProductNotFound_thenThrowsException() throws Exception {

        Customer customer = createCustomer();
        Product product = createProduct("Product", "Description", BigDecimal.valueOf(100.00), 10);

        ProductInOrderRequest productRequest = createProductInOrderRequest(product.getProductId());
        productRequest.setQuantityProduct(2);

        CreateOrderRequest request = createOrderRequest(customer.getCustomerId(), List.of(productRequest));

        ObjectMapper realMapper = new ObjectMapper();
        String jsonRequest = realMapper.writeValueAsString(request);

        when(objectMapper.readValue(jsonRequest, CreateOrderRequest.class)).thenReturn(request);
        when(customerRepository.findById(customer.getCustomerId())).thenReturn(Optional.of(customer));
        when(productRepository.findById(product.getProductId())).thenReturn(Optional.empty());

        assertThrows(ProductException.class, () -> orderService.createOrder(jsonRequest));

    }

    @Test
    @DisplayName("Не добавляет в заказ продукт, которого не хватает на складе")
    void createOrder_whenInsufficientStock_thenSkipProduct() throws Exception {
        Customer customer = createCustomer();

        Product product1 = createProduct("Product1", "Description1", BigDecimal.valueOf(100.00), 1);
        Product product2 = createProduct("Product2", "Description2", BigDecimal.valueOf(200.00), 5);

        ProductInOrderRequest request1 = createProductInOrderRequest(product1.getProductId());
        request1.setQuantityProduct(2);

        ProductInOrderRequest request2 = createProductInOrderRequest(product2.getProductId());
        request2.setQuantityProduct(1);

        CreateOrderRequest createRequest = createOrderRequest(customer.getCustomerId(), List.of(request1, request2));

        Order expectedOrder = new Order();
        expectedOrder.setOrderId(UUID.randomUUID());
        expectedOrder.setCustomer(customer);
        expectedOrder.setProducts(List.of(product2));
        expectedOrder.setTotalPrice(new BigDecimal("200.00"));

        OrderDto orderDto = new OrderDto();
        orderDto.setOrderId(expectedOrder.getOrderId());

        ObjectMapper realMapper = new ObjectMapper();
        String jsonRequest = realMapper.writeValueAsString(createRequest);
        String expectedJson = realMapper.writeValueAsString(orderDto);

        when(objectMapper.readValue(jsonRequest, CreateOrderRequest.class)).thenReturn(createRequest);
        when(customerRepository.findById(customer.getCustomerId())).thenReturn(Optional.of(customer));
        when(productRepository.findById(product1.getProductId())).thenReturn(Optional.of(product1));
        when(productRepository.findById(product2.getProductId())).thenReturn(Optional.of(product2));
        when(orderRepository.saveAndFlush(any(Order.class))).thenReturn(expectedOrder);
        when(orderMapper.toOrderDto(any(Order.class))).thenReturn(orderDto);
        when(objectMapper.writeValueAsString(any(OrderDto.class))).thenReturn(expectedJson);

        String result = orderService.createOrder(jsonRequest);

        assertNotNull(result);
        assertEquals(expectedJson, result);

    }

    @Test
    @DisplayName("Ошибка когда невалидные данные в json")
    void createOrder_whenInvalidDataInJson_thenThrowsJsonDataException() throws Exception {

        String validJson = "{}";
        when(objectMapper.readValue(validJson, CreateOrderRequest.class)).thenThrow(JsonMappingException.class);

        assertThrows(JsonDataException.class, () -> orderService.createOrder(validJson));

    }

    @Test
    @DisplayName("Вернет заказ по id")
    void getOrder_whenHavingExistingOrder_theReturn() throws Exception {

        Customer customer = createCustomer();
        Product product = createProduct("Product", "Description", BigDecimal.valueOf(100.00), 10);

        Order order = new Order();
        order.setOrderId(UUID.randomUUID());
        order.setCustomer(customer);
        order.setProducts(List.of(product));

        OrderDto orderDto = new OrderDto();
        orderDto.setOrderId(order.getOrderId());

        when(orderRepository.findById(order.getOrderId())).thenReturn(Optional.of(order));
        when(orderMapper.toOrderDto(order)).thenReturn(orderDto);

        ObjectMapper realMapper = new ObjectMapper();
        String expectedJson = realMapper.writeValueAsString(orderDto);

        when(objectMapper.writeValueAsString(orderDto)).thenReturn(expectedJson);

        String result = orderService.getOrder(order.getOrderId().toString());

        assertNotNull(result);
        assertEquals(expectedJson, result);

    }

    @Test
    @DisplayName("Ошибка при получении несуществующего заказа")
    void getOrder_whenOrderNotFound_thenThrowsException() {

        UUID orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(OrderException.class, () -> orderService.getOrder(orderId.toString()));

    }

    @Test
    @DisplayName("Ошибка при попытки конвертации в json")
    void getOrder_whenErrorConvertingToJson_thenThrowsProductException() throws Exception {

        Customer customer = createCustomer();
        Product product = createProduct("Product", "Description", BigDecimal.valueOf(100.00), 10);

        Order order = new Order();
        order.setOrderId(UUID.randomUUID());
        order.setCustomer(customer);
        order.setProducts(List.of(product));

        OrderDto orderDto = new OrderDto();
        orderDto.setOrderId(order.getOrderId());

        when(orderRepository.findById(order.getOrderId())).thenReturn(Optional.of(order));
        when(orderMapper.toOrderDto(order)).thenReturn(orderDto);
        when(objectMapper.writeValueAsString(orderDto)).thenThrow(JsonProcessingException.class);

        assertThrows(JsonException.class, () -> orderService.getOrder(order.getOrderId().toString()));

    }

    @Test
    @DisplayName("Ошибка при получении заказа по невалидному uuid")
    void getOrder_whenInvalidUUID_thenThrowsException() {

        String invalidId = "uuid";

        assertThrows(IllegalArgumentException.class, () -> orderService.getOrder(invalidId));

    }

    private Customer createCustomer() {

        Customer customer = new Customer();

        customer.setCustomerId(UUID.randomUUID());
        customer.setFirstName("FirstName");
        customer.setLastName("LastName");
        customer.setEmail("email");
        customer.setContactNumber("+79333258047");

        return customer;

    }

    private ProductDto createProductDto(Product product1) {

        ProductDto productDto = new ProductDto();

        productDto.setProductId(product1.getProductId());
        productDto.setName(product1.getName());
        productDto.setDescription(product1.getDescription());
        productDto.setPrice(product1.getPrice());
        productDto.setQuantityInStock(product1.getQuantityInStock());

        return productDto;

    }

    private CustomerDto createCustomerDto(Customer customer) {

        CustomerDto customerDto = new CustomerDto();

        customerDto.setCustomerId(customer.getCustomerId());
        customerDto.setFirstName(customer.getFirstName());
        customerDto.setLastName(customer.getLastName());
        customerDto.setEmail(customer.getEmail());
        customerDto.setContactNumber(customer.getContactNumber());

        return customerDto;

    }

    private Product createProduct(String name, String description, BigDecimal price, Integer count) {

        Product product = new Product();
        product.setProductId(UUID.randomUUID());
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantityInStock(count);

        return product;

    }

    private CreateOrderRequest createOrderRequest(UUID customerId, List<ProductInOrderRequest> products) {

        CreateOrderRequest request = new CreateOrderRequest();

        request.setCustomerID(customerId);
        request.setProducts(products);
        request.setShippingAddress("ул. Урванцева, д. 10");

        return request;

    }

    private ProductInOrderRequest createProductInOrderRequest(UUID productId) {

        ProductInOrderRequest productInOrderRequest = new ProductInOrderRequest();
        productInOrderRequest.setProductId(productId);
        productInOrderRequest.setQuantityProduct(10);

        return productInOrderRequest;

    }



}
