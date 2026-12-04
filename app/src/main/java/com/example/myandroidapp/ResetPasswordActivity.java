package com.example.myandroidapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Button btnBackToLogin;
    private EditText edtNewPassword, edtConfirmPassword;
    private ImageView ivToggleNewPassword, ivToggleConfirmPassword;
    private boolean isNewPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        initView();
        initListener();
    }

    private void initView() {
        btnBack = findViewById(R.id.btnBack);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        ivToggleNewPassword = findViewById(R.id.ivToggleNewPassword);
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword);
    }

    private void initListener() {
        // Toggle new password visibility
        if (ivToggleNewPassword != null) {
            ivToggleNewPassword.setOnClickListener(v -> {
                if (isNewPasswordVisible) {
                    edtNewPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    ivToggleNewPassword.setImageResource(R.drawable.ic_eye_off);
                    isNewPasswordVisible = false;
                } else {
                    edtNewPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    ivToggleNewPassword.setImageResource(R.drawable.ic_eye);
                    isNewPasswordVisible = true;
                }
                edtNewPassword.setSelection(edtNewPassword.getText().length());
            });
        }

        // Toggle confirm password visibility
        if (ivToggleConfirmPassword != null) {
            ivToggleConfirmPassword.setOnClickListener(v -> {
                if (isConfirmPasswordVisible) {
                    edtConfirmPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye_off);
                    isConfirmPasswordVisible = false;
                } else {
                    edtConfirmPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye);
                    isConfirmPasswordVisible = true;
                }
                edtConfirmPassword.setSelection(edtConfirmPassword.getText().length());
            });
        }

        // Nút quay lại màn hình trước
        btnBack.setOnClickListener(v -> finish());

        // Nút xác nhận đặt lại mật khẩu & gọi API reset-password
        btnBackToLogin.setOnClickListener(v -> {
            String email = getIntent().getStringExtra("email");
            String otp = getIntent().getStringExtra("otp");
            String newPassword = edtNewPassword.getText().toString().trim();
            String confirmPassword = edtConfirmPassword.getText().toString().trim();

            // Kiểm tra các ô nhập không được trống
            if (newPassword.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mật khẩu mới", Toast.LENGTH_SHORT).show();
                edtNewPassword.requestFocus();
                return;
            }

            if (confirmPassword.isEmpty()) {
                Toast.makeText(this, "Vui lòng xác nhận mật khẩu mới", Toast.LENGTH_SHORT).show();
                edtConfirmPassword.requestFocus();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
                return;
            }

            if (email == null || otp == null) {
                Toast.makeText(this, "Thiếu thông tin xác thực email hoặc OTP", Toast.LENGTH_SHORT).show();
                return;
            }

            // Đóng gói request JSON gồm { "email": "...", "otp": "...", "newPassword": "..." }
            ResetPasswordRequest request = new ResetPasswordRequest(email, otp, newPassword);

            // Gọi API reset-password qua Retrofit
            RetrofitClient.getApiService().resetPassword(request).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        // Thông báo kết quả thành công
                        Toast.makeText(ResetPasswordActivity.this, "Đặt lại mật khẩu thành công!", Toast.LENGTH_LONG).show();

                        // Chuyển hướng về màn hình LoginActivity khi hoàn tất
                        Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        String errorMessage = "Đặt lại mật khẩu thất bại. Vui lòng thử lại!";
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
                        Toast.makeText(ResetPasswordActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(ResetPasswordActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
