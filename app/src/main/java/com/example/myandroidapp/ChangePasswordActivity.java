package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText edtCurrentPassword, edtNewPassword, edtConfirmPassword;
    private ImageView ivToggleCurrentPassword, ivToggleNewPassword, ivToggleConfirmPassword;
    private boolean isCurrentPasswordVisible = false;
    private boolean isNewPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        edtCurrentPassword = findViewById(R.id.edtCurrentPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        ivToggleCurrentPassword = findViewById(R.id.ivToggleCurrentPassword);
        ivToggleNewPassword = findViewById(R.id.ivToggleNewPassword);
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword);
    }

    private void setupClickListeners() {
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
        View btnBack = findViewById(R.id.btnBackChangePassword);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // 🚀 TÍCH HỢP GỌI API ĐỔI MẬT KHẨU (PUT /api/auth/change-password)
        View btnSave = findViewById(R.id.btnSaveChangePassword);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String currentPass = edtCurrentPassword != null ? edtCurrentPassword.getText().toString().trim() : "";
                String newPass = edtNewPassword.getText().toString().trim();
                String confirmPass = edtConfirmPassword.getText().toString().trim();

                // Validation
                if (currentPass.isEmpty()) {
                    if (edtCurrentPassword != null) {
                        edtCurrentPassword.setError("Vui lòng nhập mật khẩu hiện tại");
                        edtCurrentPassword.requestFocus();
                    }
                    Toast.makeText(this, "Vui lòng nhập mật khẩu hiện tại", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (newPass.isEmpty()) {
                    edtNewPassword.setError("Vui lòng nhập mật khẩu mới");
                    edtNewPassword.requestFocus();
                    Toast.makeText(this, "Vui lòng nhập mật khẩu mới", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (confirmPass.isEmpty()) {
                    edtConfirmPassword.setError("Vui lòng xác nhận mật khẩu mới");
                    edtConfirmPassword.requestFocus();
                    Toast.makeText(this, "Vui lòng xác nhận mật khẩu mới", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!newPass.equals(confirmPass)) {
                    edtConfirmPassword.setError("Mật khẩu xác nhận không khớp");
                    edtConfirmPassword.requestFocus();
                    Toast.makeText(this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Lấy Token xác thực từ SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
                String savedToken = sharedPreferences.getString("auth_token", "");

                if (savedToken.isEmpty()) {
                    Toast.makeText(this, "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ChangePasswordActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                    return;
                }

                String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

                // 1. Đóng gói request gồm { "currentPassword": "...", "newPassword": "..." }
                ChangePasswordRequest request = new ChangePasswordRequest(currentPass, newPass);

                // 2. Gọi API PUT /api/auth/change-password bằng Retrofit
                RetrofitClient.getApiService().changePassword(authHeader, request).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ChangePasswordActivity.this, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(ChangePasswordActivity.this, ProfileActivity.class);
                            startActivity(intent);
                            finish(); // Đóng màn hình, trở về màn hình Hồ sơ (ProfileActivity)
                        } else {
                            String errorMessage = "Đổi mật khẩu thất bại!";
                            try {
                                if (response.errorBody() != null) {
                                    String errorJsonStr = response.errorBody().string();
                                    JSONObject jsonObject = new JSONObject(errorJsonStr);
                                    if (jsonObject.has("message")) {
                                        errorMessage = jsonObject.getString("message");
                                    } else if (jsonObject.has("error")) {
                                        errorMessage = jsonObject.getString("error");
                                    }
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            Toast.makeText(ChangePasswordActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                        Toast.makeText(ChangePasswordActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            });
        }

        // Toggle current password visibility
        if (ivToggleCurrentPassword != null && edtCurrentPassword != null) {
            ivToggleCurrentPassword.setOnClickListener(v -> {
                if (isCurrentPasswordVisible) {
                    edtCurrentPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    ivToggleCurrentPassword.setImageResource(R.drawable.ic_eye_off);
                    isCurrentPasswordVisible = false;
                } else {
                    edtCurrentPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    ivToggleCurrentPassword.setImageResource(R.drawable.ic_eye);
                    isCurrentPasswordVisible = true;
                }
                edtCurrentPassword.setSelection(edtCurrentPassword.getText().length());
            });
        }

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

        // Bottom navigation listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(ChangePasswordActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(ChangePasswordActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v ->
                    Toast.makeText(ChangePasswordActivity.this, "Mục Yêu thích", Toast.LENGTH_SHORT).show()
            );
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(ChangePasswordActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(ChangePasswordActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}