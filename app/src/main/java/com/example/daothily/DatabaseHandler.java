package com.example.daothily;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** SQLite helper cho bảng contacts(id, name, phone_number). */
public class DatabaseHandler extends SQLiteOpenHelper {

    // DB info
    private static final String DATABASE_NAME    = "contactsManager.db";
    private static final int    DATABASE_VERSION = 1;

    // Table & columns
    public static final String TABLE_CONTACTS = "contacts";
    public static final String KEY_ID         = "id";
    public static final String KEY_NAME       = "name";
    public static final String KEY_PH_NO      = "phone_number";

    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        final String SQL = "CREATE TABLE IF NOT EXISTS " + TABLE_CONTACTS + " ("
                + KEY_ID   + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KEY_NAME + " TEXT NOT NULL, "
                + KEY_PH_NO+ " TEXT NOT NULL"
                + ")";
        db.execSQL(SQL);
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }

    /* ---------- CRUD ---------- */

    /** Thêm 1 contact, trả về rowId. */
    public long addContact(Contact c) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(KEY_NAME,  c.getName());
        v.put(KEY_PH_NO, c.getPhoneNumber());
        return db.insert(TABLE_CONTACTS, null, v);
    }

    /** Lấy 1 contact theo id, null nếu không có. */
    public Contact getContact(int id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_CONTACTS,
                new String[]{KEY_ID, KEY_NAME, KEY_PH_NO},
                KEY_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                Contact c = new Contact();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                c.setName(cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)));
                c.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(KEY_PH_NO)));
                return c;
            }
        }
        return null;
    }

    /** Lấy toàn bộ contact (sắp theo tên). */
    public List<Contact> getAllContacts() {
        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT " + KEY_ID + "," + KEY_NAME + "," + KEY_PH_NO +
" FROM " + TABLE_CONTACTS +
        " ORDER BY " + KEY_NAME, null)) {

int idIdx   = cursor.getColumnIndexOrThrow(KEY_ID);
int nameIdx = cursor.getColumnIndexOrThrow(KEY_NAME);
int phIdx   = cursor.getColumnIndexOrThrow(KEY_PH_NO);

            while (cursor.moveToNext()) {
Contact c = new Contact();
                c.setId(cursor.getInt(idIdx));
        c.setName(cursor.getString(nameIdx));
        c.setPhoneNumber(cursor.getString(phIdx));
        list.add(c);
            }
                    }
                    return list;
    }

/** Cập nhật 1 contact theo id. Trả về số dòng ảnh hưởng. */
public int updateContact(Contact c) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues v = new ContentValues();
    v.put(KEY_NAME,  c.getName());
    v.put(KEY_PH_NO, c.getPhoneNumber());
    return db.update(TABLE_CONTACTS, v, KEY_ID + "=?",
            new String[]{String.valueOf(c.getId())});
}

/** Xoá 1 contact theo id trong đối tượng. */
public void deleteContact(Contact c) {
    SQLiteDatabase db = getWritableDatabase();
    db.delete(TABLE_CONTACTS, KEY_ID + "=?", new String[]{String.valueOf(c.getId())});
}

/* ---------- Tiện ích thêm (tuỳ dùng) ---------- */

/** Xoá toàn bộ bảng. */
public void deleteAllContacts() {
    getWritableDatabase().delete(TABLE_CONTACTS, null, null);
}

/** Đếm số contact. */
public int getContactsCount() {
    SQLiteDatabase db = getReadableDatabase();
    try (Cursor cur = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CONTACTS, null)) {
        return (cur.moveToFirst()) ? cur.getInt(0) : 0;
    }
}
}