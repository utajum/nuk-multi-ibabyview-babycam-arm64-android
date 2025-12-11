package com.es.nuk.ibabyview;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class SQLite extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "MI_CAMPRO";
    private static final int DATABASE_VERSION = 1;
    private SQLiteDatabase db;

    public SQLite(Context context) {
        super(context, DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 1);
        this.db = getWritableDatabase();
    }

    public class DBFIELD {
        public static final int CAMERA_ID = 1;
        public static final int ROW_ID = 0;

        public DBFIELD() {
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) throws SQLException {
        db.execSQL("create table MI_CAMPRO (_id INTEGER PRIMARY KEY AUTOINCREMENT,CAMERA_ID INTEGER);");
    }

    public void closeDB() {
        if (this.db != null) {
            this.db.close();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) throws SQLException {
        db.execSQL("DROP TABLE IF EXISTS MI_CAMPRO");
        onCreate(db);
    }

    public long create(String object) {
        ContentValues args = new ContentValues();
        args.put("CAMERA_ID", object);
        return this.db.insert(DATABASE_NAME, null, args);
    }

    public void update(int rowId, String object) {
        ContentValues args = new ContentValues();
        args.put("CAMERA_ID", object);
        this.db.update(DATABASE_NAME, args, "_id = " + String.valueOf(rowId), null);
    }

    public void delete(String rowId) throws SQLException {
        this.db.execSQL("delete from MI_CAMPRO where _id = " + rowId);
    }

    public String getRowIDByID(String object) {
        Cursor c = this.db.rawQuery("SELECT * FROM MI_CAMPRO", null);
        c.moveToFirst();
        while (!c.getString(1).equals(object)) {
            c.moveToNext();
        }
        return c.getString(0);
    }

    public Boolean isTargetExist(String object) {
        boolean result = false;
        this.db = getWritableDatabase();
        Cursor cursor = this.db.rawQuery("SELECT * FROM MI_CAMPRO", null);
        if (cursor != null && cursor.moveToFirst()) {
            while (true) {
                if (cursor.getString(1).equals(object)) {
                    result = true;
                    break;
                }
                if (!cursor.moveToNext()) {
                    break;
                }
            }
        }
        return Boolean.valueOf(result);
    }

    public Cursor getAllCursor() {
        return this.db.rawQuery("SELECT * FROM MI_CAMPRO", null);
    }

    public ArrayList<String> getAll() {
        ArrayList<String> objects = null;
        Cursor cursor = this.db.rawQuery("SELECT * FROM MI_CAMPRO", null);
        if (cursor != null) {
            objects = new ArrayList<>();
            for (boolean hasItem = cursor.moveToFirst(); hasItem; hasItem = cursor.moveToNext()) {
                objects.add(cursor.getString(1));
            }
        }
        return objects;
    }

    public Cursor getItemWithID(String targetID) {
        return this.db.rawQuery("SELECT * FROM MI_CAMPRO where _id=" + targetID, null);
    }

    public String get(String rowId) throws SQLException {
        Cursor cursor = this.db.query(true, DATABASE_NAME, new String[]{"CAMERA_ID"}, "_ID=" + rowId, null, null, null, null, null);
        if (cursor != null) {
            cursor.moveToFirst();
        }
        return cursor.getString(1);
    }
}
