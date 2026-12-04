package com.example.myandroidapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class VerifyOtpActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Button btnVerify, btnChangeEmail;
    private final EditText[] otpFields = new EditText[6];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_otp);

        initView();
        initListener();
        setupOtpInputs();
    }

    private void initView() {
        btnBack = findViewById(R.id.btnBack);
        btnVerify = findViewById(R.id.btnVerify);
        btnChangeEmail = findViewById(R.id.btnChangeEmail);

        otpFields[0] = findViewById(R.id.otp1);
        otpFields[1] = findViewById(R.id.otp2);
        otpFields[2] = findViewById(R.id.otp3);
        otpFields[3] = findViewById(R.id.otp4);
        otpFields[4] = findViewById(R.id.otp5);
        otpFields[5] = findViewById(R.id.otp6);
    }

    private void initListener() {
        // Nút quay lại màn hình trước
        btnBack.setOnClickListener(v -> finish());

        // Nút xác minh và tiếp tục -> chuyển sang màn hình Đặt lại mật khẩu
        btnVerify.setOnClickListener(v -> {
            StringBuilder otpCode = new StringBuilder();
            for (EditText edt : otpFields) {
                if (edt != null) {
                    otpCode.append(edt.getText().toString().trim());
                }
            }

            if (otpCode.length() < 6) {
                Toast.makeText(this, "Vui lòng nhập đủ 6 chữ số mã OTP", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = getIntent().getStringExtra("email");

            Intent intent = new Intent(VerifyOtpActivity.this, ResetPasswordActivity.class);
            intent.putExtra("email", email);
            intent.putExtra("otp", otpCode.toString());
            startActivity(intent);
        });

        // Nút sửa email
        btnChangeEmail.setOnClickListener(v -> finish());
    }

    private void setupOtpInputs() {
        for (int i = 0; i < 6; i++) {
            final int index = i;
            if (otpFields[i] != null) {
                otpFields[i].addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (s.length() == 1 && index < 5 && otpFields[index + 1] != null) {
                            otpFields[index + 1].requestFocus();
                        } else if (s.length() == 0 && index > 0 && otpFields[index - 1] != null) {
                            otpFields[index - 1].requestFocus();
                        }
                    }
                });
            }
        }
    }
}