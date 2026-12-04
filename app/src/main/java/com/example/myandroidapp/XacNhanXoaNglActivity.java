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

public class XacNhanXoaNglActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xacnhanxoangl);

        // Header back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Confirm delete button
        View btnConfirmDelete = findViewById(R.id.btnConfirmDelete);
        if (btnConfirmDelete != null) {
            btnConfirmDelete.setOnClickListener(v -> {
                Toast.makeText(this, "Đã xóa nguyên liệu khỏi tủ", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(XacNhanXoaNglActivity.this, FridgeInventoryActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }

        // Cancel / continue edit button
        View btnCancelEdit = findViewById(R.id.btnCancelEdit);
        if (btnCancelEdit != null) {
            btnCancelEdit.setOnClickListener(v -> finish());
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
                Intent intent = new Intent(XacNhanXoaNglActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(XacNhanXoaNglActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(XacNhanXoaNglActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(XacNhanXoaNglActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(XacNhanXoaNglActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
