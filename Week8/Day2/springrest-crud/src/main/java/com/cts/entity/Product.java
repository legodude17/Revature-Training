package com.cts.entity;

public class Product {
    private int id;
    private String pName;
    private double price;

    public Product(int id, String pName, double price) {
        this.id = id;
        this.pName = pName;
        this.price = price;
    }

    public Product() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPName() {
        return pName;
    }

    public void setPName(String pName) {
        this.pName = pName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

}
