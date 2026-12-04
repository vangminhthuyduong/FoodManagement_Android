package com.example.myandroidapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ThaydpActivity extends AppCompatActivity {

    private boolean isOption1Selected = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thaydp);

        // Back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        RelativeLayout cardOption1 = findViewById(R.id.cardOption1);
        RelativeLayout cardOption2 = findViewById(R.id.cardOption2);
        ImageView imgCheck1 = findViewById(R.id.imgCheck1);
        ImageView imgRadio2 = findViewById(R.id.imgRadio2);

        Button btnApplyAndCheck = findViewById(R.id.btnApplyAndCheck);

        // Option 1 click listener
        if (cardOption1 != null) {
            cardOption1.setOnClickListener(v -> {
                isOption1Selected = true;
                updateSelectionState(cardOption1, cardOption2, imgCheck1, imgRadio2);
            });
        }

        // Option 2 click listener
        if (cardOption2 != null) {
            cardOption2.setOnClickListener(v -> {
                isOption1Selected = false;
                updateSelectionState(cardOption1, cardOption2, imgCheck1, imgRadio2);
            });
        }

        // Apply and check button -> DCgoigaActivity
        if (btnApplyAndCheck != null) {
            btnApplyAndCheck.setOnClickListener(v -> {
                Toast.makeText(this, "Đã áp dụng thay đổi và kiểm tra lại", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ThaydpActivity.this, DCgoigaActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void updateSelectionState(View card1, View card2, ImageView icon1, ImageView icon2) {
        if (isOption1Selected) {
            icon1.setImageResource(R.drawable.ic_check_circle);
            icon1.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
            icon2.setImageResource(R.drawable.ic_check_circle_outline);
            icon2.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            Toast.makeText(this, "Đã chọn: Bỏ đậu phộng", Toast.LENGTH_SHORT).show();
        } else {
            icon1.setImageResource(R.drawable.ic_check_circle_outline);
            icon1.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            icon2.setImageResource(R.drawable.ic_check_circle);
            icon2.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
            Toast.makeText(this, "Đã chọn: Cân nhắc gạo rang", Toast.LENGTH_SHORT).show();
        }
    }
}
