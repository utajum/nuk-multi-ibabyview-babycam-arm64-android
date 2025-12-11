package com.es.nuk.ibabyview;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import com.google.zxing.client.android.Intents;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class DBforCameraList extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "cameraData";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "cameraDataTable";
    private SQLiteDatabase db;

    public DBforCameraList(Context context) {
        super(context, DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 1);
        this.db = getWritableDatabase();
    }

    public class DBFIELD {
        public static final int DESCRIPTION = 3;
        public static final int ID = 0;
        public static final int NOTIFICATION = 5;
        public static final int PASSWORD = 2;
        public static final int QUALITY = 4;
        public static final int UID = 1;

        public DBFIELD() {
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) throws SQLException {
        db.execSQL("create table cameraDataTable (_id INTEGER PRIMARY KEY AUTOINCREMENT,UID TEXT,PASSWORD TEXT,DESCRIPTION TEXT,QUALITY TEXT,NOTIFICATION TEXT);");
    }

    public void closeDB() {
        if (this.db != null) {
            this.db.close();
            this.db = null;
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
    }

    public long create(String UIDString, String PasswordString, String DescriptionString, String QualityString, String NotificationString) {
        ContentValues args = new ContentValues();
        args.put("UID", UIDString);
        args.put(Intents.WifiConnect.PASSWORD, PasswordString);
        args.put("DESCRIPTION", DescriptionString);
        args.put("QUALITY", QualityString);
        args.put("NOTIFICATION", NotificationString);
        return this.db.insert(TABLE_NAME, null, args);
    }

    public void update(String uniqueIDString, String UIDString, String PasswordString, String DescriptionString, String QualityString, String NotificationString) {
        Log.v("DBforCameraList", "update long");
        ContentValues args = new ContentValues();
        args.put("UID", UIDString);
        if (PasswordString != null) {
            args.put(Intents.WifiConnect.PASSWORD, PasswordString);
        }
        args.put("DESCRIPTION", DescriptionString);
        args.put("QUALITY", QualityString);
        args.put("NOTIFICATION", NotificationString);
        this.db.update(TABLE_NAME, args, "_id = " + uniqueIDString, null);
    }

    public void delete(String uniqueIDString) throws SQLException {
        this.db.execSQL("delete from cameraDataTable where _id = " + uniqueIDString);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) throws SQLException {
        db.execSQL("DROP TABLE IF EXISTS cameraDataTable");
        onCreate(db);
    }

    private Cursor getAllCursor() {
        return this.db.rawQuery("SELECT * FROM cameraDataTable", null);
    }

    public Cursor getItemCursorWithUniqueID(int uniqueID) {
        Cursor c = this.db.rawQuery("SELECT * FROM cameraDataTable where _id=" + String.valueOf(uniqueID), null);
        if (c == null) {
            return null;
        }
        c.moveToFirst();
        return c;
    }

    public BaseCameraObj getCameraObjWithUniqueID(int uniqueID) {
        Cursor targetCursor = getItemCursorWithUniqueID(uniqueID);
        BaseCameraObj tmpServerObject = new BaseCameraObj();
        tmpServerObject.sUniqueID = targetCursor.getString(0);
        tmpServerObject.sUID = targetCursor.getString(1);
        tmpServerObject.sPassword = targetCursor.getString(2);
        tmpServerObject.sDescription = targetCursor.getString(3);
        tmpServerObject.sQuality = targetCursor.getString(4);
        tmpServerObject.sNotification = targetCursor.getString(5);
        return tmpServerObject;
    }

    public ArrayList<BaseCameraObj> getAllCameraObjsFromDB() {
        Cursor allServerItems;
        synchronized (this) {
            allServerItems = getAllCursor();
        }
        if (allServerItems == null) {
            return null;
        }
        ArrayList<BaseCameraObj> resultArray = new ArrayList<>();
        int nTotalNumber = allServerItems.getCount();
        for (int i = 0; i < nTotalNumber; i++) {
            allServerItems.moveToPosition(i);
            BaseCameraObj tmpServerObject = new BaseCameraObj();
            tmpServerObject.sUniqueID = allServerItems.getString(0);
            tmpServerObject.sUID = allServerItems.getString(1);
            tmpServerObject.sPassword = allServerItems.getString(2);
            tmpServerObject.sDescription = allServerItems.getString(3);
            tmpServerObject.sQuality = allServerItems.getString(4);
            tmpServerObject.sNotification = allServerItems.getString(5);
            resultArray.add(tmpServerObject);
        }
        return resultArray;
    }
}
