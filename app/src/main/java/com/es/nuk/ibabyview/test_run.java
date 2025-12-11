package com.es.nuk.ibabyview;

import android.util.Log;
import java.io.IOException;
import java.util.ArrayList;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.ParseException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.tsccm.ThreadSafeClientConnManager;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class test_run {
    private static final boolean DEBUG = true;
    private static HttpClient _httpClient = null;
    static ArrayList<OtaInfo> AList_OTA = new ArrayList<>();
    static ArrayList<ModelInfo> AList_Model = new ArrayList<>();
    static ArrayList<SupOTAInfo> AList_SupOTA = new ArrayList<>();

    public static String getCmd(String ipaddr, String url) throws Exception {
        String strResult;
        String httpUrl = "http://" + ipaddr + url;
        Log.v("test_run", "httpUrl : " + httpUrl);
        System.out.println("adam(getCmd)-->" + httpUrl);
        HttpGet httpRequest = new HttpGet(httpUrl);
        HttpClient httpclient = getHttpClient();
        HttpResponse httpResponse = null;
        try {
            httpResponse = httpclient.execute(httpRequest);
        } catch (Exception e) {
            e.printStackTrace();
        }
        int statusCode = httpResponse.getStatusLine().getStatusCode();
        if (statusCode == 200) {
            String check_buf = EntityUtils.toString(httpResponse.getEntity());
            int req_len = check_buf.length();
            if (req_len > 1) {
                if (check_buf.substring(req_len - 1, req_len).equals("\n")) {
                    strResult = check_buf.substring(0, req_len - 1);
                } else {
                    strResult = check_buf;
                }
            } else {
                strResult = "OK";
            }
            System.out.println("adam(SC_OK)-->[" + strResult + "]");
        } else if (statusCode == 204) {
            strResult = "OK";
            System.out.println("adam(SC_NO_CONTENT)-->");
        } else {
            strResult = null;
            System.out.println("adam(ex_error)-->" + statusCode);
        }
        shutdownHttpClient();
        return strResult;
    }

    public static String gHttpCmd(String sURL) throws ParseException, IOException {
        String strResult;
        String httpUrl = "http://" + sURL;
        System.out.println("adam(getCmd)-->" + httpUrl);
        HttpGet httpRequest = new HttpGet(httpUrl);
        HttpClient httpclient = getHttpClient();
        HttpResponse httpResponse = null;
        try {
            httpResponse = httpclient.execute(httpRequest);
        } catch (ClientProtocolException e) {
            e.printStackTrace();
            System.out.println("adam(ParseException)-->0");
        } catch (IOException e2) {
            e2.printStackTrace();
            System.out.println("adam(IOException)-->0");
        }
        int statusCode = httpResponse.getStatusLine().getStatusCode();
        if (statusCode == 200) {
            String check_buf = null;
            try {
                check_buf = EntityUtils.toString(httpResponse.getEntity());
            } catch (android.net.ParseException e3) {
                e3.printStackTrace();
                System.out.println("adam(ParseException)-->1");
            } catch (IOException e4) {
                e4.printStackTrace();
                System.out.println("adam(IOException)-->1");
            }
            int req_len = check_buf.length();
            if (req_len > 1) {
                if (check_buf.substring(req_len - 1, req_len).equals("\n")) {
                    strResult = check_buf.substring(0, req_len - 1);
                } else {
                    strResult = check_buf;
                }
            } else {
                strResult = "OK";
            }
        } else if (statusCode == 204) {
            strResult = "OK";
            System.out.println("adam(SC_NO_CONTENT)-->");
        } else {
            strResult = null;
            System.out.println("adam(ex_error)-->" + statusCode);
        }
        shutdownHttpClient();
        return strResult;
    }

    private static HttpClient createHttpClient() {
        HttpParams params = new BasicHttpParams();
        HttpProtocolParams.setVersion(params, HttpVersion.HTTP_1_1);
        HttpProtocolParams.setContentCharset(params, "UTF-8");
        HttpProtocolParams.setUseExpectContinue(params, DEBUG);
        SchemeRegistry schReg = new SchemeRegistry();
        schReg.register(new Scheme("http", PlainSocketFactory.getSocketFactory(), 80));
        schReg.register(new Scheme("https", SSLSocketFactory.getSocketFactory(), 443));
        ThreadSafeClientConnManager connMgr = new ThreadSafeClientConnManager(params, schReg);
        return new DefaultHttpClient(connMgr, params);
    }

    public static void shutdownHttpClient() {
        if (_httpClient != null && _httpClient.getConnectionManager() != null) {
            _httpClient.getConnectionManager().shutdown();
            _httpClient = null;
        }
    }

    public static HttpClient getHttpClient() {
        if (_httpClient == null) {
            _httpClient = createHttpClient();
            _httpClient.getParams().setParameter("http.connection.timeout", 5000);
            _httpClient.getParams().setParameter("http.socket.timeout", 10000);
        }
        return _httpClient;
    }

    static String getSetEncrypType(String sEncrypType) {
        if (sEncrypType.contains("AES")) {
            return "AES";
        }
        if (sEncrypType.contains("TKIP")) {
            return "TKIP";
        }
        if (sEncrypType.contains("WEP")) {
            return "WEP";
        }
        if (sEncrypType.contains("NONE")) {
            return "NONE";
        }
        return sEncrypType;
    }

    static String getSetAuthMode(String sAuthMode) {
        if (sAuthMode.contains("WPAPSKWPA2PSK") || sAuthMode.contains("WPA2PSK")) {
            return "WPA2PSK";
        }
        if (sAuthMode.contains("WPA1PSK")) {
            return "WPA1PSK";
        }
        if (sAuthMode.contains("WPAPSK")) {
            return "WPAPSK";
        }
        if (sAuthMode.contains("WPANONE")) {
            return "WPANONE";
        }
        if (sAuthMode.contains("WEPAUTO")) {
            return "WEPAUTO";
        }
        if (sAuthMode.contains("WEP")) {
            return "WEP";
        }
        if (sAuthMode.contains("SHARED")) {
            return "SHARED";
        }
        if (sAuthMode.contains("OPEN")) {
            return "OPEN";
        }
        if (sAuthMode.contains("NONE")) {
            return "NONE";
        }
        if (sAuthMode.contains("WPA1PSKWPA2PSK")) {
            return "WPA2PSK";
        }
        return sAuthMode;
    }

    static boolean checkSetAuthMode(String sAuthMode) {
        if (!sAuthMode.contains("WPAPSKWPA2PSK") && !sAuthMode.contains("WPA2PSK") && !sAuthMode.contains("WPA1PSK") && !sAuthMode.contains("WPAPSK") && !sAuthMode.contains("WPANONE")) {
            return false;
        }
        return DEBUG;
    }

    public static String colorDecToHex(int p_red, int p_green, int p_blue) {
        String red = Integer.toHexString(p_red);
        String green = Integer.toHexString(p_green);
        String blue = Integer.toHexString(p_blue);
        if (red.length() == 1) {
            red = "0" + red;
        }
        if (green.length() == 1) {
            green = "0" + green;
        }
        if (blue.length() == 1) {
            blue = "0" + blue;
        }
        String colorHex = "#" + red + green + blue;
        return colorHex;
    }

    static class OtaInfo {
        int mCode;
        String mNAME;
        int mPort;
        String mURL;
        String mVER;

        public OtaInfo(String n, String v, String u, int c, int p) {
            this.mNAME = n;
            this.mVER = v;
            this.mURL = u;
            this.mCode = c;
            this.mPort = p;
        }
    }

    static void getOTA_Table() throws JSONException {
        Log.e("test_run", "----------------------getOTA_Table");
        AList_OTA.clear();
        try {
            String verjson = gHttpCmd("p2pserver.elansat.com:10000/gcm_server/app_update/nuk.json");
            System.out.println("verjson--->>>[" + verjson + "]");
            JSONArray array = new JSONArray(verjson);
            if (array.length() > 0) {
                JSONObject obj = array.getJSONObject(0);
                try {
                    int list_total = obj.getInt("OTA_COUNT");
                    if (list_total > 0) {
                        for (int oa = 0; oa < list_total; oa++) {
                            String otaTitle = "M" + String.valueOf(oa);
                            String mName = obj.getString(String.valueOf(otaTitle) + "_NAME");
                            String mVer = obj.getString(String.valueOf(otaTitle) + "_VER");
                            int mCode = obj.getInt(String.valueOf(otaTitle) + "_CODE");
                            String mUrl = obj.getString(String.valueOf(otaTitle) + "_URL");
                            int mPort = obj.getInt(String.valueOf(otaTitle) + "_PORT");
                            if (mName != null && mVer != null && mUrl != null && mCode > 0 && mPort > 0) {
                                Log.e("test_run", "getOTA_Table---->> " + mName + ":" + mVer + ":" + mCode + ":" + mUrl + ":" + mPort);
                                OtaInfo itemOTA = new OtaInfo(mName, mVer, mUrl, mCode, mPort);
                                AList_OTA.add(itemOTA);
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("test_run", "----------------------no data1");
                }
            }
        } catch (Exception e2) {
            Log.e("test_run", "----------------------no data2");
        }
    }

    static String gOTA_UpgradeVer(String MODEL) {
        String gMode = null;
        if (MODEL != null) {
            for (int oa = 0; oa < AList_OTA.size(); oa++) {
                OtaInfo itemOTA = AList_OTA.get(oa);
                if (itemOTA.mNAME.equals(MODEL) && !itemOTA.mVER.equals("")) {
                    gMode = itemOTA.mVER;
                    Log.e("test_run", "----------------------Ver:" + gMode);
                }
            }
        } else {
            Log.e("test_run", "----------------------Error 02--");
        }
        return gMode;
    }

    static String gOTA_UpgradeUrl(String MODEL, String VER, int CODE) {
        String gURL_PATH = null;
        if (VER != null && MODEL != null) {
            if (!VER.equals("--")) {
                for (int oa = 0; oa < AList_OTA.size(); oa++) {
                    OtaInfo itemOTA = AList_OTA.get(oa);
                    if (itemOTA.mNAME.equals(MODEL) && !itemOTA.mVER.equals("") && !itemOTA.mURL.equals("") && itemOTA.mCode > CODE) {
                        gURL_PATH = "/ota.cgi?version=" + itemOTA.mVER + "&url=" + itemOTA.mURL + "&port=" + itemOTA.mPort;
                        Log.e("test_run", "----------------------Url:" + gURL_PATH);
                    } else {
                        Log.e("test_run", "----Model:" + itemOTA.mNAME + "(" + MODEL + ")-" + CODE);
                    }
                }
            } else {
                Log.e("test_run", "----------------------Error 1--");
            }
        } else {
            Log.e("test_run", "----------------------Error 2--");
        }
        return gURL_PATH;
    }

    static class SupOTAInfo {
        String mNumber;

        public SupOTAInfo(String name) {
            this.mNumber = name;
        }
    }

    static class ModelInfo {
        String mDescript;
        String mNumber;

        public ModelInfo(String name, String descript) {
            this.mNumber = name;
            this.mDescript = descript;
        }
    }

    static void getModel_Table(String get_json) throws JSONException {
        AList_Model.clear();
        AList_SupOTA.clear();
        if (get_json != null) {
            try {
                JSONArray array = new JSONArray(get_json);
                if (array.length() > 0) {
                    JSONObject obj = array.getJSONObject(0);
                    int ota_list_total = obj.getInt("OTA_COUNT");
                    for (int ma = 0; ma < ota_list_total; ma++) {
                        String mName = obj.getString(String.valueOf("A" + String.valueOf(ma)) + "_NAME");
                        if (mName != null && mName.length() > 0) {
                            Log.e("test_run", "get suport OTA Model_Table---->> " + mName);
                            SupOTAInfo itemModel = new SupOTAInfo(mName);
                            AList_SupOTA.add(itemModel);
                        }
                    }
                    int list_total = obj.getInt("MODEL_COUNT");
                    for (int ma2 = 0; ma2 < list_total; ma2++) {
                        String otaTitle = "M" + String.valueOf(ma2);
                        String mName2 = obj.getString(String.valueOf(otaTitle) + "_NAME");
                        String mDescript = obj.getString(String.valueOf(otaTitle) + "_DESCRIPT");
                        if (mName2 != null && mDescript != null && mName2.length() > 0 && mDescript.length() > 0) {
                            Log.e("test_run", "getModel_Table---->> " + mName2 + ":" + mDescript);
                            ModelInfo itemModel2 = new ModelInfo(mName2, mDescript);
                            AList_Model.add(itemModel2);
                        }
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    static String get_MapDESCRIPT(String Model) {
        if (Model == null || AList_Model.size() <= 0) {
            return "NUK Multi";
        }
        for (int s = 0; s < AList_Model.size(); s++) {
            ModelInfo itemModel = AList_Model.get(s);
            if (itemModel.mNumber.equals(Model)) {
                String default_descript = itemModel.mDescript;
                Log.e("test_run", "find_MapDESCRIPT---->> " + itemModel.mNumber + ":" + itemModel.mDescript);
                return default_descript;
            }
            Log.e("test_run", "get_MapDESCRIPT---->> " + itemModel.mNumber + ":" + itemModel.mDescript);
        }
        return "NUK Multi";
    }

    static boolean isSupportOTA(String Model) {
        if (Model == null || AList_SupOTA.size() <= 0) {
            return false;
        }
        for (int s = 0; s < AList_SupOTA.size(); s++) {
            SupOTAInfo itemModel = AList_SupOTA.get(s);
            if (itemModel.mNumber.equals(Model)) {
                Log.e("test_run", "find support OTA model--->> " + itemModel.mNumber);
                return DEBUG;
            }
            Log.e("test_run", "get support OTA model--->> " + itemModel.mNumber);
        }
        return false;
    }
}
