package com.example.myandroidapp;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class TrochuyenActivity extends AppCompatActivity {

    private EditText etQuestionInput;
    private Button btnSendTrochuyen;
    private TextView tvChatMessagePlaceholder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trochuyen);

        initViews();
        setupBottomNav();
        setupHeaderListeners();
        setupSendListener();
    }

    private void initViews() {
        etQuestionInput = findViewById(R.id.etQuestionInput);
        btnSendTrochuyen = findViewById(R.id.btnSendTrochuyen);
        tvChatMessagePlaceholder = findViewById(R.id.tvChatMessagePlaceholder);
    }

    private void setupBottomNav() {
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

        // Reset Profile tab highlight if enabled by default in layout
        TextView tvNavProfile = findViewById(R.id.tvNavProfile);
        ImageView imgNavProfile = findViewById(R.id.imgNavProfile);
        if (tvNavProfile != null) {
            tvNavProfile.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tvNavProfile.setTypeface(null, Typeface.NORMAL);
        }
        if (imgNavProfile != null) {
            imgNavProfile.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        }

        // Set up click listeners for bottom navigation items
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(TrochuyenActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(TrochuyenActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(TrochuyenActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(TrochuyenActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void setupHeaderListeners() {
        ImageView btnHistoryTrochuyen = findViewById(R.id.btnHistoryTrochuyen);
        if (btnHistoryTrochuyen != null) {
            btnHistoryTrochuyen.setOnClickListener(v -> {
                Intent intent = new Intent(TrochuyenActivity.this, ChatHistoryActivity.class);
                startActivity(intent);
            });
        }

        ImageView btnBookmarkTrochuyen = findViewById(R.id.btnBookmarkTrochuyen);
        if (btnBookmarkTrochuyen != null) {
            btnBookmarkTrochuyen.setOnClickListener(v -> 
                Toast.makeText(TrochuyenActivity.this, "Sổ tay đã lưu", Toast.LENGTH_SHORT).show()
            );
        }
    }

    private void setupSendListener() {
        if (btnSendTrochuyen != null) {
            btnSendTrochuyen.setOnClickListener(v -> {
                if (etQuestionInput != null) {
                    String question = etQuestionInput.getText().toString().trim();
                    if (!TextUtils.isEmpty(question)) {
                        if (tvChatMessagePlaceholder != null) {
                            tvChatMessagePlaceholder.setVisibility(View.VISIBLE);
                            String currentText = tvChatMessagePlaceholder.getText().toString();
                            if (TextUtils.isEmpty(currentText)) {
                                tvChatMessagePlaceholder.setText("Bạn: " + question);
                            } else {
                                tvChatMessagePlaceholder.setText(currentText + "\n\nBạn: " + question);
                            }
                        }
                        etQuestionInput.setText("");
                        Toast.makeText(TrochuyenActivity.this, "Đã gửi câu hỏi!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(TrochuyenActivity.this, "Vui lòng nhập câu hỏi của bạn", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }
}
