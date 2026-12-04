package com.example.myandroidapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class EmptyFavoritesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empty_favorites);

        // Highlight Favorites tab in bottom nav
        TextView tvNavFavorites = findViewById(R.id.tvNavFavorites);
        ImageView imgNavFavorites = findViewById(R.id.imgNavFavorites);
        if (tvNavFavorites != null) {
            tvNavFavorites.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavFavorites.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavFavorites != null) {
            imgNavFavorites.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Unhighlight Fridge tab if selected by default in layout
        TextView tvNavFridge = findViewById(R.id.tvNavFridge);
        ImageView imgNavFridge = findViewById(R.id.imgNavFridge);
        if (tvNavFridge != null) {
            tvNavFridge.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tvNavFridge.setTypeface(null, Typeface.NORMAL);
        }
        if (imgNavFridge != null) {
            imgNavFridge.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        }

        // Action button 1: Khám phá món nấu -> opens RecipeSuggestionsActivity
        View btnExploreRecipes = findViewById(R.id.btnExploreRecipes);
        if (btnExploreRecipes != null) {
            btnExploreRecipes.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFavoritesActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Action button 2: Xem kế hoạch bữa ăn -> opens PlanweekActivity
        View btnViewMealPlan = findViewById(R.id.btnViewMealPlan);
        if (btnViewMealPlan != null) {
            btnViewMealPlan.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFavoritesActivity.this, PlanweekActivity.class);
                startActivity(intent);
            });
        }

        // Bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFavoritesActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFavoritesActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFavoritesActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFavoritesActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
