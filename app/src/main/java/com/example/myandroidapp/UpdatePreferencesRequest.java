package com.example.myandroidapp;

import com.google.gson.annotations.SerializedName;

public class UpdatePreferencesRequest {
    @SerializedName("dietaryRestrictions")
    private String dietaryRestrictions;

    @SerializedName("favoriteIngredients")
    private String favoriteIngredients;

    public UpdatePreferencesRequest(String dietaryRestrictions, String favoriteIngredients) {
        this.dietaryRestrictions = dietaryRestrictions;
        this.favoriteIngredients = favoriteIngredients;
    }

    public String getDietaryRestrictions() {
        return dietaryRestrictions;
    }

    public void setDietaryRestrictions(String dietaryRestrictions) {
        this.dietaryRestrictions = dietaryRestrictions;
    }

    public String getFavoriteIngredients() {
        return favoriteIngredients;
    }

    public void setFavoriteIngredients(String favoriteIngredients) {
        this.favoriteIngredients = favoriteIngredients;
    }
}
