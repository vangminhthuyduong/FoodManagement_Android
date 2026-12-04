package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KTkhiluuActivity extends AppCompatActivity {

    private AutoCompleteTextView autoCompleteItem1;
    private AutoCompleteTextView autoCompleteItem2;
    private AutoCompleteTextView autoCompleteItem3;
    private final List<String> ingredientNames = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ktkhiluu);

        autoCompleteItem1 = findViewById(R.id.autoCompleteItem1);
        autoCompleteItem2 = findViewById(R.id.autoCompleteItem2);
        autoCompleteItem3 = findViewById(R.id.autoCompleteItem3);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, ingredientNames);
        if (autoCompleteItem1 != null) autoCompleteItem1.setAdapter(adapter);
        if (autoCompleteItem2 != null) autoCompleteItem2.setAdapter(adapter);
        if (autoCompleteItem3 != null) autoCompleteItem3.setAdapter(adapter);

        // Gọi API lấy danh sách nguyên liệu chuẩn khi màn hình vừa mở
        fetchIngredients();

        // Header back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Save ingredients button
        Button btnSaveIngredients = findViewById(R.id.btnSaveIngredients);
        if (btnSaveIngredients != null) {
            btnSaveIngredients.setOnClickListener(v -> {
                Toast.makeText(this, "Đã lưu 3 nguyên liệu vào tủ lạnh thành công!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(KTkhiluuActivity.this, FridgeInventoryActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Back to quick add button
        Button btnBackToQuickAdd = findViewById(R.id.btnBackToQuickAdd);
        if (btnBackToQuickAdd != null) {
            btnBackToQuickAdd.setOnClickListener(v -> {
                Intent intent = new Intent(KTkhiluuActivity.this, ScanReceiptActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Switch merge listener
        Switch switchMerge = findViewById(R.id.switchMerge);
        if (switchMerge != null) {
            switchMerge.setOnCheckedChangeListener((buttonView, isChecked) -> {
                String message = isChecked ? "Đã bật: Gộp nguyên liệu trùng tên và HSD" : "Đã tắt: Giữ lô riêng biệt";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });
        }

        // Highlight Fridge tab in bottom navigation
        TextView tvNavFridge = findViewById(R.id.tvNavFridge);
        ImageView imgNavFridge = findViewById(R.id.imgNavFridge);
        if (tvNavFridge != null) {
            tvNavFridge.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavFridge.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavFridge != null) {
            imgNavFridge.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Setup bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(KTkhiluuActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(KTkhiluuActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(KTkhiluuActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(KTkhiluuActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(KTkhiluuActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void fetchIngredients() {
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
                            ingredientNames.clear();
                            ingredientNames.addAll(names);
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        } else {
                            Toast.makeText(KTkhiluuActivity.this, "Không có danh sách nguyên liệu chuẩn", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(KTkhiluuActivity.this, "Lỗi phân tích dữ liệu nguyên liệu", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải danh sách nguyên liệu (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(KTkhiluuActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(KTkhiluuActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
