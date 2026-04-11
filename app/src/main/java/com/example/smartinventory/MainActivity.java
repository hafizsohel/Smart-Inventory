package com.example.smartinventory;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.smartinventory.databinding.ActivityMainBinding;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.FileOutputStream;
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
        binding.btnDownloadPdf.setOnClickListener(v -> {
            generatePDF();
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

    public void generatePDF() {

        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint title = new Paint();
        Paint header = new Paint();

        PdfDocument.PageInfo pageInfo =
                new PdfDocument.PageInfo.Builder(1200, 2000, 1).create();

        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // 🎨 Background
        canvas.drawColor(android.graphics.Color.WHITE);

        // 🔥 Company Name
        title.setTextSize(50);
        title.setFakeBoldText(true);
        canvas.drawText("Smart Inventory", 50, 100, title);

        // 🔥 Invoice Title
        header.setTextSize(40);
        header.setFakeBoldText(true);
        canvas.drawText("INVOICE", 900, 100, header);

        // 🔥 Date
        paint.setTextSize(28);
        String date = new java.text.SimpleDateFormat("dd-MM-yyyy").format(new java.util.Date());
        canvas.drawText("Date: " + date, 50, 160, paint);

        // 🔥 Line
        canvas.drawLine(50, 180, 1150, 180, paint);

        // 🔥 Table Header
        int y = 250;

        header.setTextSize(30);
        header.setFakeBoldText(true);
        canvas.drawText("Product", 50, y, header);
        canvas.drawText("Qty", 500, y, header);
        canvas.drawText("Price", 700, y, header);
        canvas.drawText("Total", 900, y, header);

        canvas.drawLine(50, y + 10, 1150, y + 10, paint);

        y += 50;

        // 🔥 Data Rows
        paint.setTextSize(28);
        int grandTotal = 0;

        Cursor cursor = dbHelper.getAllData();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(1);
                int qty = Integer.parseInt(cursor.getString(2));
                int price = Integer.parseInt(cursor.getString(3));

                int total = qty * price;
                grandTotal += total;

                canvas.drawText(name, 50, y, paint);
                canvas.drawText(String.valueOf(qty), 500, y, paint);
                canvas.drawText(String.valueOf(price), 700, y, paint);
                canvas.drawText(String.valueOf(total), 900, y, paint);

                y += 45;

            } while (cursor.moveToNext());

            cursor.close();
        }
        // 🔥 Bottom Line
        y += 20;
        canvas.drawLine(50, y, 1150, y, paint);

        // 🔥 Grand Total
        y += 60;
        header.setTextSize(35);
        canvas.drawText("Grand Total: ৳ " + grandTotal, 700, y, header);
        // 🔥 Footer
        y += 100;
        paint.setTextSize(25);
        canvas.drawText("Thank you for your business!", 350, y, paint);
        pdfDocument.finishPage(page);
        // 🔥 Save File
        File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
                "Invoice.pdf");
        try {
            pdfDocument.writeTo(new FileOutputStream(file));

            Snackbar.make(binding.getRoot(), "Invoice Downloaded", Snackbar.LENGTH_LONG)
                    .setAction("OPEN", v -> {

                        Uri uri = FileProvider.getUriForFile(
                                this,
                                getPackageName() + ".provider",
                                file
                        );

                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(uri, "application/pdf");
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        startActivity(Intent.createChooser(intent, "Open Invoice"));
                    })
                    .show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error creating PDF", Toast.LENGTH_SHORT).show();
        }

        pdfDocument.close();
    }
}