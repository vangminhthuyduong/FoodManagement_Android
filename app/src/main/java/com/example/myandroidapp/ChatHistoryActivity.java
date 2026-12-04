package com.example.myandroidapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ChatHistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_history);

        // Highlight AI Assistant tab in bottom nav
        TextView tvNavAi = findViewById(R.id.tvNavAi);
        ImageView imgNavAi = findViewById(R.id.imgNavAi);
        if (tvNavAi != null) {
            tvNavAi.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavAi.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavAi != null) {
            imgNavAi.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Unhighlight Profile tab if selected by default in layout
        TextView tvNavProfile = findViewById(R.id.tvNavProfile);
        ImageView imgNavProfile = findViewById(R.id.imgNavProfile);
        if (tvNavProfile != null) {
            tvNavProfile.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tvNavProfile.setTypeface(null, Typeface.NORMAL);
        }
        if (imgNavProfile != null) {
            imgNavProfile.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        }

        // Back button
        View btnBack = findViewById(R.id.btnBackChatHistory);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // New Chat Button
        View btnNewChat = findViewById(R.id.btnNewChat);
        if (btnNewChat != null) {
            btnNewChat.setOnClickListener(v -> {
                Intent intent = new Intent(ChatHistoryActivity.this, TrochuyenActivity.class);
                startActivity(intent);
            });
        }

        // Bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(ChatHistoryActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(ChatHistoryActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(ChatHistoryActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(ChatHistoryActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
