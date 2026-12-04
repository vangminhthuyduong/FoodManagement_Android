package com.example.myandroidapp;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AsyncTaskActivity extends AppCompatActivity {
    private TextView txtStatus;
    private Button btnLoad, btnAdd;
    private EditText edtNum1, edtNum2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_async_task);

        txtStatus = findViewById(R.id.txtStatus);
        btnLoad = findViewById(R.id.btnLoad);
        btnAdd = findViewById(R.id.btnAdd);
        edtNum1 = findViewById(R.id.edtNum1);
        edtNum2 = findViewById(R.id.edtNum2);

        // 1. Nút Load tác vụ nặng
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new LoadHeavyTask().execute();
            }
        });

        // 2. Xử lý nút Add: Lấy 2 số do người dùng nhập, tính tổng ngầm
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String strNum1 = edtNum1.getText().toString().trim();
                String strNum2 = edtNum2.getText().toString().trim();

                if (strNum1.isEmpty() || strNum2.isEmpty()) {
                    Toast.makeText(AsyncTaskActivity.this, "Vui lòng nhập đủ 2 số!", Toast.LENGTH_SHORT).show();
                    return;
                }

                double num1 = Double.parseDouble(strNum1);
                double num2 = Double.parseDouble(strNum2);

                // Truyền 2 số vào AsyncTask để xử lý tính toán ngầm
                new AddTask().execute(num1, num2);
            }
        });
    }

    // Task tải tài nguyên nặng minh họa chống đơ UI
    private class LoadHeavyTask extends AsyncTask<Void, Void, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            txtStatus.setText("Đang tải tài nguyên nặng ngầm...");
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                Thread.sleep(1500); // Giả lập độ trễ
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return "Tải tài nguyên thành công!";
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            txtStatus.setText(result);
        }
    }

    // Task tính tổng 2 số bất kỳ do người dùng nhập
    private class AddTask extends AsyncTask<Double, Void, Double> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            txtStatus.setText("Đang tính toán ngầm...");
        }

        @Override
        protected Double doInBackground(Double... params) {
            try {
                Thread.sleep(1000); // Giả lập độ trễ xử lý bất đồng bộ
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            double a = params[0];
            double b = params[1];
            return a + b; // Tính tổng 2 số
        }

        @Override
        protected void onPostExecute(Double result) {
            super.onPostExecute(result);
            txtStatus.setText("Kết quả (Số 1 + Số 2) = " + result);
        }
    }
}