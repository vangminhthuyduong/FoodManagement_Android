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

public class PlanweekActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_week);

        // Header back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        View btnBackLand = findViewById(R.id.btnBackLand);
        if (btnBackLand != null) {
            btnBackLand.setOnClickListener(v -> finish());
        }

        // Basket button
        View btnBasketContainer = findViewById(R.id.btnBasketContainer);
        if (btnBasketContainer != null) {
            btnBasketContainer.setOnClickListener(v -> {
                Intent intent = new Intent(PlanweekActivity.this, ShoppingListActivity.class);
                startActivity(intent);
            });
        }

        // Collect missing ingredients button
        View btnCollectMissing = findViewById(R.id.btnCollectMissing);
        if (btnCollectMissing != null) {
            btnCollectMissing.setOnClickListener(v -> {
                Intent intent = new Intent(PlanweekActivity.this, ShoppingListActivity.class);
                startActivity(intent);
            });
        }

        // Week navigation listeners
        View tvPrevWeek = findViewById(R.id.tvPrevWeek);
        if (tvPrevWeek != null) {
            tvPrevWeek.setOnClickListener(v -> Toast.makeText(this, "Tuần trước", Toast.LENGTH_SHORT).show());
        }

        View tvNextWeek = findViewById(R.id.tvNextWeek);
        if (tvNextWeek != null) {
            tvNextWeek.setOnClickListener(v -> Toast.makeText(this, "Tuần sau", Toast.LENGTH_SHORT).show());
        }

        // Meal slot actions
        View.OnClickListener dishActionListener = v -> Toast.makeText(this, "Quản lý món ăn trong kế hoạch", Toast.LENGTH_SHORT).show();
        
        int[] actionButtonIds = {
            R.id.btnChangeDishBreakfast, R.id.btnAddDishBreakfast,
            R.id.btnChangeDishLunch, R.id.btnAddDishLunch,
            R.id.btnChangeDishDinner, R.id.btnAddDishDinner,
            R.id.btnResolveAllergy
        };

        for (int id : actionButtonIds) {
            View view = findViewById(id);
            if (view != null) {
                view.setOnClickListener(dishActionListener);
            }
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

        // Setup bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(PlanweekActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(PlanweekActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(PlanweekActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(PlanweekActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(PlanweekActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
