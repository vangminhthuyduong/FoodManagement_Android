package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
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

public class MealsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewMeals;
    private RecipeAdapter recipeAdapter;
    private final List<Recipe> recipeList = new ArrayList<>();
    private EditText etSearchMeals;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meals);

        recyclerViewMeals = findViewById(R.id.recyclerViewMeals);
        etSearchMeals = findViewById(R.id.etSearchMeals);

        if (recyclerViewMeals != null) {
            recyclerViewMeals.setLayoutManager(new LinearLayoutManager(this));
            recipeAdapter = new RecipeAdapter(
                    recipeList,
                    recipe -> {
                        Toast.makeText(MealsActivity.this, "Chọn món: " + recipe.getTitle(), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MealsActivity.this, DetailRmxtoiActivity.class);
                        startActivity(intent);
                    },
                    (recipe, position) -> {
                        if (recipe.isFavorite()) {
                            removeRecipeFromFavorites(recipe, position);
                        } else {
                            saveRecipeToFavorites(recipe, position);
                        }
                    }
            );
            recyclerViewMeals.setAdapter(recipeAdapter);
        }

        // Gọi API lấy danh sách công thức khi màn hình vừa mở
        fetchRecipes("");

        // Lắng nghe sự kiện nhập từ khóa tìm kiếm
        if (etSearchMeals != null) {
            etSearchMeals.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String query = s.toString().trim();
                    fetchRecipes(query);
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Back button -> finish()
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Header calendar button -> PlanweekActivity
        View btnCalendar = findViewById(R.id.btnCalendar);
        if (btnCalendar != null) {
            btnCalendar.setOnClickListener(v -> {
                Intent intent = new Intent(MealsActivity.this, PlanweekActivity.class);
                startActivity(intent);
            });
        }

        // Search bar -> RecipeFilterActivity
        View layoutSearchBar = findViewById(R.id.layoutSearchBar);
        if (layoutSearchBar != null) {
            layoutSearchBar.setOnClickListener(v -> {
                Intent intent = new Intent(MealsActivity.this, RecipeFilterActivity.class);
                startActivity(intent);
            });
        }

        // Profile summary -> MemberProfileActivity
        View layoutProfileSummary = findViewById(R.id.layoutProfileSummary);
        if (layoutProfileSummary != null) {
            layoutProfileSummary.setOnClickListener(v -> {
                Intent intent = new Intent(MealsActivity.this, MemberProfileActivity.class);
                startActivity(intent);
            });
        }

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

        // Setup bottom navigation click listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(MealsActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(MealsActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(MealsActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(MealsActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void fetchRecipes(String searchQuery) {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        RetrofitClient.getApiService().getRecipeRecommendations(authHeader, searchQuery, null, 1, 20).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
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
                                } else if (jsonObject.has("recipes")) {
                                    jsonArray = jsonObject.getJSONArray("recipes");
                                } else if (jsonObject.has("items")) {
                                    jsonArray = jsonObject.getJSONArray("items");
                                } else if (jsonObject.has("recommendations")) {
                                    jsonArray = jsonObject.getJSONArray("recommendations");
                                }

                                if (jsonArray != null) {
                                    parseRecipesJsonArray(jsonArray, list);
                                }
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }

                        recipeList.clear();
                        recipeList.addAll(list);
                        if (recipeAdapter != null) {
                            recipeAdapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(MealsActivity.this, "Lỗi phân tích dữ liệu gợi ý món ăn", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải gợi ý món ăn (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(MealsActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(MealsActivity.this, "Lỗi kết nối khi gọi API gợi ý: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
                else recipe.setMatchPercentage(85); // Mặc định 85%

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
                if (obj.has("allergyWarning")) {
                    allergy = obj.getString("allergyWarning");
                } else if (obj.has("allergy")) {
                    allergy = obj.getString("allergy");
                } else if (obj.has("allergyInfo")) {
                    allergy = obj.getString("allergyInfo");
                } else if (obj.has("allergens")) {
                    Object algObj = obj.get("allergens");
                    if (algObj instanceof JSONArray) {
                        JSONArray algArr = (JSONArray) algObj;
                        List<String> algList = new ArrayList<>();
                        for (int k = 0; k < algArr.length(); k++) {
                            algList.add(algArr.getString(k));
                        }
                        allergy = TextUtils.join(", ", algList);
                    } else if (algObj instanceof String) {
                        allergy = (String) algObj;
                    }
                }
                recipe.setAllergyWarning(allergy);

                // Parse isFavorite
                boolean favoriteState = false;
                if (obj.has("isFavorite")) {
                    favoriteState = obj.getBoolean("isFavorite");
                } else if (obj.has("favorite")) {
                    favoriteState = obj.getBoolean("favorite");
                } else if (obj.has("is_favorite")) {
                    favoriteState = obj.getBoolean("is_favorite");
                }
                recipe.setFavorite(favoriteState);

                list.add(recipe);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveRecipeToFavorites(Recipe recipe, int position) {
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
            Intent intent = new Intent(MealsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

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

                    recipe.setFavorite(true);
                    if (recipeAdapter != null) {
                        recipeAdapter.notifyItemChanged(position);
                    }
                    Toast.makeText(MealsActivity.this, message, Toast.LENGTH_SHORT).show();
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
                            Toast.makeText(MealsActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            break;
                        case 401:
                            Toast.makeText(MealsActivity.this, "Chưa đăng nhập hoặc phiên làm việc đã hết hạn!", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(MealsActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                            break;
                        case 404:
                            if (errorMessage.isEmpty()) errorMessage = "Không tìm thấy công thức! (404)";
                            Toast.makeText(MealsActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            break;
                        default:
                            if (errorMessage.isEmpty()) errorMessage = "Lưu yêu thích thất bại (Mã lỗi: " + code + ")";
                            Toast.makeText(MealsActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            break;
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(MealsActivity.this, "Lỗi kết nối khi lưu yêu thích: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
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
            Intent intent = new Intent(MealsActivity.this, LoginActivity.class);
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

                    recipe.setFavorite(false);
                    if (recipeAdapter != null) {
                        recipeAdapter.notifyItemChanged(position);
                    }
                    Toast.makeText(MealsActivity.this, message, Toast.LENGTH_SHORT).show();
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
                            Toast.makeText(MealsActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            break;
                        case 401:
                            Toast.makeText(MealsActivity.this, "Chưa đăng nhập hoặc phiên làm việc đã hết hạn! (401)", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(MealsActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                            break;
                        default:
                            if (errorMessage.isEmpty()) errorMessage = "Bỏ yêu thích thất bại (Mã lỗi: " + code + ")";
                            Toast.makeText(MealsActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            break;
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(MealsActivity.this, "Lỗi kết nối khi bỏ yêu thích: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
