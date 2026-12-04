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

public class FamilyManagementActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_family_management);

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
        View btnBack = findViewById(R.id.btnBackFamily);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Member Profile link clicks
        View tvProfileDuong = findViewById(R.id.tvProfileDuong);
        if (tvProfileDuong != null) {
            tvProfileDuong.setOnClickListener(v -> 
                Toast.makeText(this, "Xem hồ sơ: Dương", Toast.LENGTH_SHORT).show()
            );
        }

        View tvProfileAn = findViewById(R.id.tvProfileAn);
        if (tvProfileAn != null) {
            tvProfileAn.setOnClickListener(v -> {
                Intent intent = new Intent(FamilyManagementActivity.this, MemberProfileActivity.class);
                startActivity(intent);
            });
        }

        View layoutMemberAn = findViewById(R.id.layoutMemberAn);
        if (layoutMemberAn != null) {
            layoutMemberAn.setOnClickListener(v -> {
                Intent intent = new Intent(FamilyManagementActivity.this, MemberProfileActivity.class);
                startActivity(intent);
            });
        }

        View tvProfileMai = findViewById(R.id.tvProfileMai);
        if (tvProfileMai != null) {
            tvProfileMai.setOnClickListener(v -> 
                Toast.makeText(this, "Xem hồ sơ: Trần Ngọc Mai", Toast.LENGTH_SHORT).show()
            );
        }

        // Send invite button
        EditText etInviteEmail = findViewById(R.id.etInviteEmail);
        View btnSendInvite = findViewById(R.id.btnSendInvite);
        if (btnSendInvite != null) {
            btnSendInvite.setOnClickListener(v -> {
                String email = etInviteEmail != null ? etInviteEmail.getText().toString().trim() : "";
                if (email.isEmpty()) {
                    email = "lan.nguyen@gmail.com";
                }
                Toast.makeText(this, "Đã gửi lời mời đến " + email, Toast.LENGTH_SHORT).show();
            });
        }

        // Copy invite link button
        View btnCopyInviteLink = findViewById(R.id.btnCopyInviteLink);
        if (btnCopyInviteLink != null) {
            btnCopyInviteLink.setOnClickListener(v -> 
                Toast.makeText(this, "Đã sao chép liên kết mời vào bộ nhớ tạm", Toast.LENGTH_SHORT).show()
            );
        }

        // Bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(FamilyManagementActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(FamilyManagementActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> 
                Toast.makeText(FamilyManagementActivity.this, "Mục Yêu thích", Toast.LENGTH_SHORT).show()
            );
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(FamilyManagementActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(FamilyManagementActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
