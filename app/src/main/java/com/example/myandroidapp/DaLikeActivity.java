package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DaLikeActivity extends AppCompatActivity {

    private RecyclerView recyclerViewFavorites;
    private RecipeAdapter recipeAdapter;
    private final List<Recipe> favoriteList = new ArrayList<>();
    private EditText etSearchRecipe;

    private int currentPage = 1;
    private int limitPage = 20;
    private String currentRegionIds = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dalike);

        recyclerViewFavorites = findViewById(R.id.recyclerViewFavorites);
        etSearchRecipe = findViewById(R.id.etSearchRecipe);

        if (recyclerViewFavorites != null) {
            recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(this));
            recipeAdapter = new RecipeAdapter(
                    favoriteList,
                    recipe -> {
                        Intent intent = new Intent(DaLikeActivity.this, RecipeDetailActivity.class);
                        intent.putExtra("recipeId", recipe.getId());
                        startActivity(intent);
                    },
                    (recipe, position) -> removeRecipeFromFavorites(recipe, position)
            );
            recyclerViewFavorites.setAdapter(recipeAdapter);
        }

        // Back button -> return to previous screen
        View btnBackDaLike = findViewById(R.id.btnBackDaLike);
        if (btnBackDaLike != null) {
            btnBackDaLike.setOnClickListener(v -> finish());
        }

        // Calendar button -> Plan week
        View btnCalendar = findViewById(R.id.btnCalendar);
        if (btnCalendar != null) {
            btnCalendar.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, PlanweekActivity.class);
                startActivity(intent);
            });
        }

        // Filter button -> Recipe filter
        View btnFilter = findViewById(R.id.btnFilter);
        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, RecipeFilterActivity.class);
                startActivity(intent);
            });
        }

        // Search text watcher
        if (etSearchRecipe != null) {
            etSearchRecipe.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    fetchFavorites(s.toString().trim());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Add to week row -> Plan week
        View rowAddToWeek = findViewById(R.id.rowAddToWeek);
        if (rowAddToWeek != null) {
            rowAddToWeek.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, PlanweekActivity.class);
                startActivity(intent);
            });
        }

        // Gỏi gà đậu phộng card / image -> ThaydpActivity
        View cardGoiGaDaLike = findViewById(R.id.cardGoiGaDaLike);
        if (cardGoiGaDaLike != null) {
            cardGoiGaDaLike.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, ThaydpActivity.class);
                startActivity(intent);
            });
        }
        View imgGoiGaDaLike = findViewById(R.id.imgGoiGaDaLike);
        if (imgGoiGaDaLike != null) {
            imgGoiGaDaLike.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, ThaydpActivity.class);
                startActivity(intent);
            });
        }

        // Rau muống xào tỏi card / image -> DetailRmxtoiActivity
        View cardRauMuongDaLike = findViewById(R.id.cardRauMuongDaLike);
        if (cardRauMuongDaLike != null) {
            cardRauMuongDaLike.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, DetailRmxtoiActivity.class);
                startActivity(intent);
            });
        }
        View imgRauMuongDaLike = findViewById(R.id.imgRauMuongDaLike);
        if (imgRauMuongDaLike != null) {
            imgRauMuongDaLike.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, DetailRmxtoiActivity.class);
                startActivity(intent);
            });
        }

        // Trứng xào cà chua card / image -> CTtrungActivity
        View cardTrungXaoDaLike = findViewById(R.id.cardTrungXaoDaLike);
        if (cardTrungXaoDaLike != null) {
            cardTrungXaoDaLike.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, CTtrungActivity.class);
                startActivity(intent);
            });
        }
        View imgTrungXaoDaLike = findViewById(R.id.imgTrungXaoDaLike);
        if (imgTrungXaoDaLike != null) {
            imgTrungXaoDaLike.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, CTtrungActivity.class);
                startActivity(intent);
            });
        }

        // Favorite heart buttons
        View.OnClickListener favClickListener = v -> Toast.makeText(this, "Đã cập nhật danh sách yêu thích", Toast.LENGTH_SHORT).show();
        int[] favButtonIds = {R.id.btnFav1, R.id.btnFav2, R.id.btnFav3};
        for (int id : favButtonIds) {
            View view = findViewById(id);
            if (view != null) {
                view.setOnClickListener(favClickListener);
            }
        }

        // Highlight Favorites tab in bottom navigation
        TextView tvNavFavorites = findViewById(R.id.tvNavFavorites);
        ImageView imgNavFavorites = findViewById(R.id.imgNavFavorites);
        if (tvNavFavorites != null) {
            tvNavFavorites.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavFavorites.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavFavorites != null) {
            imgNavFavorites.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Setup bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                // Already here
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(DaLikeActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Fetch favorites when activity opens
        fetchFavorites(etSearchRecipe != null ? etSearchRecipe.getText().toString().trim() : "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh favorites list when returning to activity
        fetchFavorites(etSearchRecipe != null ? etSearchRecipe.getText().toString().trim() : "");
    }

    private void fetchFavorites(String searchQuery) {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Chưa đăng nhập, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(DaLikeActivity.this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        RetrofitClient.getApiService().getFavorites(authHeader, searchQuery, currentRegionIds, currentPage, limitPage)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        int code = response.code();
                        if (code == 401) {
                            Toast.makeText(DaLikeActivity.this, "Phiên làm việc hết hạn hoặc chưa đăng nhập! (Mã 401)", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(DaLikeActivity.this, LoginActivity.class));
                            finish();
                            return;
                        }

                        if (code == 400) {
                            Toast.makeText(DaLikeActivity.this, "Tham số yêu cầu không hợp lệ! (Mã lỗi 400)", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                String responseStr = response.body().string();
                                List<Recipe> list = new ArrayList<>();

                                try {
                                    JSONArray jsonArray = new JSONArray(responseStr);
                                    parseRecipesJsonArray(jsonArray, list);
                                } catch (Exception e1) {
                                    try {
                                        JSONObject jsonObject = new JSONObject(responseStr);
                                        JSONArray jsonArray = null;
                                        if (jsonObject.has("data")) {
                                            Object dataObj = jsonObject.get("data");
                                            if (dataObj instanceof JSONArray) {
                                                jsonArray = (JSONArray) dataObj;
                                            }
                                        } else if (jsonObject.has("favorites")) {
                                            jsonArray = jsonObject.getJSONArray("favorites");
                                        } else if (jsonObject.has("recipes")) {
                                            jsonArray = jsonObject.getJSONArray("recipes");
                                        } else if (jsonObject.has("items")) {
                                            jsonArray = jsonObject.getJSONArray("items");
                                        }

                                        if (jsonArray != null) {
                                            parseRecipesJsonArray(jsonArray, list);
                                        }
                                    } catch (Exception e2) {
                                        e2.printStackTrace();
                                    }
                                }

                                if (list.isEmpty()) {
                                    // Redirect to EmptyFavoritesActivity if list is empty
                                    Intent intent = new Intent(DaLikeActivity.this, EmptyFavoritesActivity.class);
                                    startActivity(intent);
                                    finish();
                                    return;
                                }

                                favoriteList.clear();
                                favoriteList.addAll(list);
                                if (recipeAdapter != null) {
                                    recipeAdapter.notifyDataSetChanged();
                                }

                            } catch (Exception e) {
                                e.printStackTrace();
                                Toast.makeText(DaLikeActivity.this, "Lỗi phân tích dữ liệu danh sách yêu thích", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            String errorMsg = "Lỗi tải danh sách yêu thích (Mã lỗi: " + code + ")";
                            Toast.makeText(DaLikeActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                        Toast.makeText(DaLikeActivity.this, "Lỗi kết nối khi tải danh sách yêu thích: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
                else if (obj.has("recipeId")) recipe.setId(obj.getString("recipeId"));

                if (obj.has("title")) recipe.setTitle(obj.getString("title"));
                else if (obj.has("name")) recipe.setTitle(obj.getString("name"));

                if (obj.has("meta")) recipe.setMeta(obj.getString("meta"));
                else if (obj.has("description")) recipe.setMeta(obj.getString("description"));
                else if (obj.has("category")) recipe.setMeta(obj.getString("category"));

                if (obj.has("matchPercentage")) recipe.setMatchPercentage(obj.getInt("matchPercentage"));
                else if (obj.has("match")) recipe.setMatchPercentage(obj.getInt("match"));
                else if (obj.has("matchRate")) recipe.setMatchPercentage(obj.getInt("matchRate"));
                else recipe.setMatchPercentage(85);

                // Parse missingIngredients
                List<String> missingList = new ArrayList<>();
                if (obj.has("missingIngredients")) {
                    Object missingObj = obj.get("missingIngredients");
                    if (missingObj instanceof JSONArray) {
                        JSONArray missingArr = (JSONArray) missingObj;
                        for (int j = 0; j < missingArr.length(); j++) {
                            Object item = missingArr.get(j);
                            if (item instanceof String) {
                                missingList.add((String) item);
                            } else if (item instanceof JSONObject) {
                                JSONObject ingObj = (JSONObject) item;
                                if (ingObj.has("name")) missingList.add(ingObj.getString("name"));
                                else if (ingObj.has("title")) missingList.add(ingObj.getString("title"));
                            }
                        }
                    }
                }
                recipe.setMissingIngredients(missingList);

                // Parse shouldCookSoon
                boolean cookSoon = false;
                if (obj.has("shouldCookSoon")) cookSoon = obj.getBoolean("shouldCookSoon");
                else if (obj.has("cookSoon")) cookSoon = obj.getBoolean("cookSoon");
                else if (obj.has("isCookSoon")) cookSoon = obj.getBoolean("isCookSoon");
                recipe.setShouldCookSoon(cookSoon);

                // Parse allergyWarning
                String allergy = null;
                if (obj.has("allergyWarning")) allergy = obj.getString("allergyWarning");
                else if (obj.has("allergy")) allergy = obj.getString("allergy");
                else if (obj.has("allergyInfo")) allergy = obj.getString("allergyInfo");
                recipe.setAllergyWarning(allergy);

                // In DaLikeActivity, all items are favorites
                recipe.setFavorite(true);

                list.add(recipe);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void removeRecipeFromFavorites(Recipe recipe, int position) {
        if (recipe == null || recipe.getId() == null || recipe.getId().trim().isEmpty()) {
            Toast.makeText(this, "Mã công thức không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        int recipeIdInt;
        try {
            recipeIdInt = Integer.parseInt(recipe.getId());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Mã công thức phải là số nguyên!", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DaLikeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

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

                    if (position >= 0 && position < favoriteList.size()) {
                        favoriteList.remove(position);
                        if (recipeAdapter != null) {
                            recipeAdapter.notifyItemRemoved(position);
                            recipeAdapter.notifyItemRangeChanged(position, favoriteList.size());
                        }
                    }

                    Toast.makeText(DaLikeActivity.this, message, Toast.LENGTH_SHORT).show();

                    // If list becomes empty, redirect to EmptyFavoritesActivity (keeping meal plans intact)
                    if (favoriteList.isEmpty()) {
                        Intent intent = new Intent(DaLikeActivity.this, EmptyFavoritesActivity.class);
                        startActivity(intent);
                        finish();
                    }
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
                            Toast.makeText(DaLikeActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            break;
                        case 401:
                            Toast.makeText(DaLikeActivity.this, "Chưa đăng nhập hoặc phiên làm việc hết hạn! (401)", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(DaLikeActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                            break;
                        default:
                            if (errorMessage.isEmpty()) errorMessage = "Bỏ yêu thích thất bại (Mã lỗi: " + code + ")";
                            Toast.makeText(DaLikeActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            break;
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(DaLikeActivity.this, "Lỗi kết nối khi bỏ yêu thích: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
