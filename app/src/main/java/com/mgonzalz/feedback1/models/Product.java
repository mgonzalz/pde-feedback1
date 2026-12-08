package com.mgonzalz.feedback1.models;

public class Product {

    // Definición de los atributos de la clase Producto (modelo de datos)
    private int id;
    private String name;
    private String category;
    private String image;
    private boolean purchased;
    private double price;
    private int quantity;

    // Constructor de la clase Producto
    public Product(int id, String name, String category, String image, boolean purchased, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.image = image;
        this.purchased = purchased;
        this.price = price;
        this.quantity = quantity;
    }
}
