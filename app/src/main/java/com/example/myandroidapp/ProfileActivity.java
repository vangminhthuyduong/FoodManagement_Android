package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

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

        // Setup bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Action buttons inside profile screen
        View optionPreferences = findViewById(R.id.optionPreferences);
        if (optionPreferences != null) {
            optionPreferences.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, PreferencesActivity.class);
                startActivity(intent);
            });
        }

        View optionFamily = findViewById(R.id.optionFamily);
        if (optionFamily != null) {
            optionFamily.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, FamilyManagementActivity.class);
                startActivity(intent);
            });
        }

        View optionPassword = findViewById(R.id.optionPassword);
        if (optionPassword != null) {
            optionPassword.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, ChangePasswordActivity.class);
                startActivity(intent);
            });
        }

        View cardDeleteAccount = findViewById(R.id.cardDeleteAccount);
        if (cardDeleteAccount != null) {
            cardDeleteAccount.setOnClickListener(v -> showDeleteAccountDialog());
        }

        View tvDeleteAction = findViewById(R.id.tvDeleteAction);
        if (tvDeleteAction != null) {
            tvDeleteAction.setOnClickListener(v -> showDeleteAccountDialog());
        }

        // Các ô nhập liệu thông tin hồ sơ
        EditText etDisplayName = findViewById(R.id.etDisplayName);
        EditText etPhone = findViewById(R.id.etPhone);
        EditText etEmail = findViewById(R.id.etEmail);

        // Tải cache cục bộ trước để hiển thị ngay lập tức
        SharedPreferences sharedPrefs = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String cachedName = sharedPrefs.getString("saved_fullname", "");
        String cachedPhone = sharedPrefs.getString("saved_phone", "");
        String cachedEmail = sharedPrefs.getString("saved_email", "");

        if (etDisplayName != null && !cachedName.isEmpty()) etDisplayName.setText(cachedName);
        if (etPhone != null && !cachedPhone.isEmpty()) etPhone.setText(cachedPhone);
        if (etEmail != null && !cachedEmail.isEmpty()) etEmail.setText(cachedEmail);

        // 🚀 TÍCH HỢP GỌI API CẬP NHẬT HỒ SƠ (PUT /api/settings/profile)
        View btnSaveProfile = findViewById(R.id.btnSaveProfile);
        if (btnSaveProfile != null) {
            btnSaveProfile.setOnClickListener(v -> {
                String fullName = etDisplayName != null ? etDisplayName.getText().toString().trim() : "";
                String phone = etPhone != null ? etPhone.getText().toString().trim() : "";

                // 1. Kiểm tra dữ liệu trống
                if (fullName.isEmpty()) {
                    if (etDisplayName != null) {
                        etDisplayName.setError("Vui lòng nhập họ và tên");
                        etDisplayName.requestFocus();
                    }
                    Toast.makeText(ProfileActivity.this, "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (phone.isEmpty()) {
                    if (etPhone != null) {
                        etPhone.setError("Vui lòng nhập số điện thoại");
                        etPhone.requestFocus();
                    }
                    Toast.makeText(ProfileActivity.this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 2. Lấy Token xác thực đã lưu từ SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
                String savedToken = sharedPreferences.getString("auth_token", "");

                if (savedToken.isEmpty()) {
                    Toast.makeText(ProfileActivity.this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                    return;
                }

                String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

                // 3. Đóng gói request gồm { "fullName": "...", "phone": "..." }
                UpdateProfileRequest request = new UpdateProfileRequest(fullName, phone);

                // 4. Gọi API PUT /api/settings/profile qua Retrofit
                RetrofitClient.getApiService().updateProfile(authHeader, request).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            // Lưu vào SharedPreferences để cache cục bộ tránh mất dữ liệu khi mock server chưa lưu state
                            SharedPreferences prefs = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
                            prefs.edit()
                                    .putString("saved_fullname", fullName)
                                    .putString("saved_phone", phone)
                                    .apply();

                            // Cập nhật ngay lập tức lên giao diện
                            EditText etDisplayNameLocal = findViewById(R.id.etDisplayName);
                            EditText etPhoneLocal = findViewById(R.id.etPhone);
                            if (etDisplayNameLocal != null) etDisplayNameLocal.setText(fullName);
                            if (etPhoneLocal != null) etPhoneLocal.setText(phone);

                            Toast.makeText(ProfileActivity.this, "Cập nhật hồ sơ thành công!", Toast.LENGTH_SHORT).show();
                            // Tải lại thông tin mới nhất từ máy chủ sau khi cập nhật thành công
                            fetchUserProfile();
                        } else {
                            String errorMessage = "Cập nhật hồ sơ thất bại!";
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
                            Toast.makeText(ProfileActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                        Toast.makeText(ProfileActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            });
        }

        // 🚀 TÍCH HỢP GỌI API ĐĂNG XUẤT KHI BẤM NÚT ĐĂNG XUẤT
        View btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                // 1. Lấy refreshToken từ SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
                String refreshToken = sharedPreferences.getString("refresh_token", "");
                if (refreshToken.isEmpty()) {
                    refreshToken = sharedPreferences.getString("auth_token", "");
                }

                // 2. Đóng gói dữ liệu vào LogoutRequest: { "refreshToken": "..." }
                LogoutRequest request = new LogoutRequest(refreshToken);

                // 3. Gọi API logout thông qua Retrofit
                RetrofitClient.getApiService().logout(request).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        // 4. Xóa sạch dữ liệu token trên máy
                        sharedPreferences.edit().clear().apply();

                        Toast.makeText(ProfileActivity.this, "Đã đăng xuất thành công!", Toast.LENGTH_SHORT).show();

                        // 5. Chuyển hướng về màn hình đăng nhập (LoginActivity)
                        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                        // Trường hợp mất mạng hoặc lỗi server, vẫn hỗ trợ đăng xuất cục bộ để bảo mật
                        sharedPreferences.edit().clear().apply();

                        Toast.makeText(ProfileActivity.this, "Đã đăng xuất cục bộ", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                });
            });
        }

        // Tải dữ liệu hồ sơ mới nhất từ API GET /api/settings/profile khi vừa mở màn hình
        fetchUserProfile();

        // Lắng nghe sự kiện bấm vào email để mở hộp thoại đổi email
        if (etEmail != null) {
            etEmail.setFocusable(false);
            etEmail.setClickable(true);
            etEmail.setOnClickListener(v -> showUpdateEmailDialog());
        }

        // Lắng nghe sự kiện bấm vào số điện thoại để mở hộp thoại đổi số điện thoại
        if (etPhone != null) {
            etPhone.setFocusable(false);
            etPhone.setClickable(true);
            etPhone.setOnClickListener(v -> showUpdatePhoneDialog());
        }
    }

    // 🚀 HỘP THOẠI ĐỔI EMAIL (PUT /api/settings/email)
    private void showUpdateEmailDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Đổi email mới");

        final EditText etNewEmail = new EditText(this);
        etNewEmail.setHint("Nhập email mới");
        etNewEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        final EditText etPassword = new EditText(this);
        etPassword.setHint("Nhập mật khẩu hiện tại");
        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padding, padding / 2, padding, 0);
        container.addView(etNewEmail);
        container.addView(etPassword);
        builder.setView(container);

        builder.setPositiveButton("Xác nhận đổi", (dialog, which) -> {});
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String newEmail = etNewEmail.getText().toString().trim();
            String currentPassword = etPassword.getText().toString().trim();

            // Kiểm tra các ô nhập liệu không được trống
            if (newEmail.isEmpty()) {
                etNewEmail.setError("Vui lòng nhập email mới");
                etNewEmail.requestFocus();
                Toast.makeText(this, "Vui lòng nhập email mới", Toast.LENGTH_SHORT).show();
                return;
            }

            if (currentPassword.isEmpty()) {
                etPassword.setError("Vui lòng nhập mật khẩu hiện tại");
                etPassword.requestFocus();
                Toast.makeText(this, "Vui lòng nhập mật khẩu hiện tại", Toast.LENGTH_SHORT).show();
                return;
            }

            updateEmailApi(newEmail, currentPassword);
            dialog.dismiss();
        });
    }

    private void updateEmailApi(String newEmail, String currentPassword) {
        // Lấy Bearer Token từ SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");

        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        // Đóng gói request body { "email": "...", "currentPassword": "..." }
        UpdateEmailRequest request = new UpdateEmailRequest(newEmail, currentPassword);

        // Gọi API PUT /api/settings/email qua Retrofit
        RetrofitClient.getApiService().updateEmail(authHeader, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, "Đổi email thành công!", Toast.LENGTH_SHORT).show();
                    // Cập nhật lại giao diện bằng cách tải lại thông tin hồ sơ
                    fetchUserProfile();
                } else {
                    String errorMessage = "Đổi email thất bại!";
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
                    Toast.makeText(ProfileActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(ProfileActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // 🚀 HỘP THOẠI ĐỔI SỐ ĐIỆN THOẠI (PUT /api/settings/phone)
    private void showUpdatePhoneDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Đổi số điện thoại mới");

        final EditText etNewPhone = new EditText(this);
        etNewPhone.setHint("Nhập số điện thoại mới");
        etNewPhone.setInputType(InputType.TYPE_CLASS_PHONE);

        final EditText etPassword = new EditText(this);
        etPassword.setHint("Nhập mật khẩu hiện tại");
        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padding, padding / 2, padding, 0);
        container.addView(etNewPhone);
        container.addView(etPassword);
        builder.setView(container);

        builder.setPositiveButton("Xác nhận đổi", (dialog, which) -> {});
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String newPhone = etNewPhone.getText().toString().trim();
            String currentPassword = etPassword.getText().toString().trim();

            // Kiểm tra các ô nhập liệu không được trống
            if (newPhone.isEmpty()) {
                etNewPhone.setError("Vui lòng nhập số điện thoại mới");
                etNewPhone.requestFocus();
                Toast.makeText(this, "Vui lòng nhập số điện thoại mới", Toast.LENGTH_SHORT).show();
                return;
            }

            if (currentPassword.isEmpty()) {
                etPassword.setError("Vui lòng nhập mật khẩu hiện tại");
                etPassword.requestFocus();
                Toast.makeText(this, "Vui lòng nhập mật khẩu hiện tại", Toast.LENGTH_SHORT).show();
                return;
            }

            updatePhoneApi(newPhone, currentPassword);
            dialog.dismiss();
        });
    }

    private void updatePhoneApi(String newPhone, String currentPassword) {
        // Lấy Bearer Token từ SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");

        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        // Đóng gói request body { "phone": "...", "currentPassword": "..." }
        UpdatePhoneRequest request = new UpdatePhoneRequest(newPhone, currentPassword);

        // Gọi API PUT /api/settings/phone qua Retrofit
        RetrofitClient.getApiService().updatePhone(authHeader, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, "Đổi số điện thoại thành công!", Toast.LENGTH_SHORT).show();
                    // Cập nhật lại giao diện bằng cách tải lại thông tin hồ sơ
                    fetchUserProfile();
                } else {
                    String errorMessage = "Đổi số điện thoại thất bại!";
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
                    Toast.makeText(ProfileActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(ProfileActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // 🚀 HÀM GỌI API GET /api/auth/me ĐỂ ĐỒNG BỘ THÔNG TIN NGƯỜI DÙNG MỚI NHẤT VÀO CÁC Ô INPUT
    private void fetchUserProfile() {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        RetrofitClient.getApiService().getSettingsProfile(authHeader).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseStr = response.body().string();
                        JSONObject jsonObject = new JSONObject(responseStr);
                        JSONObject userObj = jsonObject.has("data") ? jsonObject.getJSONObject("data") : jsonObject;

                        String fullName = userObj.optString("fullName", userObj.optString("name", userObj.optString("displayName", "")));
                        String email = userObj.optString("email", "");
                        String phone = userObj.optString("phone", userObj.optString("phoneNumber", ""));

                        EditText etDisplayName = findViewById(R.id.etDisplayName);
                        EditText etEmail = findViewById(R.id.etEmail);
                        EditText etPhone = findViewById(R.id.etPhone);

                        if (etDisplayName != null && !fullName.isEmpty()) {
                            etDisplayName.setText(fullName);
                        }
                        if (etEmail != null && !email.isEmpty()) {
                            etEmail.setText(email);
                        }
                        if (etPhone != null && !phone.isEmpty()) {
                            etPhone.setText(phone);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                // Không báo lỗi gián đoạn trải nghiệm nếu mất kết nối khi xem hồ sơ
            }
        });
    }

    private void showDeleteAccountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận xóa tài khoản");
        builder.setMessage("Hành động này không thể hoàn tác. Vui lòng nhập mật khẩu của bạn để xác nhận:");

        final EditText etPassword = new EditText(this);
        etPassword.setHint("Nhập mật khẩu xác nhận");
        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padding, padding / 2, padding, 0);
        container.addView(etPassword);
        builder.setView(container);

        builder.setPositiveButton("Xóa tài khoản", (dialog, which) -> {});
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String password = etPassword.getText().toString().trim();

            if (password.isEmpty()) {
                etPassword.setError("Vui lòng nhập mật khẩu xác nhận");
                etPassword.requestFocus();
                Toast.makeText(ProfileActivity.this, "Vui lòng nhập mật khẩu xác nhận", Toast.LENGTH_SHORT).show();
                return;
            }

            deleteAccountApi(password);
            dialog.dismiss();
        });
    }

    private void deleteAccountApi(String password) {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;
        DeleteAccountRequest request = new DeleteAccountRequest(password);

        RetrofitClient.getApiService().deleteAccount(authHeader, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    sharedPreferences.edit().clear().apply();

                    Toast.makeText(ProfileActivity.this, "Xóa tài khoản thành công!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    String errorMessage = "Xóa tài khoản thất bại! Mật khẩu không đúng hoặc lỗi server.";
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
                    Toast.makeText(ProfileActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(ProfileActivity.this, "Lỗi kết nối Server: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}