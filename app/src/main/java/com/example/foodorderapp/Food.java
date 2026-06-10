package com.example.foodorderapp;

public class Food {
    private int id;
    private String name;
    private double price;
    private int imageId;
    private String description;
    private int categoryId;


    public Food(int id, String name, double price, int imageId, String description, int categoryId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageId = imageId;
        this.description = description;
        this.categoryId = categoryId;
    }

    public int getCategoryId() { return categoryId; }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getImageId() { return imageId; }
    public String getDescription() { return description; }
}