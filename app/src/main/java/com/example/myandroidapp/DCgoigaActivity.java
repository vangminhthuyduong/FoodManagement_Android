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

public class DCgoigaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dcgoiga);

        // Header back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Header favorite button
        View btnHeaderFavorite = findViewById(R.id.btnHeaderFavorite);
        if (btnHeaderFavorite != null) {
            btnHeaderFavorite.setOnClickListener(v -> 
                Toast.makeText(this, "Đã lưu vào danh sách yêu thích", Toast.LENGTH_SHORT).show()
            );
        }

        // Hero image favorite button
        View btnHeroFavorite = findViewById(R.id.btnHeroFavorite);
        if (btnHeroFavorite != null) {
            btnHeroFavorite.setOnClickListener(v -> 
                Toast.makeText(this, "Đã lưu vào danh sách yêu thích", Toast.LENGTH_SHORT).show()
            );
        }

        // Action button 1: Add 4 missing ingredients to shopping list -> ShoppingListActivity
        View btnAddMissingShopping = findViewById(R.id.btnAddMissingShopping);
        if (btnAddMissingShopping != null) {
            btnAddMissingShopping.setOnClickListener(v -> {
                Intent intent = new Intent(DCgoigaActivity.this, ShoppingListActivity.class);
                startActivity(intent);
            });
        }

        // Action button 2: Plan with version V2
        View btnPlanV2 = findViewById(R.id.btnPlanV2);
        if (btnPlanV2 != null) {
            btnPlanV2.setOnClickListener(v -> {
                Intent intent = new Intent(DCgoigaActivity.this, PlanweekActivity.class);
                startActivity(intent);
            });
        }

        // Action button 3: View original recipe guide -> MoHDActivity
        View btnViewOriginal = findViewById(R.id.btnViewOriginal);
        if (btnViewOriginal != null) {
            btnViewOriginal.setOnClickListener(v -> {
                Intent intent = new Intent(DCgoigaActivity.this, MoHDActivity.class);
                startActivity(intent);
            });
        }

        // Highlight Meals tab in bottom navigation
        TextView tvNavMeals = findViewById(R.id.tvNavMeals);
        ImageView imgNavMeals = findViewById(R.id.imgNavMeals);
        if (tvNavMeals != null) {
            tvNavMeals.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavMeals.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavMeals != null) {
            imgNavMeals.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Setup bottom navigation tab click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(DCgoigaActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(DCgoigaActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(DCgoigaActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(DCgoigaActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(DCgoigaActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
