package com.example.smartinventory;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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
        holder.tvName.setText("Name: "+map.get("name"));
        holder.tvQty.setText("Qty: "+map.get("quantity"));
        holder.tvPrice.setText("Price: "+map.get("price"));

        int qty = Integer.parseInt(map.get("quantity"));
        if (qty == 0) {
            holder.tvStatus.setText("Out of Stock");
            holder.tvStatus.setBackgroundColor(android.graphics.Color.RED);
            holder.tvStatus.setTextColor(android.graphics.Color.WHITE);
        }

        holder.itemView.setOnClickListener(view -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            View dialogView = LayoutInflater.from(context)
                    .inflate(R.layout.dialog_edit, null);
            TextView tvProductName = dialogView.findViewById(R.id.tvProductName);
            EditText etQuantity = dialogView.findViewById(R.id.etQuantity);
            Button btnUpdate = dialogView.findViewById(R.id.btnUpdateQty);
            Button btnCancel = dialogView.findViewById(R.id.btnCancel);

            tvProductName.setText("Product Name: "+map.get("name"));
            etQuantity.setText(map.get("quantity"));
            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setView(dialogView)
                    .create();

            // update
            btnUpdate.setOnClickListener(v -> {
                String newQty = etQuantity.getText().toString().trim();
                if (newQty.isEmpty()) {
                    etQuantity.setError("Enter quantity");
                    return;
                }
                dbHelper.updateQty(map.get("id"), newQty);

                map.put("quantity", newQty);
                notifyItemChanged(pos);
                ((MainActivity) context).updateUI();
                Toast.makeText(context, "Updated", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });

            // cancel
            btnCancel.setOnClickListener(v -> dialog.dismiss());
            dialog.show();
        });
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
