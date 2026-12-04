package com.example.myandroidapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class TrolybepActivity extends AppCompatActivity {

    private EditText edtQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trolybep);

        edtQuestion = findViewById(R.id.edtQuestion);

        // Header history button
        View btnHistory = findViewById(R.id.btnHistory);
        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> {
                Intent intent = new Intent(TrolybepActivity.this, ChatHistoryActivity.class);
                startActivity(intent);
            });
        }

        // Header bookmark / AI tips notebook button
        View btnBookmark = findViewById(R.id.btnBookmark);
        if (btnBookmark != null) {
            btnBookmark.setOnClickListener(v -> {
                Intent intent = new Intent(TrolybepActivity.this, AiTipsActivity.class);
                startActivity(intent);
            });
        }

        // Clickable dish summary card -> Navigates to Recipe Detail
        View layoutDishSummary = findViewById(R.id.layoutDishSummary);
        if (layoutDishSummary != null) {
            layoutDishSummary.setOnClickListener(v -> {
                Intent intent = new Intent(TrolybepActivity.this, DetailRmxtoiActivity.class);
                startActivity(intent);
            });
        }

        // Send Button Action
        View btnSend = findViewById(R.id.btnSend);
        if (btnSend != null) {
            btnSend.setOnClickListener(v -> {
                if (edtQuestion != null) {
                    String question = edtQuestion.getText().toString().trim();
                    if (!question.isEmpty()) {
                        Toast.makeText(this, "Đã gửi tin nhắn cho Trợ lý AI", Toast.LENGTH_SHORT).show();
                        edtQuestion.setText("");
                    } else {
                        Toast.makeText(this, "Vui lòng nhập câu hỏi...", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        // Highlight AI Assistant tab in bottom navigation bar
        TextView tvNavAi = findViewById(R.id.tvNavAi);
        ImageView imgNavAi = findViewById(R.id.imgNavAi);
        if (tvNavAi != null) {
            tvNavAi.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavAi.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavAi != null) {
            imgNavAi.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Setup bottom navigation tab click listeners
        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(TrolybepActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(TrolybepActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(TrolybepActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(TrolybepActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(TrolybepActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
