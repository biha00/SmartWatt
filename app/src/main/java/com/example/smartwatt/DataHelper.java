package com.example.smartwatt;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DataHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "smartwatt.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_BILL = "bill";
    private static final String TAG = "SMARTWATT_DB";

    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_BILL + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units INTEGER, " +
                "total REAL, " +
                "rebate INTEGER, " +
                "finalcost REAL)";

        db.execSQL(sql);
        Log.d(TAG, "Database table created");
    }

    @Override
    public void onUpgrade( // to keep existing records.
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {


    }


    public boolean insertBill(    // insert new bill
            String month,
            int units,
            double total,
            int rebate,
            double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("total", total);
        values.put("rebate", rebate);
        values.put("finalcost", finalCost);

        long result = db.insert(TABLE_BILL, null, values);

        Log.d(TAG, "Inserted ID: " + result);

        return result != -1;
    }


    public Cursor getAllBills() {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BILL + " ORDER BY id DESC",
                null
        );

        Log.d(
                TAG,
                "Total saved records: " + cursor.getCount()
        );
        return cursor;
    }


    public Cursor getBillById(int id) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_BILL + " WHERE id = ?",
                new String[]{String.valueOf(id)}
        );
    }


    public boolean updateBill( //update bill
            int id,
            String month,
            int units,
            double total,
            int rebate,
            double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("total", total);
        values.put("rebate", rebate);
        values.put("finalcost", finalCost);

        int result = db.update(
                TABLE_BILL,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        Log.d(TAG, "Updated rows: " + result);

        return result > 0;
    }


    public boolean deleteBill(int id) { // delete bill

        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                TABLE_BILL,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        Log.d(TAG, "Deleted rows: " + result);

        return result > 0;
    }
}
