package com.example.wattbill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "wattbill.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT NOT NULL, " +
                COL_UNITS + " INTEGER NOT NULL, " +
                COL_REBATE + " REAL NOT NULL, " +
                COL_TOTAL_CHARGES + " REAL NOT NULL, " +
                COL_FINAL_COST + " REAL NOT NULL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    public long insertBill(BillRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, record.getMonth());
        values.put(COL_UNITS, record.getUnits());
        values.put(COL_REBATE, record.getRebate());
        values.put(COL_TOTAL_CHARGES, record.getTotalCharges());
        values.put(COL_FINAL_COST, record.getFinalCost());
        long id = db.insert(TABLE_BILLS, null, values);
        db.close();
        return id;
    }

    public List<BillRecord> getAllBills() {
        List<BillRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY " + COL_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                BillRecord item = new BillRecord(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNITS)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REBATE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL_COST))
                );
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public BillRecord getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BILLS, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        BillRecord item = null;
        if (cursor != null && cursor.moveToFirst()) {
            item = new BillRecord(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNITS)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REBATE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL_COST))
            );
            cursor.close();
        }
        db.close();
        return item;
    }

    public int updateBill(BillRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, record.getMonth());
        values.put(COL_UNITS, record.getUnits());
        values.put(COL_REBATE, record.getRebate());
        values.put(COL_TOTAL_CHARGES, record.getTotalCharges());
        values.put(COL_FINAL_COST, record.getFinalCost());
        int rows = db.update(TABLE_BILLS, values, COL_ID + "=?",
                new String[]{String.valueOf(record.getId())});
        db.close();
        return rows;
    }

    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BILLS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}
