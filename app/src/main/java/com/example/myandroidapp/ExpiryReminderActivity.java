package com.example.myandroidapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ExpiryReminderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expiry_reminder);

        // Highlight Fridge tab in bottom nav
        TextView tvNavFridge = findViewById(R.id.tvNavFridge);
        ImageView imgNavFridge = findViewById(R.id.imgNavFridge);
        if (tvNavFridge != null) {
            tvNavFridge.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavFridge.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavFridge != null) {
            imgNavFridge.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Back button
        View btnBack = findViewById(R.id.btnBackExpiryReminder);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Find early recipes button -> opens RecipeSuggestionsActivity
        View btnFindEarlyRecipes = findViewById(R.id.btnFindEarlyRecipes);
        if (btnFindEarlyRecipes != null) {
            btnFindEarlyRecipes.setOnClickListener(v -> {
                Intent intent = new Intent(ExpiryReminderActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
            });
        }

        // View & edit chicken button -> opens EditIngredientActivity
        View btnViewEditChicken = findViewById(R.id.btnViewEditChicken);
        if (btnViewEditChicken != null) {
            btnViewEditChicken.setOnClickListener(v -> {
                Intent intent = new Intent(ExpiryReminderActivity.this, EditIngredientActivity.class);
                startActivity(intent);
            });
        }

        // Delete expired ingredient button -> opens XacNhanXoaNglActivity
        View btnDeleteExpiredIngredient = findViewById(R.id.btnDeleteExpiredIngredient);
        if (btnDeleteExpiredIngredient != null) {
            btnDeleteExpiredIngredient.setOnClickListener(v -> {
                Intent intent = new Intent(ExpiryReminderActivity.this, XacNhanXoaNglActivity.class);
                startActivity(intent);
            });
        }

        // Bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(ExpiryReminderActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(ExpiryReminderActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(ExpiryReminderActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(ExpiryReminderActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(ExpiryReminderActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
