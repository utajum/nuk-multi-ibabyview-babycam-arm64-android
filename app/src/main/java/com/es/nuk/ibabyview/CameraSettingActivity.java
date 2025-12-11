package com.es.nuk.ibabyview;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.SQLException;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import com.google.android.gcm.GCMRegistrar;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.android.CaptureActivity;
import com.google.zxing.common.BitMatrix;
import java.util.ArrayList;
import java.util.HashMap;

/* loaded from: classes.dex */
public class CameraSettingActivity extends CommBaseActivity {
    private static final int CAMERA_CALLBACK_TAG = 999;
    private CheckBox cb_noti;
    private EditText editTextDescription;
    private EditText editTextPassword;
    private EditText editTextUID;
    SharedPreferences settings;
    private Context c = this;
    private final boolean isPhase2 = true;
    private final boolean DEBUG = false;
    private Integer targetCameraIndex = -1;
    private BaseCameraObj targetCameraObj = null;
    private DBforCameraList dbHelper = null;
    private final String Notifacation = "Notifacation";
    private boolean isOKClicked = false;

    @Override // com.es.nuk.ibabyview.CommBaseActivity, com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.camera_setting_page);
        this.isOKClicked = false;
        this.editTextUID = (EditText) findViewById(R.id.editTextUID);
        this.editTextPassword = (EditText) findViewById(R.id.editTextPassword);
        this.editTextDescription = (EditText) findViewById(R.id.editTextDescription);
        this.cb_noti = (CheckBox) findViewById(R.id.cb_noti);
        this.settings = getSharedPreferences("Notifacation", 0);
        this.dbHelper = new DBforCameraList(this);
        Bundle extra = getIntent().getExtras();
        if (extra != null) {
            this.targetCameraIndex = Integer.valueOf(extra.getInt("targetCameraIndex"));
        }
        Log.v("CameraSettingActivity", "targetCameraIndex : " + this.targetCameraIndex);
        if (this.targetCameraIndex.intValue() != -1) {
            ArrayList<BaseCameraObj> allCameraArray = this.dbHelper.getAllCameraObjsFromDB();
            this.targetCameraObj = allCameraArray.get(this.targetCameraIndex.intValue());
            Log.v("CameraSettingActivity", "targetCameraObj : " + this.targetCameraObj);
            this.editTextUID.setText(this.targetCameraObj.sUID);
            this.editTextPassword.setText(this.targetCameraObj.sPassword);
            this.editTextDescription.setText(this.targetCameraObj.sDescription);
        }
        Button qrCodeGenerater = (Button) findViewById(R.id.button3);
        qrCodeGenerater.setVisibility(0);
    }

    public void onOKButtonClick(View v) throws InterruptedException, PackageManager.NameNotFoundException {
        if (!this.isOKClicked) {
            this.isOKClicked = true;
            String UIDString = this.editTextUID.getText().toString().trim();
            String PasswordString = this.editTextPassword.getText().toString().trim();
            String DescriptionString = this.editTextDescription.getText().toString().trim();
            if (TextUtils.isEmpty(UIDString)) {
                toast(getString(R.string.input_uid));
                return;
            }
            if (TextUtils.isEmpty(PasswordString)) {
                toast(getString(R.string.input_password));
                return;
            }
            if (TextUtils.isEmpty(DescriptionString)) {
                toast(getString(R.string.input_description));
                return;
            }
            if (this.targetCameraIndex.intValue() == -1) {
                this.dbHelper.create(UIDString, PasswordString, DescriptionString, "1", this.cb_noti.isChecked() ? "Y" : "N");
            } else {
                this.dbHelper.update(this.targetCameraObj.sUniqueID, UIDString, PasswordString, DescriptionString, this.targetCameraObj.sQuality, this.cb_noti.isChecked() ? "Y" : "N");
            }
            GlobalApplication theApplication = (GlobalApplication) getApplication();
            theApplication.bCameraListShouldBeUpdated = true;
            this.dbHelper.closeDB();
            GCMRegistrar.checkDevice(this);
            GCMRegistrar.checkManifest(this);
            String regId = GCMRegistrar.getRegistrationId(this);
            HashMap<String, String> pairs = new HashMap<>();
            if (this.cb_noti.isChecked()) {
                if (regId.equals("")) {
                    GCMRegistrar.register(this, getResources().getString(R.string.SENDER_ID));
                    try {
                        Thread.sleep(3000L);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    regId = GCMRegistrar.getRegistrationId(this);
                }
                if (!TextUtils.isEmpty(regId) && UIDString.length() >= 20) {
                    pairs.put("regId", regId);
                    pairs.put("name", "Android");
                    pairs.put("email", UIDString);
                    PostC2DM.startPostC2DM(pairs, this);
                }
            } else if (this.targetCameraIndex.intValue() >= 0) {
                pairs.put("gcm_regid", regId);
                pairs.put("targetCameraId", UIDString);
                PostC2DM.cancelRegister(pairs, this);
            }
            this.settings.edit().putBoolean("noti", this.cb_noti.isChecked()).commit();
            finish();
        }
    }

    public void onCancelButtonClick(View v) {
        this.dbHelper.closeDB();
        finish();
    }

    public void deleteButtonOnClick(View v) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle(getString(R.string.warning));
        dialog.setMessage(getString(R.string.remove_camera));
        dialog.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.CameraSettingActivity.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog2, int id) {
                if (CameraSettingActivity.this.settings.getBoolean("noti", false)) {
                    if (CameraSettingActivity.this.isConnectionAvailable()) {
                        try {
                            GCMRegistrar.checkDevice(CameraSettingActivity.this);
                            GCMRegistrar.checkManifest(CameraSettingActivity.this);
                            String regId = GCMRegistrar.getRegistrationId(CameraSettingActivity.this);
                            HashMap<String, String> pairs = new HashMap<>();
                            pairs.put("gcm_regid", regId);
                            pairs.put("targetCameraId", CameraSettingActivity.this.editTextUID.getText().toString());
                            PostC2DM.cancelRegister(pairs, CameraSettingActivity.this);
                            CameraSettingActivity.this.settings.edit().putBoolean("noti", false).commit();
                        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
                            e.printStackTrace();
                        }
                    } else {
                        dialog2.cancel();
                        new AlertDialog.Builder(CameraSettingActivity.this).setMessage("Online mode is required for deleting camera.").setPositiveButton(CameraSettingActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null).show();
                        return;
                    }
                }
                dialog2.cancel();
                CameraSettingActivity.this.dbHelper.delete(CameraSettingActivity.this.targetCameraObj.sUniqueID);
                CameraSettingActivity.this.dbHelper.closeDB();
                CameraSettingActivity.this.finish();
            }
        });
        dialog.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.CameraSettingActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog2, int id) {
                dialog2.cancel();
            }
        });
        dialog.show();
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity
    public void toast(String msg) {
        Toast.makeText(this, msg, 1).show();
    }

    public void scanQRCode(View v) {
        Intent intent = new Intent(this, (Class<?>) CaptureActivity.class);
        startActivityForResult(intent, CAMERA_CALLBACK_TAG);
    }

    private void formatQRCodeError() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Invalid Format");
        builder.setNegativeButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        String myValue;
        if (requestCode == CAMERA_CALLBACK_TAG && resultCode == -1 && (myValue = data.getStringExtra("valueData")) != null) {
            EditText UIDText = (EditText) findViewById(R.id.editTextUID);
            EditText passwordEditText = (EditText) findViewById(R.id.editTextPassword);
            EditText description = (EditText) findViewById(R.id.editTextDescription);
            if (myValue.startsWith("M1:")) {
                String[] checkQRcode = myValue.split(":");
                if (!checkQRcode[0].equals("M1")) {
                    formatQRCodeError();
                    return;
                }
                String[] targetStringArray = myValue.split(";");
                UIDText.setText(targetStringArray[0].replace("M1:", ""));
                passwordEditText.setText(LibBase64.decodeString(targetStringArray[1].replace("P:", "")));
                return;
            }
            if (myValue.startsWith("UID : ")) {
                String[] checkQRcode2 = myValue.split(" : ");
                if (!checkQRcode2[0].equals("UID")) {
                    formatQRCodeError();
                    return;
                }
                String[] targetStringArray2 = myValue.split("\n");
                UIDText.setText(targetStringArray2[0].replace("UID : ", ""));
                passwordEditText.setText(targetStringArray2[1].replace("Password : ", ""));
                description.setText(targetStringArray2[2].replace("Description : ", ""));
                return;
            }
            formatQRCodeError();
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x0115  */
    /* JADX WARN: Removed duplicated region for block: B:54:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void generateQRCode(android.view.View r29) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 396
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.es.nuk.ibabyview.CameraSettingActivity.generateQRCode(android.view.View):void");
    }

    static Bitmap encodeAsBitmap(String contents, BarcodeFormat format, int desiredWidth, int desiredHeight) throws WriterException {
        String encoding = guessAppropriateEncoding(contents);
        if (encoding != null) {
            HashMap<EncodeHintType, String> hints = new HashMap<>(2);
            hints.put(EncodeHintType.CHARACTER_SET, encoding);
        }
        MultiFormatWriter writer = new MultiFormatWriter();
        BitMatrix result = writer.encode(contents, BarcodeFormat.QR_CODE, desiredWidth, desiredHeight);
        int width = result.getWidth();
        int height = result.getHeight();
        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            int offset = y * width;
            for (int x = 0; x < width; x++) {
                pixels[offset + x] = result.get(x, y) ? -16777216 : -1;
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return bitmap;
    }

    private static String guessAppropriateEncoding(CharSequence contents) {
        for (int i = 0; i < contents.length(); i++) {
            if (contents.charAt(i) > 255) {
                return "UTF-8";
            }
        }
        return null;
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        Log.v("TAG", "targetCameraObj:" + this.targetCameraObj);
        this.isOKClicked = false;
        if (this.targetCameraObj != null) {
            if (isConnectionAvailable()) {
                this.cb_noti.setEnabled(true);
                if (this.targetCameraObj.sNotification.equals("Y")) {
                    this.cb_noti.setChecked(true);
                    return;
                } else {
                    this.cb_noti.setChecked(false);
                    return;
                }
            }
            this.cb_noti.setEnabled(false);
        }
    }
}
