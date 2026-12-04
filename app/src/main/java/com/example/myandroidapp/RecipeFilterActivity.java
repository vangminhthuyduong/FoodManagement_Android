package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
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

public class RecipeFilterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_filter);

        // Gọi API lấy danh sách vùng miền khi màn hình vừa mở
        fetchRegions();

        // Highlight Meals tab in bottom nav
        TextView tvNavMeals = findViewById(R.id.tvNavMeals);
        ImageView imgNavMeals = findViewById(R.id.imgNavMeals);
        if (tvNavMeals != null) {
            tvNavMeals.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavMeals.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavMeals != null) {
            imgNavMeals.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Unhighlight Fridge tab if selected by default
        TextView tvNavFridge = findViewById(R.id.tvNavFridge);
        ImageView imgNavFridge = findViewById(R.id.imgNavFridge);
        if (tvNavFridge != null) {
            tvNavFridge.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tvNavFridge.setTypeface(null, Typeface.NORMAL);
        }
        if (imgNavFridge != null) {
            imgNavFridge.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        }

        // Back button
        View btnBack = findViewById(R.id.btnBackRecipeFilter);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Apply filter button -> Gọi API GET /api/recipes với regionIds
        View btnApplyFilter = findViewById(R.id.btnApplyFilter);
        if (btnApplyFilter != null) {
            btnApplyFilter.setOnClickListener(v -> applyRegionFilter());
        }

        // Bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(RecipeFilterActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(RecipeFilterActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> 
                Toast.makeText(RecipeFilterActivity.this, "Mục Yêu thích", Toast.LENGTH_SHORT).show()
            );
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(RecipeFilterActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(RecipeFilterActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void fetchRegions() {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        RetrofitClient.getApiService().getRegions(authHeader).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseStr = response.body().string();
                        List<String> regionNames = new ArrayList<>();
                        try {
                            JSONArray jsonArray = new JSONArray(responseStr);
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject obj = jsonArray.getJSONObject(i);
                                String name = obj.has("name") ? obj.getString("name") : "";
                                if (!name.isEmpty()) regionNames.add(name);
                            }
                        } catch (Exception e1) {
                            try {
                                JSONObject jsonObject = new JSONObject(responseStr);
                                JSONArray jsonArray = null;
                                if (jsonObject.has("data")) {
                                    Object dataObj = jsonObject.get("data");
                                    if (dataObj instanceof JSONArray) {
                                        jsonArray = (JSONArray) dataObj;
                                    }
                                } else if (jsonObject.has("regions")) {
                                    jsonArray = jsonObject.getJSONArray("regions");
                                }
                                if (jsonArray != null) {
                                    for (int i = 0; i < jsonArray.length(); i++) {
                                        JSONObject obj = jsonArray.getJSONObject(i);
                                        String name = obj.has("name") ? obj.getString("name") : "";
                                        if (!name.isEmpty()) regionNames.add(name);
                                    }
                                }
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }

                        if (!regionNames.isEmpty()) {
                            Toast.makeText(RecipeFilterActivity.this, "Đã tải danh sách vùng miền lọc món", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(RecipeFilterActivity.this, "Lỗi phân tích dữ liệu vùng miền", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải danh sách vùng miền (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(RecipeFilterActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(RecipeFilterActivity.this, "Lỗi kết nối khi tải vùng miền: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyRegionFilter() {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        // Truyền query parameter regionIds chứa ID các vùng miền cách nhau bằng dấu phẩy
        String selectedRegionIds = "1,3"; // Ví dụ các ID vùng miền được người dùng chọn

        RetrofitClient.getApiService().getRecipes(authHeader, null, selectedRegionIds, 1, 20).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseStr = response.body().string();
                        List<Recipe> filteredRecipes = new ArrayList<>();
                        try {
                            JSONArray jsonArray = new JSONArray(responseStr);
                            parseRecipesJsonArray(jsonArray, filteredRecipes);
                        } catch (Exception e1) {
                            try {
                                JSONObject jsonObject = new JSONObject(responseStr);
                                JSONArray jsonArray = null;
                                if (jsonObject.has("data")) {
                                    Object dataObj = jsonObject.get("data");
                                    if (dataObj instanceof JSONArray) {
                                        jsonArray = (JSONArray) dataObj;
                                    }
                                } else if (jsonObject.has("recipes")) {
                                    jsonArray = jsonObject.getJSONArray("recipes");
                                }
                                if (jsonArray != null) {
                                    parseRecipesJsonArray(jsonArray, filteredRecipes);
                                }
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }

                        Toast.makeText(RecipeFilterActivity.this, "Đã áp dụng bộ lọc vùng miền! Tìm thấy " + filteredRecipes.size() + " món.", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RecipeFilterActivity.this, RecipeSuggestionsActivity.class);
                        startActivity(intent);
                        finish();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(RecipeFilterActivity.this, "Lỗi phân tích kết quả lọc công thức", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi áp dụng bộ lọc (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(RecipeFilterActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(RecipeFilterActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void parseRecipesJsonArray(JSONArray jsonArray, List<Recipe> list) {
        try {
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Recipe recipe = new Recipe();
                if (obj.has("id")) recipe.setId(obj.getString("id"));
                else if (obj.has("_id")) recipe.setId(obj.getString("_id"));

                if (obj.has("title")) recipe.setTitle(obj.getString("title"));
                else if (obj.has("name")) recipe.setTitle(obj.getString("name"));

                if (obj.has("meta")) recipe.setMeta(obj.getString("meta"));
                else if (obj.has("description")) recipe.setMeta(obj.getString("description"));

                if (obj.has("matchPercentage")) recipe.setMatchPercentage(obj.getInt("matchPercentage"));
                else recipe.setMatchPercentage(85);

                list.add(recipe);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
