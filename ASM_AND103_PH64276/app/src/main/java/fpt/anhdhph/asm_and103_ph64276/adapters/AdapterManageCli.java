package fpt.anhdhph.asm_and103_ph64276.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import fpt.anhdhph.asm_and103_ph64276.R;
import fpt.anhdhph.asm_and103_ph64276.models.User;

public class AdapterManageCli extends RecyclerView.Adapter<AdapterManageCli.UserViewHolder> {
    private Context context;
    private List<User> userList;

    public AdapterManageCli(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
    }
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manage_cli, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        if (user == null) return;

        holder.tvTen.setText("Tên: " + user.getName());
        holder.tvGioiTinh.setText("Giới tính: " + user.getGender());
        holder.tvNgaySinh.setText("Ngày sinh: " + user.getDateOfBirth());
        holder.tvSdt.setText("SDT: " + user.getPhone());
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }


    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvTen, tvNgaySinh, tvGioiTinh, tvSdt;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTen = itemView.findViewById(R.id.tvTen);
            tvNgaySinh = itemView.findViewById(R.id.tvNgaySinh);
            tvGioiTinh = itemView.findViewById(R.id.tvGioiTinh);
            tvSdt = itemView.findViewById(R.id.tvSdt);
        }
    }
}
