package com.example.foodorderapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "FoodOrderDB";
    private static final int DATABASE_VERSION = 2; // 数据库版本升级

    public static final String TABLE_ORDERS = "orders";
    public static final String KEY_ORDER_ID = "order_id";
    public static final String KEY_ORDER_TIME = "order_time";
    public static final String KEY_TOTAL_PRICE = "total_price";

    public static final String TABLE_ORDER_ITEMS = "order_items";
    public static final String KEY_ITEM_ID = "item_id";
    public static final String KEY_FOOD_NAME = "food_name";
    public static final String KEY_FOOD_PRICE = "food_price";
    public static final String KEY_QUANTITY = "quantity";

    public static final String TABLE_USERS = "users";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_PASSWORD = "password";
    public static final String KEY_AVATAR_PATH = "avatar_path";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_ORDERS_TABLE = "CREATE TABLE " + TABLE_ORDERS + "("
                + KEY_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_ORDER_TIME + " TEXT,"
                + KEY_TOTAL_PRICE + " REAL" + ")";
        db.execSQL(CREATE_ORDERS_TABLE);


        String CREATE_ORDER_ITEMS_TABLE = "CREATE TABLE " + TABLE_ORDER_ITEMS + "("
                + KEY_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_ORDER_ID + " INTEGER,"
                + KEY_FOOD_NAME + " TEXT,"
                + KEY_FOOD_PRICE + " REAL,"
                + KEY_QUANTITY + " INTEGER,"
                + "FOREIGN KEY(" + KEY_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + KEY_ORDER_ID + "))";
        db.execSQL(CREATE_ORDER_ITEMS_TABLE);


        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USERNAME + " TEXT UNIQUE,"
                + KEY_PASSWORD + " TEXT,"
                + KEY_AVATAR_PATH + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }


    public long saveOrder(String orderTime, double totalPrice, List<CartItem> items) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues orderValues = new ContentValues();
        orderValues.put(KEY_ORDER_TIME, orderTime);
        orderValues.put(KEY_TOTAL_PRICE, totalPrice);

        long orderId = db.insert(TABLE_ORDERS, null, orderValues);

        for (CartItem item : items) {
            ContentValues itemValues = new ContentValues();
            itemValues.put(KEY_ORDER_ID, orderId);
            itemValues.put(KEY_FOOD_NAME, item.getFood().getName());
            itemValues.put(KEY_FOOD_PRICE, item.getFood().getPrice());
            itemValues.put(KEY_QUANTITY, item.getQuantity());
            db.insert(TABLE_ORDER_ITEMS, null, itemValues);
        }

        db.close();
        return orderId;
    }


    public long registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, username);
        values.put(KEY_PASSWORD, password);
        values.put(KEY_AVATAR_PATH, "");
        return db.insert(TABLE_USERS, null, values);
    }


    public User loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                KEY_USERNAME + "=? AND " + KEY_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);

        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID));
            String avatarPath = cursor.getString(cursor.getColumnIndexOrThrow(KEY_AVATAR_PATH));
            cursor.close();
            db.close();
            return new User(id, username, password, avatarPath);
        }
        cursor.close();
        db.close();
        return null;
    }


    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                KEY_USERNAME + "=?",
                new String[]{username},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }


    public boolean resetPassword(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_PASSWORD, newPassword);
        int rowsAffected = db.update(TABLE_USERS, values,
                KEY_USERNAME + "=?",
                new String[]{username});
        db.close();
        return rowsAffected > 0;
    }


    public boolean updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, user.getUsername());
        values.put(KEY_PASSWORD, user.getPassword());
        values.put(KEY_AVATAR_PATH, user.getAvatarPath());
        int rowsAffected = db.update(TABLE_USERS, values,
                KEY_USER_ID + "=?",
                new String[]{String.valueOf(user.getId())});
        db.close();
        return rowsAffected > 0;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                KEY_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor.moveToFirst()) {
            String username = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USERNAME));
            String password = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PASSWORD));
            String avatarPath = cursor.getString(cursor.getColumnIndexOrThrow(KEY_AVATAR_PATH));
            cursor.close();
            db.close();
            return new User(userId, username, password, avatarPath);
        }
        cursor.close();
        db.close();
        return null;
    }
}