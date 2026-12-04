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

public class MemberProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_profile);

        // Highlight Profile tab in bottom nav
        TextView tvNavProfile = findViewById(R.id.tvNavProfile);
        ImageView imgNavProfile = findViewById(R.id.imgNavProfile);
        if (tvNavProfile != null) {
            tvNavProfile.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavProfile.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavProfile != null) {
            imgNavProfile.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Back button
        View btnBack = findViewById(R.id.btnBackMemberProfile);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Save member profile button
        View btnSaveMemberProfile = findViewById(R.id.btnSaveMemberProfile);
        if (btnSaveMemberProfile != null) {
            btnSaveMemberProfile.setOnClickListener(v -> {
                Toast.makeText(this, "Đã lưu hồ sơ Nguyễn Minh An", Toast.LENGTH_SHORT).show();
                finish();
            });
        }

        // Action icons for adding intolerance or dislike
        View btnAddIntolerance = findViewById(R.id.btnAddIntolerance);
        if (btnAddIntolerance != null) {
            btnAddIntolerance.setOnClickListener(v -> 
                Toast.makeText(this, "Thêm thông tin không dung nạp", Toast.LENGTH_SHORT).show()
            );
        }

        View btnAddDislike = findViewById(R.id.btnAddDislike);
        if (btnAddDislike != null) {
            btnAddDislike.setOnClickListener(v -> 
                Toast.makeText(this, "Thêm thực phẩm không thích", Toast.LENGTH_SHORT).show()
            );
        }

        // Bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(MemberProfileActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(MemberProfileActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> 
                Toast.makeText(MemberProfileActivity.this, "Mục Yêu thích", Toast.LENGTH_SHORT).show()
            );
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(MemberProfileActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(MemberProfileActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
