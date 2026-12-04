package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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

public class FridgeActivity extends AppCompatActivity {

    private RecyclerView rvFridgeItems;
    private FridgeAdapter fridgeAdapter;
    private List<Ingredient> ingredientList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fridge);

        // Giữ nguyên số liệu cũ (mock data mặc định)
        loadDefaultSampleData();

        // RecyclerView Setup
        rvFridgeItems = findViewById(R.id.rvFridgeItems);
        if (rvFridgeItems != null) {
            rvFridgeItems.setLayoutManager(new LinearLayoutManager(this));
            fridgeAdapter = new FridgeAdapter(ingredientList, new FridgeAdapter.OnItemClickListener() {
                @Override
                public void onEditClick(Ingredient ingredient) {
                    showEditIngredientDialog(ingredient);
                }

                @Override
                public void onPlusClick(Ingredient ingredient) {
                    updateQuantity(ingredient, 1);
                }

                @Override
                public void onMinusClick(Ingredient ingredient) {
                    updateQuantity(ingredient, -1);
                }

                @Override
                public void onDeleteClick(Ingredient ingredient) {
                    confirmDeleteIngredient(ingredient);
                }
            });
            rvFridgeItems.setAdapter(fridgeAdapter);
        }

        // Back button to return to EmptyFridgeActivity
        View btnBackFridge = findViewById(R.id.btnBackFridge);
        if (btnBackFridge != null) {
            btnBackFridge.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, EmptyFridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Header basket & notification buttons
        View btnBasket = findViewById(R.id.btnBasket);
        if (btnBasket != null) {
            btnBasket.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, ShoppingListActivity.class);
                startActivity(intent);
            });
        }

        View btnNotification = findViewById(R.id.btnNotification);
        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, NotificationActivity.class);
                startActivity(intent);
            });
        }

        // Search bar click -> FridgeInventoryActivity
        View layoutSearch = findViewById(R.id.layoutSearch);
        if (layoutSearch != null) {
            layoutSearch.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, FridgeInventoryActivity.class);
                startActivity(intent);
            });
        }

        // Action button: Thêm nguyên liệu (Task 2)
        View btnAddIngredient = findViewById(R.id.btnAddIngredient);
        if (btnAddIngredient != null) {
            btnAddIngredient.setOnClickListener(v -> showAddIngredientDialog());
        }

        // Action button: Gợi ý món nấu
        View btnSuggestRecipes = findViewById(R.id.btnSuggestRecipes);
        if (btnSuggestRecipes != null) {
            btnSuggestRecipes.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
            });
        }

        // Expiry notification button
        View btnExpiryNotification = findViewById(R.id.btnExpiryNotification);
        if (btnExpiryNotification != null) {
            btnExpiryNotification.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, ExpiryReminderActivity.class);
                startActivity(intent);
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
                // Already here
            });
        }

        View navTabMeals = findViewById(R.id.navTabMeals);
        if (navTabMeals != null) {
            navTabMeals.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, RecipeSuggestionsActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabFavorites = findViewById(R.id.navTabFavorites);
        if (navTabFavorites != null) {
            navTabFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, EmptyFavoritesActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabAi = findViewById(R.id.navTabAi);
        if (navTabAi != null) {
            navTabAi.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, TrolyBepnhaActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(FridgeActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void loadDefaultSampleData() {
        if (ingredientList.isEmpty()) {
            ingredientList.add(new Ingredient("1", "Nấm rơm", "200g", "Đã hết hạn"));
            ingredientList.add(new Ingredient("2", "Rau muống", "1 bó", "Sắp hết hạn (1 ngày)"));
            ingredientList.add(new Ingredient("3", "Cà chua", "5 quả", "Còn 5 ngày"));
            ingredientList.add(new Ingredient("4", "Tỏi", "1 củ", "Còn 14 ngày"));
            ingredientList.add(new Ingredient("5", "Thịt gà", "500g", "Sắp hết hạn (2 ngày)"));
            ingredientList.add(new Ingredient("6", "Trứng gà", "10 quả", "Còn 9 ngày"));
            ingredientList.add(new Ingredient("7", "Nước mắm", "1 chai", "Còn 70 ngày"));
            ingredientList.add(new Ingredient("8", "Dầu ăn", "1 chai", "Còn 70 ngày"));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchFridgeData();
    }

    // Task 1: Lấy danh sách nguyên liệu tủ lạnh GET /api/fridge
    private void fetchFridgeData() {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            Toast.makeText(this, "Phiên làm việc hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        RetrofitClient.getApiService().getFridge(authHeader).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseStr = response.body().string();
                        List<Ingredient> list = new ArrayList<>();
                        try {
                            JSONArray jsonArray = new JSONArray(responseStr);
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject obj = jsonArray.getJSONObject(i);
                                Ingredient ing = parseIngredient(obj);
                                if (ing != null) list.add(ing);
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
                                } else if (jsonObject.has("ingredients")) {
                                    jsonArray = jsonObject.getJSONArray("ingredients");
                                } else if (jsonObject.has("items")) {
                                    jsonArray = jsonObject.getJSONArray("items");
                                }

                                if (jsonArray != null) {
                                    for (int i = 0; i < jsonArray.length(); i++) {
                                        JSONObject obj = jsonArray.getJSONObject(i);
                                        Ingredient ing = parseIngredient(obj);
                                        if (ing != null) list.add(ing);
                                    }
                                }
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }

                        if (!list.isEmpty()) {
                            ingredientList.clear();
                            ingredientList.addAll(list);
                        } else {
                            loadDefaultSampleData();
                        }

                        if (fridgeAdapter != null) {
                            fridgeAdapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(FridgeActivity.this, "Lỗi phân tích dữ liệu tủ lạnh", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(FridgeActivity.this, "Không thể tải danh sách tủ lạnh", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(FridgeActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                loadDefaultSampleData();
                if (fridgeAdapter != null) {
                    fridgeAdapter.notifyDataSetChanged();
                }
            }
        });
    }

    private Ingredient parseIngredient(JSONObject obj) {
        try {
            Ingredient ing = new Ingredient();
            if (obj.has("id")) ing.setId(obj.getString("id"));
            else if (obj.has("_id")) ing.setId(obj.getString("_id"));
            else if (obj.has("ingredientId")) ing.setId(obj.getString("ingredientId"));

            if (obj.has("name")) ing.setName(obj.getString("name"));
            if (obj.has("quantity")) ing.setQuantity(obj.getString("quantity"));
            if (obj.has("expiryDate")) ing.setExpiryDate(obj.getString("expiryDate"));
            if (obj.has("category")) ing.setCategory(obj.getString("category"));
            return ing;
        } catch (Exception e) {
            return null;
        }
    }

    // Task 2: Thêm nguyên liệu POST /api/fridge
    private void showAddIngredientDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm nguyên liệu mới");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_ingredient, null);
        final EditText etIngredientId = view.findViewById(R.id.etIngredientId);
        final EditText etQuantity = view.findViewById(R.id.etIngredientQuantity);
        final EditText etUnit = view.findViewById(R.id.etIngredientUnit);
        final EditText etExpiryDate = view.findViewById(R.id.etIngredientExpiry);
        builder.setView(view);

        builder.setPositiveButton("Thêm", (dialog, which) -> {});
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String strId = etIngredientId.getText().toString().trim();
            String strQuantity = etQuantity.getText().toString().trim();
            String unit = etUnit.getText().toString().trim();
            String expiresAt = etExpiryDate.getText().toString().trim();

            if (strId.isEmpty() || strQuantity.isEmpty() || unit.isEmpty() || expiresAt.isEmpty()) {
                Toast.makeText(FridgeActivity.this, "Vui lòng nhập đầy đủ thông tin (ID, số lượng, đơn vị, hạn sử dụng)", Toast.LENGTH_SHORT).show();
                return;
            }

            int ingredientId;
            double quantity;
            try {
                ingredientId = Integer.parseInt(strId);
                quantity = Double.parseDouble(strQuantity);
            } catch (NumberFormatException e) {
                Toast.makeText(FridgeActivity.this, "ID và Số lượng phải là số hợp lệ!", Toast.LENGTH_SHORT).show();
                return;
            }

            addIngredientApi(ingredientId, quantity, unit, expiresAt);
            dialog.dismiss();
        });
    }

    private void addIngredientApi(int ingredientId, double quantity, String unit, String expiresAt) {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        if (savedToken.isEmpty()) {
            // Tạm thời dùng dữ liệu mẫu khi chưa có token đăng nhập
            loadDefaultSampleData();
            if (fridgeAdapter != null) {
                fridgeAdapter.notifyDataSetChanged();
            }
            return;
        }

        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        AddIngredientRequest request = new AddIngredientRequest(ingredientId, quantity, unit, expiresAt);

        RetrofitClient.getApiService().addFridgeItem(authHeader, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FridgeActivity.this, "Thêm nguyên liệu thành công!", Toast.LENGTH_SHORT).show();
                    fetchFridgeData(); // Tự động tải lại danh sách tủ lạnh
                } else {
                    Toast.makeText(FridgeActivity.this, "Thêm nguyên liệu thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(FridgeActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Task 3: Cập nhật nguyên liệu PUT /api/fridge/{id} (Tăng/giảm hoặc sửa)
    private void updateQuantity(Ingredient ingredient, int delta) {
        if (ingredient.getId() == null || ingredient.getId().isEmpty()) {
            Toast.makeText(this, "Không tìm thấy ID nguyên liệu", Toast.LENGTH_SHORT).show();
            return;
        }

        int currentQty = 1;
        try {
            currentQty = Integer.parseInt(ingredient.getQuantity().replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            currentQty = 1;
        }

        int newQty = currentQty + delta;
        if (newQty < 0) newQty = 0;
        String updatedQuantityString = String.valueOf(newQty);

        sendUpdateApi(ingredient.getId(), ingredient.getName(), updatedQuantityString, ingredient.getExpiryDate());
    }

    private void showEditIngredientDialog(Ingredient ingredient) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chỉnh sửa nguyên liệu");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_ingredient, null);
        final EditText etName = view.findViewById(R.id.etEditIngredientName);
        final EditText etQuantity = view.findViewById(R.id.etEditIngredientQuantity);
        final EditText etExpiryDate = view.findViewById(R.id.etEditIngredientExpiry);

        etName.setText(ingredient.getName());
        etQuantity.setText(ingredient.getQuantity());
        etExpiryDate.setText(ingredient.getExpiryDate());

        builder.setView(view);

        builder.setPositiveButton("Lưu", (dialog, which) -> {});
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String quantity = etQuantity.getText().toString().trim();
            String expiryDate = etExpiryDate.getText().toString().trim();

            if (name.isEmpty() || quantity.isEmpty() || expiryDate.isEmpty()) {
                Toast.makeText(FridgeActivity.this, "Không được để trống thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            sendUpdateApi(ingredient.getId(), name, quantity, expiryDate);
            dialog.dismiss();
        });
    }

    private void sendUpdateApi(String id, String name, String quantity, String expiryDate) {
        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        AddIngredientRequest request = new AddIngredientRequest(name, quantity, expiryDate);

        RetrofitClient.getApiService().updateFridgeItem(authHeader, id, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FridgeActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    fetchFridgeData();
                } else {
                    Toast.makeText(FridgeActivity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(FridgeActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Task 4: Xóa nguyên liệu DELETE /api/fridge/{id}
    private void confirmDeleteIngredient(Ingredient ingredient) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa nguyên liệu \"" + ingredient.getName() + "\" khỏi tủ lạnh không?")
                .setPositiveButton("Xóa", (dialog, which) -> deleteIngredientApi(ingredient.getId()))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteIngredientApi(String id) {
        if (id == null || id.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy ID nguyên liệu", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sharedPreferences = getSharedPreferences("AuthPrefs", MODE_PRIVATE);
        String savedToken = sharedPreferences.getString("auth_token", "");
        String authHeader = savedToken.startsWith("Bearer ") ? savedToken : "Bearer " + savedToken;

        RetrofitClient.getApiService().deleteFridgeItem(authHeader, id).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FridgeActivity.this, "Xóa nguyên liệu thành công!", Toast.LENGTH_SHORT).show();
                    fetchFridgeData();
                } else {
                    Toast.makeText(FridgeActivity.this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(FridgeActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
