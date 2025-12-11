package com.es.nuk.ibabyview;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@SuppressLint({"Wakelock"})
/* loaded from: classes.dex */
public class PostC2DM {
    private static final String CANCEL_SERVER = "http://push2.hesdo.nl:10000/gcm_server/deleteData.php";
    static final String SERVER_URL = "http://push2.hesdo.nl:10000/gcm_server/register.php";

    public static void startPostC2DM(Map<String, String> pairs, Context context) {
        try {
            post(pairs, context);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void post(Map<String, String> params, Context context) throws IOException {
        try {
            URL url = new URL(SERVER_URL);
            StringBuilder bodyBuilder = new StringBuilder();
            Iterator<Map.Entry<String, String>> iterator = params.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, String> param = iterator.next();
                bodyBuilder.append(param.getKey()).append('=').append(param.getValue());
                if (iterator.hasNext()) {
                    bodyBuilder.append('&');
                }
            }
            String body = bodyBuilder.toString();
            byte[] bytes = body.getBytes();
            HttpURLConnection conn = null;
            try {
                Log.e("URL", "> " + url);
                conn = (HttpURLConnection) url.openConnection();
                conn.setDoOutput(true);
                conn.setUseCaches(false);
                conn.setFixedLengthStreamingMode(bytes.length);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
                OutputStream out = conn.getOutputStream();
                out.write(bytes);
                out.close();
                int status = conn.getResponseCode();
                if (status != 200) {
                    throw new IOException("Post failed with error code " + status);
                }
                SQLite sql = new SQLite(context);
                sql.create(CameraListActivity.currentID);
                Intent intent = new Intent("UPLOAD_SUCCEED");
                intent.putExtra("MESSAGE", params.get("email"));
                context.sendBroadcast(intent);
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("invalid url: http://push2.hesdo.nl:10000/gcm_server/register.php");
        }
    }

    public static void cancelRegister(HashMap<String, String> params, Context context) {
        StringBuilder bodyBuilder = new StringBuilder();
        Iterator<Map.Entry<String, String>> iterator = params.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, String> param = iterator.next();
            bodyBuilder.append(param.getKey()).append('=').append(param.getValue());
            if (iterator.hasNext()) {
                bodyBuilder.append('&');
            }
        }
        try {
            URL url = new URL("http://push2.hesdo.nl:10000/gcm_server/deleteData.php?" + ((Object) bodyBuilder));
            HttpURLConnection conn = null;
            try {
                try {
                    Log.e("URL", "> " + url);
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(30000);
                    conn.setReadTimeout(30000);
                    int status = conn.getResponseCode();
                    if (status != 200) {
                        throw new IOException("Post failed with error code " + status);
                    }
                    if (conn != null) {
                        conn.disconnect();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            } catch (Throwable th) {
                if (conn != null) {
                    conn.disconnect();
                }
                throw th;
            }
        } catch (MalformedURLException e2) {
            throw new IllegalArgumentException("invalid url: http://push2.hesdo.nl:10000/gcm_server/deleteData.php");
        }
    }

    @SuppressLint("UnspecifiedImmutableFlag")
    public static void generateNotification(Context context, int count, String message) {
        long when = System.currentTimeMillis();
        int nid = 0;
        if (count > 0) {
            nid = count * 10;
        }
        if (message.indexOf("Upgrade") >= 0) {
            nid++;
        } else if (message.indexOf("Download") >= 0) {
            nid += 2;
        }
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        String title = context.getString(R.string.app_name);
        Intent notificationIntent = new Intent(context, (Class<?>) ELPortalActivity.class);
        notificationIntent.setFlags(603979776);
        PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(context)
                .setSmallIcon(R.drawable.ic_launcher)
                .setTicker(message)
                .setWhen(when)
                .setContentTitle(title)
                .setContentText(message)
                .setContentIntent(intent)
                .build();
        notification.flags |= 16;
        notification.defaults |= 1;
        notification.defaults |= 2;
        notificationManager.notify(nid, notification);
    }
}
