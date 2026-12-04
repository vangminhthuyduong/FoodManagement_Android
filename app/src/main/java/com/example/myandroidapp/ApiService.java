package com.example.myandroidapp;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // 1. Đăng nhập
    @POST("api/auth/login")
    Call<ResponseBody> login(@Body LoginRequest request);

    // 2. Đăng ký
    @POST("api/auth/register")
    Call<ResponseBody> register(@Body RegisterRequest request);

    // 3. Đăng xuất
    @POST("api/auth/logout")
    Call<ResponseBody> logout(@Body LogoutRequest request);

    // 4. Quên mật khẩu
    @POST("api/auth/forgot-password")
    Call<ResponseBody> forgotPassword(@Body ForgotPasswordRequest request);

    // 8. Đặt lại mật khẩu bằng OTP
    @POST("api/auth/reset-password")
    Call<ResponseBody> resetPassword(@Body ResetPasswordRequest request);

    // 5. Đổi mật khẩu
    @PUT("api/auth/change-password")
    Call<ResponseBody> changePassword(
            @Header("Authorization") String token,
            @Body ChangePasswordRequest request
    );

    // 6. Cập nhật hồ sơ
    @PUT("api/settings/profile")
    Call<ResponseBody> updateProfile(
            @Header("Authorization") String token,
            @Body UpdateProfileRequest request
    );

    // 6.1. Cập nhật email
    @PUT("api/settings/email")
    Call<ResponseBody> updateEmail(
            @Header("Authorization") String token,
            @Body UpdateEmailRequest request
    );

    // 6.2. Cập nhật số điện thoại
    @PUT("api/settings/phone")
    Call<ResponseBody> updatePhone(
            @Header("Authorization") String token,
            @Body UpdatePhoneRequest request
    );

    // 7. Lấy thông tin cá nhân
    @GET("api/auth/me")
    Call<ResponseBody> getProfile(@Header("Authorization") String token);

    // 9. Lấy thông tin cài đặt hồ sơ
    @GET("api/settings/profile")
    Call<ResponseBody> getSettingsProfile(@Header("Authorization") String token);

    // 16. Lấy thông tin sở thích người dùng
    @GET("api/preferences")
    Call<ResponseBody> getPreferences(@Header("Authorization") String token);

    // 17. Cập nhật thông tin sở thích người dùng
    @PUT("api/preferences")
    Call<ResponseBody> updatePreferences(
            @Header("Authorization") String token,
            @Body UpdatePreferencesRequest request
    );

    // 18. Lấy danh sách vùng miền
    @GET("api/regions")
    Call<ResponseBody> getRegions(@Header("Authorization") String token);

    // 19. Lấy danh sách công thức
    @GET("api/recipes")
    Call<ResponseBody> getRecipes(
            @Header("Authorization") String token,
            @Query("search") String search,
            @Query("regionIds") String regionIds,
            @Query("page") Integer page,
            @Query("limit") Integer limit
    );

    // 20. Gợi ý món ăn thông minh
    @GET("api/recipes/recommendations")
    Call<ResponseBody> getRecipeRecommendations(
            @Header("Authorization") String token,
            @Query("search") String search,
            @Query("regionIds") String regionIds,
            @Query("page") Integer page,
            @Query("limit") Integer limit
    );

    // 21. Lấy chi tiết công thức
    @GET("api/recipes/{id}")
    Call<ResponseBody> getRecipeDetail(
            @Header("Authorization") String token,
            @Path("id") String recipeId
    );

    // 22. Lấy danh sách công thức yêu thích
    @GET("api/favorites")
    Call<ResponseBody> getFavorites(
            @Header("Authorization") String token,
            @Query("search") String search,
            @Query("regionIds") String regionIds,
            @Query("page") Integer page,
            @Query("limit") Integer limit
    );

    // 23. Lưu công thức vào yêu thích
    @POST("api/favorites/{recipeId}")
    Call<ResponseBody> addFavorite(
            @Header("Authorization") String token,
            @Path("recipeId") int recipeId
    );

    // 24. Xóa công thức khỏi yêu thích
    @DELETE("api/favorites/{recipeId}")
    Call<ResponseBody> deleteFavorite(
            @Header("Authorization") String token,
            @Path("recipeId") int recipeId
    );

    // 10. Lấy danh sách nguyên liệu trong tủ lạnh
    @GET("api/fridge")
    Call<ResponseBody> getFridge(@Header("Authorization") String token);

    // 11. Thêm nguyên liệu vào tủ lạnh
    @POST("api/fridge")
    Call<ResponseBody> addFridgeItem(
            @Header("Authorization") String token,
            @Body AddIngredientRequest request
    );

    // 12. Cập nhật thông tin nguyên liệu
    @PUT("api/fridge/{id}")
    Call<ResponseBody> updateFridgeItem(
            @Header("Authorization") String token,
            @Path("id") String id,
            @Body AddIngredientRequest request
    );

    // 13. Xóa nguyên liệu khỏi tủ lạnh
    @DELETE("api/fridge/{id}")
    Call<ResponseBody> deleteFridgeItem(
            @Header("Authorization") String token,
            @Path("id") String id
    );

    // 14. Xóa tài khoản người dùng
    @HTTP(method = "DELETE", path = "api/settings/delete-account", hasBody = true)
    Call<ResponseBody> deleteAccount(
            @Header("Authorization") String token,
            @Body DeleteAccountRequest request
    );

    // 15. Lấy danh sách nguyên liệu chuẩn
    @GET("api/ingredients")
    Call<ResponseBody> getIngredients(@Header("Authorization") String token);

}