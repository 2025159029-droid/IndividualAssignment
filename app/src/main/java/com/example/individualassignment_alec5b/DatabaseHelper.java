package com.example.individualassignment_alec5b;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "BillWise.db";
    public static final String TABLE_NAME = "bills";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_NAME + " (" +
                "ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "MONTH TEXT, " +
                "UNIT INTEGER, " +
                "TOTAL REAL, " +
                "REBATE REAL, " +
                "FINALCOST REAL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean insertBill(String month, int unit, double total, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("MONTH", month);
        values.put("UNIT", unit);
        values.put("TOTAL", total);
        values.put("REBATE", rebate);
        values.put("FINALCOST", finalCost);

        long result = db.insert(TABLE_NAME, null, values);
        return result != -1;
    }

    public ArrayList<Bill> getAllBills() {
        ArrayList<Bill> billList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME, null);

        if (cursor.moveToFirst()) {
            do {
                Bill bill = new Bill(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getDouble(3),
                        cursor.getDouble(4),
                        cursor.getDouble(5)
                );
                billList.add(bill);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return billList;
    }

    public boolean updateBill(String id, String month, int unit, double total, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("MONTH", month);
        values.put("UNIT", unit);
        values.put("TOTAL", total);
        values.put("REBATE", rebate);
        values.put("FINALCOST", finalCost);

        int result = db.update(TABLE_NAME, values, "ID=?", new String[]{id});
        return result > 0;
    }

    public boolean deleteBill(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, "ID=?", new String[]{id});
        return result > 0;
    }
}