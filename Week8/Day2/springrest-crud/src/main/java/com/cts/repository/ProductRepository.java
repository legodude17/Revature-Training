package com.cts.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.cts.entity.Product;

@Repository
public class ProductRepository {
    // private List<Product> products = new ArrayList<>();
    private static final List<Product> products = new ArrayList<>();
    private static int nextId = 104;

    static {
        products.add(new Product(101, "Chair", 1500.0));
        products.add(new Product(102, "Table", 4500.0));
        products.add(new Product(103, "Laptop", 55000.0));
    }

    public List<Product> loadProducts() {
        // products.add(new Product(1, "Laptop", 1200.00));
        // products.add(new Product(2, "Smartphone", 800.00));
        // products.add(new Product(3, "Chips", 5.99));
        return new ArrayList<>(products);
    }

    public Optional<Product> getProductById(int id) {
        return products.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .map(p -> new Product(p.getId(), p.getPName(), p.getPrice()));
    }

    public Product saveProduct(Product product) {
        products.add(product);
        return product;
    }

    public Product updateProduct(Product product) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == product.getId()) {
                products.set(i, product);
                return product;
            }
        }
        return null;
    }

    public void deleteProduct(int id) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == id) {
                products.remove(i);
                return;
            }
        }
    }
}
