package com.example.smartinventory;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    ArrayList<HashMap<String ,String >> arrayList = new ArrayList<>();
    Context context;
    DatabaseHelper dbHelper;

    public ProductAdapter(ArrayList<HashMap<String, String>> arrayList, Context context, DatabaseHelper dbHelper) {
        this.arrayList = arrayList;
        this.context = context;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public ProductAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductAdapter.ViewHolder holder, int position) {
        HashMap<String ,String > map = arrayList.get(position);
        holder.tvName.setText(map.get("name"));
        holder.tvPrice.setText(map.get("quantity"));
        holder.tvQty.setText(map.get("price"));

        /*String status = map.get("status");
        holder.tvStatus.setText(status);

        switch (status) {
            case "High":
                holder.tvStatus.setBackgroundColor();
                break;
            case "Medium":
                holder.tvStatus.setChipBackgroundColorResource(R.color.yellow);
                break;
            case "Low":
                holder.tvStatus.setChipBackgroundColorResource(R.color.green);
                break;
        }*/

    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
    TextView tvName,tvPrice,tvQty,tvStatus;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQty = itemView.findViewById(R.id.tvQuantity);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
