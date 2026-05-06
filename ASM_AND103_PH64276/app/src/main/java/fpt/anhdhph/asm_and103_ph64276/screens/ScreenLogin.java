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

public class ScreenLogin extends AppCompatActivity {

    TextInputEditText edtTel, edtPass;
    Button btnLogin;
    TextView tvRecover, tvRegister;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_screen_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();

        login();

        pins();
    }

    void mapping(){
        edtTel = findViewById(R.id.edtTel);
        edtPass = findViewById(R.id.edtPass);
        btnLogin = findViewById(R.id.btnLogin);
        tvRecover = findViewById(R.id.tvRecover);
        tvRegister = findViewById(R.id.tvRegister);
    }

    void login() {
        btnLogin.setOnClickListener(v -> {
            String phone = edtTel.getText().toString().trim();
            String password = edtPass.getText().toString().trim();

            if (phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = new User();
            user.setPhone(phone);
            user.setPassword(password);

            HttpRequest httpRequest = new HttpRequest();
            httpRequest.getApiService().login(user).enqueue(new Callback<ResponseData<User>>() {
                @Override
                public void onResponse(Call<ResponseData<User>> call, Response<ResponseData<User>> response) {
                    if (response.isSuccessful() && response.body() != null) {

                        getSharedPreferences("user_prefs", MODE_PRIVATE)
                                .edit()
                                .putString("phone", phone)
                                .apply();

                        Toast.makeText(ScreenLogin.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(ScreenLogin.this, ScreenMain.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(ScreenLogin.this, "Sai số điện thoại hoặc mật khẩu", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseData<User>> call, Throwable t) {
                    Toast.makeText(ScreenLogin.this, "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    void pins(){
        tvRecover.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScreenRecover1.class);
            startActivity(intent);
        });
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScreenRegister.class);
            startActivity(intent);
        });
    }

}