package com.cts.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cts.entity.Product;
import com.cts.repository.ProductRepository;

@Service
public class ProductService implements IProductService {

    final ProductRepository productRepository;

    ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.loadProducts();
    }

    @Override
    public Optional<Product> getProductById(int id) {
        return productRepository.getProductById(id);
    }

    @Override
    public Product createProduct(Product product) {
        return productRepository.saveProduct(product);
    }

    @Override
    public Product updateProduct(Product product) {
        return productRepository.updateProduct(product);
    }

    @Override
    public void deleteProduct(int id) {
        productRepository.deleteProduct(id);
    }
}
