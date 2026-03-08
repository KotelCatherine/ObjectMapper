package ru.itk.objectmapper.controller;

import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import ru.itk.objectmapper.exception.JsonDataException;
import ru.itk.objectmapper.exception.JsonException;
import ru.itk.objectmapper.exception.ProductException;
import ru.itk.objectmapper.service.ProductService;

@RestController
@RequestMapping("api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @PostMapping("/createProduct")
    public String createProduct(@RequestBody String jsonProduct) throws JsonException, JsonDataException {
        return service.createProduct(jsonProduct);
    }

    @GetMapping("/product/{id}")
    public String getProduct(@PathVariable String id) throws ProductException, JsonException {
        return service.getProduct(id);
    }

    @GetMapping("/allProducts")
    public String getAllProducts(@ParameterObject Pageable pageable) throws JsonException {
        return service.getAllProducts(pageable);
    }

    @PutMapping("/updatProduct/{id}")
    public String updateProduct(@PathVariable String id, @RequestBody String jsonProduct) throws JsonException, JsonDataException, ProductException {
        return service.updateProduct(id, jsonProduct);
    }

    @DeleteMapping("/deleProduct/{id}")
    public void deleteProduct(@PathVariable String id) throws ProductException {
        service.deleteProduct(id);
    }

}
