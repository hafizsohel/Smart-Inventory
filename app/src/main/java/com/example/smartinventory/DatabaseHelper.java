package com.example.smartinventory;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "Inventory_Database", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table product(id INTEGER primary key autoincrement, name TEXT, quantity INTEGER, price INTEGER)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("drop table if exists product");
    }

    public void insertProducts(String name,String quantity,String price){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name",name);
        values.put("quantity",quantity);
        values.put("price",price);

        db.insert("Product",null,values);
    }
    public Cursor getAllData(){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("Select * from Product",null);
        return cursor;
    }

    public double calculateTotalProduct(){
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("Select * from Product",null);

        if (cursor!=null && cursor.getCount()>0){
            while (cursor.moveToNext()){
                double amount = cursor.getDouble(2);
                total = amount+total;
            }
        }
        return total;
    }

    public double calculateTotalTk(){
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("Select * from Product",null);

        if (cursor!=null && cursor.getCount()>0){
            while (cursor.moveToNext()){
                double amount = cursor.getDouble(3);
                total = amount+total;
            }
        }
        return total;
    }

    public int calculateOutOfStock(){
        int total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM Product WHERE quantity = 0", null);

        if (cursor != null && cursor.getCount() > 0){
            while (cursor.moveToNext()){
                total++;
            }
            cursor.close();
        }
        return total;
    }
    public int calculateLowStock(){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Product WHERE quantity BETWEEN 1 AND 5", null);

        if (cursor != null && cursor.moveToFirst()){
            int total = cursor.getInt(0);
            cursor.close();
            return total;
        }
        return 0;
    }

    public void updateQty(String id, String qty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("quantity", qty);

        db.update("product", values, "id=?", new String[]{id});
    }
}
