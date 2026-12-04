package com.example.myandroidapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditIngredientActivity extends AppCompatActivity {

    private AutoCompleteTextView autoCompleteIngredientName;
    private TextView tvIngredientGroup;
    private final Map<String, String> ingredientCategoryMap = new HashMap<>();
    private final List<String> ingredientNames = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private String currentIngredientName = "";
    private String currentIngredientGroup = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_ingredient);

        autoCompleteIngredientName = findViewById(R.id.autoCompleteIngredientName);
        tvIngredientGroup = findViewById(R.id.tvIngredientGroup);

        // Nhận dữ liệu đồng bộ nguyên liệu đang sửa từ Intent (nếu có)
        if (getIntent() != null) {
            currentIngredientName = getIntent().getStringExtra("ingredient_name");
            currentIngredientGroup = getIntent().getStringExtra("ingredient_group");
            if (currentIngredientGroup == null || currentIngredientGroup.isEmpty()) {
                currentIngredientGroup = getIntent().getStringExtra("category");
            }
        }

        if (currentIngredientName != null && !currentIngredientName.isEmpty() && autoCompleteIngredientName != null) {
            autoCompleteIngredientName.setText(currentIngredientName);
        }
        if (currentIngredientGroup != null && !currentIngredientGroup.isEmpty() && tvIngredientGroup != null) {
            tvIngredientGroup.setText(currentIngredientGroup);
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, ingredientNames);
        if (autoCompleteIngredientName != null) {
            autoCompleteIngredientName.setAdapter(adapter);
            autoCompleteIngredientName.setOnItemClickListener((parent, view, position, id) -> {
                String selectedName = adapter.getItem(position);
                if (selectedName != null && ingredientCategoryMap.containsKey(selectedName)) {
                    String category = ingredientCategoryMap.get(selectedName);
                    if (tvIngredientGroup != null) {
                        tvIngredientGroup.setText(category != null && !category.isEmpty() ? category : "Chưa phân loại");
                    }
                }
            });
        }

        // Gọi API lấy danh sách nguyên liệu khi màn hình vừa mở
        fetchIngredients();

        // Back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                Intent intent = new Intent(EditIngredientActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Lưu thay đổi -> FridgeActivity
        View btnSaveChanges = findViewById(R.id.btnSaveChanges);
        if (btnSaveChanges != null) {
            btnSaveChanges.setOnClickListener(v -> {
                Toast.makeText(EditIngredientActivity.this, "Đã lưu thay đổi", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(EditIngredientActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Xóa nguyên liệu -> FridgeActivity
        View btnDeleteIngredient = findViewById(R.id.btnDeleteIngredient);
        if (btnDeleteIngredient != null) {
            btnDeleteIngredient.setOnClickListener(v -> {
                Toast.makeText(EditIngredientActivity.this, "Đã xóa nguyên liệu", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(EditIngredientActivity.this, FridgeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        View navTabProfile = findViewById(R.id.navTabProfile);
        if (navTabProfile != null) {
            navTabProfile.setOnClickListener(v -> {
                Intent intent = new Intent(EditIngredientActivity.this, ProfileActivity.class);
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
                        Map<String, String> map = new HashMap<>();

                        try {
                            JSONArray jsonArray = new JSONArray(responseStr);
                            parseJsonArray(jsonArray, names, map);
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
                                    parseJsonArray(jsonArray, names, map);
                                }
                            } catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }

                        if (!names.isEmpty()) {
                            ingredientNames.clear();
                            ingredientNames.addAll(names);
                            ingredientCategoryMap.clear();
                            ingredientCategoryMap.putAll(map);
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }

                            // Đồng bộ với nguyên liệu đang sửa nếu có trong danh sách
                            if (currentIngredientName != null && !currentIngredientName.isEmpty()) {
                                if (ingredientCategoryMap.containsKey(currentIngredientName)) {
                                    String cat = ingredientCategoryMap.get(currentIngredientName);
                                    if (cat != null && !cat.isEmpty() && tvIngredientGroup != null) {
                                        tvIngredientGroup.setText(cat);
                                    }
                                }
                            }
                        } else {
                            Toast.makeText(EditIngredientActivity.this, "Không có danh sách nguyên liệu chuẩn", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(EditIngredientActivity.this, "Lỗi phân tích dữ liệu nguyên liệu", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Lỗi tải danh sách nguyên liệu (Mã lỗi: " + response.code() + ")";
                    Toast.makeText(EditIngredientActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Toast.makeText(EditIngredientActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void parseJsonArray(JSONArray jsonArray, List<String> names, Map<String, String> map) {
        try {
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String name = null;
                if (obj.has("name")) {
                    name = obj.getString("name");
                } else if (obj.has("ingredientName")) {
                    name = obj.getString("ingredientName");
                }

                String category = "";
                if (obj.has("category")) {
                    category = obj.getString("category");
                } else if (obj.has("group")) {
                    category = obj.getString("group");
                } else if (obj.has("ingredientGroup")) {
                    category = obj.getString("ingredientGroup");
                }

                if (name != null && !name.isEmpty() && !names.contains(name)) {
                    names.add(name);
                    map.put(name, category);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
