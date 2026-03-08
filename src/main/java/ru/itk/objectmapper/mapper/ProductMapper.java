package ru.itk.objectmapper.mapper;

import org.mapstruct.Mapper;
import ru.itk.objectmapper.dto.ProductDto;
import ru.itk.objectmapper.model.Product;
import ru.itk.objectmapper.request.UpdateProductRequest;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductDto mapToDto(Product product);

    Product mapToProduct(UpdateProductRequest updateProductRequest);

}
