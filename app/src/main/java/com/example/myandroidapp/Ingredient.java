package com.example.myandroidapp;

import com.google.gson.annotations.SerializedName;

public class Ingredient {
    @SerializedName(value = "id", alternate = {"_id", "ingredientId"})
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("quantity")
    private String quantity;

    @SerializedName("expiryDate")
    private String expiryDate;

    @SerializedName("category")
    private String category;

    public Ingredient() {}

    public Ingredient(String id, String name, String quantity, String expiryDate) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
