package com.rahibjafarov.productapp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.rahibjafarov.productapp.dto.CreateProductRequest;
import com.rahibjafarov.productapp.dto.ProductDto;
import com.rahibjafarov.productapp.dto.UpdateProductRequest;
import com.rahibjafarov.productapp.event.producer.ProductProducer;
import com.rahibjafarov.productapp.mapper.ProductMapper;
import com.rahibjafarov.productapp.model.Product;
import com.rahibjafarov.productapp.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;


import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductProducer productProducer;
    private ObjectMapper objectMapper;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductProducer productProducer, ObjectMapper objectMapper, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productProducer = productProducer;
        this.objectMapper = objectMapper;
        this.productMapper = productMapper;
    }

    @Cacheable(value = "product", key = "#id")
    public ProductDto getById(Long id) {
        return productMapper.toDto(productRepository.findById(id).orElseThrow( () -> new RuntimeException("Product not found")));
    }

    @Transactional
    public ProductDto save(CreateProductRequest createProductRequest) {
        Product product = productMapper.toEntity(createProductRequest);
        productRepository.save(product);
        return productMapper.toDto(product);
    }

    @Cacheable(value = "product", key = "#updateProductRequest.id")
    public ProductDto update(UpdateProductRequest updateProductRequest) {

        Product product = productMapper.toEntity(updateProductRequest);
        return productMapper.toDto(productRepository.save(product));
    }

    @CacheEvict(value = "product", key = "#id")
    public ProductDto deleteById(Long id) {
        ProductDto dto = getById(id);
        productRepository.deleteById(id);
        return dto;
    }

    public ProductDto sendProduct(Long productId) throws JsonProcessingException {
        ProductDto product = getById(productId);
        String productJson = this.objectMapper.writeValueAsString(product);
        this.productProducer.sendMessage(productJson);
        return product;
    }
}
