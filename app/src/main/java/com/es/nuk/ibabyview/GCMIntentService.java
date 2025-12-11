package com.es.nuk.ibabyview;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.android.gcm.GCMBaseIntentService;
import com.google.android.gcm.GCMConstants;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class GCMIntentService extends GCMBaseIntentService {
    static final String SENDER_ID = "254112973265";
    private final boolean DEBUG;
    private final String Notifacation;
    private final String TAG;
    private SharedPreferences settings;

    public GCMIntentService() {
        super(SENDER_ID);
        this.DEBUG = false;
        this.TAG = "GCMIntentService";
        this.Notifacation = "Notifacation";
    }

    @Override // com.google.android.gcm.GCMBaseIntentService
    protected void onError(Context arg0, String arg1) {
        Log.i("R_ID", arg1);
        Intent intent = new Intent(GCMConstants.ERROR_AUTHENTICATION_FAILED);
        arg0.sendBroadcast(intent);
    }

    @Override // com.google.android.gcm.GCMBaseIntentService
    protected void onMessage(Context arg0, Intent arg1) {
        String pushMessage;
        String message = arg1.getExtras().getString("price");
        Log.v("GCMIntentService", "================== push message : " + message);
        String[] UID = message.split(":");
        if (UID.length >= 3) {
            pushMessage = String.valueOf(UID[1]) + UID[2];
        } else if (UID.length >= 2) {
            pushMessage = UID[1];
        } else {
            pushMessage = UID[0];
        }
        this.settings = getSharedPreferences("Notifacation", 0);
        this.settings.getBoolean("noti", false);
        DBforCameraList dbhelper = new DBforCameraList(this);
        ArrayList<BaseCameraObj> channels = dbhelper.getAllCameraObjsFromDB();
        dbhelper.closeDB();
        for (int i = 0; i < channels.size(); i++) {
            int listc = i + 1;
            BaseCameraObj targetCameraObj = channels.get(i);
            if (targetCameraObj.sUID.equals(UID[0])) {
                if (pushMessage.contains("Upgrade") || pushMessage.contains("Download")) {
                    PostC2DM.generateNotification(arg0, listc, pushMessage);
                } else if (targetCameraObj.sNotification.equals("Y")) {
                    PostC2DM.generateNotification(arg0, listc, pushMessage);
                }
            }
        }
    }

    @Override // com.google.android.gcm.GCMBaseIntentService
    protected void onRegistered(Context arg0, String arg1) {
    }

    @Override // com.google.android.gcm.GCMBaseIntentService
    protected void onUnregistered(Context arg0, String arg1) {
    }
}
