package com.es.nuk.ibabyview;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.es.nuk.ibabyview.BaseActivity;
import com.google.android.gcm.GCMConstants;
import com.google.android.gcm.GCMRegistrar;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;

/* loaded from: classes.dex */
public class CameraListActivity extends CommBaseActivity implements AdapterView.OnItemClickListener {
    public static String currentID;
    public static boolean hasConnecttion;
    private static String m_target_ip_address;
    public static ProgressDialog waitDialog;
    private Cursor cursor;
    private DBforCameraList dbForServerList;
    private ListView listView;
    private SeverListAdapter m_adapter;
    private String m_selectedDevice_ip;
    private String messageFromThread;
    private static DP2PContext m_DP2PInstance = null;
    protected static String currentUID = null;
    public ArrayList<BaseCameraObj> m_SeverData = null;
    private String url = "http://www.google.com";
    int rows_num = 0;
    int currentLodingIndex = 0;
    int posting_num = 0;
    Boolean isPostfinished = false;
    int getting_num = 0;
    private ProgressDialog httpGetProgressDialog = null;
    private Boolean bFirstTimeQueryDone = false;
    private BaseCameraObj targetSelectedItem = null;
    private Boolean bKeepInApp = false;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.es.nuk.ibabyview.CameraListActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(GCMConstants.ERROR_AUTHENTICATION_FAILED)) {
                Toast.makeText(context, "Bad Google Account password !", 1).show();
            }
            boolean isRegister = false;
            if (action.equals("UPLOAD_SUCCEED")) {
                isRegister = true;
            }
            if (action.equals("CANCEL_SUCCEED")) {
                isRegister = false;
            }
            Bundle extra = intent.getExtras();
            if (extra != null) {
                String id = extra.getString("MESSAGE");
                for (int i = 0; i <= CameraListActivity.this.listView.getLastVisiblePosition() - CameraListActivity.this.listView.getFirstVisiblePosition(); i++) {
                    View view = CameraListActivity.this.listView.getChildAt(i);
                    BaseCameraObj object = (BaseCameraObj) ((ImageView) view.findViewById(R.id.imageView1)).getTag();
                    if (object.sUID.equals(id)) {
                        if (isRegister) {
                            ((ImageView) view.findViewById(R.id.imageView1)).setImageResource(R.drawable.on);
                        } else {
                            ((ImageView) view.findViewById(R.id.imageView1)).setImageResource(R.drawable.off);
                        }
                    }
                }
            }
        }
    };
    private Runnable doListRefreshRunnable = new Runnable() { // from class: com.es.nuk.ibabyview.CameraListActivity.2
        @Override // java.lang.Runnable
        public void run() {
            CameraListActivity.this.m_adapter.notifyDataSetChanged();
            CameraListActivity.this.dismissCommonProgressDialog();
        }
    };
    private Runnable showMessageFromThread = new Runnable() { // from class: com.es.nuk.ibabyview.CameraListActivity.3
        @Override // java.lang.Runnable
        public void run() {
            CameraListActivity.this.dismissCommonProgressDialog();
            CameraListActivity.this.toast(CameraListActivity.this.messageFromThread);
            CameraListActivity.this.messageFromThread = null;
        }
    };
    private Runnable launchWithLocalLanMode = new Runnable() { // from class: com.es.nuk.ibabyview.CameraListActivity.4
        @Override // java.lang.Runnable
        public void run() {
            CameraListActivity.this.dismissCommonProgressDialog();
            CameraListActivity.this.launchCameraActivityWithSourceTypeMode(0);
        }
    };
    private Runnable launchWithP2PMode = new Runnable() { // from class: com.es.nuk.ibabyview.CameraListActivity.5
        @Override // java.lang.Runnable
        public void run() {
            CameraListActivity.this.dismissCommonProgressDialog();
            CameraListActivity.this.launchCameraActivityWithSourceTypeMode(1);
        }
    };

    @Override // com.es.nuk.ibabyview.CommBaseActivity, com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cameralist);
        this.dbForServerList = new DBforCameraList(this);
        this.m_SeverData = this.dbForServerList.getAllCameraObjsFromDB();
        this.m_adapter = new SeverListAdapter(this, R.layout.serverlistcell, this.m_SeverData);
        this.listView = (ListView) findViewById(R.id.listView1);
        this.listView.setAdapter((ListAdapter) this.m_adapter);
        this.listView.setOnItemClickListener(this);
        this.listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.es.nuk.ibabyview.CameraListActivity.6
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                return true;
            }
        });
        this.listView.setClickable(true);
        this.listView.setDivider(null);
        this.listView.setDividerHeight(0);
        this.listView.setCacheColorHint(BaseActivity.Constants.CommunicationInterval);
        this.m_adapter = new SeverListAdapter(this, R.layout.serverlistcell, this.m_SeverData);
        this.listView.setAdapter((ListAdapter) this.m_adapter);
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity
    public void didFinishWithGetRequest(String requestString, String resultString, Header[] respondHeaders) {
        super.didFinishWithGetRequest(requestString, resultString, respondHeaders);
        hasConnecttion = true;
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        Log.i("CameraListActivity", "onResume");
        registerReceiver(this.receiver, new IntentFilter("UPLOAD_SUCCEED"));
        registerReceiver(this.receiver, new IntentFilter("CANCEL_SUCCEED"));
        registerReceiver(this.receiver, new IntentFilter(GCMConstants.ERROR_AUTHENTICATION_FAILED));
        startListRefresh();
        this.bKeepInApp = false;
    }

    public void addCameraButtonObClick(View addButton) {
        this.bKeepInApp = true;
        Intent intent = new Intent(this, (Class<?>) CameraSettingActivity.class);
        Bundle bundle = new Bundle();
        bundle.putInt("targetCameraIndex", -1);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    private String handleHttpRequestString(String ipString, String portString) {
        return "http://" + ipString + "/query-nvr-list.xml";
    }

    private class SeverListAdapter extends ArrayAdapter<BaseCameraObj> {
        String SENDER_ID;
        public Activity activity;
        public ArrayList<BaseCameraObj> items;
        private SQLite sql;

        public SeverListAdapter(Activity listActivity, int textViewResourceId, ArrayList<BaseCameraObj> items) {
            super(listActivity, textViewResourceId, items);
            this.SENDER_ID = "";
            this.SENDER_ID = listActivity.getResources().getString(R.string.SENDER_ID);
            this.items = items;
            this.activity = listActivity;
            this.sql = new SQLite(listActivity);
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                LayoutInflater vi = (LayoutInflater) getContext().getSystemService("layout_inflater");
                v = vi.inflate(R.layout.serverlistcell, (ViewGroup) null);
            }
            BaseCameraObj o = this.items.get(position);
            if (o != null) {
                ArrayList<String> set = this.sql.getAll();
                boolean isConnect = false;
                Iterator<String> it = set.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    String temp = it.next();
                    if (o.sUID.equals(temp)) {
                        isConnect = true;
                        break;
                    }
                }
                if (isConnect) {
                    ((ImageView) v.findViewById(R.id.imageView1)).setImageResource(R.drawable.on);
                } else {
                    ((ImageView) v.findViewById(R.id.imageView1)).setImageResource(R.drawable.off);
                }
                ((ImageView) v.findViewById(R.id.imageView1)).setTag(o);
                ((ImageView) v.findViewById(R.id.imageView1)).setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.CameraListActivity.SeverListAdapter.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View arg0) {
                        if (!CameraListActivity.hasConnecttion) {
                            new AlertDialog.Builder(SeverListAdapter.this.activity).setMessage(CameraListActivity.this.getString(R.string.no_connect)).setNeutralButton(CameraListActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null).show();
                            return;
                        }
                        BaseCameraObj object = (BaseCameraObj) arg0.getTag();
                        ArrayList<String> set2 = SeverListAdapter.this.sql.getAll();
                        boolean isConnect2 = false;
                        Iterator<String> it2 = set2.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                break;
                            }
                            String temp2 = it2.next();
                            if (object.sUID.equals(temp2)) {
                                isConnect2 = true;
                                break;
                            }
                        }
                        try {
                            GCMRegistrar.checkDevice(CameraListActivity.this);
                            GCMRegistrar.checkManifest(CameraListActivity.this);
                            String regId = GCMRegistrar.getRegistrationId(CameraListActivity.this);
                            CameraListActivity.currentID = object.sUID;
                            HashMap<String, String> pairs = new HashMap<>();
                            if (isConnect2) {
                                pairs.put("gcm_regid", regId);
                                pairs.put("targetCameraId", CameraListActivity.currentID);
                                PostC2DM.cancelRegister(pairs, CameraListActivity.this);
                            } else {
                                if (regId.equals("")) {
                                    GCMRegistrar.register(CameraListActivity.this, SeverListAdapter.this.SENDER_ID);
                                    return;
                                }
                                pairs.put("regId", regId);
                                pairs.put("name", "Android");
                                pairs.put("email", CameraListActivity.currentID);
                                PostC2DM.startPostC2DM(pairs, CameraListActivity.this);
                            }
                        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
                            e.printStackTrace();
                        }
                    }
                });
                ImageView button = (ImageView) v.findViewById(R.id.imageView2);
                button.setTag(Integer.valueOf(position));
                button.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.CameraListActivity.SeverListAdapter.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v2) {
                        CameraListActivity.this.bKeepInApp = true;
                        Intent intent = new Intent(v2.getContext(), (Class<?>) CameraSettingActivity.class);
                        Bundle bundle = new Bundle();
                        bundle.putInt("targetCameraIndex", ((Integer) v2.getTag()).intValue());
                        intent.putExtras(bundle);
                        CameraListActivity.this.startActivity(intent);
                    }
                });
                TextView description = (TextView) v.findViewById(R.id.textViewDescription);
                TextView UID = (TextView) v.findViewById(R.id.textViewUID);
                TextView status = (TextView) v.findViewById(R.id.textViewStatus);
                description.setText(String.valueOf(CameraListActivity.this.getString(R.string.description)) + o.sDescription);
                UID.setText("UID: " + o.sUID);
                status.setText("");
            }
            return v;
        }
    }

    public void backButtonOnClick(View v) {
        finish();
    }

    public String findIPinRow(int row) {
        this.cursor.moveToPosition(row);
        return this.cursor.getString(2);
    }

    public String findportinRow(int row) {
        this.cursor.moveToPosition(row);
        return this.cursor.getString(2);
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
        if (!isConnectionAvailable()) {
            toast(getString(R.string.no_internet_connect_check_network));
            return;
        }
        this.targetSelectedItem = this.m_SeverData.get(arg2);
        launchCommonProgressDialog(null, getString(R.string.connecting_camera));
        Runnable connectingRunnable = new Runnable() { // from class: com.es.nuk.ibabyview.CameraListActivity.7
            @Override // java.lang.Runnable
            public void run() {
                CameraListActivity.this.doItemSelectedProcess();
            }
        };
        Thread thread = new Thread(null, connectingRunnable, "ConnectingThread");
        thread.start();
    }

    public void startListRefresh() {
        launchCommonProgressDialog(getString(R.string.please_wait), getString(R.string.updating));
        this.m_SeverData.clear();
        this.m_SeverData.addAll(this.dbForServerList.getAllCameraObjsFromDB());
        Runnable queryNvrListRunnable = new Runnable() { // from class: com.es.nuk.ibabyview.CameraListActivity.8
            @Override // java.lang.Runnable
            public void run() {
                CameraListActivity.this.runOnUiThread(CameraListActivity.this.doListRefreshRunnable);
            }
        };
        Thread thread = new Thread(null, queryNvrListRunnable, "queryNvrListRunnable");
        thread.start();
    }

    @Override // com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        this.dbForServerList.closeDB();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doItemSelectedProcess() {
        int ret = launch_DP2P_API(this.targetSelectedItem.sUID);
        Boolean.valueOf(false);
        if (this.targetSelectedItem.sDescription.equals("111")) {
            ret = 1;
            Boolean.valueOf(true);
        }
        if (ret == -1) {
            System.out.printf("Connection Status = " + m_DP2PInstance.getConnectionStatus() + "\n", new Object[0]);
            System.out.printf("Session Status = " + m_DP2PInstance.getSessionStatus() + "\n", new Object[0]);
            System.out.printf("Please show connection error on the GUI and goto the selection of the camera list again\n", new Object[0]);
            this.messageFromThread = getString(R.string.camera_not_available);
            runOnUiThread(this.showMessageFromThread);
            return;
        }
        if (ret == 0) {
            runOnUiThread(this.launchWithLocalLanMode);
            return;
        }
        m_DP2PInstance.avInitialize(3);
        if (m_DP2PInstance.avClientStart(this.targetSelectedItem.sLogin, this.targetSelectedItem.sPassword, 20L) < 0) {
            System.out.printf("Connection Status = " + m_DP2PInstance.getConnectionStatus() + "\n", new Object[0]);
            System.out.printf("Session Status = " + m_DP2PInstance.getSessionStatus() + "\n", new Object[0]);
            System.out.printf("Please show connection error on the GUI and goto the selection of the camera list again\n", new Object[0]);
            this.messageFromThread = getString(R.string.camera_not_available);
            runOnUiThread(this.showMessageFromThread);
            return;
        }
        this.m_selectedDevice_ip = m_DP2PInstance.getDeviceIP();
        runOnUiThread(this.launchWithP2PMode);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void launchCameraActivityWithSourceTypeMode(int SourcType) {
        this.bKeepInApp = true;
        Bundle bundle = new Bundle();
        bundle.putString("server_ip", this.m_selectedDevice_ip);
        bundle.putString("target_UID", this.targetSelectedItem.sUID);
        bundle.putString("target_Login", this.targetSelectedItem.sLogin);
        bundle.putString("target_Password", this.targetSelectedItem.sPassword);
        bundle.putInt("server_port", 80);
        bundle.putString("camera_description", this.targetSelectedItem.sDescription);
        bundle.putInt("source_type", SourcType);
        GlobalApplication theApplication = (GlobalApplication) getApplication();
        theApplication.g_DP2PInstance = m_DP2PInstance;
        Intent intent = new Intent(this, (Class<?>) ELCamActivity.class);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    private int launch_DP2P_API(String device_UID) {
        System.out.println("StreamClient start...");
        if (m_DP2PInstance == null) {
            m_DP2PInstance = new DP2PContext(device_UID);
        } else {
            m_DP2PInstance.setUID(device_UID);
        }
        boolean conn_ret = m_DP2PInstance.Initialize(0, "m1.iotcplatform.com", "m2.iotcplatform.com", "m4.iotcplatform.com", "m5.iotcplatform.com");
        if (!conn_ret) {
            return -1;
        }
        System.out.printf("Trying Search_Device_ByUID (%s)\n", device_UID);
        int SID = m_DP2PInstance.Connect();
        if (SID < 0) {
            System.out.printf("Connect_ByUID return: %d...!!\n", Integer.valueOf(SID));
            return -1;
        }
        m_DP2PInstance.Session_Check();
        int conn_mode = m_DP2PInstance.getConnectionMode();
        System.out.println("conn_mode = " + conn_mode + "\n");
        if (conn_mode == 2) {
            this.m_selectedDevice_ip = m_DP2PInstance.getDeviceIP();
            System.out.printf("avClientStop OK\n", new Object[0]);
            m_DP2PInstance.Session_Close();
            System.out.printf("IOTC_Session_Close OK\n", new Object[0]);
            m_DP2PInstance.DeInitialize();
            return 0;
        }
        this.m_selectedDevice_ip = null;
        return 1;
    }

    private boolean launch_CGI(String server_ip, String port, String query_string, String expect_value) throws IllegalStateException, IOException {
        String httpGetRequestString = "http://" + server_ip + query_string;
        String retString = performHttpGet(httpGetRequestString);
        return retString != null && retString.compareTo(expect_value) == 0;
    }

    private String performHttpGet(String httpGetRequestString) throws IllegalStateException, IOException {
        try {
            HttpParams httpParameters = new BasicHttpParams();
            HttpConnectionParams.setConnectionTimeout(httpParameters, 1500);
            HttpConnectionParams.setSoTimeout(httpParameters, 5000);
            HttpClient client = new DefaultHttpClient(httpParameters);
            HttpGet request = new HttpGet(httpGetRequestString);
            HttpResponse response = client.execute(request);
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                return null;
            }
            InputStream instream = entity.getContent();
            String retSrc = convertStreamToString(instream);
            return retSrc;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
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

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int _iKeyCode, KeyEvent _evnt) {
        if ((_iKeyCode != 4 || _evnt.getRepeatCount() != 0) && (_iKeyCode != 3 || _evnt.getRepeatCount() != 0)) {
            return super.onKeyDown(_iKeyCode, _evnt);
        }
        GlobalApplication theApplication = (GlobalApplication) getApplication();
        theApplication.bAppShouldBeTerminated = true;
        finish();
        return true;
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        unregisterReceiver(this.receiver);
        if (!this.bKeepInApp.booleanValue()) {
            finish();
        }
    }
}
