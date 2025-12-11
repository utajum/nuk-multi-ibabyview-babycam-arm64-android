package com.es.nuk.ibabyview;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.StatFs;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Gallery;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ViewFlipper;
import com.estagreen.GestureBaseView.GestureImageViewListener;
import java.io.File;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class BaseActivity extends CommBaseActivity implements GestureImageViewListener {
    public static final int CANNOT_STAT_ERROR = -2;
    public static final int NO_STORAGE_ERROR = -1;
    protected ArrayList<MotionDetectionObject> MotionDetectionObjects;
    protected float ScaleWidth;
    protected View cameraCoverView;
    protected VideoGLSurfaceView cameraView;
    protected FrameLayout cropFrameLayout;
    protected TextView fpsTextView;
    FrameLayout frameLayout;
    public boolean isAddMotionDetection;
    protected LinearLayout linearLayoutSideControls;
    protected CropHighlightView mCrop;
    protected CropImageView mImageView;
    boolean mSaving;
    boolean mWaitingToPick;
    protected String m_CameraDescription;
    protected String m_IPString;
    protected int m_ServPort;
    protected int m_SourceType;
    protected String m_httpAuthorizationString;
    protected String m_targetLogin;
    protected String m_targetPassword;
    protected String m_targetUID;
    protected TextView recordVideoFileTextView;
    protected ImageView recordingImageView;
    protected FrameLayout seekBarFrameLayout;
    private long startTimeOfRecordingOrPlayback;
    protected ImageView tempIcon;
    int viewHeight;
    int viewWidth;
    private final boolean BEBUG = false;
    protected DP2PContext m_DP2PInstance = null;
    private boolean previousIsConnected = false;
    private boolean previousIsPlayingRecordVideoFile = false;
    private int previousDisplayMode = -1;
    protected int currentDisplayMode = -1;
    private EPayloadInfo updatePayloadInfo = new EPayloadInfo();
    protected DP2P_Client theP2PClient = null;
    protected int previousP2PClientStatus = 0;
    protected boolean p2pProgressDialogAppeared = false;
    private final Handler mHandler = new Handler();
    public String command2 = "";
    private final int MSG_STOP_SHOW_TMP = 0;
    private final int MILLISECOND = 1;
    private boolean updateTmp = true;
    private boolean onTick = false;
    private int getTmpCounter = -10;
    private int countTmp = 0;
    private int showTmp = 2;
    Runnable mRunFaceDetection = new Runnable() { // from class: com.es.nuk.ibabyview.BaseActivity.1
        Matrix mImageMatrix = new Matrix();

        /* JADX INFO: Access modifiers changed from: private */
        public void makeDefault(int i) {
            CropHighlightView hv = new CropHighlightView(BaseActivity.this.mImageView);
            Rect imageRect = new Rect(0, 0, BaseActivity.this.viewWidth, BaseActivity.this.viewHeight);
            MotionDetectionObject temp = BaseActivity.this.MotionDetectionObjects.get(i - 1);
            RectF cropRect = new RectF(temp.getX() / BaseActivity.this.ScaleWidth, temp.getY() / BaseActivity.this.ScaleWidth, (temp.getX() / BaseActivity.this.ScaleWidth) + (temp.getWidth() / BaseActivity.this.ScaleWidth), (temp.getY() / BaseActivity.this.ScaleWidth) + (temp.getHeight() / BaseActivity.this.ScaleWidth));
            hv.setup(this.mImageMatrix, imageRect, cropRect, false, false);
            hv.setIsEnable(temp.getStatus());
            BaseActivity.this.mImageView.add(hv);
        }

        @Override // java.lang.Runnable
        public void run() {
            this.mImageMatrix.setValues(new float[]{1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f});
            BaseActivity.this.mHandler.post(new Runnable() { // from class: com.es.nuk.ibabyview.BaseActivity.1.1
                @Override // java.lang.Runnable
                public void run() {
                    for (int i = 1; i < BaseActivity.this.MotionDetectionObjects.size() + 1; i++) {
                        makeDefault(i);
                    }
                    BaseActivity.this.mImageView.invalidate();
                }
            });
        }
    };

    public class Constants {
        public static final int CommunicationInterval = 200;
        public static final double MinimumFreeSpace = 1.073741824E9d;

        public Constants() {
        }
    }

    public class DisplayMode {
        public static final int DISPLAYMODE_CAMERA = 0;
        public static final int DISPLAYMODE_GMAP = 3;
        public static final int DISPLAYMODE_LOADING = 1;
        public static final int DISPLAYMODE_RECORD_SETTING_ = 2;
        public static final int DISPLAYMODE_UNKNOWN = -1;

        public DisplayMode() {
        }
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity, com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override // com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Log.i("BaseActivity", "onDestroy");
        this.getTmpCounter = -10;
        this.countTmp = 0;
        this.showTmp = 0;
        this.cameraView.destroyView();
    }

    protected void prepareVideoGLSurfaceView() {
        this.frameLayout = (FrameLayout) getWindow().getDecorView().findViewById(R.id.frameLayoutDisplayArea);
        this.recordVideoFileTextView = (TextView) this.frameLayout.findViewById(R.id.textViewRecordVideoFileName);
        FrameLayout cameraFrameLayout = (FrameLayout) getWindow().getDecorView().findViewById(R.id.cameraFrameLayout);
        this.fpsTextView = (TextView) cameraFrameLayout.findViewById(R.id.textViewVideoFPS);
        this.recordingImageView = (ImageView) this.frameLayout.findViewById(R.id.imageViewRecording);
        this.tempIcon = (ImageView) findViewById(R.id.tempIcon);
        this.cameraView = new VideoGLSurfaceView(this, this.m_SourceType, this.m_IPString, this.m_ServPort, this.m_targetUID, this.m_targetLogin, this.m_targetPassword, this.m_httpAuthorizationString, this.m_DP2PInstance);
        if (this.m_SourceType == 1) {
            setP2PMode(true, this.m_DP2PInstance);
            this.cameraView.setImageSourceProfile(2, 15);
        }
        Rect rectgle = new Rect();
        Window window = getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(rectgle);
        int StatusBarHeight = rectgle.top;
        int contentViewTop = window.findViewById(android.R.id.content).getTop();
        int i = contentViewTop - StatusBarHeight;
        Display display = getWindowManager().getDefaultDisplay();
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        if (dm.densityDpi != 240) {
            if (dm.densityDpi == 160) {
            } else if (dm.densityDpi == 120) {
            }
        }
        int displayHeight = (display.getHeight() - 0) - StatusBarHeight;
        this.viewHeight = displayHeight;
        this.viewWidth = (int) (this.viewHeight * 1.3333d);
        this.cameraView.setLayoutParams(new Gallery.LayoutParams(this.viewWidth, this.viewHeight));
        this.cameraView.setSupportGesture(true);
        this.cameraView.setMaxScale(3.0f);
        this.cameraView.setMinScale(1.0f);
        Bitmap.Config conf = Bitmap.Config.ARGB_8888;
        Bitmap bmp = Bitmap.createBitmap(this.viewWidth, this.viewHeight, conf);
        this.cameraView.setImageBitmap(bmp);
        this.frameLayout.addView(this.cameraView);
        this.ScaleWidth = (float) (640.0d / this.viewWidth);
        this.seekBarFrameLayout = (FrameLayout) findViewById(R.id.seekBarFrameLayout);
        this.linearLayoutSideControls = (LinearLayout) findViewById(R.id.LinearLayoutSideControls);
        this.cameraCoverView = new View(this);
        this.cameraCoverView.setBackgroundColor(-16777216);
        this.cameraCoverView.setLayoutParams(new Gallery.LayoutParams(this.viewWidth, this.viewHeight));
        this.cameraCoverView.setVisibility(4);
        this.frameLayout.addView(this.cameraCoverView);
        this.recordVideoFileTextView.setText("");
        this.frameLayout.bringChildToFront(this.recordVideoFileTextView);
        this.recordingImageView.setVisibility(4);
        this.frameLayout.bringChildToFront(this.recordingImageView);
        this.frameLayout.bringChildToFront(this.fpsTextView);
        this.frameLayout.bringChildToFront(this.tempIcon);
        Button btnSetRecord = (Button) findViewById(R.id.button3);
        LinearLayout layout = (LinearLayout) findViewById(R.id.m_layout);
        this.frameLayout.bringChildToFront(layout);
        final ViewFlipper mViewFlipper = (ViewFlipper) findViewById(R.id.viewFlipperMain);
        btnSetRecord.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.BaseActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                mViewFlipper.setDisplayedChild(2);
            }
        });
        onWillSwitchDisplayMode(0);
        Runnable r = new Runnable() { // from class: com.es.nuk.ibabyview.BaseActivity.3
            Boolean bFirstRunDone = false;

            @Override // java.lang.Runnable
            public void run() {
                String fpsString;
                boolean currentIsConnected = BaseActivity.this.cameraView.isConnected();
                if (BaseActivity.this.previousDisplayMode == -1) {
                    BaseActivity.this.onWillSwitchDisplayMode(1);
                    BaseActivity.this.previousDisplayMode = 1;
                }
                if (!currentIsConnected) {
                    if (BaseActivity.this.previousIsConnected) {
                        BaseActivity.this.onDisConnectedDevice();
                    }
                } else {
                    if (!BaseActivity.this.previousIsConnected) {
                        BaseActivity.this.onConnectedDevice(0);
                    }
                    BaseActivity.this.onUpdateLightStatus(BaseActivity.this.cameraView.isLightOn());
                    if (BaseActivity.this.cameraView.shouldDoSnapshot()) {
                        BaseActivity.this.onShouldDoSnapshotFromRemote();
                    }
                }
                BaseActivity.this.previousIsConnected = currentIsConnected;
                boolean currentIsPlayingRecordVideoFile = BaseActivity.this.isPlayingRecordVideoFile();
                if (!currentIsPlayingRecordVideoFile && BaseActivity.this.previousIsPlayingRecordVideoFile) {
                    BaseActivity.this.onStopPlayingRecordedFile();
                }
                BaseActivity.this.previousIsPlayingRecordVideoFile = currentIsPlayingRecordVideoFile;
                if (BaseActivity.this.isRecording() && BaseActivity.this.startTimeOfRecordingOrPlayback != 0) {
                    long currentTime = System.currentTimeMillis();
                    long secondsPlayed = (currentTime - BaseActivity.this.startTimeOfRecordingOrPlayback) / 1000;
                    String playedTimeString = String.format("%02d:%02d:%02d", Long.valueOf(secondsPlayed / 3600), Long.valueOf((secondsPlayed % 3600) / 60), Long.valueOf(secondsPlayed % 60));
                    BaseActivity.this.recordVideoFileTextView.setText(playedTimeString);
                }
                if (BaseActivity.this.getTmpCounter != -1) {
                    if (BaseActivity.this.getTmpCounter >= 0 && 49 >= BaseActivity.this.getTmpCounter) {
                        BaseActivity.this.countTmp += BaseActivity.this.cameraView.getTemperature();
                    }
                } else {
                    BaseActivity.this.showTmp = BaseActivity.this.cameraView.getTemperature();
                }
                BaseActivity.this.getTmpCounter++;
                if (BaseActivity.this.getTmpCounter == 50) {
                    BaseActivity.this.showTmp = BaseActivity.this.countTmp / 50;
                    BaseActivity.this.getTmpCounter = 0;
                    BaseActivity.this.countTmp = 0;
                }
                if (ELCamActivity.hasTemperature) {
                    fpsString = "\n " + String.valueOf(BaseActivity.this.showTmp) + "°C/" + String.valueOf(((BaseActivity.this.showTmp * 9) / 5) + 32) + "°F";
                    if (ELCamActivity.bShowVideo) {
                        BaseActivity.this.tempIcon.setVisibility(0);
                    }
                } else {
                    fpsString = "";
                    BaseActivity.this.tempIcon.setVisibility(4);
                }
                BaseActivity.this.fpsTextView.setText(fpsString);
                if (BaseActivity.this.m_SourceType == 1) {
                    int newP2PClientStatus = BaseActivity.this.cameraView.getP2PStatus();
                    if (newP2PClientStatus != BaseActivity.this.previousP2PClientStatus) {
                        if (newP2PClientStatus == 1) {
                            if (!BaseActivity.this.p2pProgressDialogAppeared) {
                                Log.i("BaseActivity", "Launch Progress Dialog..." + toString());
                                BaseActivity.this.p2pProgressDialogAppeared = true;
                            }
                        } else {
                            BaseActivity.this.dismissCommonProgressDialog();
                            BaseActivity.this.p2pProgressDialogAppeared = false;
                            if (newP2PClientStatus != 2) {
                                if (newP2PClientStatus == 3) {
                                    AlertDialog.Builder builder = new AlertDialog.Builder(BaseActivity.this);
                                    builder.setTitle(BaseActivity.this.getString(R.string.camera_disconnected));
                                    DialogInterface.OnClickListener okClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.BaseActivity.3.1
                                        @Override // android.content.DialogInterface.OnClickListener
                                        public void onClick(DialogInterface dialog, int which) {
                                            BaseActivity.this.finish();
                                        }
                                    };
                                    builder.setNeutralButton(BaseActivity.this.getString(R.string.button_ok), okClick);
                                    AlertDialog alert = builder.create();
                                    alert.show();
                                } else if (newP2PClientStatus == 4) {
                                    AlertDialog.Builder builder2 = new AlertDialog.Builder(BaseActivity.this);
                                    builder2.setTitle("Connect to Camera Fail.");
                                    DialogInterface.OnClickListener okClick2 = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.BaseActivity.3.2
                                        @Override // android.content.DialogInterface.OnClickListener
                                        public void onClick(DialogInterface dialog, int which) {
                                            BaseActivity.this.finish();
                                        }
                                    };
                                    builder2.setNeutralButton(BaseActivity.this.getString(R.string.button_ok), okClick2);
                                    AlertDialog alert2 = builder2.create();
                                    alert2.show();
                                }
                            }
                        }
                    }
                    BaseActivity.this.previousP2PClientStatus = newP2PClientStatus;
                }
                this.bFirstRunDone = true;
                BaseActivity.this.cameraView.postDelayed(this, 200L);
            }
        };
        this.cameraView.postDelayed(r, 50L);
    }

    protected boolean isAudioAvailalbe() {
        return this.cameraView.isAudioDataAvailable();
    }

    protected byte[] getAudioData() {
        return this.cameraView.getAudioData();
    }

    private void parsePayloadAsEBikeInfo(byte[] payload, EPayloadInfo theEBikeInfo) {
    }

    private static short twoBytesToShort(byte b1, byte b2) {
        return (short) ((b1 << 8) | (b2 & 255));
    }

    private static long fourBytesToLong(byte b1, byte b2, byte b3, byte b4) {
        int temp0 = b1 & 255;
        int temp1 = b2 & 255;
        int temp2 = b3 & 255;
        int temp3 = b4 & 255;
        return (temp0 << 24) + (temp1 << 16) + (temp2 << 8) + temp3;
    }

    public void onConnectingDevice() {
    }

    public void onConnectedDevice(int NewDisplayMode) {
    }

    public void onDisConnectedDevice() {
    }

    public void onWillSwitchDisplayMode(int NewDisplayMode) {
        this.currentDisplayMode = NewDisplayMode;
    }

    public void onUpdateEBikeInfo(EPayloadInfo UpdatedInfo) {
    }

    public void onUpdateLightStatus(boolean lightIsOn) {
    }

    public void onShouldDoSnapshotFromRemote() {
    }

    public double getVolume() {
        if (this.cameraView == null) {
            return 0.0d;
        }
        return this.cameraView.getVolume();
    }

    public double getTemperature() {
        if (this.cameraView == null) {
            return 0.0d;
        }
        return this.cameraView.getTemperature();
    }

    protected boolean isRecording() {
        return this.cameraView.isRecording();
    }

    protected void startRecord() {
        if (!this.cameraView.isRecording()) {
            this.cameraView.startRecord();
            this.recordingImageView.setVisibility(0);
            Runnable r = new Runnable() { // from class: com.es.nuk.ibabyview.BaseActivity.4
                @Override // java.lang.Runnable
                public void run() {
                    if (BaseActivity.this.cameraView.isRecording()) {
                        long currentTime = System.currentTimeMillis();
                        long secondsPlayed = (currentTime - BaseActivity.this.startTimeOfRecordingOrPlayback) / 1000;
                        if (BaseActivity.this.getExternalStorageFreeSpace() >= 1.073741824E9d) {
                            if (secondsPlayed > 300) {
                                BaseActivity.this.stopRecord();
                                return;
                            } else {
                                BaseActivity.this.cameraView.postDelayed(this, 5000L);
                                return;
                            }
                        }
                        BaseActivity.this.stopRecord();
                        AlertDialog.Builder builder = new AlertDialog.Builder(BaseActivity.this);
                        builder.setMessage(BaseActivity.this.getString(R.string.free_space_less_1024M_video_record));
                        builder.setNeutralButton(BaseActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
                        AlertDialog alert = builder.create();
                        alert.show();
                    }
                }
            };
            this.cameraView.postDelayed(r, 5000L);
            this.startTimeOfRecordingOrPlayback = System.currentTimeMillis();
        }
    }

    protected void stopRecord() {
        if (this.cameraView.isRecording()) {
            this.cameraView.stopRecord();
            this.recordingImageView.setVisibility(4);
            ImageButton recordButton = (ImageButton) findViewById(R.id.recordButton);
            recordButton.setImageResource(R.drawable.record_2);
            this.recordVideoFileTextView.setText("");
            this.startTimeOfRecordingOrPlayback = 0L;
        }
    }

    protected boolean isPlayingRecordVideoFile() {
        return this.cameraView.isPlayingRecordVideoFile();
    }

    protected void startPlayingRecordedFile(String targetFilePathName) {
        String getName;
        if (!this.cameraView.isPlayingRecordVideoFile()) {
            this.cameraView.startPlayingRecordedFile(targetFilePathName);
            String[] stringCompomentArray = targetFilePathName.split("/");
            String fileName = stringCompomentArray[stringCompomentArray.length - 1];
            if (fileName.endsWith(".avi")) {
                getName = fileName.replace(".avi", "");
            } else {
                getName = fileName.replace(".m4v", "");
            }
            this.recordVideoFileTextView.setText(getName);
        }
    }

    protected void stopPlayingRecordedFile() {
        if (this.cameraView.isPlayingRecordVideoFile()) {
            this.cameraView.stopPlayingRecordedFile();
        }
    }

    public void onStopPlayingRecordedFile() {
        this.recordVideoFileTextView.setText("");
    }

    protected double getExternalStorageFreeSpace() {
        File path = Environment.getExternalStorageDirectory();
        return getFreeSpaceWithPath(path.getPath());
    }

    protected double getFreeSpaceWithPath(String targetPath) {
        File filePath = new File(targetPath);
        StatFs stat = new StatFs(targetPath);
        double free_memory = stat.getAvailableBlocks() * stat.getBlockSize();
        Log.i("ELCamActivity", "Free Space of " + targetPath + " is :" + String.valueOf((free_memory / 1024.0d) / 1024.0d) + "MB" + (filePath.canWrite() ? " Writtable" : " x"));
        return free_memory;
    }

    public void addRectangleFrame(ArrayList<MotionDetectionObject> objects) {
    }

    protected void setRectangleFrame() {
        String command = "http://" + this.m_IPString + "/param.cgi?action=update";
        if (this.m_SourceType != 1) {
            for (int i = 0; i < this.mImageView.mHighlightViews.size(); i++) {
                Rect temp = this.mImageView.mHighlightViews.get(i).getCropRect();
                command = String.valueOf(command) + "&Motion.M" + i + ".X=" + ((int) ((temp.left * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i + ".Y=" + ((int) ((temp.top * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i + ".Width=" + ((int) (((temp.right - temp.left) * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i + ".Height=" + ((int) (((temp.bottom - temp.top) * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i + ".Enabled=" + this.mImageView.MotionDetectionObjects.get(i).getStatus();
            }
        } else {
            for (int i2 = 0; i2 < 2; i2++) {
                Rect temp2 = this.mImageView.mHighlightViews.get(i2).getCropRect();
                command = String.valueOf(command) + "&Motion.M" + i2 + ".X=" + ((int) ((temp2.left * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i2 + ".Y=" + ((int) ((temp2.top * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i2 + ".Width=" + ((int) (((temp2.right - temp2.left) * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i2 + ".Height=" + ((int) (((temp2.bottom - temp2.top) * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i2 + ".Enabled=" + this.mImageView.MotionDetectionObjects.get(i2).getStatus();
            }
            this.command2 = "http://" + this.m_IPString + "/param.cgi?action=update";
            for (int i3 = 2; i3 < 4; i3++) {
                Rect temp3 = this.mImageView.mHighlightViews.get(i3).getCropRect();
                this.command2 = String.valueOf(this.command2) + "&Motion.M" + i3 + ".X=" + ((int) ((temp3.left * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i3 + ".Y=" + ((int) ((temp3.top * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i3 + ".Width=" + ((int) (((temp3.right - temp3.left) * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i3 + ".Height=" + ((int) (((temp3.bottom - temp3.top) * this.ScaleWidth) + 0.5d)) + "&Motion.M" + i3 + ".Enabled=" + this.mImageView.MotionDetectionObjects.get(i3).getStatus();
            }
        }
        Log.i("leo", command);
        Log.i("leo", this.command2);
        startHttpGet(command, false, null, null, null, null);
    }

    public static int calculatePicturesRemaining() {
        try {
            String storageDirectory = Environment.getExternalStorageDirectory().toString();
            StatFs stat = new StatFs(storageDirectory);
            float remaining = (stat.getAvailableBlocks() * stat.getBlockSize()) / 400000.0f;
            return (int) remaining;
        } catch (Exception e) {
            return -2;
        }
    }

    @Override // com.estagreen.GestureBaseView.GestureImageViewListener
    public void onTouch(float x, float y) {
    }

    @Override // com.estagreen.GestureBaseView.GestureImageViewListener
    public void onScale(float scale) {
    }

    @Override // com.estagreen.GestureBaseView.GestureImageViewListener
    public void onPosition(float x, float y) {
    }

    @Override // com.estagreen.GestureBaseView.GestureImageViewListener
    public void m_onLongClick() {
    }
}
