package fpt.anhdhph.asm_and103_ph64276.screens;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.adapters.AdapterManageCli;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.models.User;
import fpt.anhdhph.asm_and103_ph64276.services.HttpRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScreenManageCli extends AppCompatActivity {

    Toolbar toolbar;
    RecyclerView rvCli;
    AdapterManageCli adapterManageCli;
    ArrayList<User> allUsers = new ArrayList<User>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_screen_manage_cli);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();

        loadUsers();
    }

    void mapping(){
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Quản lý khách hàng");
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvCli = findViewById(R.id.rvCli);
        rvCli.setLayoutManager(new LinearLayoutManager(this));
        adapterManageCli = new AdapterManageCli(this, allUsers);
        rvCli.setAdapter(adapterManageCli);
        rvCli.setHasFixedSize(true);
    }

    void loadUsers(){
        HttpRequest httpRequest = new HttpRequest();
        httpRequest.getApiService().getAllUsers().enqueue(new Callback<ResponseData<ArrayList<User>>>() {
            @Override
            public void onResponse(Call<ResponseData<ArrayList<User>>> call, Response<ResponseData<ArrayList<User>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // xử lý data
                    allUsers.clear();
                    allUsers.addAll(response.body().getData());
                    adapterManageCli.notifyDataSetChanged();
                } else {
                    // lỗi
                    Toast.makeText(ScreenManageCli.this, "Lỗi", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseData<ArrayList<User>>> call, Throwable t) {
                // lỗi
                Toast.makeText(ScreenManageCli.this, "Lỗi", Toast.LENGTH_SHORT).show();
            }
        });
    }
}