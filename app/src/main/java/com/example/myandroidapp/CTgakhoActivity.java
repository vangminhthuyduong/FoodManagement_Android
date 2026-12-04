package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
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

public class CTgakhoActivity extends AppCompatActivity {

    private TextView tvHeaderTitle, tvRecipeTitle, tvRecipeDesc, tvSourceUrl, tvBadgeCookSoon;
    private ImageView btnHeaderFavorite, btnHeroFavorite, imgRecipeHero;
    private String recipeId;
    private boolean isFavoriteState = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ctgakho);

        // Get views
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvRecipeTitle = findViewById(R.id.tvRecipeTitle);
        tvRecipeDesc = findViewById(R.id.tvRecipeDesc);
        tvSourceUrl = findViewById(R.id.tvSourceUrl);
        tvBadgeCookSoon = findViewById(R.id.tvBadgeCookSoon);
        btnHeaderFavorite = findViewById(R.id.btnHeaderFavorite);
        btnHeroFavorite = findViewById(R.id.btnHeroFavorite);
        imgRecipeHero = findViewById(R.id.imgRecipeHero);

        // Get recipeId from Intent
        Intent intent = getIntent();
        if (intent != null) {
            recipeId = intent.getStringExtra("recipeId");
            if (recipeId == null) recipeId = intent.getStringExtra("id");
            if (recipeId == null) recipeId = intent.getStringExtra("RECIPE_ID");
        }
        if (recipeId == null || recipeId.isEmpty()) {
            recipeId = "1"; // Default fallback recipe id
        }

        // Header back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Favorite buttons
        if (btnHeaderFavorite != null) {
            btnHeaderFavorite.setOnClickListener(v -> toggleFavorite());
        }
        if (btnHeroFavorite != null) {
            btnHeroFavorite.setOnClickListener(v -> toggleFavorite());
        }

        // Action button 1: Thêm gừng vào mua sắm -> ShoppingListActivity
        View btnAddGingerShopping = findViewById(R.id.btnAddGingerShopping);
        if (btnAddGingerShopping != null) {
            btnAddGingerShopping.setOnClickListener(v -> {
                Toast.makeText(this, "Đã thêm gừng vào mua sắm", Toast.LENGTH_SHORT).show();
                Intent shopIntent = new Intent(CTgakhoActivity.this, ShoppingListActivity.class);
                startActivity(shopIntent);
            });
        }

        // Action button 2: Thêm vào kế hoạch bữa ăn -> PlanweekActivity
        View btnAddMealPlan = findViewById(R.id.btnAddMealPlan);
        if (btnAddMealPlan != null) {
            btnAddMealPlan.setOnClickListener(v -> {
                Toast.makeText(this, "Đã thêm vào kế hoạch bữa ăn", Toast.LENGTH_SHORT).show();
                Intent planIntent = new Intent(CTgakhoActivity.this, PlanweekActivity.class);
                startActivity(planIntent);
            });
        }

        // Action button 3: Lưu vào yêu thích
        View btnFavorite = findViewById(R.id.btnFavorite);
        if (btnFavorite != null) {
            btnFavorite.setOnClickListener(v -> toggleFavorite());
        }

        // Highlight Meals tab in bottom navigation
        TextView tvNavMeals = findViewById(R.id.tvNavMeals);
        ImageView imgNavMeals = findViewById(R.id.imgNavMeals);
        if (tvNavMeals != null) {
            tvNavMeals.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavMeals.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavMeals != null) {
            imgNavMeals.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Setup bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent navIntent = new Intent(CTgakhoActivity.this, FridgeActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent navIntent = new Intent(CTgakhoActivity.this, RecipeSuggestionsActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent navIntent = new Intent(CTgakhoActivity.this, DaLikeActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent navIntent = new Intent(CTgakhoActivity.this, TrolyBepnhaActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent navIntent = new Intent(CTgakhoActivity.this, ProfileActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        // Fetch recipe detail from API
        fetchRecipeDetail(recipeId);
    }

    private void fetchRecipeDetail(String id) {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        RetrofitClient.getApiService().getRecipeDetail(authHeader, id).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseStr = response.body().string();
                        JSONObject jsonObject = new JSONObject(responseStr);

                        JSONObject recipeObj = jsonObject;
                        if (jsonObject.has("data")) {
                            recipeObj = jsonObject.getJSONObject("data");
                        } else if (jsonObject.has("recipe")) {
                            recipeObj = jsonObject.getJSONObject("recipe");
                        }

                        displayRecipeDetail(recipeObj);

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(CTgakhoActivity.this, "Lỗi phân tích dữ liệu chi tiết công thức", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải chi tiết công thức (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(CTgakhoActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(CTgakhoActivity.this, "Lỗi kết nối khi lấy chi tiết công thức: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayRecipeDetail(JSONObject obj) {
        try {
            // Recipe Title
            String title = "";
            if (obj.has("title")) title = obj.getString("title");
            else if (obj.has("name")) title = obj.getString("name");

            if (!title.isEmpty()) {
                if (tvRecipeTitle != null) tvRecipeTitle.setText(title);
                if (tvHeaderTitle != null) tvHeaderTitle.setText(title);
            }

            // Recipe Description
            String desc = "";
            if (obj.has("description")) desc = obj.getString("description");
            else if (obj.has("meta")) desc = obj.getString("meta");

            if (!desc.isEmpty() && tvRecipeDesc != null) {
                tvRecipeDesc.setText(desc);
            }

            // Source URL
            if (obj.has("sourceUrl") || obj.has("source_url")) {
                String sourceUrl = obj.has("sourceUrl") ? obj.getString("sourceUrl") : obj.getString("source_url");
                if (sourceUrl != null && !sourceUrl.trim().isEmpty() && tvSourceUrl != null) {
                    tvSourceUrl.setText("Link nguồn: " + sourceUrl);
                    tvSourceUrl.setVisibility(View.VISIBLE);
                    tvSourceUrl.setOnClickListener(v -> {
                        try {
                            Intent urlIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(sourceUrl));
                            startActivity(urlIntent);
                        } catch (Exception e) {
                            Toast.makeText(CTgakhoActivity.this, "Không thể mở đường dẫn nguồn", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            // Favorite Status
            if (obj.has("isFavorite")) {
                isFavoriteState = obj.getBoolean("isFavorite");
            } else if (obj.has("favorite")) {
                isFavoriteState = obj.getBoolean("favorite");
            }
            updateFavoriteUI();

            // Should cook soon badge
            boolean cookSoon = false;
            if (obj.has("shouldCookSoon")) cookSoon = obj.getBoolean("shouldCookSoon");
            else if (obj.has("cookSoon")) cookSoon = obj.getBoolean("cookSoon");
            if (tvBadgeCookSoon != null) {
                tvBadgeCookSoon.setVisibility(cookSoon ? View.VISIBLE : View.GONE);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void toggleFavorite() {
        if (recipeId == null || recipeId.trim().isEmpty()) {
            Toast.makeText(this, "Mã công thức không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        int recipeIdInt;
        try {
            recipeIdInt = Integer.parseInt(recipeId);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Mã công thức phải là số nguyên!", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(CTgakhoActivity.this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        if (isFavoriteState) {
            // Delete favorite (DELETE /api/favorites/{recipeId})
            RetrofitClient.getApiService().deleteFavorite(authHeader, recipeIdInt).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    if (response.isSuccessful() && response.code() == 200) {
                        String message = "Đã bỏ khỏi danh sách yêu thích";
                        if (response.body() != null) {
                            try {
                                String bodyStr = response.body().string();
                                JSONObject jsonObject = new JSONObject(bodyStr);
                                if (jsonObject.has("message")) {
                                    message = jsonObject.getString("message");
                                }
                            } catch (Exception ignored) {}
                        }

                        isFavoriteState = false;
                        updateFavoriteUI();
                        Toast.makeText(CTgakhoActivity.this, message, Toast.LENGTH_SHORT).show();
                    } else {
                        int code = response.code();
                        String errorMessage = "";
                        if (response.errorBody() != null) {
                            try {
                                String errorJson = response.errorBody().string();
                                JSONObject jsonObj = new JSONObject(errorJson);
                                if (jsonObj.has("message")) {
                                    errorMessage = jsonObj.getString("message");
                                } else if (jsonObj.has("error")) {
                                    errorMessage = jsonObj.getString("error");
                                }
                            } catch (Exception ignored) {}
                        }

                        switch (code) {
                            case 400:
                                if (errorMessage.isEmpty()) errorMessage = "ID công thức không hợp lệ! (400)";
                                Toast.makeText(CTgakhoActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                            case 401:
                                Toast.makeText(CTgakhoActivity.this, "Chưa đăng nhập hoặc phiên làm việc đã hết hạn! (401)", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(CTgakhoActivity.this, LoginActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                                break;
                            default:
                                if (errorMessage.isEmpty()) errorMessage = "Bỏ yêu thích thất bại (Mã lỗi: " + code + ")";
                                Toast.makeText(CTgakhoActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    Toast.makeText(CTgakhoActivity.this, "Lỗi kết nối khi bỏ yêu thích: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Add favorite (POST /api/favorites/{recipeId})
            RetrofitClient.getApiService().addFavorite(authHeader, recipeIdInt).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        int code = response.code();
                        String message = (code == 201) ? "Đã thêm công thức vào danh sách yêu thích!" : "Công thức đã có trong danh sách yêu thích!";
                        if (response.body() != null) {
                            try {
                                String bodyStr = response.body().string();
                                JSONObject jsonObject = new JSONObject(bodyStr);
                                if (jsonObject.has("message")) {
                                    message = jsonObject.getString("message");
                                }
                            } catch (Exception ignored) {}
                        }

                        isFavoriteState = true;
                        updateFavoriteUI();
                        Toast.makeText(CTgakhoActivity.this, message, Toast.LENGTH_SHORT).show();
                    } else {
                        int code = response.code();
                        String errorMessage = "";
                        if (response.errorBody() != null) {
                            try {
                                String errorJson = response.errorBody().string();
                                JSONObject jsonObj = new JSONObject(errorJson);
                                if (jsonObj.has("message")) {
                                    errorMessage = jsonObj.getString("message");
                                } else if (jsonObj.has("error")) {
                                    errorMessage = jsonObj.getString("error");
                                }
                            } catch (Exception ignored) {}
                        }

                        switch (code) {
                            case 400:
                                if (errorMessage.isEmpty()) errorMessage = "Mã công thức không hợp lệ! (400)";
                                Toast.makeText(CTgakhoActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                            case 401:
                                Toast.makeText(CTgakhoActivity.this, "Chưa đăng nhập hoặc phiên làm việc đã hết hạn!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(CTgakhoActivity.this, LoginActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                                break;
                            case 404:
                                if (errorMessage.isEmpty()) errorMessage = "Không tìm thấy công thức! (404)";
                                Toast.makeText(CTgakhoActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                            default:
                                if (errorMessage.isEmpty()) errorMessage = "Lưu yêu thích thất bại (Mã lỗi: " + code + ")";
                                Toast.makeText(CTgakhoActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    Toast.makeText(CTgakhoActivity.this, "Lỗi kết nối khi lưu yêu thích: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateFavoriteUI() {
        int color = isFavoriteState ? ContextCompat.getColor(this, R.color.primary_green) : ContextCompat.getColor(this, R.color.text_secondary);
        if (btnHeaderFavorite != null) {
            btnHeaderFavorite.setColorFilter(color);
        }
        if (btnHeroFavorite != null) {
            btnHeroFavorite.setColorFilter(color);
        }
    }
}
