package fpt.anhdhph.asm_and103_ph64276.screens;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.models.User;
import fpt.anhdhph.asm_and103_ph64276.services.HttpRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScreenProfile extends AppCompatActivity {

    TextInputEditText edtName, edtBirthday, edtPhone, edtPass, edtDob;
    RadioButton rbMale, rbFemale;
    HttpRequest httpRequest;
    Toolbar toolbar;
    ImageView dpDob;
    Button btnSave;
    RadioGroup rgGender;
    TextView tvDel;
    User currentUser;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_screen_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();

        loadProfile();

        datePick();

        editProfile();

        delProfile();

    }

    void mapping(){
        edtName = findViewById(R.id.edtName);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        edtBirthday = findViewById(R.id.edtDob);
        edtPhone = findViewById(R.id.edtPhone);
        edtPass = findViewById(R.id.edtPass);
        edtDob = findViewById(R.id.edtDob);
        httpRequest = new HttpRequest();
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Thông tin cá nhân");
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        dpDob = findViewById(R.id.dpDob);
        btnSave = findViewById(R.id.btnSave);
        rgGender = findViewById(R.id.rgGender);
        tvDel = findViewById(R.id.tvDel);
    }

    void loadProfile(){
        // Ưu tiên lấy từ SharedPreferences (có thể là số mới sau khi update)
        String phone = getSharedPreferences("user_prefs", MODE_PRIVATE).getString("phone", "");

        // Nếu prefs chưa có thì lấy từ Intent (khi mới đăng nhập xong)
        if (phone.isEmpty()) {
            phone = getIntent().getStringExtra("phone");
        }

        httpRequest.getApiService().getUserByPhone(phone).enqueue(new Callback<ResponseData<User>>() {
            @Override
            public void onResponse(Call<ResponseData<User>> call, Response<ResponseData<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body().getData();
                    if (user != null) {
                        currentUser = user;

                        edtName.setText(user.getName());
                        edtBirthday.setText(user.getDateOfBirth());
                        edtPhone.setText(user.getPhone());
                        edtPass.setText(user.getPassword());

                        if ("Nam".equalsIgnoreCase(user.getGender())) {
                            rbMale.setChecked(true);
                        } else if ("Nữ".equalsIgnoreCase(user.getGender())) {
                            rbFemale.setChecked(true);
                        }
                    }
                } else {
                    Toast.makeText(ScreenProfile.this, "Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseData<User>> call, Throwable t) {
                Toast.makeText(ScreenProfile.this, "Lỗi kết nối đến máy chủ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void datePick(){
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
                        ScreenProfile.this,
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

    void editProfile() {
        btnSave.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String gender = rbMale.isChecked() ? "Nam" : "Nữ";
            String dob = edtBirthday.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String pass = edtPass.getText().toString().trim();

            String oldPhone = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    .getString("phone", "");

            if (name.isEmpty() || dob.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = new User();
            user.setName(name);
            user.setGender(gender);
            user.setDateOfBirth(dob);
            user.setPhone(phone);
            user.setPassword(pass);

            httpRequest.getApiService().updateUserByPhone(oldPhone, user).enqueue(new Callback<ResponseData<User>>() {
                @Override
                public void onResponse(Call<ResponseData<User>> call, Response<ResponseData<User>> response) {
                    if (response.isSuccessful() && response.body() != null) {

                        getSharedPreferences("user_prefs", MODE_PRIVATE)
                                .edit()
                                .putString("phone", phone)
                                .apply();

                        Toast.makeText(ScreenProfile.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ScreenProfile.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseData<User>> call, Throwable t) {
                    Toast.makeText(ScreenProfile.this, "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    void delProfile(){
        tvDel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new androidx.appcompat.app.AlertDialog.Builder(ScreenProfile.this)
                        .setTitle("Xác nhận xóa tài khoản")
                        .setMessage("Bạn có chắc chắn muốn xóa tài khoản không? Hành động này không thể hoàn tác.")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            String phone = getSharedPreferences("user_prefs", MODE_PRIVATE).getString("phone", "");

                            httpRequest.getApiService().deleteUserByPhone(phone).enqueue(new Callback<ResponseData<Void>>() {
                                @Override
                                public void onResponse(Call<ResponseData<Void>> call, Response<ResponseData<Void>> response) {
                                    if (response.isSuccessful()) {
                                        Toast.makeText(ScreenProfile.this, "Xóa tài khoản thành công", Toast.LENGTH_SHORT).show();

                                        getSharedPreferences("user_prefs", MODE_PRIVATE).edit().clear().apply();

                                        Intent intent = new Intent(ScreenProfile.this, ScreenLogin.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Toast.makeText(ScreenProfile.this, "Xóa tài khoản thất bại", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<ResponseData<Void>> call, Throwable t) {
                                    Toast.makeText(ScreenProfile.this, "Lỗi kết nối máy chủ", Toast.LENGTH_SHORT).show();
                                }
                            });
                        })
                        .setNegativeButton("Hủy", (dialog, which) -> {
                            dialog.dismiss();
                        })
                        .show();
            }
        });
    }

}