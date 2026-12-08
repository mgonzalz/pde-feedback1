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

    // Creación de getter y setter para cada atributo
    // Getter y setter de id
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Getter y setter de name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter y setter de category
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    // Getter y setter de image
    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    // Getter y setter de purchased
    public boolean isPurchased() {
        return purchased;
    }

    public void setPurchased(boolean purchased) {
        this.purchased = purchased;
    }

    // Getter y setter de price
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    // Getter y setter de quantity
    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Método para obtener el total del producto
    public double getTotalPrice() {
        return price * quantity;
    }
}
