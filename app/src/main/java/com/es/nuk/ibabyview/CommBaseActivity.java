package com.es.nuk.ibabyview;

import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.widget.Toast;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.json.JSONException;

/* loaded from: classes.dex */
public class CommBaseActivity extends CropMonitoredActivity {
    public static final String COMMAND_COMFIRM = "/ioctl.cgi?action=restart_codec";
    public static final String COMMAND_FPS15 = "/param.cgi?action=update&Root.ImageSource.Sub1Enable=0";
    public static final String COMMAND_FPS25 = "/param.cgi?action=update&Root.ImageSource.Sub1Enable=1";
    public static final String COMMAND_PTZ_DOWN = "/i2c.cgi?action=write&id=60&len=3&cmd=810182";
    public static final String COMMAND_PTZ_DOWN_ONE_MOVE = "/ioctl.cgi?action=pt_move&direction=2";
    public static final String COMMAND_PTZ_HORIZONTAL = "/i2c.cgi?action=write&id=62&len=3&cmd=810081";
    public static final String COMMAND_PTZ_LEFT = "/i2c.cgi?action=write&id=62&len=3&cmd=8141C2";
    public static final String COMMAND_PTZ_LEFT_ONE_MOVE = "/ioctl.cgi?action=pt_move&direction=3";
    public static final String COMMAND_PTZ_RIGHT = "/i2c.cgi?action=write&id=62&len=3&cmd=810182";
    public static final String COMMAND_PTZ_RIGHT_ONE_MOVE = "/ioctl.cgi?action=pt_move&direction=4";
    public static final String COMMAND_PTZ_UP = "/i2c.cgi?action=write&id=60&len=3&cmd=8141C2";
    public static final String COMMAND_PTZ_UP_ONE_MOVE = "/ioctl.cgi?action=pt_move&direction=1";
    public static final String COMMAND_PTZ_VERTICAL = "/i2c.cgi?action=write&id=60&len=3&cmd=810081";
    public static final String COMMAND_SETSERVER = "/param.cgi?action=update&PushMessenger.Enabled=1&PushMessenger.ServerName=p2pserver.elansat.com&PushMessenger.Android_URL=/gcm_server/send_message.php&PushMessenger.ServerPort=10000";
    public static String New_Firmware = null;
    public static final String SET_DURATION_OF_MOTION = "/param.cgi?action=update&Motion.TriggeredDuration=";
    public static String Url_Upgrafe = null;
    public static final String VERSION_SP = "0.0.0";
    public static final String r_CamGUI = "/param.cgi?action=list&group=Root.Properties.GUI";
    public static final String r_CamLight = "/param.cgi?action=list&group=ColorLight";
    public static final String r_CamSSID = "/param.cgi?action=list&group=Interface1.WiFi.SSID";
    public static final String r_CamVersion = "/param.cgi?action=list&group=Root.Properties.Firmware";
    public static final String r_CamVolume = "/param.cgi?action=list&group=Root.AudioVolume";
    public static final String r_MotionQ = "/param.cgi?action=list&group=Motion";
    public static final String r_TempQ = "/param.cgi?action=list&group=TemperatureDetection";
    public static final String r_TempQ_E = "/param.cgi?action=list&group=Root.TemperatureDetection.Enabled";
    public static final String r_VolumQ = "/param.cgi?action=list&group=VolumeDetection";
    private String targetUrl;
    private String targetVideoPathInSD;
    public static boolean apMode = false;
    public static String currentModel = "--";
    public static String currentVersion = "--";
    public static int currentNumber = -1;
    boolean checkVDB = false;
    boolean hasPTZ = false;
    boolean showPTZ = false;
    boolean hasRunDef = true;
    boolean hasColorNight = false;
    private ProgressDialog httpGetProgressDialog = null;
    private ProgressDialog httpPostProgressDialog = null;
    private ProgressDialog commonProgressDialog = null;
    private boolean bEnableP2PMode = false;
    DP2P_Client theP2PClient = null;
    private DP2PContext m_DP2PInstance = null;
    private Runnable downliadSucceed = new Runnable() { // from class: com.es.nuk.ibabyview.CommBaseActivity.1
        @Override // java.lang.Runnable
        public void run() {
            CommBaseActivity.this.downliadSucceed(CommBaseActivity.this.targetVideoPathInSD);
        }
    };
    private Runnable downloadFailed = new Runnable() { // from class: com.es.nuk.ibabyview.CommBaseActivity.2
        @Override // java.lang.Runnable
        public void run() {
            CommBaseActivity.this.downloadFailed(CommBaseActivity.this.targetUrl);
        }
    };

    private class Constants {
        public static final int CONNECTION_TIMEOUT = 10000;
        public static final int SOCKET_TIMEOUT = 10000;

        private Constants() {
        }
    }

    public static boolean isNumeric(String str) {
        if (str == null) {
            return false;
        }
        Pattern pattern = Pattern.compile("[0-9]*");
        Matcher isNum = pattern.matcher(str);
        return isNum.matches();
    }

    void checkApMode(int link, String IP) {
        apMode = false;
        if (link == 0 && IP != null && IP.equals("192.168.30.1")) {
            apMode = true;
        }
    }

    void GetVersionUpgradeUrl() {
        New_Firmware = test_run.gOTA_UpgradeVer(currentModel);
        Url_Upgrafe = test_run.gOTA_UpgradeUrl(currentModel, currentVersion, currentNumber);
    }

    @Override // com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    public void toast(String msg) {
        Toast.makeText(this, msg, 1).show();
    }

    protected void launchCommonProgressDialog(String promptString1, String promptString2) {
        if (this.commonProgressDialog != null) {
            this.commonProgressDialog.dismiss();
            this.commonProgressDialog = null;
        }
        this.commonProgressDialog = ProgressDialog.show(this, promptString1, promptString2, true);
    }

    protected void dismissCommonProgressDialog() {
        if (this.commonProgressDialog != null) {
            this.commonProgressDialog.dismiss();
            this.commonProgressDialog = null;
        }
    }

    public void setPreferenceString(String keyString, String contentString) {
        String PreferenceName;
        try {
            PreferenceName = "Preference_" + getPackageManager().getPackageInfo(getPackageName(), 0).packageName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            PreferenceName = "DefaultPreference";
        }
        SharedPreferences settings = getSharedPreferences(PreferenceName, 0);
        settings.edit().putString(keyString, contentString).commit();
    }

    public String getPreferenceString(String keyString) {
        String PreferenceName;
        try {
            PreferenceName = "Preference_" + getPackageManager().getPackageInfo(getPackageName(), 0).packageName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            PreferenceName = "DefaultPreference";
        }
        SharedPreferences settings = getSharedPreferences(PreferenceName, 0);
        String contentString = settings.getString(keyString, "");
        return contentString;
    }

    public boolean isConnectionAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService("connectivity");
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnectedOrConnecting();
    }

    public void setP2PMode(boolean enableP2PMode, DP2PContext DP2PInstance) {
        this.bEnableP2PMode = enableP2PMode;
        this.m_DP2PInstance = DP2PInstance;
        if (enableP2PMode) {
            this.theP2PClient = new DP2P_Client(this.m_DP2PInstance);
        } else {
            this.theP2PClient = null;
        }
    }

    class gHttpCGI_Command extends Thread {
        private String IP_Add;
        private String send_Cmd;

        gHttpCGI_Command(String IP, String cmd) {
            this.IP_Add = IP;
            this.send_Cmd = cmd;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            if (!CommBaseActivity.this.bEnableP2PMode) {
                if (!CommBaseActivity.apMode) {
                    try {
                        test_run.getOTA_Table();
                    } catch (org.json.JSONException e) {
                        e.printStackTrace();
                    }
                }
                String[] cmdCGI = {CommBaseActivity.r_CamSSID, CommBaseActivity.r_CamGUI, CommBaseActivity.r_VolumQ, CommBaseActivity.r_CamVolume, CommBaseActivity.r_TempQ_E, CommBaseActivity.r_CamVersion};
                for (String s_cmd : cmdCGI) {
                    if (s_cmd.equals(CommBaseActivity.r_CamVersion)) {
                        CommBaseActivity.this.hasRunDef = false;
                    }
                    String cgiRequest = null;
                    try {
                        cgiRequest = test_run.getCmd(this.IP_Add, s_cmd);
                        Thread.sleep(500L);
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                    if (cgiRequest != null) {
                        didFinishGetRequestRunnable runnable = CommBaseActivity.this.new didFinishGetRequestRunnable(s_cmd, cgiRequest, null);
                        CommBaseActivity.this.runOnUiThread(runnable);
                    }
                }
                return;
            }
            String[] cmdCGI2 = {CommBaseActivity.r_CamGUI, CommBaseActivity.r_VolumQ, CommBaseActivity.r_CamVolume};
            for (String s_cmd2 : cmdCGI2) {
                int t = 0;
                while (true) {
                    if (t >= 60) {
                        break;
                    }
                    String cgiRequest2 = null;
                    try {
                        cgiRequest2 = CommBaseActivity.this.theP2PClient.sendCGICommand(s_cmd2);
                    } catch (InterruptedException e12) {
                        e12.printStackTrace();
                    }
                    if (CommBaseActivity.this.theP2PClient.getLastCGICode() == 0 && cgiRequest2 != null) {
                        didFinishGetRequestRunnable runnable2 = CommBaseActivity.this.new didFinishGetRequestRunnable(s_cmd2, cgiRequest2, null);
                        CommBaseActivity.this.runOnUiThread(runnable2);
                        break;
                    } else {
                        try {
                            Thread.sleep(500L);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        t++;
                    }
                }
            }
        }
    }

    class HttpGetThread extends Thread {
        private List<String> extraHttpGetHeaderNameArray;
        private List<String> extraHttpGetHeaderValueArray;
        private String targetHttpGetString;

        HttpGetThread(String httpGetString, List<String> extraHeaderNameArray, List<String> extraHttpGetHeaderValueArray) {
            this.targetHttpGetString = null;
            this.extraHttpGetHeaderNameArray = null;
            this.extraHttpGetHeaderValueArray = null;
            this.targetHttpGetString = httpGetString;
            this.extraHttpGetHeaderNameArray = extraHeaderNameArray;
            this.extraHttpGetHeaderValueArray = extraHttpGetHeaderValueArray;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                CommBaseActivity.this.performHttpGet(this.targetHttpGetString, this.extraHttpGetHeaderNameArray, this.extraHttpGetHeaderValueArray);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    class P2PHttpGetThread extends Thread {
        private String targetHttpGetString;

        P2PHttpGetThread(String httpGetString) {
            this.targetHttpGetString = null;
            this.targetHttpGetString = httpGetString;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            CommBaseActivity.this.performP2PHttpGet(this.targetHttpGetString);
        }
    }

    class HttpPostThread extends Thread {
        private List<String> extraHttpPostHeaderNameArray;
        private List<String> extraHttpPostHeaderValueArray;
        private String httpPostContentString;
        private String targetHttpPostString;

        HttpPostThread(String httpPostString, String httpPostContentString, List<String> extraHeaderNameArray, List<String> extraHttpGetHeaderValueArray) {
            this.targetHttpPostString = null;
            this.httpPostContentString = null;
            this.extraHttpPostHeaderNameArray = null;
            this.extraHttpPostHeaderValueArray = null;
            this.targetHttpPostString = httpPostString;
            this.httpPostContentString = httpPostContentString;
            this.extraHttpPostHeaderNameArray = extraHeaderNameArray;
            this.extraHttpPostHeaderValueArray = extraHttpGetHeaderValueArray;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                CommBaseActivity.this.performHttpPost(this.targetHttpPostString, this.httpPostContentString, this.extraHttpPostHeaderNameArray, this.extraHttpPostHeaderValueArray);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    protected boolean En_p2pMode() {
        return this.bEnableP2PMode;
    }

    protected boolean startHttpGet(String targetHttpGetString, boolean showProgressDialog, String promptString1, String promptString2, List<String> extraHeaderNames, List<String> extraHeaderValues) {
        if (targetHttpGetString == null || targetHttpGetString.length() == 0) {
            return false;
        }
        if (!this.bEnableP2PMode) {
            Log.i("CommonBaseActivity", "Start GET Request:" + targetHttpGetString);
            HttpGetThread thread = new HttpGetThread(targetHttpGetString, extraHeaderNames, extraHeaderValues);
            thread.setName("HttpGetBackground");
            thread.start();
        } else {
            Log.i("CommonBaseActivity", "Start P2P GET Request:" + targetHttpGetString);
            P2PHttpGetThread thread2 = new P2PHttpGetThread(targetHttpGetString);
            thread2.setName("P2PHttpGetBackground");
            thread2.start();
        }
        if (!showProgressDialog) {
            return true;
        }
        this.httpGetProgressDialog = ProgressDialog.show(this, promptString1, promptString2, true);
        return true;
    }

    protected boolean startHttpPost(String targetHttpPostString, boolean showProgressDialog, String promptString1, String promptString2, String postContentString, List<String> extraHeaderNames, List<String> extraHeaderValues) {
        if (targetHttpPostString == null || targetHttpPostString.length() == 0 || postContentString == null || postContentString.length() == 0) {
            return false;
        }
        HttpPostThread thread = new HttpPostThread(targetHttpPostString, postContentString, extraHeaderNames, extraHeaderValues);
        thread.setName("HttpPostBackground");
        thread.start();
        if (showProgressDialog) {
            this.httpPostProgressDialog = ProgressDialog.show(this, promptString1, promptString2, true);
        }
        return true;
    }

    class HttpPostFileThread extends Thread {
        private List<String> extraHttpPostHeaderNameArray;
        private List<String> extraHttpPostHeaderValueArray;
        private String httpPostFilePathString;
        private String targetHttpPostString;

        HttpPostFileThread(String httpPostString, String postFilePathString, List<String> extraHeaderNameArray, List<String> extraHttpGetHeaderValueArray) {
            this.targetHttpPostString = null;
            this.httpPostFilePathString = null;
            this.extraHttpPostHeaderNameArray = null;
            this.extraHttpPostHeaderValueArray = null;
            this.targetHttpPostString = httpPostString;
            this.httpPostFilePathString = postFilePathString;
            this.extraHttpPostHeaderNameArray = extraHeaderNameArray;
            this.extraHttpPostHeaderValueArray = extraHttpGetHeaderValueArray;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                CommBaseActivity.this.performHttpPostFile(this.targetHttpPostString, this.httpPostFilePathString);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    protected boolean startHttpPostFile(String targetHttpPostString, boolean showProgressDialog, String promptString1, String promptString2, String postFilePathString, List<String> extraHeaderNames, List<String> extraHeaderValues) {
        if (targetHttpPostString == null || targetHttpPostString.length() == 0 || postFilePathString == null || postFilePathString.length() == 0) {
            return false;
        }
        HttpPostFileThread thread = new HttpPostFileThread(targetHttpPostString, postFilePathString, extraHeaderNames, extraHeaderValues);
        thread.setName("HttpPostBackground");
        thread.start();
        if (showProgressDialog) {
            this.httpPostProgressDialog = ProgressDialog.show(this, promptString1, promptString2, true);
        }
        return true;
    }

    public void didFinishWithGetRequest(String requestString, String resultString, Header[] respondHeaders) {
    }

    public void didFailWithGetRequest(String requestString) {
    }

    public void didFinishWithPostRequest(String requestString, String resultString, Header[] respondHeaders) {
    }

    public void didFailWithPostRequest(String requestString) {
    }

    private class didFinishGetRequestRunnable implements Runnable {
        private Header[] originalHttpGetRespondHeaders;
        private String originalHttpGetResultString;
        private String originalHttpGetString;

        public didFinishGetRequestRunnable(String httpGetString, String httpGetResultString, Header[] httpGetRespondHeaders) {
            this.originalHttpGetString = null;
            this.originalHttpGetResultString = null;
            this.originalHttpGetRespondHeaders = null;
            this.originalHttpGetString = httpGetString;
            this.originalHttpGetResultString = httpGetResultString;
            this.originalHttpGetRespondHeaders = httpGetRespondHeaders;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (CommBaseActivity.this.httpGetProgressDialog != null) {
                CommBaseActivity.this.httpGetProgressDialog.dismiss();
            }
            CommBaseActivity.this.httpGetProgressDialog = null;
            CommBaseActivity.this.didFinishWithGetRequest(this.originalHttpGetString, this.originalHttpGetResultString, this.originalHttpGetRespondHeaders);
        }
    }

    private class didFailGetRequestRunnable implements Runnable {
        private String originalHttpGetString;

        public didFailGetRequestRunnable(String httpGetString) {
            this.originalHttpGetString = null;
            this.originalHttpGetString = httpGetString;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (CommBaseActivity.this.httpGetProgressDialog != null) {
                CommBaseActivity.this.httpGetProgressDialog.dismiss();
            }
            CommBaseActivity.this.httpGetProgressDialog = null;
            CommBaseActivity.this.didFailWithGetRequest(this.originalHttpGetString);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performHttpGet(String currentHttpGetString, List<String> extraHttpGetHeaderNameArray, List<String> extraHttpGetHeaderValueArray) throws IllegalStateException, IOException {
        String httpGetResultString = null;
        Header[] lastHttpGetRespondHeaders = null;
        try {
            HttpParams httpParameters = new BasicHttpParams();
            HttpConnectionParams.setConnectionTimeout(httpParameters, 10000);
            HttpConnectionParams.setSoTimeout(httpParameters, 10000);
            HttpClient client = new DefaultHttpClient(httpParameters);
            HttpGet request = new HttpGet(currentHttpGetString);
            if (extraHttpGetHeaderNameArray != null) {
                for (int i = 0; i < extraHttpGetHeaderNameArray.size(); i++) {
                    String headerNameTmp = extraHttpGetHeaderNameArray.get(i);
                    String headerValueTmp = extraHttpGetHeaderValueArray.get(i);
                    request.setHeader(headerNameTmp, headerValueTmp);
                }
            }
            HttpResponse response = client.execute(request);
            String retSrc = null;
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                InputStream instream = entity.getContent();
                retSrc = convertStreamToString(instream);
            }
            lastHttpGetRespondHeaders = response.getAllHeaders();
            httpGetResultString = retSrc;
            Log.i("performHttpGet", "Done with Command: " + currentHttpGetString + " Result:\n" + retSrc);
        } catch (Exception e) {
            String messageString = e.getMessage();
            if (messageString == null) {
                messageString = e.toString();
            }
            Log.e("performHttpGet", messageString);
            didFailGetRequestRunnable runnable = new didFailGetRequestRunnable(currentHttpGetString);
            runOnUiThread(runnable);
        }
        if (httpGetResultString != null) {
            didFinishGetRequestRunnable runnable2 = new didFinishGetRequestRunnable(currentHttpGetString, httpGetResultString, lastHttpGetRespondHeaders);
            runOnUiThread(runnable2);
        } else {
            didFailGetRequestRunnable runnable3 = new didFailGetRequestRunnable(currentHttpGetString);
            runOnUiThread(runnable3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performP2PHttpGet(String currentHttpGetString) {
        try {
            String finalCGICommand = currentHttpGetString.replace("http://", "");
            int startIndex = finalCGICommand.indexOf("/");
            String resultString = this.theP2PClient.sendCGICommand(finalCGICommand.substring(startIndex));
            if (resultString != null) {
                didFinishGetRequestRunnable runnable = new didFinishGetRequestRunnable(currentHttpGetString, resultString, null);
                runOnUiThread(runnable);
            } else {
                didFailGetRequestRunnable runnable2 = new didFailGetRequestRunnable(currentHttpGetString);
                runOnUiThread(runnable2);
            }
        } catch (Exception e) {
            String messageString = e.getMessage();
            if (messageString == null) {
                messageString = e.toString();
            }
            Log.e("performP2PHttpGet", messageString);
            didFailGetRequestRunnable runnable3 = new didFailGetRequestRunnable(currentHttpGetString);
            runOnUiThread(runnable3);
        }
    }

    private class didFinishPostRequestRunnable implements Runnable {
        private Header[] originalHttpPostRespondHeaders;
        private String originalHttpPostResultString;
        private String originalHttpPostString;

        public didFinishPostRequestRunnable(String httpPostString, String httpPostResultString, Header[] httpPostRespondHeaders) {
            this.originalHttpPostString = null;
            this.originalHttpPostResultString = null;
            this.originalHttpPostRespondHeaders = null;
            this.originalHttpPostString = httpPostString;
            this.originalHttpPostResultString = httpPostResultString;
            this.originalHttpPostRespondHeaders = httpPostRespondHeaders;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (CommBaseActivity.this.httpPostProgressDialog != null) {
                CommBaseActivity.this.httpPostProgressDialog.dismiss();
            }
            CommBaseActivity.this.httpPostProgressDialog = null;
            CommBaseActivity.this.didFinishWithPostRequest(this.originalHttpPostString, this.originalHttpPostResultString, this.originalHttpPostRespondHeaders);
        }
    }

    private class didFailPostRequestRunnable implements Runnable {
        private String originalHttpPostString;

        public didFailPostRequestRunnable(String httpPostString) {
            this.originalHttpPostString = null;
            this.originalHttpPostString = httpPostString;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (CommBaseActivity.this.httpPostProgressDialog != null) {
                CommBaseActivity.this.httpPostProgressDialog.dismiss();
            }
            CommBaseActivity.this.httpPostProgressDialog = null;
            CommBaseActivity.this.didFailWithGetRequest(this.originalHttpPostString);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performHttpPost(String currentHttpPostString, String httpPostContentString, List<String> extraHttpPostHeaderNameArray, List<String> extraHttpPostHeaderValueArray) throws IllegalStateException, IOException {
        String httpPostResultString = null;
        Header[] lastHttpPostRespondHeaders = null;
        try {
            HttpParams httpParameters = new BasicHttpParams();
            HttpConnectionParams.setConnectionTimeout(httpParameters, 10000);
            HttpConnectionParams.setSoTimeout(httpParameters, 10000);
            DefaultHttpClient defaultHttpClient = new DefaultHttpClient(httpParameters);
            HttpPost post = new HttpPost(currentHttpPostString);
            if (extraHttpPostHeaderNameArray != null) {
                for (int i = 0; i < extraHttpPostHeaderNameArray.size(); i++) {
                    String headerNameTmp = extraHttpPostHeaderNameArray.get(i);
                    String headerValueTmp = extraHttpPostHeaderValueArray.get(i);
                    post.setHeader(headerNameTmp, headerValueTmp);
                }
            }
            StringEntity se = new StringEntity(httpPostContentString, "UTF-8");
            se.setContentType("text/xml");
            post.setEntity(se);
            post.setURI(new URI(currentHttpPostString));
            HttpResponse response = defaultHttpClient.execute(post);
            lastHttpPostRespondHeaders = response.getAllHeaders();
            String retSrc = null;
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                InputStream instream = entity.getContent();
                retSrc = convertStreamToString(instream);
            }
            httpPostResultString = retSrc;
        } catch (Exception e) {
            String messageString = e.getMessage();
            if (messageString == null) {
                messageString = e.toString();
            }
            Log.e("performHttpPost", messageString);
            didFailPostRequestRunnable runnable = new didFailPostRequestRunnable(currentHttpPostString);
            runOnUiThread(runnable);
        }
        if (httpPostResultString != null) {
            didFinishPostRequestRunnable runnable2 = new didFinishPostRequestRunnable(currentHttpPostString, httpPostResultString, lastHttpPostRespondHeaders);
            runOnUiThread(runnable2);
        } else {
            didFailPostRequestRunnable runnable3 = new didFailPostRequestRunnable(currentHttpPostString);
            runOnUiThread(runnable3);
        }
    }

    protected void performHttpPostStream(String targetIP, String httpPostFilePathString, DataOutputStream m_outputStream, int bufferSize) throws IOException {
        HttpURLConnection connection = null;
        DataOutputStream m_outputStream2 = null;
        String urlServer = "http://" + targetIP + "/audio.upload?format=g711";
        try {
            URL url = new URL(urlServer);
            connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.setDoOutput(true);
            connection.setUseCaches(false);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Connection", "Keep-Alive");
            connection.setRequestProperty("Content-Type", "multipart/form-data;boundary=*****");
            m_outputStream2 = new DataOutputStream(connection.getOutputStream());
            m_outputStream2.writeBytes(String.valueOf("--") + "*****\r\n");
            m_outputStream2.writeBytes("Content-Disposition: form-data; name=\"uploadedfile\";filename=\"lullaby_02.pcm\"\r\n");
            m_outputStream2.writeBytes("\r\n");
            byte[] buffer = new byte[bufferSize];
            int bytesRead = m_outputStream2.size();
            while (bytesRead > 0) {
                m_outputStream2.write(buffer, 0, bufferSize);
            }
            m_outputStream2.writeBytes("\r\n");
            m_outputStream2.writeBytes(String.valueOf("--") + "*****--\r\n");
            connection.getResponseCode();
            connection.getResponseMessage();
            m_outputStream2.flush();
            m_outputStream2.close();
            didFinishPostRequestRunnable runnable = new didFinishPostRequestRunnable(urlServer, null, null);
            runOnUiThread(runnable);
        } catch (Exception e) {
            e.printStackTrace();
            didFailPostRequestRunnable runnable2 = new didFailPostRequestRunnable(urlServer);
            runOnUiThread(runnable2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:15:0x0182  */
    /* JADX WARN: Removed duplicated region for block: B:9:0x012f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void performHttpPostFile(java.lang.String r28, java.lang.String r29) throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 409
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.es.nuk.ibabyview.CommBaseActivity.performHttpPostFile(java.lang.String, java.lang.String):void");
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

    public boolean isTablet() {
        Display display = getWindowManager().getDefaultDisplay();
        int displayWidth = display.getWidth();
        int displayHeight = display.getHeight();
        return displayWidth >= 1024 || displayHeight >= 1024;
    }

    public void downloadMP4(String path, File fileName) throws IOException {
        this.targetUrl = path;
        this.targetVideoPathInSD = fileName.toString();
        try {
            URL url = new URL(path);
            URLConnection connection = url.openConnection();
            connection.connect();
            InputStream input = new BufferedInputStream(url.openStream());
            OutputStream output = new FileOutputStream(fileName);
            byte[] data = new byte[DP2PContext.MAX_SIZE_IOCTRL_BUF];
            while (true) {
                int count = input.read(data);
                if (count != -1) {
                    output.write(data, 0, count);
                } else {
                    output.flush();
                    output.close();
                    input.close();
                    runOnUiThread(this.downliadSucceed);
                    return;
                }
            }
        } catch (MalformedURLException e) {
            runOnUiThread(this.downloadFailed);
        } catch (IOException e2) {
            runOnUiThread(this.downloadFailed);
        }
    }

    public void downliadSucceed(String path) {
    }

    public void downloadFailed(String url) {
    }
}
