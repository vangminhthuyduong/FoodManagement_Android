package com.example.myandroidapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private static final String KEY_INPUT_TEXT = "saved_input_text";
    private static final String KEY_IS_EMAIL_MODE = "saved_is_email_mode";

    private ImageView btnBack;
    private TextView btnChipEmail;
    private TextView btnChipPhone;
    private EditText edtAccountInput;
    private TextView tvAccountInputLabel;
    private Button btnSendOtp;
    private Button btnBackToLogin;

    private boolean isEmailMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initViews();

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        } else {
            updateChipUi();
        }

        setupClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnChipEmail = findViewById(R.id.btnChipEmail);
        btnChipPhone = findViewById(R.id.btnChipPhone);
        edtAccountInput = findViewById(R.id.edtAccountInput);
        tvAccountInputLabel = findViewById(R.id.tvAccountInputLabel);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
    }

    private void restoreState(Bundle savedInstanceState) {
        if (savedInstanceState.containsKey(KEY_IS_EMAIL_MODE)) {
            isEmailMode = savedInstanceState.getBoolean(KEY_IS_EMAIL_MODE);
        }
        updateChipUi();
        if (savedInstanceState.containsKey(KEY_INPUT_TEXT)) {
            edtAccountInput.setText(savedInstanceState.getString(KEY_INPUT_TEXT));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_IS_EMAIL_MODE, isEmailMode);
        outState.putString(KEY_INPUT_TEXT, edtAccountInput.getText().toString());
    }

    private void updateChipUi() {
        if (isEmailMode) {
            btnChipEmail.setBackgroundResource(R.drawable.bg_chip_selected);
            btnChipEmail.setTextColor(getResources().getColor(R.color.white, getTheme()));

            btnChipPhone.setBackgroundResource(R.drawable.bg_chip_unselected);
            btnChipPhone.setTextColor(getResources().getColor(R.color.text_dark, getTheme()));

            tvAccountInputLabel.setText(R.string.label_registered_email);
            edtAccountInput.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS | InputType.TYPE_CLASS_TEXT);
            edtAccountInput.setHint(R.string.hint_email_phone);
        } else {
            btnChipPhone.setBackgroundResource(R.drawable.bg_chip_selected);
            btnChipPhone.setTextColor(getResources().getColor(R.color.white, getTheme()));

            btnChipEmail.setBackgroundResource(R.drawable.bg_chip_unselected);
            btnChipEmail.setTextColor(getResources().getColor(R.color.text_dark, getTheme()));

            tvAccountInputLabel.setText(R.string.label_registered_phone);
            edtAccountInput.setInputType(InputType.TYPE_CLASS_PHONE);
            edtAccountInput.setHint(R.string.sample_phone);
        }
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnChipEmail.setOnClickListener(v -> {
            if (!isEmailMode) {
                isEmailMode = true;
                updateChipUi();
            }
        });

        btnChipPhone.setOnClickListener(v -> {
            if (isEmailMode) {
                isEmailMode = false;
                updateChipUi();
            }
        });

        // 🚀 TÍCH HỢP GỌI API QUÊN MẬT KHẨU KHI BẤM GỬI MÃ OTP
        btnSendOtp.setOnClickListener(v -> {
            String email = edtAccountInput.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Đóng gói dữ liệu gửi lên { "email": "..." }
            ForgotPasswordRequest request = new ForgotPasswordRequest(email);

            // 2. Gọi API forgot-password qua Retrofit
            RetrofitClient.getApiService().forgotPassword(request).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(ForgotPasswordActivity.this, "Đã gửi mã OTP thành công đến " + email, Toast.LENGTH_LONG).show();

                        // Chuyển hướng sang màn hình VerifyOtpActivity kèm theo email vừa nhập
                        Intent intent = new Intent(ForgotPasswordActivity.this, VerifyOtpActivity.class);
                        intent.putExtra("email", email);
                        startActivity(intent);
                    } else {
                        // Đọc thông báo lỗi từ server trả về nếu không tìm thấy tài khoản
                        String errorMessage = "Gửi mã OTP thất bại. Vui lòng kiểm tra lại email!";
                        try {
                            if (response.errorBody() != null) {
                                String errorJsonStr = response.errorBody().string();
                                JSONObject jsonObject = new JSONObject(errorJsonStr);
                                if (jsonObject.has("message")) {
                                    errorMessage = jsonObject.getString("message");
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        Toast.makeText(ForgotPasswordActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(ForgotPasswordActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}