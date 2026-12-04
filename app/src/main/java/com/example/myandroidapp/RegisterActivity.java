package com.example.myandroidapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private static final String KEY_FULL_NAME = "saved_full_name";
    private static final String KEY_EMAIL = "saved_email";
    private static final String KEY_PHONE = "saved_phone";
    private static final String KEY_PASSWORD = "saved_password";
    private static final String KEY_CONFIRM_PASSWORD = "saved_confirm_password";
    private static final String KEY_TERMS = "saved_terms";

    private ImageView btnBack;
    private EditText edtFullName;
    private EditText edtEmail;
    private EditText edtPhone;
    private EditText edtPassword;
    private EditText edtConfirmPassword;
    private ImageView ivTogglePassword;
    private ImageView ivToggleConfirmPassword;
    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;
    private CheckBox cbTerms;
    private Button btnCreateAccount;
    private Button btnLoginRedirect;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        }

        setupClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword);
        cbTerms = findViewById(R.id.cbTerms);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        btnLoginRedirect = findViewById(R.id.btnLoginRedirect);
    }

    private void restoreState(Bundle savedInstanceState) {
        if (savedInstanceState.containsKey(KEY_FULL_NAME)) {
            edtFullName.setText(savedInstanceState.getString(KEY_FULL_NAME));
        }
        if (savedInstanceState.containsKey(KEY_EMAIL)) {
            edtEmail.setText(savedInstanceState.getString(KEY_EMAIL));
        }
        if (savedInstanceState.containsKey(KEY_PHONE) && edtPhone != null) {
            edtPhone.setText(savedInstanceState.getString(KEY_PHONE));
        }
        if (savedInstanceState.containsKey(KEY_PASSWORD)) {
            edtPassword.setText(savedInstanceState.getString(KEY_PASSWORD));
        }
        if (savedInstanceState.containsKey(KEY_CONFIRM_PASSWORD)) {
            edtConfirmPassword.setText(savedInstanceState.getString(KEY_CONFIRM_PASSWORD));
        }
        if (savedInstanceState.containsKey(KEY_TERMS)) {
            cbTerms.setChecked(savedInstanceState.getBoolean(KEY_TERMS));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_FULL_NAME, edtFullName.getText().toString());
        outState.putString(KEY_EMAIL, edtEmail.getText().toString());
        if (edtPhone != null) {
            outState.putString(KEY_PHONE, edtPhone.getText().toString());
        }
        outState.putString(KEY_PASSWORD, edtPassword.getText().toString());
        outState.putString(KEY_CONFIRM_PASSWORD, edtConfirmPassword.getText().toString());
        outState.putBoolean(KEY_TERMS, cbTerms.isChecked());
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

        // Back arrow -> Return to Login screen
        btnBack.setOnClickListener(v -> finish());

        // 🚀 1. SỰ KIỆN KHI BẤM NÚT "TẠO TÀI KHOẢN" (GỌI API RETROFIT)
        btnCreateAccount.setOnClickListener(v -> {
            String fullName = edtFullName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String phone = edtPhone != null ? edtPhone.getText().toString().trim() : "";
            String password = edtPassword.getText().toString().trim();
            String confirmPassword = edtConfirmPassword.getText().toString().trim();

            // Kiểm tra các ràng buộc dữ liệu đầu vào (Validation)
            if (fullName.isEmpty()) {
                edtFullName.setError("Vui lòng nhập họ và tên");
                edtFullName.requestFocus();
                Toast.makeText(this, "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show();
                return;
            }
            if (email.isEmpty()) {
                edtEmail.setError("Vui lòng nhập email");
                edtEmail.requestFocus();
                Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (phone.isEmpty()) {
                if (edtPhone != null) {
                    edtPhone.setError("Vui lòng nhập số điện thoại");
                    edtPhone.requestFocus();
                }
                Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                edtPassword.setError("Vui lòng nhập mật khẩu");
                edtPassword.requestFocus();
                Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }
            if (confirmPassword.isEmpty()) {
                edtConfirmPassword.setError("Vui lòng xác nhận mật khẩu");
                edtConfirmPassword.requestFocus();
                Toast.makeText(this, "Vui lòng xác nhận mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.equals(confirmPassword)) {
                edtConfirmPassword.setError("Mật khẩu xác nhận không khớp");
                edtConfirmPassword.requestFocus();
                Toast.makeText(this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!cbTerms.isChecked()) {
                Toast.makeText(this, "Vui lòng đồng ý với Điều khoản sử dụng", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🚀 2. ĐÓNG GÓI DỮ LIỆU GỬI LÊN SERVER: { "email": "...", "phone": "...", "password": "...", "fullName": "..." }
            RegisterRequest request = new RegisterRequest(email, phone, password, fullName);

            // 🚀 3. GỌI API ĐĂNG KÝ QUA RETROFIT CLIENT
            RetrofitClient.getApiService().register(request).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        // Đăng ký thành công -> Hiện Toast thông báo và quay về màn hình Đăng nhập
                        Toast.makeText(RegisterActivity.this, "Đăng ký thành công! Hãy đăng nhập.", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        // Đăng ký thất bại (Ví dụ: Email đã tồn tại) -> Đọc thông báo lỗi từ Server trả về
                        String errorMessage = "Đăng ký thất bại!";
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
                        Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    // Lỗi kết nối mạng hoặc lỗi server không phản hồi
                    Toast.makeText(RegisterActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        // "Đã có tài khoản? Đăng nhập" button -> Return to LoginActivity
        btnLoginRedirect.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}