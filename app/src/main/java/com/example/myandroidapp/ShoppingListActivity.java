package com.example.myandroidapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ShoppingListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_list);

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
        View btnBack = findViewById(R.id.btnBackShoppingList);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Action button: Đưa 2 mục đã mua vào tủ -> opens MoveItemsToFridgeActivity
        View btnMoveBoughtToFridge = findViewById(R.id.btnMoveBoughtToFridge);
        if (btnMoveBoughtToFridge != null) {
            btnMoveBoughtToFridge.setOnClickListener(v -> {
                Intent intent = new Intent(ShoppingListActivity.this, MoveItemsToFridgeActivity.class);
                startActivity(intent);
            });
        }

        // Bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(ShoppingListActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(ShoppingListActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> 
                Toast.makeText(ShoppingListActivity.this, "Mục Yêu thích", Toast.LENGTH_SHORT).show()
            );
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(ShoppingListActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(ShoppingListActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
