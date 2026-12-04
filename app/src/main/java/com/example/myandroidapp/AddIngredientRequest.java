package com.example.myandroidapp;

import com.google.gson.annotations.SerializedName;

public class AddIngredientRequest {
    @SerializedName("ingredientId")
    private Integer ingredientId;

    @SerializedName("quantity")
    private Object quantity;

    @SerializedName("unit")
    private String unit;

    @SerializedName("expiresAt")
    private String expiresAt;

    @SerializedName("name")
    private String name;

    @SerializedName("expiryDate")
    private String expiryDate;

    // Constructor cho việc Thêm nguyên liệu (POST /api/fridge)
    public AddIngredientRequest(int ingredientId, double quantity, String unit, String expiresAt) {
        this.ingredientId = ingredientId;
        this.quantity = quantity;
        this.unit = unit;
        this.expiresAt = expiresAt;
    }

    // Constructor tương thích ngược cho việc cập nhật cũ
    public AddIngredientRequest(String name, String quantity, String expiryDate) {
        this.name = name;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public Integer getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(Integer ingredientId) {
        this.ingredientId = ingredientId;
    }

    public Object getQuantity() {
        return quantity;
    }

    public void setQuantity(Object quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }
}
