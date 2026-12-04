package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.CheckBox;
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

public class LoginActivity extends AppCompatActivity {

    private static final String KEY_EMAIL = "saved_email";
    private static final String KEY_PASSWORD = "saved_password";
    private static final String KEY_REMEMBER = "saved_remember";

    private EditText edtEmail, edtPassword;
    private ImageView ivTogglePassword;
    private boolean isPasswordVisible = false;
    private CheckBox cbRememberMe;
    private Button btnLogin, btnRegister;
    private TextView tvForgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        } else {
            // Kiểm tra trạng thái ghi nhớ đăng nhập: Nếu không tích chọn, các ô input được để trống mặc định
            SharedPreferences prefs = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
            boolean rememberMe = prefs.getBoolean(KEY_REMEMBER, false);
            if (rememberMe) {
                String savedEmail = prefs.getString(KEY_EMAIL, "");
                String savedPassword = prefs.getString(KEY_PASSWORD, "");
                edtEmail.setText(savedEmail);
                edtPassword.setText(savedPassword);
                cbRememberMe.setChecked(true);
            } else {
                edtEmail.setText("");
                edtPassword.setText("");
                cbRememberMe.setChecked(false);
            }
        }

        setupClickListeners();
    }

    private void initViews() {
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
    }

    private void restoreState(Bundle savedInstanceState) {
        if (savedInstanceState.containsKey(KEY_EMAIL)) {
            edtEmail.setText(savedInstanceState.getString(KEY_EMAIL));
        }
        if (savedInstanceState.containsKey(KEY_PASSWORD)) {
            edtPassword.setText(savedInstanceState.getString(KEY_PASSWORD));
        }
        if (savedInstanceState.containsKey(KEY_REMEMBER)) {
            cbRememberMe.setChecked(savedInstanceState.getBoolean(KEY_REMEMBER));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_EMAIL, edtEmail.getText().toString());
        outState.putString(KEY_PASSWORD, edtPassword.getText().toString());
        outState.putBoolean(KEY_REMEMBER, cbRememberMe.isChecked());
    }

    private void setupClickListeners() {
        // Toggle password visibility
        if (ivTogglePassword != null) {
            ivTogglePassword.setOnClickListener(v -> {
                if (isPasswordVisible) {
                    edtPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
                    isPasswordVisible = false;
                } else {
                    edtPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    ivTogglePassword.setImageResource(R.drawable.ic_eye);
                    isPasswordVisible = true;
                }
                edtPassword.setSelection(edtPassword.getText().length());
            });
        }

        // Xử lý nút Đăng nhập gọi API thực tế
        btnLogin.setOnClickListener(v -> {
            String identifier = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            // 1. Kiểm tra dữ liệu trống
            if (identifier.isEmpty()) {
                edtEmail.setError("Vui lòng nhập email hoặc số điện thoại");
                edtEmail.requestFocus();
                Toast.makeText(this, "Vui lòng nhập email hoặc số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                edtPassword.setError("Vui lòng nhập mật khẩu");
                edtPassword.requestFocus();
                Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Đóng gói dữ liệu vào LoginRequest với JSON: { "identifier": "...", "password": "..." }
            LoginRequest request = new LoginRequest(identifier, password);

            // 3. Gọi API POST /api/auth/login bằng Retrofit
            RetrofitClient.getApiService().login(request).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String token = "";
                        String refreshToken = "";
                        try {
                            String responseStr = response.body().string();
                            JSONObject jsonObject = new JSONObject(responseStr);
                            if (jsonObject.has("token")) {
                                token = jsonObject.getString("token");
                            } else if (jsonObject.has("accessToken")) {
                                token = jsonObject.getString("accessToken");
                            }

                            if (jsonObject.has("refreshToken")) {
                                refreshToken = jsonObject.getString("refreshToken");
                            }

                            if (jsonObject.has("data")) {
                                JSONObject dataObj = jsonObject.getJSONObject("data");
                                if (token.isEmpty()) {
                                    if (dataObj.has("token")) {
                                        token = dataObj.getString("token");
                                    } else if (dataObj.has("accessToken")) {
                                        token = dataObj.getString("accessToken");
                                    }
                                }
                                if (refreshToken.isEmpty() && dataObj.has("refreshToken")) {
                                    refreshToken = dataObj.getString("refreshToken");
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        // 4. Lưu token và xử lý ghi nhớ đăng nhập
                        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("auth_token", token);
                        editor.putString("refresh_token", refreshToken);

                        if (cbRememberMe.isChecked()) {
                            editor.putBoolean(KEY_REMEMBER, true);
                            editor.putString(KEY_EMAIL, identifier);
                            editor.putString(KEY_PASSWORD, password);
                        } else {
                            editor.putBoolean(KEY_REMEMBER, false);
                            editor.remove(KEY_EMAIL);
                            editor.remove(KEY_PASSWORD);
                        }
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

                        // 5. Chuyển màn hình khi thành công sang EmptyFridgeActivity
                        Intent intent = new Intent(LoginActivity.this, EmptyFridgeActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        String errorMessage = "Đăng nhập thất bại!";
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
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    Toast.makeText(LoginActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        // Chuyển sang màn hình Đăng ký
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Chuyển sang màn hình Quên mật khẩu
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }
}