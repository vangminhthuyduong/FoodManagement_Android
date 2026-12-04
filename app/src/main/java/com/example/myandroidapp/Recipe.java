package com.example.myandroidapp;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Recipe {
    @SerializedName(value = "id", alternate = {"_id", "recipeId"})
    private String id;

    @SerializedName(value = "title", alternate = {"name"})
    private String title;

    @SerializedName(value = "meta", alternate = {"description", "category"})
    private String meta;

    @SerializedName(value = "matchPercentage", alternate = {"match", "matchRate"})
    private int matchPercentage;

    @SerializedName(value = "missingIngredients", alternate = {"missing", "missing_ingredients"})
    private List<String> missingIngredients;

    @SerializedName(value = "shouldCookSoon", alternate = {"cookSoon", "isCookSoon", "priority"})
    private boolean shouldCookSoon;

    @SerializedName(value = "allergyWarning", alternate = {"allergy", "allergyInfo", "allergens"})
    private String allergyWarning;

    @SerializedName(value = "isFavorite", alternate = {"favorite", "is_favorite"})
    private boolean isFavorite;

    public Recipe() {}

    public Recipe(String id, String title, String meta, int matchPercentage) {
        this.id = id;
        this.title = title;
        this.meta = meta;
        this.matchPercentage = matchPercentage;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMeta() { return meta; }
    public void setMeta(String meta) { this.meta = meta; }

    public int getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(int matchPercentage) { this.matchPercentage = matchPercentage; }

    public List<String> getMissingIngredients() { return missingIngredients; }
    public void setMissingIngredients(List<String> missingIngredients) { this.missingIngredients = missingIngredients; }

    public boolean isShouldCookSoon() { return shouldCookSoon; }
    public void setShouldCookSoon(boolean shouldCookSoon) { this.shouldCookSoon = shouldCookSoon; }

    public String getAllergyWarning() { return allergyWarning; }
    public void setAllergyWarning(String allergyWarning) { this.allergyWarning = allergyWarning; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}
