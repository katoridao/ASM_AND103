package fpt.anhdhph.asm_and103_ph64276.screens;

import android.os.Bundle;
import android.widget.Button;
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

public class ScreenRecover2 extends AppCompatActivity {

    TextInputEditText edtPass1, edtPass2;
    Button btnConfirm;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_screen_recover2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();

        confirm();
    }

    void mapping(){
        edtPass1 = findViewById(R.id.edtPass1);
        edtPass2 = findViewById(R.id.edtPass2);
        btnConfirm = findViewById(R.id.btnConfirm);
    }

    void confirm() {
        btnConfirm.setOnClickListener(v -> {
            String newPass = edtPass1.getText().toString().trim();
            String rePass = edtPass2.getText().toString().trim();

            if (newPass.isEmpty() || rePass.isEmpty()) {
                Toast.makeText(this, "Không được bỏ trống!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(rePass)) {
                Toast.makeText(this, "Mật khẩu nhập lại không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            String phone = getIntent().getStringExtra("phone");
            if (phone == null || phone.isEmpty()) {
                Toast.makeText(this, "Không tìm thấy số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }

            HttpRequest httpRequest = new HttpRequest();
            httpRequest.getApiService().recoverPassword(phone, newPass)
                    .enqueue(new Callback<ResponseData<User>>() {
                        @Override
                        public void onResponse(Call<ResponseData<User>> call, Response<ResponseData<User>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Toast.makeText(ScreenRecover2.this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(ScreenRecover2.this, "Không thể đổi mật khẩu", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ResponseData<User>> call, Throwable t) {
                            Toast.makeText(ScreenRecover2.this, "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
                        }
                    });

        });
    }

}