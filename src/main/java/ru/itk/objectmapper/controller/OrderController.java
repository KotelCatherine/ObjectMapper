package ru.itk.objectmapper.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.itk.objectmapper.exception.*;
import ru.itk.objectmapper.service.OrderService;

@RestController
@RequestMapping("api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    @PostMapping("/creatOrder")
    public String createOrder(@RequestBody String jsonOrder) throws JsonException, CustomerException, JsonDataException, ProductException {
        return service.createOrder(jsonOrder);
    }

    @GetMapping("/order/{id}")
    public String getOrder(@PathVariable String id) throws OrderException, JsonException {
        return service.getOrder(id);
    }

}
