package com.es.nuk.ibabyview;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.DhcpInfo;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import com.google.android.gcm.GCMRegistrar;
import com.tutk.IOTC.IOTCAPIs;
import com.tutk.IOTC.St_SInfo;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.json.JSONException;

/* loaded from: classes.dex */
public class ELPortalActivity extends CommBaseActivity {
    static String SENDER_ID = "";
    private Runnable httpRequestRunnable;
    private String m_device_ip;
    private int m_device_port;
    private List<String> extraHttpGetHeaderNameArray = null;
    private List<String> extraHttpGetHeaderValueArray = null;
    private Handler handler = new Handler();
    String verName = null;
    String packageName = null;

    @Override // com.es.nuk.ibabyview.CommBaseActivity, com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.portal);
        SENDER_ID = getResources().getString(R.string.SENDER_ID);
        Log.v("ELPortalActivity", "onCreate");
        try {
            String ModeList = loadJSONFromAsset();
            test_run.getModel_Table(ModeList);
            String regId = GCMRegistrar.getRegistrationId(this);
            if (TextUtils.isEmpty(regId)) {
                GCMRegistrar.register(this, getResources().getString(R.string.SENDER_ID));
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        } catch (org.json.JSONException e) {
            e.printStackTrace();
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        Log.v("ELPortalActivity", "onResume");
        this.handler = new Handler() { // from class: com.es.nuk.ibabyview.ELPortalActivity.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                GlobalApplication theApplication = (GlobalApplication) ELPortalActivity.this.getApplication();
                if (theApplication.bAppShouldBeTerminated.booleanValue()) {
                    Log.i("ELPortalActivity", "App will be terminated.");
                    System.exit(0);
                    ELPortalActivity.this.finish();
                    return;
                }
                ELPortalActivity.this.selectRunningMode();
            }
        };
        Runnable runnable = new Runnable() { // from class: com.es.nuk.ibabyview.ELPortalActivity.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                ELPortalActivity.this.handler.sendEmptyMessage(1);
            }
        };
        Thread thread = new Thread(runnable);
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectRunningMode() {
        if (isConnectionAvailable()) {
            int wMobile = -1;
            ConnectivityManager conMan = (ConnectivityManager) getSystemService("connectivity");
            NetworkInfo networkINfo = conMan.getActiveNetworkInfo();
            if (networkINfo != null) {
                wMobile = networkINfo.getType();
            }
            if (wMobile == 1) {
                try {
                    if (launch_CGI("192.168.30.1", "80", "/param.cgi?action=list&group=Interface1.NetworkType", "Interface1.NetworkType=Ap\n")) {
                        Bundle bundle = new Bundle();
                        bundle.putString("server_ip", "192.168.30.1");
                        bundle.putInt("server_port", 80);
                        bundle.putString("target_UID", "");
                        bundle.putInt("source_type", 0);
                        Intent intent = new Intent(this, (Class<?>) ELCamActivity.class);
                        intent.putExtras(bundle);
                        startActivity(intent);
                        finish();
                        return;
                    }
                } catch (java.io.IOException e) {
                    e.printStackTrace();
                }
                WifiManager wifii = (WifiManager) getSystemService("wifi");
                DhcpInfo d = wifii.getDhcpInfo();
                String s_gateway = intToIp(d.gateway);
                String s_dns1 = intToIp(d.dns1);
                String s_dns2 = intToIp(d.dns2);
                Log.i("leo", "s_gateway:" + s_gateway + "\ns_dns1:" + s_dns1 + "\ns_dns2:" + s_dns2);
                if (s_gateway.equals("192.168.30.1")) {
                    if (s_dns1.equals("0.0.0.0") || s_dns2.equals("0.0.0.0")) {
                        new AlertDialog.Builder(this).setMessage(getString(R.string.can_not_connect_check_network)).setNeutralButton(getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELPortalActivity.3
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog, int which) {
                                ELPortalActivity.this.selectRunningMode();
                            }
                        }).show();
                        return;
                    }
                    return;
                }
                show_available_device_list();
                return;
            }
            show_available_device_list();
            return;
        }
        show_available_device_list();
    }

    public String intToIp(int addr) {
        StringBuilder sbAppend = new StringBuilder(String.valueOf(addr & 255)).append(".");
        int addr2 = addr >>> 8;
        StringBuilder sbAppend2 = sbAppend.append(addr2 & 255).append(".");
        int addr3 = addr2 >>> 8;
        return sbAppend2.append(addr3 & 255).append(".").append((addr3 >>> 8) & 255).toString();
    }

    private void show_available_device_list() {
        Intent intent = new Intent(this, (Class<?>) CameraListActivity.class);
        startActivity(intent);
    }

    private void device_selected_callback(String UID, String pwd) {
        if (launch_DP2P_API(UID)) {
            Bundle bundle = new Bundle();
            bundle.putString("server_ip", this.m_device_ip);
            bundle.putString("target_UID", UID);
            bundle.putInt("server_port", 80);
            bundle.putInt("source_type", 1);
            Intent intent = new Intent(this, (Class<?>) ELCamActivity.class);
            intent.putExtras(bundle);
            startActivity(intent);
            return;
        }
        try {
            if (launch_CGI(this.m_device_ip, "80", "/param.cgi?action=list&group=Interface1.NetworkType", "Interface1.NetworkType=Ap\n")) {
                Bundle bundle2 = new Bundle();
                bundle2.putString("server_ip", this.m_device_ip);
                bundle2.putInt("server_port", 80);
                Intent intent2 = new Intent(this, (Class<?>) ELCamActivity.class);
                intent2.putExtras(bundle2);
                startActivity(intent2);
                return;
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        Bundle bundle3 = new Bundle();
        bundle3.putString("server_ip", this.m_device_ip);
        bundle3.putString("target_UID", UID);
        bundle3.putInt("server_port", 80);
        bundle3.putInt("source_type", 1);
        Intent intent3 = new Intent(this, (Class<?>) ELCamActivity.class);
        intent3.putExtras(bundle3);
        startActivity(intent3);
    }

    private boolean launch_DP2P_API(String device_UID) {
        St_SInfo Sinfo = new St_SInfo();
        new IOTCAPIs();
        System.out.println("StreamClient start...");
        int ret = IOTCAPIs.IOTC_Initialize(0, "m1.iotcplatform.com", "m2.iotcplatform.com", "m4.iotcplatform.com", "m5.iotcplatform.com");
        System.out.printf("IOTC_Initialize() ret = %d\n", Integer.valueOf(ret));
        if (ret != 0) {
            System.out.printf("IOTCAPIs_Device exit...!!\n", new Object[0]);
            return false;
        }
        int SID = IOTCAPIs.IOTC_Connect_ByUID(device_UID);
        IOTCAPIs.IOTC_Session_Check(SID, Sinfo);
        String ip_string = new String(Sinfo.RemoteIP);
        String str = "  " + (Sinfo.Mode == 0 ? "P2P" : "Relay") + ", NAT=type" + IOTCAPIs.IOTC_Get_Nat_Type() + ", ip=" + ip_string;
        System.out.println(str);
        if (Sinfo.Mode != 2) {
            return false;
        }
        this.m_device_ip = new String(Sinfo.RemoteIP).trim();
        return true;
    }

    private boolean launch_CGI(String server_ip, String port, String query_string, String expect_value) throws IllegalStateException, IOException {
        String httpGetRequestString = "http://" + server_ip + query_string;
        String retString = performHttpGet(httpGetRequestString);
        if (retString == null) {
            return false;
        }
        retString.trim();
        return retString.compareTo(expect_value) == 0;
    }

    private String performHttpGet(String httpGetRequestString) throws IllegalStateException, IOException {
        String retSrc = null;
        try {
            HttpParams httpParameters = new BasicHttpParams();
            HttpConnectionParams.setConnectionTimeout(httpParameters, 1500);
            HttpConnectionParams.setSoTimeout(httpParameters, 5000);
            HttpClient client = new DefaultHttpClient(httpParameters);
            HttpGet request = new HttpGet(httpGetRequestString);
            if (this.extraHttpGetHeaderNameArray != null) {
                for (int i = 0; i < this.extraHttpGetHeaderNameArray.size(); i++) {
                    String headerNameTmp = this.extraHttpGetHeaderNameArray.get(i);
                    String headerValueTmp = this.extraHttpGetHeaderValueArray.get(i);
                    request.setHeader(headerNameTmp, headerValueTmp);
                }
            }
            HttpResponse response = client.execute(request);
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                return null;
            }
            InputStream instream = entity.getContent();
            retSrc = convertStreamToString(instream);
            return retSrc;
        } catch (Exception e) {
            e.printStackTrace();
            return retSrc;
        }
    }

    private static String convertStreamToString(InputStream is) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return sb.toString();
    }

    public void getSysInfo(Context context) throws PackageManager.NameNotFoundException {
        try {
            PackageManager packageManager = context.getPackageManager();
            this.packageName = context.getPackageName();
            PackageInfo packInfo = packageManager.getPackageInfo(this.packageName, 0);
            this.verName = packInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("RG", e.getMessage());
        }
    }

    public String getVerName(Context context) throws PackageManager.NameNotFoundException {
        getSysInfo(context);
        return this.verName;
    }

    public String getPatchName(Context context) throws PackageManager.NameNotFoundException {
        getSysInfo(context);
        String patch = "/data/data/" + this.packageName + "/shared_prefs/auto.bin";
        return patch;
    }

    public String loadJSONFromAsset() throws IOException {
        try {
            InputStream is = getAssets().open("model.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");
            return json;
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
