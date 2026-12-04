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

public class MoHDActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mohd);

        // Header back button -> finish()
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Primary Action Button: "Tôi đã hiểu — Mở trang gốc ↗" -> GoigakodpActivity
        View btnToiDaHieu = findViewById(R.id.btnToiDaHieu);
        if (btnToiDaHieu != null) {
            btnToiDaHieu.setOnClickListener(v -> {
                Toast.makeText(this, "Đang mở hướng dẫn công thức gốc...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MoHDActivity.this, GoigakodpActivity.class);
                startActivity(intent);
            });
        }

        // Secondary Action Button: "Quay lại công thức V2" -> finish()
        View btnQuayLai = findViewById(R.id.btnQuayLai);
        if (btnQuayLai != null) {
            btnQuayLai.setOnClickListener(v -> finish());
        }

        // Clickable Card: Original Recipe Guide Card -> GoigakodpActivity
        View cardOriginalGuide = findViewById(R.id.cardOriginalGuide);
        if (cardOriginalGuide != null) {
            cardOriginalGuide.setOnClickListener(v -> {
                Toast.makeText(this, "Đang mở hướng dẫn công thức gốc...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MoHDActivity.this, GoigakodpActivity.class);
                startActivity(intent);
            });
        }

        // Highlight Meals tab in bottom navigation bar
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
                Intent intent = new Intent(MoHDActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(MoHDActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(MoHDActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(MoHDActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(MoHDActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
