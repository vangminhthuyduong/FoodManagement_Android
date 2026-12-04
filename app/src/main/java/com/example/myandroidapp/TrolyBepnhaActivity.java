package com.example.myandroidapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class TrolyBepnhaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_troly_bepnha);

        // Header history and bookmark buttons
        View btnHistory = findViewById(R.id.btnHistory);
        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, ChatHistoryActivity.class);
                startActivity(intent);
            });
        }

        View btnBookmark = findViewById(R.id.btnBookmark);
        if (btnBookmark != null) {
            btnBookmark.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, AiTipsActivity.class);
                startActivity(intent);
            });
        }

        // Recipe preview click -> open DetailRmxtoiActivity
        View cardRecipePreview = findViewById(R.id.cardRecipePreview);
        if (cardRecipePreview != null) {
            cardRecipePreview.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, DetailRmxtoiActivity.class);
                startActivity(intent);
            });
        }

        // Warning recipe click -> open MealsActivity or RecipeDetailActivity
        View btnViewWarningRecipe = findViewById(R.id.btnViewWarningRecipe);
        if (btnViewWarningRecipe != null) {
            btnViewWarningRecipe.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, MealsActivity.class);
                startActivity(intent);
            });
        }

        // Add photo card click -> open PhotoAnalysisActivity
        View cardAddPhoto = findViewById(R.id.cardAddPhoto);
        if (cardAddPhoto != null) {
            cardAddPhoto.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, PhotoAnalysisActivity.class);
                startActivity(intent);
            });
        }

        // Highlight AI Assistant tab in bottom navigation
        TextView tvNavAi = findViewById(R.id.tvNavAi);
        ImageView imgNavAi = findViewById(R.id.imgNavAi);
        if (tvNavAi != null) {
            tvNavAi.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavAi.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavAi != null) {
            imgNavAi.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Setup bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                // Already here
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(TrolyBepnhaActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
