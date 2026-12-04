package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddIngredientActivity extends AppCompatActivity {

    private final List<String> standardIngredientNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ingredient);

        // Gọi API lấy danh sách nguyên liệu chuẩn khi màn hình vừa mở để hỗ trợ đối chiếu/thêm thủ công
        fetchStandardIngredients();

        // Back arrow -> Return to EmptyFridgeActivity
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, EmptyFridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Option 1: Chụp ảnh nguyên liệu -> PhotoAnalysisActivity
        View optionCamera = findViewById(R.id.optionCamera);
        if (optionCamera != null) {
            optionCamera.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, PhotoAnalysisActivity.class);
                startActivity(intent);
            });
        }

        // Option 2: Chọn ảnh từ thư viện -> PhotoAnalysisActivity
        View optionGallery = findViewById(R.id.optionGallery);
        if (optionGallery != null) {
            optionGallery.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, PhotoAnalysisActivity.class);
                startActivity(intent);
            });
        }

        // Option 3: Quét hóa đơn -> ScanReceiptActivity
        View optionInvoice = findViewById(R.id.optionInvoice);
        if (optionInvoice != null) {
            optionInvoice.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, ScanReceiptActivity.class);
                startActivity(intent);
            });
        }

        // Manual alternative button -> ManualAddIngredientActivity
        View btnManualAlternative = findViewById(R.id.btnManualAlternative);
        if (btnManualAlternative != null) {
            btnManualAlternative.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, ManualAddIngredientActivity.class);
                startActivity(intent);
            });
        }

        // Bottom Navigation Listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, EmptyFridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(AddIngredientActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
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
                        Toast.makeText(AddIngredientActivity.this, "Lỗi phân tích danh mục nguyên liệu chuẩn", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải danh mục nguyên liệu (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(AddIngredientActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(AddIngredientActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
