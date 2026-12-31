package com.cts;

public class Main {
    public static void main(String[] args) {
        ProductDAO.insert(new Product("Laptop", 10000));
        ProductDAO.insert(new Product("Chips", 5.99));

        for (Product p : ProductDAO.readAll()) {
            System.out.println(p);
        }

        ProductDAO.update(4, "Potato Chips", 6.99);
        System.out.println(ProductDAO.readOne(4));

        ProductDAO.delete(5);

        for (Product p : ProductDAO.readAll()) {
            System.out.println(p);
        }
    }
}