package fpt.anhdhph.asm_and103_ph64276.screens;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.adapters.AdapterManagePro;
import fpt.anhdhph.asm_and103_ph64276.models.Product;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.services.HttpRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScreenManagePro extends AppCompatActivity {

    private RecyclerView rvPro;
    private FloatingActionButton btnAddPro;
    private AdapterManagePro adapter;
    private final ArrayList<Product> products = new ArrayList<>();
    private final HttpRequest http = new HttpRequest();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_screen_manage_pro);
        setupToolbar();
        setupRecyclerView();
        setupFabButton();
        loadProducts();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quản lý sản phẩm");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        rvPro = findViewById(R.id.rvPro);
        rvPro.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdapterManagePro(this, products, this::loadProducts);
        rvPro.setAdapter(adapter);
    }

    private void setupFabButton() {
        btnAddPro = findViewById(R.id.btnAddPro);
        btnAddPro.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_pro, null);
        TextInputEditText edtName = view.findViewById(R.id.edtProName);
        TextInputEditText edtPrice = view.findViewById(R.id.edtPrice);
        TextInputEditText edtDes = view.findViewById(R.id.edtDes);
        TextInputEditText edtImg = view.findViewById(R.id.edtImageUrl);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Thêm sản phẩm")
                .setView(view)
                .setPositiveButton("Thêm", null) // override sau
                .setNegativeButton("Huỷ", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = getTextValue(edtName);
                String price = getTextValue(edtPrice);
                String des = getTextValue(edtDes);
                String img = getTextValue(edtImg);

                if (name.isEmpty() || price.isEmpty()) {
                    showToast("Vui lòng nhập tên và giá");
                    return;
                }

                Product newPro = new Product(name, price, des, img);
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);

                http.getApiService().addProduct(newPro).enqueue(new Callback<ResponseData<Product>>() {
                    @Override
                    public void onResponse(Call<ResponseData<Product>> call, Response<ResponseData<Product>> res) {
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                        if (res.isSuccessful() && res.body() != null) {
                                showToast("Thêm sản phẩm thành công");
                                dialog.dismiss();
                                loadProducts();
                        } else {
                            showToast("Phản hồi không hợp lệ: " + res.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseData<Product>> call, Throwable t) {
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                        showToast("Lỗi kết nối: " + t.getMessage());
                    }
                });
            });
        });

        dialog.show();
    }

    private void loadProducts() {
        http.getApiService().getAllProducts().enqueue(new Callback<ResponseData<ArrayList<Product>>>() {
            @Override
            public void onResponse(Call<ResponseData<ArrayList<Product>>> call, Response<ResponseData<ArrayList<Product>>> res) {
                if (res.isSuccessful() && res.body() != null && res.body().getStatus() == 200) {
                    products.clear();
                    products.addAll(res.body().getData());
                    adapter.notifyDataSetChanged();
                } else {
                    showToast("Tải sản phẩm thất bại");
                }
            }

            @Override
            public void onFailure(Call<ResponseData<ArrayList<Product>>> call, Throwable t) {
                showToast("Không thể kết nối: " + t.getMessage());
            }
        });
    }

    // Utility
    private String getTextValue(TextInputEditText edt) {
        return edt.getText() != null ? edt.getText().toString().trim() : "";
    }

    private void showToast(String msg) {
        Toast.makeText(ScreenManagePro.this, msg, Toast.LENGTH_SHORT).show();
    }
}
