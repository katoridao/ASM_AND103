package fpt.anhdhph.asm_and103_ph64276.screens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.models.User;
import fpt.anhdhph.asm_and103_ph64276.services.HttpRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScreenRecover1 extends AppCompatActivity {

    TextInputEditText edtTel;
    Button btnConfirm;
    TextView tvBack;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_screen_recover1);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();

        confirm();

        back();
    }

    void mapping(){
        edtTel = findViewById(R.id.edtTel);
        btnConfirm = findViewById(R.id.btnXacNhan);
        tvBack = findViewById(R.id.tvBack);
    }

    void confirm() {
        btnConfirm.setOnClickListener(v -> {
            String phone = edtTel.getText().toString().trim();

            if (phone.isEmpty()) {
                edtTel.setError("Vui lòng nhập số điện thoại");
                return;
            }

            HttpRequest httpRequest = new HttpRequest();
            httpRequest.getApiService().checkPhone(phone).enqueue(new Callback<ResponseData<User>>() {
                @Override
                public void onResponse(Call<ResponseData<User>> call, Response<ResponseData<User>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Intent intent = new Intent(ScreenRecover1.this, ScreenRecover2.class);
                        intent.putExtra("phone", phone);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(ScreenRecover1.this, "Số điện thoại chưa được đăng ký", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseData<User>> call, Throwable t) {
                    Toast.makeText(ScreenRecover1.this, "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    void back(){
        tvBack.setOnClickListener(v -> {
            finish();
        });
    }

}