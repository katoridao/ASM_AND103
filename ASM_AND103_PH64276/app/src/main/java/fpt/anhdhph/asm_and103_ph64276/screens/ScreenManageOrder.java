package fpt.anhdhph.asm_and103_ph64276.screens;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.adapters.AdapterManageOrder;
import fpt.anhdhph.asm_and103_ph64276.models.Order;

public class ScreenManageOrder extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvEmptyOrders;
    private RecyclerView rvOrders;
    private AdapterManageOrder adapterManageOrder;
    private List<Order> allOrders = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_screen_manage_order);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();


    }
    void mapping(){
        toolbar = findViewById(R.id.toolbar);
        tvEmptyOrders = findViewById(R.id.tv_empty_orders);
        rvOrders = findViewById(R.id.rv_orders);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Quản lý đơn hàng");
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
}