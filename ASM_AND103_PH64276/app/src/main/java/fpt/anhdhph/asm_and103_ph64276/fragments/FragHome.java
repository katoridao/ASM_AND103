package fpt.anhdhph.asm_and103_ph64276.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.adapters.AdapterHome;
import fpt.anhdhph.asm_and103_ph64276.models.Product;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.services.HttpRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FragHome extends Fragment {

    private RecyclerView recyclerView;
    private AdapterHome adapterHome;
    private final ArrayList<Product> productList = new ArrayList<>();
    private final HttpRequest http = new HttpRequest();
    private androidx.appcompat.widget.SearchView searchView;
    private final ArrayList<Product> originalList = new ArrayList<>(); // danh sách gốc, không thay đổi


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.frag_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        searchView = view.findViewById(R.id.search_view);

        recyclerView = view.findViewById(R.id.recycler_products);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        adapterHome = new AdapterHome(getContext(), productList);
        recyclerView.setAdapter(adapterHome);

        loadProducts();

        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                // Hoặc gọi searchProducts(query); để tìm theo API
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return false;
            }
        });
    }

    private void loadProducts() {
        http.getApiService().getAllProducts().enqueue(new Callback<ResponseData<ArrayList<Product>>>() {
            @Override
            public void onResponse(Call<ResponseData<ArrayList<Product>>> call, Response<ResponseData<ArrayList<Product>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getStatus() == 200) {
                    originalList.clear();
                    originalList.addAll(response.body().getData());

                    productList.clear();
                    productList.addAll(originalList);

                    adapterHome.notifyDataSetChanged();

                } else {
                    Toast.makeText(getContext(), "Tải sản phẩm thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseData<ArrayList<Product>>> call, Throwable t) {
                Toast.makeText(getContext(), "Không thể kết nối", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filter(String query) {
        query = query.toLowerCase().trim();
        List<Product> filtered = new ArrayList<>();
        if (query.isEmpty()) {
            filtered.addAll(originalList);
        } else {
            for (Product p : originalList) {
                if (p.getName().toLowerCase().contains(query)) {
                    filtered.add(p);
                }
            }
        }
        productList.clear();
        productList.addAll(filtered);
        adapterHome.notifyDataSetChanged();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProducts();
    }
}
