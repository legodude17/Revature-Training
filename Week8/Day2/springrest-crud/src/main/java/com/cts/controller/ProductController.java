package com.cts.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.entity.Product;
import com.cts.service.IProductService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;


@RequestMapping("/api")
@RestController
public class ProductController {

    final IProductService productService;

    ProductController(IProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/hello")
    public String printHello() {
        return "Hello, Spring!";
    }

    @GetMapping("/products")
    public List<Product> printProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/product/{id}")
    public Product getMethodName(@PathVariable int id) {
        return productService.getProductById(id).get();
    }
    
    @PostMapping("/products")
    public Product addProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }
    
    @PutMapping("/products")
    public Product updateProduct(@RequestBody Product product) {
        return productService.updateProduct(product);
    }

    @DeleteMapping("/product/{id}")
    public void deleteProduct(@PathVariable int id) {
        productService.deleteProduct(id);
    }
}
