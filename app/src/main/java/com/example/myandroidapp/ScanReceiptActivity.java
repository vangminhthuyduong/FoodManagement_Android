package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScanReceiptActivity extends AppCompatActivity {

    private TextView tvReceiptItemName1, tvReceiptItemName2, tvReceiptItemName3;
    private View itemReadIngredient1, itemReadIngredient2, itemReadIngredient3;
    private final List<String> standardIngredientNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_receipt);

        tvReceiptItemName1 = findViewById(R.id.tvReceiptItemName1);
        tvReceiptItemName2 = findViewById(R.id.tvReceiptItemName2);
        tvReceiptItemName3 = findViewById(R.id.tvReceiptItemName3);
        itemReadIngredient1 = findViewById(R.id.itemReadIngredient1);
        itemReadIngredient2 = findViewById(R.id.itemReadIngredient2);
        itemReadIngredient3 = findViewById(R.id.itemReadIngredient3);

        // Gọi API lấy danh sách nguyên liệu chuẩn khi màn hình vừa mở
        fetchStandardIngredients();

        // Cho phép chạm vào từng dòng nguyên liệu đọc từ hóa đơn để chuẩn hóa tên
        if (itemReadIngredient1 != null) {
            itemReadIngredient1.setOnClickListener(v -> showStandardizeDialog(tvReceiptItemName1));
        }
        if (itemReadIngredient2 != null) {
            itemReadIngredient2.setOnClickListener(v -> showStandardizeDialog(tvReceiptItemName2));
        }
        if (itemReadIngredient3 != null) {
            itemReadIngredient3.setOnClickListener(v -> showStandardizeDialog(tvReceiptItemName3));
        }

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                Intent intent = new Intent(ScanReceiptActivity.this, AddIngredientActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        Button btnContinueCheck = findViewById(R.id.btnContinueCheckFromReceipt);
        if (btnContinueCheck != null) {
            btnContinueCheck.setOnClickListener(v -> {
                Intent intent = new Intent(ScanReceiptActivity.this, AddIngredientActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        Button btnRescan = findViewById(R.id.btnRescanOrChooseReceipt);
        if (btnRescan != null) {
            btnRescan.setOnClickListener(v -> {
                Intent intent = new Intent(ScanReceiptActivity.this, AddIngredientActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(ScanReceiptActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void showStandardizeDialog(TextView targetTextView) {
        if (targetTextView == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chuẩn hóa tên nguyên liệu hóa đơn");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_ingredient, null);
        final AutoCompleteTextView autoComplete = dialogView.findViewById(R.id.etIngredientId);
        if (autoComplete != null) {
            autoComplete.setHint("Nhập hoặc chọn tên chuẩn");
            autoComplete.setText(targetTextView.getText().toString());
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, standardIngredientNames);
            autoComplete.setAdapter(adapter);
        }
        builder.setView(dialogView);

        builder.setPositiveButton("Xác nhận", (dialog, which) -> {
            if (autoComplete != null) {
                String newName = autoComplete.getText().toString().trim();
                if (!newName.isEmpty()) {
                    targetTextView.setText(newName);
                    Toast.makeText(this, "Đã chuẩn hóa thành: " + newName, Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void fetchStandardIngredients() {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        RetrofitClient.getApiService().getIngredients(authHeader).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseStr = response.body().string();
                        List<String> names = new ArrayList<>();

                        try {
                            JSONArray jsonArray = new JSONArray(responseStr);
                            parseJsonArray(jsonArray, names);
                        } catch (Exception e1) {
                            try {
                                JSONObject jsonObject = new JSONObject(responseStr);
                                JSONArray jsonArray = null;
                                if (jsonObject.has("data")) {
                                    Object dataObj = jsonObject.get("data");
                                    if (dataObj instanceof JSONArray) {
                                        jsonArray = (JSONArray) dataObj;
                                    }
                                } else if (jsonObject.has("ingredients")) {
                                    jsonArray = jsonObject.getJSONArray("ingredients");
                                } else if (jsonObject.has("items")) {
                                    jsonArray = jsonObject.getJSONArray("items");
                                }

                                if (jsonArray != null) {
                                    parseJsonArray(jsonArray, names);
                                }
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }

                        if (!names.isEmpty()) {
                            standardIngredientNames.clear();
                            standardIngredientNames.addAll(names);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(ScanReceiptActivity.this, "Lỗi phân tích danh mục nguyên liệu chuẩn", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải danh mục nguyên liệu (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(ScanReceiptActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(ScanReceiptActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void parseJsonArray(JSONArray jsonArray, List<String> names) {
        try {
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String name = null;
                if (obj.has("name")) {
                    name = obj.getString("name");
                } else if (obj.has("ingredientName")) {
                    name = obj.getString("ingredientName");
                }

                if (name != null && !name.isEmpty() && !names.contains(name)) {
                    names.add(name);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
