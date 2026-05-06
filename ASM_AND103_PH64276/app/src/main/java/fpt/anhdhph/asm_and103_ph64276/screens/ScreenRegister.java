package fpt.anhdhph.asm_and103_ph64276.screens;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.models.District;
import fpt.anhdhph.asm_and103_ph64276.models.DistrictRequest;
import fpt.anhdhph.asm_and103_ph64276.models.Province;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.models.User;
import fpt.anhdhph.asm_and103_ph64276.models.Ward;
import fpt.anhdhph.asm_and103_ph64276.services.GHNRequest;
import fpt.anhdhph.asm_and103_ph64276.services.HttpRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScreenRegister extends AppCompatActivity {

    TextInputEditText edtName, edtDob, edtTel, edtPass;
    RadioGroup rgGender;
    Spinner spProvince, spDistrict, spWard;
    Button btnSignUp;
    TextView tvRecover, tvLogin;
    ImageView dpDob;

    GHNRequest ghnRequest;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_screen_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();

        datePick();

        register();

        pins();
    }

    void mapping(){
        edtName = findViewById(R.id.edtName);
        edtDob = findViewById(R.id.edtDob);
        edtTel = findViewById(R.id.edtTel);
        edtPass = findViewById(R.id.edtPass);
        rgGender = findViewById(R.id.rgGender);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvRecover = findViewById(R.id.tvRecover);
        tvLogin = findViewById(R.id.tvLogin);
        dpDob = findViewById(R.id.dpDob);

        ghnRequest = new GHNRequest();
    }

    void datePick() {
        dpDob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                String dateText = edtDob.getText().toString().trim();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                sdf.setLenient(false);

                if (!dateText.isEmpty()) {
                    try {
                        Date date = sdf.parse(dateText);
                        calendar.setTime(date);
                        edtDob.setError(null);
                    } catch (ParseException e) {
                        edtDob.setError("Ngày không hợp lệ! (dd/MM/yyyy)");
                        return;
                    }
                }

                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH);
                int day = calendar.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePicker = new DatePickerDialog(
                        ScreenRegister.this,
                        (view, selectedYear, selectedMonth, selectedDay) -> {
                            String formattedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                                    selectedDay, selectedMonth + 1, selectedYear);
                            edtDob.setText(formattedDate);
                            edtDob.setError(null);
                        }, year, month, day);

                datePicker.show();
            }
        });
    }

    void register() {
        btnSignUp.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String gender = rgGender.getCheckedRadioButtonId() == R.id.rbMale ? "Nam" : "Nữ";
            String dob = edtDob.getText().toString().trim();
            String phone = edtTel.getText().toString().trim();
            String pass = edtPass.getText().toString().trim();

            // Validate
            if (name.isEmpty() || dob.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            if (pass.length() < 6) {
                edtPass.setError("Mật khẩu phải ít nhất 6 ký tự");
                return;
            }

            // Tạo user object
            User user = new User(name, gender, dob, phone, pass);

            // Gọi API
            HttpRequest httpRequest = new HttpRequest();
            httpRequest.getApiService().register(user).enqueue(new Callback<ResponseData<User>>() {
                @Override
                public void onResponse(Call<ResponseData<User>> call, Response<ResponseData<User>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(ScreenRegister.this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(ScreenRegister.this, "Số điện thoại đã được đăng ký", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseData<User>> call, Throwable t) {
                    Toast.makeText(ScreenRegister.this, "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
                    Log.e("REGISTER", "onFailure: ", t);
                }
            });
        });
    }


    void pins(){
        tvRecover.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScreenRecover1.class);
            startActivity(intent);
        });
        tvLogin.setOnClickListener(v -> {
            finish();
        });
    }

}