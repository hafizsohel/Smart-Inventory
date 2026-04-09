package com.example.smartinventory;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.smartinventory.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    DatabaseHelper dbHelper;
    ProductAdapter adapter;
    ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        dbHelper = new DatabaseHelper(this);
        updateUI();



        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(arrayList, this,dbHelper);
        binding.recyclerView.setAdapter(adapter);
        loadData();

        binding.btnFabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AddProductBottomSheet sheet = new AddProductBottomSheet();
                sheet.show(getSupportFragmentManager(), "AddSheet");
            }
        });
    }
    public void updateUI() {
        binding.tvProduct.setText("Qty: "+dbHelper.calculateTotalProduct());
        binding.tvTotalTk.setText("৳: "+dbHelper.calculateTotalTk());
        binding.outStockCount.setText(String.valueOf(dbHelper.calculateOutOfStock()));
        binding.lowStockCount.setText(String.valueOf(dbHelper.calculateLowStock()));
    }

    public Cursor loadData() {
        Cursor cursor = dbHelper.getAllData();
        arrayList.clear();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String quantity = cursor.getString(2);
                String price = cursor.getString(3);

                HashMap<String, String> map = new HashMap<>();
                map.put("id", "" + id);
                map.put("name", name);
                map.put("quantity", quantity);
                map.put("price", price);
                arrayList.add(map);
            }
            cursor.close();
            updateUI();
            adapter.notifyDataSetChanged();
        }
        return cursor;

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}