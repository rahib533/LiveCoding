package com.rahibjafarov.productapp.mapper;

import com.rahibjafarov.productapp.dto.CreateProductRequest;
import com.rahibjafarov.productapp.dto.ProductDto;
import com.rahibjafarov.productapp.dto.UpdateProductRequest;
import com.rahibjafarov.productapp.model.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductDto toDto(Product product);
    Product toEntity(ProductDto productDto);
    Product toEntity(CreateProductRequest request);
    Product toEntity(UpdateProductRequest request);
}
