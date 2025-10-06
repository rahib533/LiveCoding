package com.rahibjafarov.productapp.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.rahibjafarov.productapp.dto.CreateProductRequest;
import com.rahibjafarov.productapp.dto.ProductDto;
import com.rahibjafarov.productapp.dto.UpdateProductRequest;
import com.rahibjafarov.productapp.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@RequestMapping("/product")
public class ProductController {
    private final ProductService productService;
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/get/{id}")
    public ProductDto get(@PathVariable Long id){
        return productService.getById(id);
    }

    @PostMapping("/create")
    public ResponseEntity<ProductDto> create(@RequestBody CreateProductRequest createProductRequest){
        var created = productService.save(createProductRequest);
        return ResponseEntity.created(URI.create("product/get/"+created.id())).body(created);
    }

    @PutMapping("/update")
    public ResponseEntity<ProductDto> update(@RequestBody UpdateProductRequest updateProductRequest){
        return ResponseEntity.ok(productService.update(updateProductRequest));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ProductDto> delete(@PathVariable Long id){
        return ResponseEntity.ok(productService.deleteById(id));
    }

    @GetMapping("/send/{id}")
    public ResponseEntity<ProductDto> send(@PathVariable Long id) throws JsonProcessingException {
        return ResponseEntity.ok(productService.sendProduct(id));
    }
}
