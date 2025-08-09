package com.example.cs360project_haddyfarhat;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class UserDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "UsersDB";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "Users";
    private static final String COUNTER = "Counter";

    private static final String USERNAME_FIELD = "USERNAME";
    private static final String PASSWORD_FIELD = "PASSWORD";

    public UserDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COUNTER + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                USERNAME_FIELD + " TEXT, " +
                PASSWORD_FIELD + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {

    }

    public boolean createUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put(USERNAME_FIELD, username);
        contentValues.put(PASSWORD_FIELD, password);

        long result = db.insert(TABLE_NAME, null, contentValues);

        return result != -1; // return status of insert
    }

    public boolean validateUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE " +
                USERNAME_FIELD + " = ? AND " + PASSWORD_FIELD + " = ?", new String[]{username, password});

        boolean doesUserExist = cursor.getCount() > 0;

        cursor.close();

        return doesUserExist;
    }
}
