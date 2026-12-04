
package com.example.tp7;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

public class MonOpenHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "mydb.db";
    private static final int DATABASE_VERSION = 1;
    public MonOpenHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE USERS (" + "EMAIL TEXT PRIMARY KEY NOT NULL, " + "FIRSTNAME TEXT, " + "LASTNAME TEXT, " + "PASSWORD TEXT)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS USERS");

        onCreate(db);
    }

    public static int addUser(SQLiteDatabase db, User user) {

        ContentValues values = new ContentValues();

        values.put("EMAIL", user.getEmail());
        values.put("FIRSTNAME", user.getFirstname());
        values.put("LASTNAME", user.getLastname());
        values.put("PASSWORD", user.getPassword());

        long result = db.insert("USERS", null, values);

        if (result == -1) {
            return 0;
        } else {
            return 1;
        }
    }

    public static User getUser(SQLiteDatabase db, String email) {

        Cursor cursor = db.query(
                "USERS",
                new String[]{"EMAIL", "FIRSTNAME", "LASTNAME", "PASSWORD"},
                "EMAIL = ?",
                new String[]{email},
                null,
                null,
                null
        );

        User user = null;

        if (cursor.moveToFirst()) {

            String firstname = cursor.getString(
                    cursor.getColumnIndexOrThrow("FIRSTNAME"));

            String lastname = cursor.getString(
                    cursor.getColumnIndexOrThrow("LASTNAME"));

            String password = cursor.getString(
                    cursor.getColumnIndexOrThrow("PASSWORD"));

            String userEmail = cursor.getString(
                    cursor.getColumnIndexOrThrow("EMAIL"));

            user = new User(userEmail, firstname, lastname, password);
        }

        cursor.close();

        return user;
    }

}
