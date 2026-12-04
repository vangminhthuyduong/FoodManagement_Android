package com.example.myandroidapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class EmptyFridgeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empty_fridge);

        // Header basket & notification buttons
        View btnBasket = findViewById(R.id.btnBasket);
        if (btnBasket != null) {
            btnBasket.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, ShoppingListActivity.class);
                startActivity(intent);
            });
        }

        View btnNotification = findViewById(R.id.btnNotification);
        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, NotificationActivity.class);
                startActivity(intent);
            });
        }

        // Click on fridge empty state icon to navigate to FridgeActivity
        View imgFridgeEmpty = findViewById(R.id.imgFridgeEmpty);
        if (imgFridgeEmpty != null) {
            imgFridgeEmpty.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, FridgeActivity.class);
                startActivity(intent);
            });
        }

        // Action button 1: Thêm nguyên liệu thủ công
        View btnAddManual = findViewById(R.id.btnAddManual);
        if (btnAddManual != null) {
            btnAddManual.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, ManualAddIngredientActivity.class);
                startActivity(intent);
            });
        }

        // Action button 2: Chụp ảnh hoặc quét nhanh -> Chuyển tới AddIngredientActivity
        View btnScanCamera = findViewById(R.id.btnScanCamera);
        if (btnScanCamera != null) {
            btnScanCamera.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, AddIngredientActivity.class);
                startActivity(intent);
            });
        }

        // Family setup row
        View rowFamilySetup = findViewById(R.id.rowFamilySetup);
        if (rowFamilySetup != null) {
            rowFamilySetup.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, FamilyManagementActivity.class);
                startActivity(intent);
            });
        }

        // Highlight Fridge tab in bottom navigation
        TextView tvNavFridge = findViewById(R.id.tvNavFridge);
        ImageView imgNavFridge = findViewById(R.id.imgNavFridge);
        if (tvNavFridge != null) {
            tvNavFridge.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavFridge.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavFridge != null) {
            imgNavFridge.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Setup bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                // Already here
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(EmptyFridgeActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
