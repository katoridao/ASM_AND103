package fpt.anhdhph.asm_and103_ph64276.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.models.Product;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.services.HttpRequest;
import fpt.anhdhph.asm_and103_ph64276.services.OnProductUpdatedListener;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdapterManagePro extends RecyclerView.Adapter<AdapterManagePro.ViewHolder> {

    private final Context context;
    private final ArrayList<Product> productList;
    private final OnProductUpdatedListener listener;
    private final HttpRequest httpRequest = new HttpRequest();

    public AdapterManagePro(Context context, ArrayList<Product> productList, OnProductUpdatedListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manage_pro, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvProName.setText(product.getName());
        holder.tvPrice.setText("Giá: " + product.getPrice());
        holder.tvDes.setText("Mô tả: " + product.getDescription());

        // Set ảnh mặc định, vì không dùng Glide
        holder.imageViewPro.setImageResource(R.drawable.ic_launcher_background);

        holder.btnEdit.setOnClickListener(v -> showEditDialog(product));
        holder.itemView.setOnLongClickListener(v -> {
            showDeleteDialog(product);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProName, tvPrice, tvDes;
        ImageView imageViewPro, btnEdit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProName = itemView.findViewById(R.id.tvProName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDes = itemView.findViewById(R.id.tvDes);
            imageViewPro = itemView.findViewById(R.id.imageViewPro);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }

    private void showEditDialog(Product product) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_pro, null);
        EditText edtName = view.findViewById(R.id.edtProName);
        EditText edtPrice = view.findViewById(R.id.edtPrice);
        EditText edtDes = view.findViewById(R.id.edtDes);
        EditText edtImage = view.findViewById(R.id.edtImageUrl);

        edtName.setText(product.getName());
        edtPrice.setText(product.getPrice());
        edtDes.setText(product.getDescription());
        edtImage.setText(product.getImage());

        new AlertDialog.Builder(context)
                .setTitle("Sửa sản phẩm")
                .setView(view)
                .setPositiveButton("Cập nhật", (dialog, which) -> {
                    String newName = edtName.getText().toString().trim();
                    String newPrice = edtPrice.getText().toString().trim();
                    String newDes = edtDes.getText().toString().trim();
                    String newImage = edtImage.getText().toString().trim();

                    if (newName.isEmpty() || newPrice.isEmpty()) {
                        Toast.makeText(context, "Tên và giá không được để trống", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    product.setName(newName);
                    product.setPrice(newPrice);
                    product.setDescription(newDes);
                    product.setImage(newImage);

                    httpRequest.getApiService().editProduct(product.getId(), product)
                            .enqueue(new Callback<ResponseData<Product>>() {
                                @Override
                                public void onResponse(Call<ResponseData<Product>> call, Response<ResponseData<Product>> response) {
                                    if (response.isSuccessful() && response.body() != null) {
                                        Toast.makeText(context, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                                        if (listener != null) listener.onProductUpdated();
                                    } else {
                                        Toast.makeText(context, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<ResponseData<Product>> call, Throwable t) {
                                    Toast.makeText(context, "Lỗi kết nối khi cập nhật", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void showDeleteDialog(Product product) {
        new AlertDialog.Builder(context)
                .setTitle("Xoá sản phẩm")
                .setMessage("Bạn có chắc muốn xoá sản phẩm \"" + product.getName() + "\" không?")
                .setPositiveButton("Xoá", (dialog, which) -> {
                    httpRequest.getApiService().deleteProduct(product.getId())
                            .enqueue(new Callback<ResponseData<Product>>() {
                                @Override
                                public void onResponse(Call<ResponseData<Product>> call, Response<ResponseData<Product>> response) {
                                    if (response.isSuccessful() && response.body() != null && response.body().getStatus() == 200) {
                                        Toast.makeText(context, "Đã xoá sản phẩm", Toast.LENGTH_SHORT).show();
                                        if (listener != null) listener.onProductUpdated();
                                    } else {
                                        Toast.makeText(context, "Không thể xoá sản phẩm", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<ResponseData<Product>> call, Throwable t) {
                                    Toast.makeText(context, "Lỗi xoá sản phẩm", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }
}
