package com.example.myandroidapp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public abstract class RetrofitClient {
    private static final String BASE_URL = "https://api.hminhtri.cloud/"; // Lưu ý: BASE_URL chuẩn của Retrofit thường kết thúc bằng dấu / ngay sau tên domain, không nên để chữ /api-docs/ ở đây nếu các API trong ApiService của bạn đã ghi sẵn /api/auth/...
    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            // 1. Tạo Interceptor để bắt và in toàn bộ Log request/response ra Logcat
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // 2. Gắn Interceptor vào OkHttpClient
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build();

            // 3. Cấu hình Gson lenient
            Gson gson = new GsonBuilder()
                    .setLenient()
                    .create();

            // 4. Xây dựng Retrofit tích hợp OkHttpClient mới tạo
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient) // 👈 Đưa OkHttpClient vào đây
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}