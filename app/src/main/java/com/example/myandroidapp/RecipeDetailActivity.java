package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecipeDetailActivity extends AppCompatActivity {

    private TextView tvHeaderTitle, tvRecipeName, tvRecipeDesc, tvSourceUrl, tvBadgeCookSoon;
    private ImageView btnHeaderFavorite, btnHeroFavorite, imgRecipeHero;
    private LinearLayout cardIngredients;
    private String recipeId;
    private boolean isFavoriteState = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        // Get views
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvRecipeName = findViewById(R.id.tvRecipeName);
        tvRecipeDesc = findViewById(R.id.tvRecipeDesc);
        tvSourceUrl = findViewById(R.id.tvSourceUrl);
        tvBadgeCookSoon = findViewById(R.id.tvBadgeCookSoon);
        btnHeaderFavorite = findViewById(R.id.btnHeaderFavorite);
        btnHeroFavorite = findViewById(R.id.btnHeroFavorite);
        imgRecipeHero = findViewById(R.id.imgRecipeHero);
        cardIngredients = findViewById(R.id.cardIngredients);

        // Get recipeId from Intent
        Intent intent = getIntent();
        if (intent != null) {
            recipeId = intent.getStringExtra("recipeId");
            if (recipeId == null) recipeId = intent.getStringExtra("id");
            if (recipeId == null) recipeId = intent.getStringExtra("RECIPE_ID");
        }
        if (recipeId == null || recipeId.isEmpty()) {
            recipeId = "1"; // Fallback default recipe id
        }

        // Header back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Header favorite button
        if (btnHeaderFavorite != null) {
            btnHeaderFavorite.setOnClickListener(v -> toggleFavorite());
        }
        if (btnHeroFavorite != null) {
            btnHeroFavorite.setOnClickListener(v -> toggleFavorite());
        }

        // Action buttons
        View btnAddOysterShopping = findViewById(R.id.btnAddOysterShopping);
        if (btnAddOysterShopping != null) {
            btnAddOysterShopping.setOnClickListener(v -> {
                Intent shopIntent = new Intent(RecipeDetailActivity.this, ShoppingListActivity.class);
                startActivity(shopIntent);
            });
        }

        View btnAddToMealPlan = findViewById(R.id.btnAddToMealPlan);
        if (btnAddToMealPlan != null) {
            btnAddToMealPlan.setOnClickListener(v -> {
                Intent planIntent = new Intent(RecipeDetailActivity.this, PlanweekActivity.class);
                startActivity(planIntent);
            });
        }

        View btnViewCookingGuide = findViewById(R.id.btnViewCookingGuide);
        if (btnViewCookingGuide != null) {
            btnViewCookingGuide.setOnClickListener(v -> {
                Intent guideIntent = new Intent(RecipeDetailActivity.this, DetailRmxtoiActivity.class);
                startActivity(guideIntent);
            });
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
                Intent navIntent = new Intent(RecipeDetailActivity.this, FridgeActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent navIntent = new Intent(RecipeDetailActivity.this, RecipeSuggestionsActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent navIntent = new Intent(RecipeDetailActivity.this, EmptyFavoritesActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent navIntent = new Intent(RecipeDetailActivity.this, TrolyBepnhaActivity.class);
                startActivity(navIntent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent navIntent = new Intent(RecipeDetailActivity.this, ProfileActivity.class);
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

                        // If response wrapped in "data" or "recipe"
                        JSONObject recipeObj = jsonObject;
                        if (jsonObject.has("data")) {
                            recipeObj = jsonObject.getJSONObject("data");
                        } else if (jsonObject.has("recipe")) {
                            recipeObj = jsonObject.getJSONObject("recipe");
                        }

                        displayRecipeDetail(recipeObj);

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(RecipeDetailActivity.this, "Lỗi phân tích dữ liệu chi tiết công thức", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải chi tiết công thức (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(RecipeDetailActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(RecipeDetailActivity.this, "Lỗi kết nối khi lấy chi tiết công thức: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
                if (tvRecipeName != null) tvRecipeName.setText(title);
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
                            Toast.makeText(RecipeDetailActivity.this, "Không thể mở đường dẫn nguồn", Toast.LENGTH_SHORT).show();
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

            // Parse Ingredients (available & missing)
            if (obj.has("ingredients") && cardIngredients != null) {
                JSONArray ingredientsArr = obj.getJSONArray("ingredients");
                if (ingredientsArr.length() > 0) {
                    cardIngredients.removeAllViews();
                    for (int i = 0; i < ingredientsArr.length(); i++) {
                        JSONObject ing = ingredientsArr.getJSONObject(i);
                        String ingName = ing.has("name") ? ing.getString("name") : (ing.has("title") ? ing.getString("title") : "");
                        String ingAmount = ing.has("amount") ? ing.getString("amount") : (ing.has("quantity") ? ing.getString("quantity") : "");
                        boolean inFridge = ing.has("inFridge") ? ing.getBoolean("inFridge") : (ing.has("available") ? ing.getBoolean("available") : true);

                        View itemView = createIngredientItemView(ingName, ingAmount, inFridge);
                        cardIngredients.addView(itemView);

                        if (i < ingredientsArr.length() - 1) {
                            View divider = new View(this);
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT, 1);
                            lp.setMargins(0, 12, 0, 12);
                            divider.setLayoutParams(lp);
                            divider.setBackgroundColor(ContextCompat.getColor(this, R.color.border_color));
                            cardIngredients.addView(divider);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private View createIngredientItemView(String name, String amount, boolean inFridge) {
        RelativeLayout layout = new RelativeLayout(this);
        layout.setPadding(0, 12, 0, 12);

        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        RelativeLayout.LayoutParams textParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        textParams.addRule(RelativeLayout.ALIGN_PARENT_START);
        textLayout.setLayoutParams(textParams);

        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
        tvName.setTextSize(14);
        tvName.setTypeface(null, Typeface.BOLD);
        textLayout.addView(tvName);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(inFridge ? "Đã có trong tủ lạnh" : "Còn thiếu");
        tvStatus.setTextColor(inFridge ? ContextCompat.getColor(this, R.color.primary_green) : Color.parseColor("#DC2626"));
        tvStatus.setTextSize(12);
        textLayout.addView(tvStatus);

        layout.addView(textLayout);

        if (amount != null && !amount.isEmpty()) {
            TextView tvAmount = new TextView(this);
            tvAmount.setText(amount);
            tvAmount.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
            tvAmount.setTextSize(14);
            tvAmount.setTypeface(null, Typeface.BOLD);

            RelativeLayout.LayoutParams amtParams = new RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
            amtParams.addRule(RelativeLayout.ALIGN_PARENT_END);
            amtParams.addRule(RelativeLayout.CENTER_VERTICAL);
            tvAmount.setLayoutParams(amtParams);

            layout.addView(tvAmount);
        }

        return layout;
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
            startActivity(new Intent(RecipeDetailActivity.this, LoginActivity.class));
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
                        Toast.makeText(RecipeDetailActivity.this, message, Toast.LENGTH_SHORT).show();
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
                                Toast.makeText(RecipeDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                            case 401:
                                Toast.makeText(RecipeDetailActivity.this, "Chưa đăng nhập hoặc phiên làm việc đã hết hạn! (401)", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(RecipeDetailActivity.this, LoginActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                                break;
                            default:
                                if (errorMessage.isEmpty()) errorMessage = "Bỏ yêu thích thất bại (Mã lỗi: " + code + ")";
                                Toast.makeText(RecipeDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    Toast.makeText(RecipeDetailActivity.this, "Lỗi kết nối khi bỏ yêu thích: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(RecipeDetailActivity.this, message, Toast.LENGTH_SHORT).show();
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
                                Toast.makeText(RecipeDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                            case 401:
                                Toast.makeText(RecipeDetailActivity.this, "Chưa đăng nhập hoặc phiên làm việc đã hết hạn!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(RecipeDetailActivity.this, LoginActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                                break;
                            case 404:
                                if (errorMessage.isEmpty()) errorMessage = "Không tìm thấy công thức! (404)";
                                Toast.makeText(RecipeDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                            default:
                                if (errorMessage.isEmpty()) errorMessage = "Lưu yêu thích thất bại (Mã lỗi: " + code + ")";
                                Toast.makeText(RecipeDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                break;
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    Toast.makeText(RecipeDetailActivity.this, "Lỗi kết nối khi lưu yêu thích: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
