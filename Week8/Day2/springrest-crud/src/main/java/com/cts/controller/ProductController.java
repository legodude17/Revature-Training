package com.cts.controller;

import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.entity.Product;
import com.cts.exception.ResourceNotFoundException;
import com.cts.service.IProductService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RequestMapping("/api")
@RestController
public class ProductController {

    final IProductService productService;
    final Environment environment;

    ProductController(IProductService productService, Environment environment) {
        this.productService = productService;
        this.environment = environment;
    }

    @GetMapping("/hello")
    public String printHello() {
        return "Hello, Spring!";
    }

    @GetMapping("/products")
    // @GetMapping(path = "/products", produces = { MediaType.APPLICATION_XML_VALUE })
    public List<Product> printProducts() {
        System.out.println(environment.getProperty("spring.application.name"));
        return productService.getAllProducts();
    }

    @GetMapping("/product/{id}")
    public Product printProductById(@PathVariable int id) throws ResourceNotFoundException {
        return productService.getProductById(id).orElseThrow(() -> new ResourceNotFoundException("The requested product ID is not available: " + id));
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
