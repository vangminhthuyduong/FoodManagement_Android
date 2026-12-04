package com.example.myandroidapp;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class Lab3 extends AppCompatActivity {
    private EditText edtSeconds;
    private Button btnSetAlarm;
    private TextView txtCountdown;
    private CountDownTimer uiCountDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab3);

        // Xin quyền thông báo cho Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        edtSeconds = findViewById(R.id.edtSeconds);
        btnSetAlarm = findViewById(R.id.btnSetAlarm);
        txtCountdown = findViewById(R.id.txtCountdown);

        btnSetAlarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String strSec = edtSeconds.getText().toString().trim();
                int seconds = strSec.isEmpty() ? 30 : Integer.parseInt(strSec);

                // 1. Cập nhật số hiển thị lên vòng tròn giao diện
                txtCountdown.setText(String.valueOf(seconds));

                // 2. Chạy đếm ngược trực tiếp trên màn hình
                if (uiCountDownTimer != null) {
                    uiCountDownTimer.cancel();
                }

                uiCountDownTimer = new CountDownTimer(seconds * 1000L, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        long secLeft = millisUntilFinished / 1000;
                        txtCountdown.setText(String.valueOf(secLeft));
                    }

                    @Override
                    public void onFinish() {
                        txtCountdown.setText("0");
                    }
                }.start();

                // 3. Khởi chạy Foreground Service xử lý Rung + Chuông + Notification ngầm
                Intent intent = new Intent(Lab3.this, TimerService.class);
                intent.putExtra("EXTRA_SECONDS", seconds);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }

                Toast.makeText(Lab3.this, "Đã bật hẹn giờ " + seconds + " giây!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (uiCountDownTimer != null) {
            uiCountDownTimer.cancel();
        }
    }
}