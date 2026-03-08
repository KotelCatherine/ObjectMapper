package ru.itk.objectmapper.service;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.itk.objectmapper.dto.ProductDto;
import ru.itk.objectmapper.exception.JsonDataException;
import ru.itk.objectmapper.exception.JsonException;
import ru.itk.objectmapper.exception.ProductException;
import ru.itk.objectmapper.mapper.ProductMapper;
import ru.itk.objectmapper.model.Product;
import ru.itk.objectmapper.repository.ProductRepository;
import ru.itk.objectmapper.request.CreateProductRequest;
import ru.itk.objectmapper.request.UpdateProductRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ObjectMapper mapper;

    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("Создание продукта с валидными данными")
    void createProduct_whenValidRequest_thenCreate() throws Exception {

        ObjectMapper realMapper = new ObjectMapper();

        CreateProductRequest request = new CreateProductRequest();
        request.setName("Product");
        request.setPrice(BigDecimal.valueOf(100.00));
        request.setQuantityInStock(10);

        Product savedProduct = new Product();
        savedProduct.setProductId(UUID.randomUUID());
        savedProduct.setName(request.getName());
        savedProduct.setPrice(request.getPrice());
        savedProduct.setQuantityInStock(request.getQuantityInStock());

        String jsonRequest = realMapper.writeValueAsString(request);
        String expectedJson = realMapper.writeValueAsString(savedProduct);

        when(mapper.readValue(jsonRequest, CreateProductRequest.class)).thenReturn(request);
        when(productRepository.saveAndFlush(any(Product.class))).thenReturn(savedProduct);
        when(mapper.writeValueAsString(any(Product.class))).thenReturn(expectedJson);


        String result = productService.createProduct(jsonRequest);


        assertNotNull(result);
        assertEquals(expectedJson, result);

        verify(productRepository).saveAndFlush(any(Product.class));

    }

    @Test
    @DisplayName("Ошибка при создании продукта с невалидным JSON")
    void createProduct_whenInvalidJson_thenThrowsJsonException() throws Exception {

        String invalidJson = "{}";
        when(mapper.readValue(invalidJson, CreateProductRequest.class)).thenThrow(JsonParseException.class);

        assertThrows(JsonException.class, () -> productService.createProduct(invalidJson));

    }

    @Test
    @DisplayName("Получение продукта по существующему ID")
    void getProduct_whenProductExists_thenReturn() throws Exception {

        UUID productId = UUID.randomUUID();
        Product product = new Product();
        product.setProductId(productId);
        product.setName("Product");
        product.setPrice(BigDecimal.valueOf(100.00));
        product.setQuantityInStock(10);

        ProductDto productDto = new ProductDto();
        productDto.setProductId(productId);
        productDto.setName(product.getName());
        productDto.setPrice(product.getPrice());
        productDto.setQuantityInStock(product.getQuantityInStock());

        ObjectMapper realMapper = new ObjectMapper();
        String expectedJson = realMapper.writeValueAsString(productDto);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productMapper.mapToDto(product)).thenReturn(productDto);
        when(mapper.writeValueAsString(productDto)).thenReturn(expectedJson);

        String result = productService.getProduct(productId.toString());

        assertNotNull(result);
        assertEquals(expectedJson, result);

    }

    @Test
    @DisplayName("Ошибка при получении несуществующего продукта")
    void getProduct_whenProductNotFound_thenThrowsException() {

        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ProductException.class, () -> productService.getProduct(productId.toString()));

    }

    @Test
    @DisplayName("Ошибка при получении продукта с невалидным id")
    void getProduct_whenInvalidUUID_thenThrowsException() {

        String invalidId = "id";

        assertThrows(IllegalArgumentException.class, () -> productService.getProduct(invalidId));

    }

    @Test
    @DisplayName("Ошибка при конвертации продукта в JSON")
    void getProduct_whenJsonProcessingException_thenThrowsJsonException() throws Exception {

        UUID productId = UUID.randomUUID();
        Product product = new Product();
        product.setProductId(productId);

        ProductDto productDto = new ProductDto();
        productDto.setProductId(productId);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productMapper.mapToDto(product)).thenReturn(productDto);
        when(mapper.writeValueAsString(productDto)).thenThrow(JsonProcessingException.class);

        assertThrows(JsonException.class, () -> productService.getProduct(productId.toString()));

    }

    @Test
    @DisplayName("Получение всех продуктов с пагинацией")
    void getAllProducts_whenPageable_thenReturnPage() throws Exception {

        Pageable pageable = PageRequest.of(0, 10);

        Product product1 = new Product();
        product1.setProductId(UUID.randomUUID());
        product1.setName("Product 1");

        Product product2 = new Product();
        product2.setProductId(UUID.randomUUID());
        product2.setName("Product 2");

        List<Product> productList = List.of(product1, product2);
        Page<Product> productPage = new PageImpl<>(productList, pageable, productList.size());

        ProductDto productDto1 = new ProductDto();
        productDto1.setProductId(product1.getProductId());
        productDto1.setName(product1.getName());

        ProductDto productDto2 = new ProductDto();
        productDto2.setProductId(product2.getProductId());
        productDto2.setName(product2.getName());

        List<ProductDto> productDtoList = List.of(productDto1, productDto2);
        Page<ProductDto> productDtoPage = new PageImpl<>(productDtoList, pageable, productDtoList.size());

        ObjectMapper realMapper = new ObjectMapper();
        String expectedJson = realMapper.writeValueAsString(productDtoPage);

        when(productRepository.findAll(pageable)).thenReturn(productPage);
        when(productMapper.mapToDto(product1)).thenReturn(productDto1);
        when(productMapper.mapToDto(product2)).thenReturn(productDto2);
        when(mapper.writeValueAsString(productDtoPage)).thenReturn(expectedJson);

        String result = productService.getAllProducts(pageable);

        assertNotNull(result);
        assertEquals(expectedJson, result);

    }

    @Test
    @DisplayName("Получение всех продуктов без сортировки")
    void getAllProducts_whenNoSort_thenCreateDefaultPageable() throws Exception {

        Pageable pageable = PageRequest.of(0, 10);

        Product product = new Product();
        product.setProductId(UUID.randomUUID());
        product.setName("Product");

        List<Product> productList = List.of(product);
        Page<Product> productPage = new PageImpl<>(productList, pageable, productList.size());

        ProductDto productDto = new ProductDto();
        productDto.setProductId(product.getProductId());
        productDto.setName(product.getName());

        List<ProductDto> productDtoList = List.of(productDto);
        Page<ProductDto> productDtoPage = new PageImpl<>(productDtoList, pageable, productDtoList.size());

        ObjectMapper realMapper = new ObjectMapper();
        String expectedJson = realMapper.writeValueAsString(productDtoPage);

        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);
        when(productMapper.mapToDto(product)).thenReturn(productDto);
        when(mapper.writeValueAsString(productDtoPage)).thenReturn(expectedJson);

        String result = productService.getAllProducts(pageable);

        assertNotNull(result);
        assertEquals(expectedJson, result);

    }

    @Test
    @DisplayName("Ошибка при конвертации страницы продуктов в JSON")
    void getAllProducts_whenJsonProcessingException_thenThrowsJsonException() throws Exception {

        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = Page.empty();

        when(productRepository.findAll(pageable)).thenReturn(productPage);
        when(mapper.writeValueAsString(any())).thenThrow(JsonProcessingException.class);

        assertThrows(JsonException.class, () -> productService.getAllProducts(pageable));

    }

    @Test
    @DisplayName("Обновление продукта с валидными данными")
    void updateProduct_whenValidRequest_thenUpdate() throws Exception {

        ObjectMapper realMapper = new ObjectMapper();
        UUID productId = UUID.randomUUID();

        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated Product");
        request.setPrice(new BigDecimal("150.00"));
        request.setQuantityInStock(5);

        Product existingProduct = new Product();
        existingProduct.setProductId(productId);
        existingProduct.setName("Old Product");
        existingProduct.setPrice(new BigDecimal("100.00"));
        existingProduct.setQuantityInStock(10);

        Product updatedProduct = new Product();
        updatedProduct.setProductId(productId);
        updatedProduct.setName(request.getName());
        updatedProduct.setPrice(request.getPrice());
        updatedProduct.setQuantityInStock(request.getQuantityInStock());

        String jsonRequest = realMapper.writeValueAsString(request);
        String expectedJson = realMapper.writeValueAsString(updatedProduct);

        when(mapper.readValue(jsonRequest, UpdateProductRequest.class)).thenReturn(request);
        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productMapper.mapToProduct(request)).thenReturn(updatedProduct);
        when(productRepository.saveAndFlush(updatedProduct)).thenReturn(updatedProduct);
        when(mapper.writeValueAsString(updatedProduct)).thenReturn(expectedJson);

        String result = productService.updateProduct(productId.toString(), jsonRequest);

        assertNotNull(result);
        assertEquals(expectedJson, result);

        verify(productRepository).saveAndFlush(updatedProduct);

    }

    @Test
    @DisplayName("Ошибка при обновлении несуществующего продукта")
    void updateProduct_whenProductNotFound_thenThrowsException() throws Exception {
       
        ObjectMapper realMapper = new ObjectMapper();
        UUID productId = UUID.randomUUID();

        UpdateProductRequest request = new UpdateProductRequest();
        request.setName("Updated Product");

        String jsonRequest = realMapper.writeValueAsString(request);

        when(mapper.readValue(jsonRequest, UpdateProductRequest.class)).thenReturn(request);
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ProductException.class, () -> productService.updateProduct(productId.toString(), jsonRequest));

    }

    @Test
    @DisplayName("Ошибка при обновлении продукта с невалидным JSON")
    void updateProduct_whenInvalidJson_thenThrowsJsonException() throws Exception {

        UUID productId = UUID.randomUUID();
        String invalidJson = "{}";

        when(mapper.readValue(invalidJson, UpdateProductRequest.class)).thenThrow(JsonParseException.class);

        assertThrows(JsonException.class, () -> productService.updateProduct(productId.toString(), invalidJson));

    }

    @Test
    @DisplayName("Ошибка при обновлении продукта с невалидными данными в JSON")
    void updateProduct_whenInvalidDataInJson_thenThrowsJsonDataException() throws Exception {

        UUID productId = UUID.randomUUID();
        String jsonRequest = "{}";

        when(mapper.readValue(jsonRequest, UpdateProductRequest.class)).thenThrow(JsonMappingException.class);

        assertThrows(JsonDataException.class, () -> productService.updateProduct(productId.toString(), jsonRequest));

    }

    @Test
    @DisplayName("Удаление существующего продукта")
    void deleteProduct_whenProductExists_thenDelete() throws ProductException {

        UUID productId = UUID.randomUUID();
        Product product = new Product();
        product.setProductId(productId);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        productService.deleteProduct(productId.toString());

        verify(productRepository).findById(productId);
        verify(productRepository).deleteById(productId);

    }

    @Test
    @DisplayName("Ошибка при удалении несуществующего продукта")
    void deleteProduct_whenProductNotFound_thenThrowsException() {

        UUID productId = UUID.randomUUID();

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ProductException.class, () -> productService.deleteProduct(productId.toString()));

    }

    @Test
    @DisplayName("Ошибка при удалении продукта с невалидным UUID")
    void deleteProduct_whenInvalidUUID_thenThrowsException() {

        String invalidId = "not-a-uuid";

        assertThrows(IllegalArgumentException.class, () -> productService.deleteProduct(invalidId));

    }
}