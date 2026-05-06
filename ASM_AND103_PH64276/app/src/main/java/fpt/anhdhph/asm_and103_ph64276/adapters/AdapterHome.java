package fpt.anhdhph.asm_and103_ph64276.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.models.Product;
import fpt.anhdhph.asm_and103_ph64276.screens.LocationActivity;
import fpt.anhdhph.asm_and103_ph64276.screens.ScreenPayment;

public class AdapterHome extends RecyclerView.Adapter<AdapterHome.ViewHolder> {

    private final Context context;
    private final List<Product> productList;

    public AdapterHome(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public AdapterHome.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pro, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterHome.ViewHolder holder, int position) {
        Product product = productList.get(position);
        if (product == null) return;

        holder.tvProductName.setText(product.getName());
        holder.tvProductPrice.setText(product.getPrice() + " VND");
        holder.imgProduct.setImageResource(R.drawable.sample_coffee);

        holder.btnBuy.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            Intent intent = new Intent(context, LocationActivity.class);
            intent.putExtras(bundle);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvProductName, tvProductPrice;
        Button btnBuy;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imgProduct = itemView.findViewById(R.id.img_product);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvProductPrice = itemView.findViewById(R.id.tv_product_price);
            btnBuy = itemView.findViewById(R.id.btnBuy);
        }
    }

//    public void updateList(List<Product> newList) {
//        productList.clear();
//        productList.addAll(newList);
//        notifyDataSetChanged();
//    }

}
