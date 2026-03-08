package ru.itk.objectmapper.mapper;

import org.mapstruct.Mapper;
import ru.itk.objectmapper.dto.OrderDto;
import ru.itk.objectmapper.model.Order;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderDto toOrderDto(Order order);

}
