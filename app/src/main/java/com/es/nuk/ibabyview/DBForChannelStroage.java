package com.es.nuk.ibabyview;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/* loaded from: classes.dex */
public class DBForChannelStroage extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "recordData";
    private static final int DATABASE_VERSION = 1;
    private SQLiteDatabase db;

    public DBForChannelStroage(Context context) {
        super(context, DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 1);
        this.db = getWritableDatabase();
    }

    public class DBFIELD {
        public static final int ROW_ID = 0;
        public static final int command = 4;
        public static final int days = 2;
        public static final int enable = 5;
        public static final int ruleIndex = 1;
        public static final int time = 3;

        public DBFIELD() {
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) throws SQLException {
        db.execSQL("create table recordData (_id INTEGER PRIMARY KEY AUTOINCREMENT,Rule_Index TEXT,Days TEXT,Time TEXT,Command TEXT,enable TEXT);");
    }

    public void closeDB() {
        if (this.db != null) {
            this.db.close();
        }
    }

    public Boolean thereIsSameInDB(String IP) {
        this.db = getWritableDatabase();
        Cursor c = this.db.rawQuery("SELECT * FROM recordData", null);
        c.moveToFirst();
        for (int i = 0; i < c.getCount(); i++) {
            c.moveToNext();
            if (c.getString(2).equals(IP)) {
                return true;
            }
        }
        return false;
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
    }

    public long create(String Rule_Index, String Days, String Time, String Command, String enable) {
        ContentValues args = new ContentValues();
        args.put("Rule_Index", Rule_Index);
        args.put("Days", Days);
        args.put("Time", Time);
        args.put("Command", Command);
        args.put("enable", enable);
        return this.db.insert(DATABASE_NAME, null, args);
    }

    public void update(int rowId, String Rule_Index, String Days, String Time, String Command, String enable) {
        ContentValues args = new ContentValues();
        args.put("Rule_Index", Rule_Index);
        args.put("Days", Days);
        args.put("Time", Time);
        args.put("Command", Command);
        args.put("enable", enable);
        this.db.update(DATABASE_NAME, args, "_id = " + String.valueOf(rowId), null);
    }

    public String findrowIDByIP(String IP) {
        Cursor c = this.db.rawQuery("SELECT * FROM recordData", null);
        c.moveToFirst();
        while (!c.getString(2).equals(IP)) {
            c.moveToNext();
        }
        return c.getString(0);
    }

    public void delete(int rowId) throws SQLException {
        this.db.execSQL("delete from recordData where _id = " + rowId);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) throws SQLException {
        db.execSQL("DROP TABLE IF EXISTS recordData");
    }

    public Cursor getAll() {
        return this.db.rawQuery("SELECT * FROM recordData", null);
    }

    public Cursor getServerItemCursorWithID(String targetID) {
        return this.db.rawQuery("SELECT * FROM recordData where _id=" + targetID, null);
    }

    public Cursor get(long rowId) throws SQLException {
        Cursor cursor = this.db.query(true, DATABASE_NAME, new String[]{"Rule_Index", "Days", "Times", "Command", "enable"}, "_ID=" + rowId, null, null, null, null, null);
        if (cursor == null) {
            return null;
        }
        cursor.moveToFirst();
        return cursor;
    }
}
