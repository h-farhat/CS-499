package com.example.cs360project_haddyfarhat;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class InventoryDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "InventoryDB";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "Inventory";

    private static final String USERNAME_FIELD = "USERNAME";
    private static final String TITLE_FIELD = "TITLE";
    private static final String QUANTITY_FIELD = "QUANTITY";
    private static final String VALUE_FIELD = "VALUE";
    private static final String ID_FIELD = "ID";

    public InventoryDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                ID_FIELD + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                USERNAME_FIELD + " TEXT, " +
                TITLE_FIELD + " TEXT, " +
                QUANTITY_FIELD + " INTEGER, " +
                VALUE_FIELD + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {

    }

    public Cursor getInventory(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + USERNAME_FIELD + " = ?", new String[]{username});
    }

    public Cursor getItemById(String username, int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + USERNAME_FIELD + " = ? AND " + ID_FIELD + " = ?", new String[]{username, String.valueOf(id)});
    }

    public boolean insertItem(String username, String title, int quantity, float value) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put(USERNAME_FIELD, username);
        contentValues.put(TITLE_FIELD, title);
        contentValues.put(QUANTITY_FIELD, quantity);
        contentValues.put(VALUE_FIELD, value);

        long result = db.insert(TABLE_NAME, null, contentValues);

        return result != -1; // return status of insert
    }

    public boolean updateItem(String username, int id, String title, int quantity, double value) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        if (title != null) {
            contentValues.put(TITLE_FIELD, title);
        }
        if (quantity != -1) {
            contentValues.put(QUANTITY_FIELD, quantity);
        }
        if (value != -1) {
            contentValues.put(VALUE_FIELD, value);
        }

        if (contentValues.size() == 0) {
            return false;
        }

        int result = db.update(TABLE_NAME, contentValues, USERNAME_FIELD + " = ? AND " + ID_FIELD + " = ?", new String[]{username, String.valueOf(id)});

        return result > 0; // return status of update
    }

    public boolean deleteItem(String username, int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, USERNAME_FIELD + " = ? AND " + ID_FIELD + " = ?", new String[]{username, String.valueOf(id)});
        return result > 0; // return status of delete
    }
}
