package com.example.rentaluapk;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "rent.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_USER = "user";
    private static final String TABLE_RENTAL_DETAILS = "rental_details";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";

    private static final String COLUMN_REFERENCE_NUMBER = "reference_number";
    private static final String COLUMN_PROPERTY_TYPE = "property_type";
    private static final String COLUMN_BEDROOMS = "bedrooms";
    private static final String COLUMN_DATE_TIME = "date_time";
    private static final String COLUMN_RENT_PRICE = "rent_price";
    private static final String COLUMN_FURNITURE_TYPE = "furniture_type";
    private static final String COLUMN_REMARK = "remark";
    private static final String COLUMN_REPORTER_NAME = "reporter_name";
    private static final String COLUMN_REPORTER_EMAIL = "reporter_email";
    private static final String COLUMN_IMAGE_PATH = "image_path";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USER + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT, "
                + COLUMN_EMAIL + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT)";
        db.execSQL(CREATE_USER_TABLE);

        String CREATE_RENTAL_TABLE = "CREATE TABLE " + TABLE_RENTAL_DETAILS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_REFERENCE_NUMBER + " TEXT, "
                + COLUMN_PROPERTY_TYPE + " TEXT, "
                + COLUMN_BEDROOMS + " TEXT, "
                + COLUMN_DATE_TIME + " DATETIME, "
                + COLUMN_RENT_PRICE + " REAL, "
                + COLUMN_FURNITURE_TYPE + " TEXT, "
                + COLUMN_REMARK + " TEXT, "
                + COLUMN_REPORTER_NAME + " TEXT, "
                + COLUMN_REPORTER_EMAIL + " TEXT, "
                + COLUMN_IMAGE_PATH + " TEXT)";
        db.execSQL(CREATE_RENTAL_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RENTAL_DETAILS);
        onCreate(db);
    }

    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_NAME, name);
        contentValues.put(COLUMN_EMAIL, email);
        contentValues.put(COLUMN_PASSWORD, password);
        long result = db.insert(TABLE_USER, null, contentValues);
        db.close();
        return result != -1;
    }

    public boolean checkUserEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + " = ?",
                new String[]{email}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public boolean validateLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?",
                new String[]{email, password}, null, null, null);
        boolean valid = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return valid;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER,
                new String[]{COLUMN_NAME},
                COLUMN_EMAIL + " = ?",
                new String[]{email}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            String userName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
            cursor.close();
            return userName;
        }
        return null;
    }

    public String getUserPassword(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER,
                new String[]{COLUMN_PASSWORD},
                COLUMN_EMAIL + " = ?",
                new String[]{email},
                null, null, null);

        String password = "";
        if (cursor != null && cursor.moveToFirst()) {
            password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));
            cursor.close();
        }
        db.close();
        return password;
    }


    public Cursor getAllRentals() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_RENTAL_DETAILS, null, null, null, null, null, null);
    }

    public Cursor getRentalByReference(String referenceNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_RENTAL_DETAILS,
                null,
                COLUMN_REFERENCE_NUMBER + " = ?",
                new String[]{referenceNumber},
                null, null, null);
    }

    public boolean addRental(String referenceNumber, String propertyType, String bedrooms, String dateTime,
                             double rentPrice, String furnitureType, String remark,
                             String reporterName, String reporterEmail, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REFERENCE_NUMBER, referenceNumber);
        values.put(COLUMN_PROPERTY_TYPE, propertyType);
        values.put(COLUMN_BEDROOMS, bedrooms);
        values.put(COLUMN_DATE_TIME, dateTime);
        values.put(COLUMN_RENT_PRICE, rentPrice);
        values.put(COLUMN_FURNITURE_TYPE, furnitureType);
        values.put(COLUMN_REMARK, remark);
        values.put(COLUMN_REPORTER_NAME, reporterName);
        values.put(COLUMN_REPORTER_EMAIL, reporterEmail);
        values.put(COLUMN_IMAGE_PATH, imagePath);
        long result = db.insert(TABLE_RENTAL_DETAILS, null, values);
        db.close();
        return result != -1;
    }

    public boolean updateRental(String referenceNumber, String propertyType, String bedrooms, String dateTime,
                                double rentPrice, String furnitureType, String remark,
                                String reporterName, String reporterEmail, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PROPERTY_TYPE, propertyType);
        values.put(COLUMN_BEDROOMS, bedrooms);
        values.put(COLUMN_DATE_TIME, dateTime);
        values.put(COLUMN_RENT_PRICE, rentPrice);
        values.put(COLUMN_FURNITURE_TYPE, furnitureType);
        values.put(COLUMN_REMARK, remark);
        values.put(COLUMN_REPORTER_NAME, reporterName);
        values.put(COLUMN_REPORTER_EMAIL, reporterEmail);
        values.put(COLUMN_IMAGE_PATH, imagePath);

        int rows = db.update(TABLE_RENTAL_DETAILS, values,
                COLUMN_REFERENCE_NUMBER + " = ?", new String[]{referenceNumber});
        db.close();
        return rows > 0;
    }


    public boolean deleteRental(String referenceNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_RENTAL_DETAILS, COLUMN_REFERENCE_NUMBER + " = ?", new String[]{referenceNumber});
        db.close();
        return result > 0;
    }

}