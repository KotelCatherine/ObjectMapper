package ru.itk.objectmapper.service;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itk.objectmapper.dto.ProductDto;
import ru.itk.objectmapper.exception.JsonDataException;
import ru.itk.objectmapper.exception.JsonException;
import ru.itk.objectmapper.exception.ProductException;
import ru.itk.objectmapper.exception.enums.JsonDataErrorCodeEnum;
import ru.itk.objectmapper.exception.enums.JsonErrorCodeEnum;
import ru.itk.objectmapper.exception.enums.ProductErrorCodeEnum;
import ru.itk.objectmapper.mapper.ProductMapper;
import ru.itk.objectmapper.model.Product;
import ru.itk.objectmapper.repository.ProductRepository;
import ru.itk.objectmapper.request.CreateProductRequest;
import ru.itk.objectmapper.request.UpdateProductRequest;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;
    private final ObjectMapper mapper;

    @Transactional(rollbackFor = Exception.class)
    public String createProduct(String jsonProduct) throws JsonDataException, JsonException {

        try {

            CreateProductRequest request = mapper.readValue(jsonProduct, CreateProductRequest.class);
            Product product = new Product();

            product.setName(request.getName());
            product.setPrice(request.getPrice());
            product.setQuantityInStock(request.getQuantityInStock());

            product = productRepository.saveAndFlush(product);

            return mapper.writeValueAsString(product);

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

    public String getProduct(String id) throws ProductException, JsonException {

        try {

            UUID uuid = UUID.fromString(id);
            Product product = productRepository.findById(uuid)
                    .orElseThrow(() -> new ProductException(ProductErrorCodeEnum.NOT_FOUND_PRODUCT_BY_ID));

            ProductDto productDto = productMapper.mapToDto(product);

            return mapper.writeValueAsString(productDto);

        } catch (JsonProcessingException exception) {

            log.error("JsonProcessingException", exception);
            throw new JsonException(JsonErrorCodeEnum.ERROR_CONVERTING_TO_JSON);

        }

    }

    public String getAllProducts(Pageable pageable) throws JsonException {

        try {

            if (!pageable.getSort().isSorted()) {
                pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
            }

            Page<Product> products = productRepository.findAll(pageable);

            Page<ProductDto> productsDto = products.map(productMapper::mapToDto);

            return mapper.writeValueAsString(productsDto);

        } catch (JsonProcessingException exception) {

            log.error("JsonProcessingException", exception);
            throw new JsonException(JsonErrorCodeEnum.ERROR_CONVERTING_TO_JSON);

        }

    }

    @Transactional(rollbackFor = Exception.class)
    public String updateProduct(String id, String jsonProduct) throws JsonException, JsonDataException, ProductException {
        try {
            UUID uuid = UUID.fromString(id);
            UpdateProductRequest request = mapper.readValue(jsonProduct, UpdateProductRequest.class);

            Product product = productRepository.findById(uuid)
                    .orElseThrow(() -> new ProductException(ProductErrorCodeEnum.NOT_FOUND_PRODUCT_BY_ID));

            product = productMapper.mapToProduct(request);

            product = productRepository.saveAndFlush(product);

            return mapper.writeValueAsString(product);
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

    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(String id) throws ProductException {

        UUID uuid = UUID.fromString(id);

        productRepository.findById(uuid)
                .orElseThrow(() -> new ProductException(ProductErrorCodeEnum.NOT_FOUND_PRODUCT_BY_ID));

        productRepository.deleteById(uuid);

    }

}
