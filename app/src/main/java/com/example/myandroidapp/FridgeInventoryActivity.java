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

public class FridgeInventoryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewIngredients;
    private FridgeAdapter fridgeAdapter;
    private final List<Ingredient> allIngredients = new ArrayList<>();
    private final List<Ingredient> filteredIngredients = new ArrayList<>();

    private EditText etSearchQuery;
    private TextView chipAll, chipVegetables, chipMeatEggs, chipSpices;
    private String selectedGroup = "Tất cả";
    private String currentKeyword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fridge_inventory);

        recyclerViewIngredients = findViewById(R.id.recyclerViewIngredients);
        etSearchQuery = findViewById(R.id.etSearchQuery);
        chipAll = findViewById(R.id.chipAll);
        chipVegetables = findViewById(R.id.chipVegetables);
        chipMeatEggs = findViewById(R.id.chipMeatEggs);
        chipSpices = findViewById(R.id.chipSpices);

        if (recyclerViewIngredients != null) {
            recyclerViewIngredients.setLayoutManager(new LinearLayoutManager(this));
            fridgeAdapter = new FridgeAdapter(filteredIngredients, new FridgeAdapter.OnItemClickListener() {
                @Override
                public void onEditClick(Ingredient ingredient) {
                    Intent intent = new Intent(FridgeInventoryActivity.this, EditIngredientActivity.class);
                    intent.putExtra("ingredient_name", ingredient.getName());
                    intent.putExtra("ingredient_group", ingredient.getCategory());
                    startActivity(intent);
                }

                @Override
                public void onPlusClick(Ingredient ingredient) {
                    Toast.makeText(FridgeInventoryActivity.this, "Tăng số lượng: " + ingredient.getName(), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onMinusClick(Ingredient ingredient) {
                    Toast.makeText(FridgeInventoryActivity.this, "Giảm số lượng: " + ingredient.getName(), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onDeleteClick(Ingredient ingredient) {
                    Toast.makeText(FridgeInventoryActivity.this, "Xóa: " + ingredient.getName(), Toast.LENGTH_SHORT).show();
                }
            });
            recyclerViewIngredients.setAdapter(fridgeAdapter);
        }

        // Setup search filter
        if (etSearchQuery != null) {
            etSearchQuery.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentKeyword = s.toString().trim();
                    filterData();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Setup group chip filters
        setupChipListeners();

        // Gọi API lấy danh sách nguyên liệu khi màn hình vừa mở
        fetchIngredients();

        // Back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeInventoryActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Xem kết quả trong tủ lạnh -> FridgeActivity
        View btnViewResultsInFridge = findViewById(R.id.btnViewResultsInFridge);
        if (btnViewResultsInFridge != null) {
            btnViewResultsInFridge.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeInventoryActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Xóa các bộ lọc -> Reset
        View btnClearAllFilters = findViewById(R.id.btnClearAllFilters);
        if (btnClearAllFilters != null) {
            btnClearAllFilters.setOnClickListener(v -> resetFilters());
        }

        View tvClearReset = findViewById(R.id.tvClearReset);
        if (tvClearReset != null) {
            tvClearReset.setOnClickListener(v -> resetFilters());
        }

        // Highlight Fridge tab in bottom nav
        TextView tvNavFridge = findViewById(R.id.tvNavFridge);
        ImageView imgNavFridge = findViewById(R.id.imgNavFridge);
        if (tvNavFridge != null) {
            tvNavFridge.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvNavFridge.setTypeface(null, Typeface.BOLD);
        }
        if (imgNavFridge != null) {
            imgNavFridge.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
        }

        // Bottom navigation listeners
        View navTabFridge = findViewById(R.id.navTabFridge);
        if (navTabFridge != null) {
            navTabFridge.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeInventoryActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeInventoryActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> 
                Toast.makeText(FridgeInventoryActivity.this, "Mục Yêu thích", Toast.LENGTH_SHORT).show()
            );
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeInventoryActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeInventoryActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void setupChipListeners() {
        View.OnClickListener chipListener = v -> {
            String group = "Tất cả";
            if (v == chipVegetables) group = "Rau củ";
            else if (v == chipMeatEggs) group = "Thịt & trứng";
            else if (v == chipSpices) group = "Gia vị";
            else if (v == chipAll) group = "Tất cả";

            selectedGroup = group;
            updateChipUI(group);
            filterData();
        };

        if (chipAll != null) chipAll.setOnClickListener(chipListener);
        if (chipVegetables != null) chipVegetables.setOnClickListener(chipListener);
        if (chipMeatEggs != null) chipMeatEggs.setOnClickListener(chipListener);
        if (chipSpices != null) chipSpices.setOnClickListener(chipListener);
    }

    private void updateChipUI(String group) {
        TextView[] chips = {chipAll, chipVegetables, chipMeatEggs, chipSpices};
        String[] groups = {"Tất cả", "Rau củ", "Thịt & trứng", "Gia vị"};

        for (int i = 0; i < chips.length; i++) {
            if (chips[i] != null) {
                if (groups[i].equals(group)) {
                    chips[i].setBackgroundResource(R.drawable.bg_chip_selected);
                    chips[i].setTextColor(ContextCompat.getColor(this, R.color.white));
                    chips[i].setTypeface(null, Typeface.BOLD);
                } else {
                    chips[i].setBackgroundResource(R.drawable.bg_chip_unselected);
                    chips[i].setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                    chips[i].setTypeface(null, Typeface.NORMAL);
                }
            }
        }
    }

    private void resetFilters() {
        selectedGroup = "Tất cả";
        currentKeyword = "";
        if (etSearchQuery != null) etSearchQuery.setText("");
        updateChipUI("Tất cả");
        filterData();
        Toast.makeText(this, "Đã đặt lại bộ lọc", Toast.LENGTH_SHORT).show();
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
                        List<Ingredient> list = new ArrayList<>();

                        try {
                            JSONArray jsonArray = new JSONArray(responseStr);
                            parseJsonArray(jsonArray, list);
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
                                    parseJsonArray(jsonArray, list);
                                }
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }

                        allIngredients.clear();
                        allIngredients.addAll(list);
                        filterData();

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(FridgeInventoryActivity.this, "Lỗi phân tích dữ liệu nguyên liệu", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải danh sách nguyên liệu (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(FridgeInventoryActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(FridgeInventoryActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void parseJsonArray(JSONArray jsonArray, List<Ingredient> list) {
        try {
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Ingredient ing = new Ingredient();
                if (obj.has("id")) ing.setId(obj.getString("id"));
                else if (obj.has("_id")) ing.setId(obj.getString("_id"));
                else if (obj.has("ingredientId")) ing.setId(obj.getString("ingredientId"));

                if (obj.has("name")) ing.setName(obj.getString("name"));
                else if (obj.has("ingredientName")) ing.setName(obj.getString("ingredientName"));

                if (obj.has("quantity")) ing.setQuantity(obj.getString("quantity"));
                if (obj.has("expiryDate")) ing.setExpiryDate(obj.getString("expiryDate"));

                if (obj.has("category")) ing.setCategory(obj.getString("category"));
                else if (obj.has("group")) ing.setCategory(obj.getString("group"));
                else if (obj.has("ingredientGroup")) ing.setCategory(obj.getString("ingredientGroup"));

                list.add(ing);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void filterData() {
        filteredIngredients.clear();
        for (Ingredient ing : allIngredients) {
            boolean matchesGroup = selectedGroup.equals("Tất cả") || 
                    (ing.getCategory() != null && ing.getCategory().equalsIgnoreCase(selectedGroup));
            
            boolean matchesKeyword = currentKeyword.isEmpty() || 
                    (ing.getName() != null && ing.getName().toLowerCase().contains(currentKeyword.toLowerCase()));

            if (matchesGroup && matchesKeyword) {
                filteredIngredients.add(ing);
            }
        }

        if (fridgeAdapter != null) {
            fridgeAdapter.notifyDataSetChanged();
        }
    }
}
