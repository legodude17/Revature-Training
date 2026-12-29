package com.cts.service;

import java.util.List;
import java.util.Optional;

import com.cts.entity.Product;

public interface IProductService {
    public List<Product> getAllProducts();
    public Optional<Product> getProductById(int id);
    public Product createProduct(Product product);
    public Product updateProduct(Product product);
    public void deleteProduct(int id);
}
