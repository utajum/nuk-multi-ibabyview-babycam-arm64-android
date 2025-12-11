package com.google.zxing.client.android.wifi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiManager;
import android.util.Log;
import android.widget.TextView;
import com.es.nuk.ibabyview.R;

/* loaded from: classes.dex */
final class WifiReceiver extends BroadcastReceiver {
    private static final String TAG = WifiReceiver.class.getSimpleName();
    private final WifiManager mWifiManager;
    private final WifiActivity parent;
    private final TextView statusView;

    WifiReceiver(WifiManager wifiManager, WifiActivity wifiActivity, TextView statusView, String ssid) {
        this.parent = wifiActivity;
        this.statusView = statusView;
        this.mWifiManager = wifiManager;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("android.net.wifi.supplicant.STATE_CHANGE")) {
            handleChange((SupplicantState) intent.getParcelableExtra("newState"), intent.hasExtra("supplicantError"));
            return;
        }
        if (intent.getAction().equals("android.net.wifi.STATE_CHANGE")) {
            handleNetworkStateChanged((NetworkInfo) intent.getParcelableExtra("networkInfo"));
            return;
        }
        if (intent.getAction().equals("android.net.conn.CONNECTIVITY_CHANGE")) {
            ConnectivityManager con = (ConnectivityManager) this.parent.getSystemService("connectivity");
            NetworkInfo[] s = con.getAllNetworkInfo();
            for (NetworkInfo i : s) {
                if (i.getTypeName().contentEquals("WIFI")) {
                    NetworkInfo.State state = i.getState();
                    String ssid = this.mWifiManager.getConnectionInfo().getSSID();
                    if (state == NetworkInfo.State.CONNECTED && ssid != null) {
                        this.mWifiManager.saveConfiguration();
                        String label = this.parent.getString(R.string.wifi_connected);
                        this.statusView.setText(String.valueOf(label) + '\n' + ssid);
                        Runnable delayKill = new Killer(this.parent);
                        delayKill.run();
                    }
                    if (state == NetworkInfo.State.DISCONNECTED) {
                        Log.d(TAG, "Got state Disconnected for ssid: " + ssid);
                        this.parent.gotError();
                    }
                }
            }
        }
    }

    private void handleNetworkStateChanged(NetworkInfo networkInfo) {
        NetworkInfo.DetailedState state = networkInfo.getDetailedState();
        if (state == NetworkInfo.DetailedState.FAILED) {
            Log.d(TAG, "Detailed Network state failed");
            this.parent.gotError();
        }
    }

    private void handleChange(SupplicantState state, boolean hasError) {
        if (hasError || state == SupplicantState.INACTIVE) {
            Log.d(TAG, "Found an error");
            this.parent.gotError();
        }
    }
}
