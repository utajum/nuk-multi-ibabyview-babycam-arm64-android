package com.es.nuk.ibabyview;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.SQLException;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.SparseArray;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;
import com.es.nuk.ibabyview.CommBaseActivity;
import com.es.nuk.ibabyview.RangeSeekBar;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.Socket;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import org.apache.http.Header;

@SuppressLint({"SimpleDateFormat"})
/* loaded from: classes.dex */
public class ELCamActivity extends BaseActivity implements SeekBar.OnSeekBarChangeListener, MediaPlayer.OnCompletionListener, MediaPlayer.OnPreparedListener, MediaPlayer.OnErrorListener {
    static final int HZ_50 = 0;
    static final int HZ_60 = 1;
    public static boolean hasVolume = false;
    private static final boolean isFakeFPS = true;
    private static SparseArray<ArrayList<String>> obj = null;
    private static ArrayList<String> objects = null;
    private static final boolean relayModeMessageSwitch = true;
    private static final int relayTime = 4;
    private int BatLevel;
    private String MOTION_DETECTION_URL;
    private String SCHEDULE_URL;
    LinearLayout View_PTZ;
    private Bitmap bmpBlue;
    private Bitmap bmpGreen;
    private Bitmap bmpPurple;
    private Bitmap bmpRed;
    private Bitmap bmpYellow;
    int currentBatteryIndexID;
    int currentBikeIndexID;
    int currentEnergyIndexID;
    int currentModeIndexID;
    private String currentSSID;
    int currentShiftIndexID;
    private String currentWPAPSK;
    private ProgressDialog dialog;
    RealyCounter exitAct;
    boolean isChanged;
    boolean isLedOn;
    private ImageView ivBlue;
    private ImageView ivGreen;
    private ImageView ivNLFocus;
    private ImageView ivPurple;
    private ImageView ivRed;
    private ImageView ivYellow;
    ImageView iv_ptzDown;
    ImageView iv_ptzLeft;
    ImageView iv_ptzRight;
    ImageView iv_ptzUp;
    private LinearLayout llNightLight;
    AudioTrack mMusicTrack;
    Thread mSampleThread;
    Thread mStreamThread;
    private ViewFlipper mViewFlipper;
    ImageButton ptz_sw;
    private ProgressBar recordBar;
    private String recordDirectory;
    private String recordHour;
    private String recordMinute;
    private TextView recordText;
    private ScheduleAdapter scheduleAdapter;
    private ArrayList<ScheduleObject> scheduleObjects;
    int seekBarValue;
    private Map<Integer, Integer> seekBarValues;
    private String targetURL;
    private ImageView turboImage;
    private ImageView turboImage_2;
    private static ArrayList<Integer> currentFrameRatePair = new ArrayList<>();
    static boolean bShowVideo = true;
    public static String RecordVideoFolderName = "RecordVideo";
    public static String FromCamera = "FromCamera";
    public static int motion_sensitivity = 0;
    public static boolean hasTemperature = true;
    public static boolean hasUpgrade = false;
    private static int nightLightStatus = 4;
    private static int nightLightStatusCGI = 4;
    private static boolean isBreathingLight = false;
    private static boolean isBreathingLightCGI = false;
    private static boolean isNightLight = false;
    private static boolean isNightLightCGI = false;
    private static int nightLightTimer = 5;
    private static int nightLightTimerCGI = 5;
    private String[] dayOfWeek = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    int currentHz = -1;
    String currentBTime = null;
    ArrayList<RecordObject> record_record = null;
    RecordAdapter m_adapter = null;
    private Context context = this;
    boolean isFistTimeVolumQuery = false;
    boolean useAllSchedule = false;
    private int i = 0;
    private int j = 0;
    Timer timer = new Timer(true);
    private Handler handler = new Handler();
    private Boolean current_Turbo = false;
    private ArrayList<Integer> availableImageProfileArray = new ArrayList<>();
    private ArrayList<Integer> imageProfileFPSArray = new ArrayList<>();
    private int currentImageProfile = -1;
    private boolean bQuerySSIDOnly = false;
    private boolean isAudioRecording = false;
    private boolean lastLightIsOn = false;
    boolean shouldPlayAudio = false;
    boolean mStopAudioThreads = true;
    boolean containNotiAbility = false;
    private int cVolMax = 100;
    private int cVolMin = 35;
    private int finalTargetVolumDetectNum = 1;
    private int currentVolum = 0;
    private int currentSpeakerVolum = 10;
    private SeekBar volumSeekBar = null;
    private SeekBar speakerVolumSeekBar = null;
    private Boolean isSpeakerSet = false;
    ArrayList<String> fullsongpath = new ArrayList<>();
    ArrayList<String> allSong = new ArrayList<>();
    ArrayList<String> allArtist = new ArrayList<>();
    ArrayList<String> allBytes = new ArrayList<>();
    boolean isUploadToPlay = true;
    ArrayList<String> fullVideoPathArray = new ArrayList<>();
    AlertDialog currentVideoFileListDialog = null;
    String currentP2PUIDString = null;
    private AlertDialog settingAlertView = null;
    private final int MSG_GET_TEMPERATURE = 0;
    private boolean isCameraSetting = false;
    private int count_sec = 0;
    private String defaultCameraName = "NUK Multi";
    private int fakeFPS = 0;
    boolean isPtUpBtnLongPressed = false;
    boolean isPtDownBtnLongPressed = false;
    boolean isPtLeftBtnLongPressed = false;
    boolean isPtRightBtnLongPressed = false;
    Runnable getCameraInformation_r = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.1
        @Override // java.lang.Runnable
        public void run() {
            CommBaseActivity.gHttpCGI_Command thread = new CommBaseActivity.gHttpCGI_Command(ELCamActivity.this.m_IPString, null);
            thread.setName("HttpGetBackground");
            thread.start();
        }
    };
    private Runnable showTime = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.2
        @Override // java.lang.Runnable
        public void run() {
            if (ELCamActivity.this.turboImage.getVisibility() == 4) {
                ELCamActivity.this.turboImage.setVisibility(0);
                ELCamActivity.this.turboImage_2.setVisibility(0);
            } else if (ELCamActivity.this.turboImage.getVisibility() == 0) {
                ELCamActivity.this.turboImage.setVisibility(4);
                ELCamActivity.this.turboImage_2.setVisibility(4);
            }
            ELCamActivity.this.handler.postDelayed(ELCamActivity.this.showTime, 500L);
        }
    };
    Handler tmpHandler = new Handler() { // from class: com.es.nuk.ibabyview.ELCamActivity.3
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case 0:
                    if (ELCamActivity.hasVolume) {
                        ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_TempQ_E, false, null, null, null, null);
                        Log.v("", "removeMessages");
                        ELCamActivity.this.tmpHandler.removeMessages(0);
                        break;
                    } else {
                        Log.v("", "not has volume");
                        ELCamActivity.this.tmpHandler.sendEmptyMessageDelayed(0, 1000L);
                        break;
                    }
            }
        }
    };
    private Runnable doQueryHomeAPs = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.4
        @Override // java.lang.Runnable
        public void run() {
            try {
                ELCamActivity.this.queryHomeAPsFromCamera();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    };
    Runnable mSamples = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.5
        @Override // java.lang.Runnable
        public void run() {
            Thread.currentThread().setPriority(1);
            int bufferSize = AudioTrack.getMinBufferSize(22050, 2, 2);
            if (bufferSize < 4096) {
                bufferSize = 4096;
            }
            AudioTrack audioTrack = new AudioTrack(3, 22050, 2, 2, bufferSize, 1);
            audioTrack.setStereoVolume(1.0f, 1.0f);
            audioTrack.play();
            while (!ELCamActivity.this.mStopAudioThreads) {
                while (ELCamActivity.this.isAudioAvailalbe() && !ELCamActivity.this.mStopAudioThreads) {
                    byte[] location = ELCamActivity.this.getAudioData();
                    if (location != null) {
                        try {
                            audioTrack.write(location, 0, 4096);
                        } catch (Throwable t) {
                            Log.e("AudioPlayThread", t.getLocalizedMessage());
                            return;
                        }
                    }
                }
            }
            audioTrack.flush();
            audioTrack.stop();
        }
    };
    View.OnClickListener ptListener = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.6
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            int id = v.getId();
            if (id == R.id.iv_ptz_up) {
                ELCamActivity.this.isPtUpBtnLongPressed = false;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_UP_ONE_MOVE, false, null, null, null, null);
                return;
            }
            if (id == R.id.iv_ptz_down) {
                ELCamActivity.this.isPtDownBtnLongPressed = false;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_DOWN_ONE_MOVE, false, null, null, null, null);
            } else if (id == R.id.iv_ptz_left) {
                ELCamActivity.this.isPtLeftBtnLongPressed = false;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_LEFT_ONE_MOVE, false, null, null, null, null);
            } else if (id == R.id.iv_ptz_right) {
                ELCamActivity.this.isPtRightBtnLongPressed = false;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_RIGHT_ONE_MOVE, false, null, null, null, null);
            }
        }
    };
    View.OnLongClickListener ptLongListener = new View.OnLongClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.7
        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View v) {
            int id = v.getId();
            if (id == R.id.iv_ptz_up) {
                ELCamActivity.this.isPtUpBtnLongPressed = true;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_UP, false, null, null, null, null);
            } else if (id == R.id.iv_ptz_down) {
                ELCamActivity.this.isPtDownBtnLongPressed = true;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_DOWN, false, null, null, null, null);
            } else if (id == R.id.iv_ptz_left) {
                ELCamActivity.this.isPtLeftBtnLongPressed = true;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_LEFT, false, null, null, null, null);
            } else if (id == R.id.iv_ptz_right) {
                ELCamActivity.this.isPtRightBtnLongPressed = true;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_RIGHT, false, null, null, null, null);
            }
            return true;
        }
    };
    View.OnTouchListener ptTouchListener = new View.OnTouchListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.8
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View v, MotionEvent event) {
            int id = v.getId();
            switch (event.getAction()) {
                case 0:
                    if (id == R.id.iv_ptz_up) {
                        ELCamActivity.this.iv_ptzUp.setImageResource(R.drawable.ptz_2u);
                    } else if (id == R.id.iv_ptz_down) {
                        ELCamActivity.this.iv_ptzDown.setImageResource(R.drawable.ptz_2d);
                    } else if (id == R.id.iv_ptz_left) {
                        ELCamActivity.this.iv_ptzLeft.setImageResource(R.drawable.ptz_2l);
                    } else if (id == R.id.iv_ptz_right) {
                        ELCamActivity.this.iv_ptzRight.setImageResource(R.drawable.ptz_2r);
                    }
                    return false;
                case 1:
                    if (id == R.id.iv_ptz_up) {
                        ELCamActivity.this.iv_ptzUp.setImageResource(R.drawable.ptz_u);
                        if (ELCamActivity.this.isPtUpBtnLongPressed) {
                            ELCamActivity.this.isPtUpBtnLongPressed = false;
                            try {
                                Thread.sleep(50L);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                            ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_VERTICAL, false, null, null, null, null);
                        }
                    } else if (id == R.id.iv_ptz_down) {
                        ELCamActivity.this.iv_ptzDown.setImageResource(R.drawable.ptz_d);
                        if (ELCamActivity.this.isPtDownBtnLongPressed) {
                            ELCamActivity.this.isPtDownBtnLongPressed = false;
                            try {
                                Thread.sleep(50L);
                            } catch (InterruptedException e2) {
                                e2.printStackTrace();
                            }
                            ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_VERTICAL, false, null, null, null, null);
                        }
                    } else if (id == R.id.iv_ptz_left) {
                        ELCamActivity.this.iv_ptzLeft.setImageResource(R.drawable.ptz_l);
                        if (ELCamActivity.this.isPtLeftBtnLongPressed) {
                            ELCamActivity.this.isPtLeftBtnLongPressed = false;
                            try {
                                Thread.sleep(50L);
                            } catch (InterruptedException e3) {
                                e3.printStackTrace();
                            }
                            ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_HORIZONTAL, false, null, null, null, null);
                        }
                    } else if (id == R.id.iv_ptz_right) {
                        ELCamActivity.this.iv_ptzRight.setImageResource(R.drawable.ptz_r);
                        if (ELCamActivity.this.isPtRightBtnLongPressed) {
                            ELCamActivity.this.isPtRightBtnLongPressed = false;
                            try {
                                Thread.sleep(50L);
                            } catch (InterruptedException e4) {
                                e4.printStackTrace();
                            }
                            ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_PTZ_HORIZONTAL, false, null, null, null, null);
                        }
                    }
                    return false;
                default:
                    return false;
            }
        }
    };

    private class NightLightColor {
        public static final int NIGHT_LIGHT_BLUE = 4;
        public static final int NIGHT_LIGHT_GREEN = 1;
        public static final int NIGHT_LIGHT_PURPLE = 2;
        public static final int NIGHT_LIGHT_RED = 0;
        public static final int NIGHT_LIGHT_YELLOW = 3;

        private NightLightColor() {
        }
    }

    @Override // com.es.nuk.ibabyview.BaseActivity, com.es.nuk.ibabyview.CommBaseActivity, com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        currentModel = "--";
        currentVersion = null;
        currentNumber = -1;
        New_Firmware = null;
        Url_Upgrafe = null;
        this.ptz_sw = (ImageButton) findViewById(R.id.PtzButton);
        this.View_PTZ = (LinearLayout) findViewById(R.id.PTZ_Layout);
        this.iv_ptzUp = (ImageView) findViewById(R.id.iv_ptz_up);
        this.iv_ptzRight = (ImageView) findViewById(R.id.iv_ptz_right);
        this.iv_ptzLeft = (ImageView) findViewById(R.id.iv_ptz_left);
        this.iv_ptzDown = (ImageView) findViewById(R.id.iv_ptz_down);
        this.iv_ptzUp.setOnClickListener(this.ptListener);
        this.iv_ptzRight.setOnClickListener(this.ptListener);
        this.iv_ptzLeft.setOnClickListener(this.ptListener);
        this.iv_ptzDown.setOnClickListener(this.ptListener);
        this.iv_ptzUp.setOnLongClickListener(this.ptLongListener);
        this.iv_ptzRight.setOnLongClickListener(this.ptLongListener);
        this.iv_ptzLeft.setOnLongClickListener(this.ptLongListener);
        this.iv_ptzDown.setOnLongClickListener(this.ptLongListener);
        this.iv_ptzUp.setOnTouchListener(this.ptTouchListener);
        this.iv_ptzRight.setOnTouchListener(this.ptTouchListener);
        this.iv_ptzLeft.setOnTouchListener(this.ptTouchListener);
        this.iv_ptzDown.setOnTouchListener(this.ptTouchListener);
        this.View_PTZ.setVisibility(4);
        this.ptz_sw.setVisibility(8);
        this.checkVDB = false;
        this.hasPTZ = false;
        this.hasRunDef = true;
        this.hasColorNight = false;
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        this.m_IPString = bundle.getString("server_ip");
        this.m_ServPort = bundle.getInt("server_port");
        this.m_SourceType = bundle.getInt("source_type");
        this.m_targetUID = bundle.getString("target_UID");
        this.m_targetLogin = bundle.getString("target_Login");
        this.m_targetPassword = bundle.getString("target_Password");
        String descriptionString = bundle.getString("camera_description");
        this.SCHEDULE_URL = "http://" + this.m_IPString + "/schedule_record.asp";
        this.MOTION_DETECTION_URL = "http://" + this.m_IPString + "/param.cgi?action=list&group=Root.Motion";
        SQLite sql = new SQLite(this);
        ArrayList<String> set = sql.getAll();
        Iterator<String> it = set.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            String temp = it.next();
            if (this.m_targetUID.equals(temp)) {
                this.containNotiAbility = true;
                break;
            }
        }
        checkApMode(this.m_SourceType, this.m_IPString);
        GlobalApplication theApplication = (GlobalApplication) getApplication();
        this.m_DP2PInstance = theApplication.g_DP2PInstance;
        if (descriptionString == null) {
            descriptionString = "";
        }
        findViewById(R.id.btn_clock).setVisibility(4);
        if (this.m_SourceType == 1) {
            if (this.m_DP2PInstance.getConnectionMode() == 1) {
                this.m_CameraDescription = String.valueOf(descriptionString) + " (by P2P Relay)";
                findViewById(R.id.btn_clock).setVisibility(0);
                this.exitAct = new RealyCounter(240000L, 1000L);
                this.count_sec = 0;
                this.exitAct.start();
                Log.i("RealyMode", "Start .....................");
                Toast toast = Toast.makeText(this, getString(R.string.video_end_4min), 1);
                toast.setGravity(17, 0, 0);
                toast.show();
            } else if (this.m_DP2PInstance.getConnectionMode() == 0) {
                this.m_CameraDescription = String.valueOf(descriptionString) + " (by P2P)";
            } else {
                this.m_CameraDescription = String.valueOf(descriptionString) + " (unkonwn)";
            }
        } else if (this.m_SourceType == 0) {
            this.m_CameraDescription = String.valueOf(descriptionString) + " (by Direct)";
        } else {
            this.m_CameraDescription = descriptionString;
        }
        if (this.m_targetPassword != null) {
            this.m_httpAuthorizationString = "Basic " + LibBase64.encodeString("admin:" + this.m_targetPassword);
        } else {
            this.m_httpAuthorizationString = "";
        }
        this.timer.schedule(new timerTask(), 1500L, 1500L);
        this.mViewFlipper = (ViewFlipper) findViewById(R.id.viewFlipperMain);
        if (this.m_SourceType == 1) {
            this.mViewFlipper.setDisplayedChild(0);
        } else {
            this.mViewFlipper.setDisplayedChild(1);
        }
        if (this.m_SourceType == 1) {
            ImageButton uploadMP3Button = (ImageButton) findViewById(R.id.talkButton);
            ImageButton talkButton = (ImageButton) findViewById(R.id.uploadMP3Button);
            uploadMP3Button.setVisibility(4);
            talkButton.setVisibility(4);
            this.shouldPlayAudio = true;
            ImageButton lightButton = (ImageButton) findViewById(R.id.lightButton);
            lightButton.setImageResource(R.drawable.ir_on);
        } else {
            this.shouldPlayAudio = true;
        }
        SharedPreferences useAllSchedulePreferences = getSharedPreferences("Preference", 0);
        this.useAllSchedule = useAllSchedulePreferences.getBoolean("useAllSchedule", true);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.isFistTimeVolumQuery = false;
        GlobalApplication theApplication = (GlobalApplication) getApplication();
        if (theApplication.isBackFromVideoActivity) {
            theApplication.isBackFromVideoActivity = !theApplication.isBackFromVideoActivity;
            return;
        }
        startHttpGet("http://" + this.m_IPString + "/param.cgi?action=list&group=Root.ImageSource.Sub1Enable", false, null, null, null, null);
        FrameLayout frameLayout = (FrameLayout) getWindow().getDecorView().findViewById(R.id.frameLayoutDisplayArea);
        Runnable r = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.9
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.prepareVideoGLSurfaceView();
                ELCamActivity.this.bQuerySSIDOnly = true;
                ELCamActivity.this.queryImageSourceProfileFromCamera();
            }
        };
        frameLayout.postDelayed(r, 50L);
        Runnable startAudioPlaybackRunnable = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.10
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.RunAudioThreads();
            }
        };
        new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.11
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_CamVolume, false, null, null, null, null);
            }
        };
        new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.12
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_CamSSID, false, null, null, null, null);
            }
        };
        new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.13
            @Override // java.lang.Runnable
            public void run() {
                if (ELCamActivity.this.m_SourceType == 0 && !ELCamActivity.apMode) {
                    ELCamActivity.this.hasRunDef = false;
                    ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_CamVersion, false, null, null, null, null);
                }
            }
        };
        new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.14
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_TempQ_E, false, null, null, null, null);
            }
        };
        new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.15
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_CamGUI, false, null, null, null, null);
            }
        };
        Runnable gettingVolumeRunnable = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.16
            @Override // java.lang.Runnable
            @SuppressLint({"NewApi"})
            public void run() {
                int sVol;
                ProgressBar volumeProgress = (ProgressBar) ELCamActivity.this.findViewById(R.id.volumeProgress);
                int vol = (int) ELCamActivity.this.getVolume();
                if (ELCamActivity.this.cVolMax > 0 && ELCamActivity.this.cVolMin > 0 && ELCamActivity.this.cVolMax > ELCamActivity.this.cVolMin) {
                    int rVol = ELCamActivity.this.cVolMax - ELCamActivity.this.cVolMin;
                    volumeProgress.setMax(rVol);
                    if (vol >= ELCamActivity.this.cVolMin) {
                        if (vol > ELCamActivity.this.cVolMax) {
                            sVol = ELCamActivity.this.cVolMax;
                        } else {
                            sVol = vol - ELCamActivity.this.cVolMin;
                        }
                    } else {
                        sVol = 0;
                    }
                } else {
                    volumeProgress.setMax(91);
                    sVol = 91 - vol;
                }
                if (Build.VERSION.SDK_INT >= 11) {
                    ObjectAnimator animation = ObjectAnimator.ofInt(volumeProgress, "progress", sVol);
                    animation.setDuration(100L);
                    animation.setInterpolator(new DecelerateInterpolator());
                    animation.start();
                } else {
                    volumeProgress.setProgress(sVol);
                }
                ELCamActivity.this.handler.postDelayed(this, 100L);
            }
        };
        new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.17
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.getCurrentVolumeNotiNumber();
            }
        };
        VerticalSeekBar volumeSeekBar = (VerticalSeekBar) findViewById(R.id.MseekBarVDT);
        volumeSeekBar.setProgressDrawable(new ColorDrawable(android.R.color.transparent));
        volumeSeekBar.setOnSeekBarChangeListener(this);
        int set_delay = 0;
        if (this.m_SourceType == 1) {
            set_delay = 3000;
        }
        this.handler.postDelayed(this.getCameraInformation_r, set_delay + 2000);
        this.handler.postDelayed(gettingVolumeRunnable, set_delay + 2300);
        this.handler.postDelayed(startAudioPlaybackRunnable, set_delay + 2500);
    }

    private boolean isNeedOTAFWModel(String model) {
        if (model == null) {
            return false;
        }
        boolean ret = false;
        String[] ModelList = {"1.8.0", "1.8.0r1", "1.8.0r2"};
        for (String ver_str : ModelList) {
            if (model.equals(ver_str)) {
                ret = true;
            }
        }
        return ret;
    }

    private void openOptionsDialog() throws PackageManager.NameNotFoundException {
        hasUpgrade = false;
        if (this.m_SourceType == 0 && !apMode && currentVersion != null) {
            if (test_run.isSupportOTA(currentModel)) {
                if (Url_Upgrafe != null && New_Firmware != null) {
                    hasUpgrade = true;
                }
            } else if (currentVersion.equals(CommBaseActivity.VERSION_SP)) {
                hasUpgrade = true;
            }
        }
        ELPortalActivity PortalActibvity = new ELPortalActivity();
        String Ver = getString(R.string.app_name);
        String APPVER = PortalActibvity.getVerName(this);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        if (APPVER != null && Ver != null) {
            Ver = String.valueOf(Ver) + " ( v" + APPVER + " )";
        }
        builder.setTitle(Ver);
        if (hasUpgrade) {
            if (test_run.isSupportOTA(currentModel)) {
                builder.setMessage(String.valueOf(getString(R.string.release_date)) + this.currentBTime + "\n" + getString(R.string.firmware_version) + currentVersion + "\n" + getString(R.string.update_message));
                builder.setPositiveButton(getString(R.string.close), (DialogInterface.OnClickListener) null);
                builder.setNegativeButton(getString(R.string.upgrade), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.18
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        DialogInterface.OnClickListener UpgradeClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.18.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog2, int which2) {
                                ArrayList<String> extraHeaderFields = new ArrayList<>();
                                ArrayList<String> extraHeaderValues = new ArrayList<>();
                                extraHeaderFields.add("Authorization");
                                extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + ELCamActivity.Url_Upgrafe, true, null, "Setting Camera Update Message...", extraHeaderFields, extraHeaderValues);
                                ELCamActivity.currentVersion = null;
                            }
                        };
                        DialogInterface.OnClickListener UpgradeClose = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.18.2
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog2, int which2) {
                            }
                        };
                        AlertDialog.Builder builder2 = new AlertDialog.Builder(ELCamActivity.this);
                        builder2.setTitle("Are you sure to upgrade the camera to \n" + ELCamActivity.New_Firmware + ".");
                        builder2.setNegativeButton("OK", UpgradeClick);
                        builder2.setPositiveButton("Cancel", UpgradeClose);
                        AlertDialog alert = builder2.create();
                        alert.show();
                    }
                });
            } else {
                builder.setMessage(String.valueOf(getString(R.string.release_date)) + this.currentBTime + "\n" + getString(R.string.firmware_version) + currentVersion + "\n" + getString(R.string.update_message));
                builder.setPositiveButton(getString(R.string.close), (DialogInterface.OnClickListener) null);
                builder.setNegativeButton(getString(R.string.upgrade), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.19
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        ArrayList<String> extraHeaderFields = null;
                        ArrayList<String> extraHeaderValues = null;
                        if (ELCamActivity.this.m_httpAuthorizationString != null) {
                            extraHeaderFields = new ArrayList<>();
                            extraHeaderValues = new ArrayList<>();
                            extraHeaderFields.add("Authorization");
                            extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                        }
                        ELPortalActivity PortalActibvity2 = new ELPortalActivity();
                        try {
                            ELCamActivity.this.startHttpPostFile("http://" + ELCamActivity.this.m_IPString + "/audio.upload?format=fw", false, ELCamActivity.this.getString(R.string.upload_mp3), ELCamActivity.this.getString(R.string.upload), PortalActibvity2.getPatchName(ELCamActivity.this), extraHeaderFields, extraHeaderValues);
                        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        } else {
            if (this.currentBTime != null && currentVersion != null) {
                builder.setMessage("\n" + getString(R.string.firmware_version) + currentVersion + "\n" + getString(R.string.release_date) + this.currentBTime);
            } else {
                builder.setMessage("\n" + getString(R.string.firmware_version) + "---\n" + getString(R.string.release_date) + "---");
            }
            builder.setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
        }
        AlertDialog alert = builder.create();
        alert.show();
    }

    private void openFrequencyDialog() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.hz_choose, (ViewGroup) findViewById(R.id.hzLayout));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setTitle(getString(R.string.frequency_setting));
        RadioGroup rg = (RadioGroup) layout.findViewById(R.id.radioGroup1);
        if (this.currentHz == 0) {
            rg.check(R.id.radio0);
        } else if (this.currentHz == 1) {
            rg.check(R.id.radio1);
        }
        final RadioButton radio50Hz = (RadioButton) layout.findViewById(R.id.radio0);
        final RadioButton radio60Hz = (RadioButton) layout.findViewById(R.id.radio1);
        Button OKBtn = (Button) layout.findViewById(R.id.btnOK);
        Button cancelBtn = (Button) layout.findViewById(R.id.btnCancel);
        cancelBtn.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                alertDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
            }
        });
        OKBtn.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.21
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int currentSelection = -1;
                if (radio50Hz.isChecked()) {
                    currentSelection = 0;
                }
                if (radio60Hz.isChecked()) {
                    currentSelection = 1;
                }
                if (currentSelection != ELCamActivity.this.currentHz) {
                    ArrayList<String> extraHeaderFields = new ArrayList<>();
                    ArrayList<String> extraHeaderValues = new ArrayList<>();
                    extraHeaderFields.add("Authorization");
                    extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                    ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/param.cgi?action=update&ImageSource.I0.LightBand=" + String.valueOf(currentSelection), true, null, "Setting camera Hertz...", extraHeaderFields, extraHeaderValues);
                    ELCamActivity.this.currentHz = currentSelection;
                }
                alertDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
            }
        });
        alertDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openAlertResetDialog() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setCancelable(false);
        dialog.setTitle(getString(R.string.warning));
        dialog.setMessage(getString(R.string.msg_reset_default));
        dialog.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.22
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog2, int id) {
                ArrayList<String> extraHeaderFields = null;
                ArrayList<String> extraHeaderValues = null;
                if (ELCamActivity.this.m_httpAuthorizationString != null) {
                    extraHeaderFields = new ArrayList<>();
                    extraHeaderValues = new ArrayList<>();
                    extraHeaderFields.add("Authorization");
                    extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                }
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/ioctl.cgi?action=factory_default", false, null, null, extraHeaderFields, extraHeaderValues);
                dialog2.cancel();
                ELCamActivity.this.showSettingDialogs();
            }
        });
        dialog.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.23
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog2, int id) {
                dialog2.cancel();
                ELCamActivity.this.showSettingDialogs();
            }
        });
        dialog.show();
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int _iKeyCode, KeyEvent _evnt) {
        if ((_iKeyCode == 4 && _evnt.getRepeatCount() == 0) || (_iKeyCode == 3 && _evnt.getRepeatCount() == 0)) {
            if (this.cameraView != null) {
                if (isRecording()) {
                    recordButtonOnClick(null);
                    try {
                        Thread.sleep(100L);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                if (this.m_SourceType != 1) {
                    try {
                        test_run.getCmd(this.m_IPString, "/ioctl.cgi?action=stop_mp3&item=send");
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
            }
            finish();
            System.exit(0);
            return true;
        }
        return super.onKeyDown(_iKeyCode, _evnt);
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        if (isRecording()) {
            recordButtonOnClick(null);
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        this.mStopAudioThreads = true;
        if (this.m_SourceType != 1) {
            startHttpGet("http://" + this.m_IPString + "/ioctl.cgi?action=stop_mp3&item=send", false, "", "", null, null);
        }
        if (this.exitAct != null) {
            this.exitAct.cancel();
        }
        finish();
    }

    @Override // com.es.nuk.ibabyview.BaseActivity, com.es.nuk.ibabyview.CropMonitoredActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    public void turboShining() {
        this.turboImage.setVisibility(0);
        this.turboImage_2.setVisibility(0);
        this.handler.postDelayed(this.showTime, 500L);
    }

    public void turboStopShining() {
        this.turboImage.setVisibility(4);
        this.turboImage_2.setVisibility(4);
        this.handler.removeCallbacks(this.showTime);
    }

    public void OkMethod(View v) {
    }

    public void BtnRelayTimeClick(View v) {
        int minuteToLeft = (240 - this.count_sec) / 60;
        int secondToLeft = (240 - this.count_sec) % 60;
        String message = "This video session would be end after " + minuteToLeft + " minute " + secondToLeft + " second";
        Toast toast = Toast.makeText(this, message, 0);
        toast.setGravity(17, 0, 0);
        toast.show();
    }

    public void BtnInfoClick(View v) throws PackageManager.NameNotFoundException {
        if (currentVersion == null) {
            getCurrentVersion();
        } else {
            openOptionsDialog();
        }
    }

    public void settingButtonOnClick(View v) {
        Runnable getCurrentWPAPSK = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.24
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.queryWifiSettingsFromCamera(false);
            }
        };
        if (this.m_SourceType == 1 && this.currentWPAPSK == null) {
            this.handler.post(getCurrentWPAPSK);
        } else {
            showPasswordDialog();
        }
    }

    private void showPasswordDialog() {
        LayoutInflater inflaterPW = (LayoutInflater) getSystemService("layout_inflater");
        View layoutPW = inflaterPW.inflate(R.layout.camera_password_dialog, (ViewGroup) null);
        final EditText et_PW = (EditText) layoutPW.findViewById(R.id.et_cameraPW);
        AlertDialog.Builder builderPW = new AlertDialog.Builder(this);
        builderPW.setView(layoutPW);
        final AlertDialog alertDialogPW = builderPW.create();
        alertDialogPW.setCanceledOnTouchOutside(false);
        alertDialogPW.setTitle(getString(R.string.camera_password));
        alertDialogPW.setButton(-2, getString(R.string.button_cancel), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.25
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                alertDialogPW.dismiss();
            }
        });
        alertDialogPW.setButton(-1, getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.26
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (!et_PW.getText().toString().equals(ELCamActivity.this.currentWPAPSK)) {
                    new AlertDialog.Builder(ELCamActivity.this.context).setMessage(ELCamActivity.this.getString(R.string.wrong_password)).setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null).show();
                } else {
                    ELCamActivity.this.showSettingDialogs();
                }
                alertDialogPW.dismiss();
            }
        });
        alertDialogPW.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSettingDialogs() {
        Log.i("bird", "vol = " + String.valueOf(getVolume()));
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.settings_dialog, (ViewGroup) findViewById(R.id.layout_root));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        this.settingAlertView = alertDialog;
        DialogInterface.OnClickListener CloseClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.27
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        };
        alertDialog.setButton(getString(R.string.close), CloseClick);
        Button wifiSettingBtn = (Button) layout.findViewById(R.id.buttonWifiSetting);
        Button joinHomeAPBtn = (Button) layout.findViewById(R.id.buttonJoinHomeAP);
        Button cameraSettin = (Button) layout.findViewById(R.id.buttonCameraSetting);
        Button motionDetection = (Button) layout.findViewById(R.id.buttonMotionDetection);
        Button notificationBtn = (Button) layout.findViewById(R.id.buttonNotification);
        Button nightLightBtn = (Button) layout.findViewById(R.id.buttonNightLight);
        Button uploadMP3Btn = (Button) layout.findViewById(R.id.buttonUploadMp3);
        Button resetBtn = (Button) layout.findViewById(R.id.buttonReset);
        if (this.m_SourceType == 1) {
            wifiSettingBtn.setVisibility(8);
            joinHomeAPBtn.setVisibility(8);
            cameraSettin.setVisibility(8);
            resetBtn.setVisibility(8);
        } else {
            wifiSettingBtn.setVisibility(0);
            joinHomeAPBtn.setVisibility(0);
            cameraSettin.setVisibility(0);
            resetBtn.setVisibility(0);
        }
        if (this.m_SourceType == 0) {
            if (this.hasPTZ) {
                uploadMP3Btn.setVisibility(0);
            }
            if (this.hasColorNight) {
                nightLightBtn.setVisibility(0);
            }
        }
        View.OnClickListener ClickWifiSetting = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.28
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ELCamActivity.this.bQuerySSIDOnly = false;
                ELCamActivity.this.queryWifiSettingsFromCamera(true);
                alertDialog.dismiss();
            }
        };
        View.OnClickListener ClickJoinHomeAPSetting = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.29
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ELCamActivity.this.queryUIDFromCamera();
                alertDialog.dismiss();
            }
        };
        View.OnClickListener ClickCameraDetailSetting = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.30
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ELCamActivity.this.isCameraSetting = true;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/param.cgi?action=list&group=Root.Properties.System.SerialNumber", true, ELCamActivity.this.getString(R.string.querying_), ELCamActivity.this.getString(R.string.please_wait), null, null);
                ELCamActivity.this.showCameraDetailSettings();
                alertDialog.dismiss();
            }
        };
        View.OnClickListener ClickMotionDetection = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.31
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                alertDialog.dismiss();
                ELCamActivity.this.startHttpGet(ELCamActivity.this.MOTION_DETECTION_URL, false, null, null, null, null);
            }
        };
        View.OnClickListener ClickNotification = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.32
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ELCamActivity.this.launchTimeIntervalDialog();
                alertDialog.dismiss();
            }
        };
        View.OnClickListener ClickNightLight = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.33
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                alertDialog.dismiss();
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_CamLight, true, null, ELCamActivity.this.getString(R.string.querying_), null, null);
            }
        };
        View.OnClickListener ClickUploadMP3 = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.34
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ELCamActivity.this.isUploadToPlay = false;
                ELCamActivity.this.uploadMP3();
                alertDialog.dismiss();
            }
        };
        View.OnClickListener ClickReset = new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.35
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ELCamActivity.this.openAlertResetDialog();
                alertDialog.dismiss();
            }
        };
        wifiSettingBtn.setOnClickListener(ClickWifiSetting);
        joinHomeAPBtn.setOnClickListener(ClickJoinHomeAPSetting);
        cameraSettin.setOnClickListener(ClickCameraDetailSetting);
        motionDetection.setOnClickListener(ClickMotionDetection);
        notificationBtn.setOnClickListener(ClickNotification);
        nightLightBtn.setOnClickListener(ClickNightLight);
        uploadMP3Btn.setOnClickListener(ClickUploadMP3);
        resetBtn.setOnClickListener(ClickReset);
        alertDialog.setTitle("");
        alertDialog.show();
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void addRectangleFrame(ArrayList<MotionDetectionObject> objects2) {
        super.addRectangleFrame(objects2);
        if (!this.isAddMotionDetection) {
            this.isAddMotionDetection = true;
            this.linearLayoutSideControls.setVisibility(8);
            this.seekBarFrameLayout.setVisibility(8);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(this.viewWidth, this.viewHeight, 3);
            this.cropFrameLayout = new FrameLayout(this);
            this.mImageView = new CropImageView(this);
            this.cropFrameLayout.setLayoutParams(lp);
            this.mImageView.setLayoutParams(lp);
            FrameLayout.LayoutParams lp2 = new FrameLayout.LayoutParams(-2, -2, 5);
            Button btn_ok = new Button(this);
            btn_ok.setText(" " + getString(R.string.button_ok) + " ");
            btn_ok.setLayoutParams(lp2);
            btn_ok.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.36
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    LayoutInflater inflater = (LayoutInflater) ELCamActivity.this.getSystemService("layout_inflater");
                    View layout = inflater.inflate(R.layout.moton_detection_dialog, (ViewGroup) ELCamActivity.this.findViewById(R.id.layout_root));
                    AlertDialog.Builder builder = new AlertDialog.Builder(ELCamActivity.this);
                    builder.setView(layout);
                    final AlertDialog alertDialog = builder.create();
                    alertDialog.setCanceledOnTouchOutside(false);
                    Button btn_YES = (Button) layout.findViewById(R.id.btn_YES);
                    Button btn_NO = (Button) layout.findViewById(R.id.btn_NO);
                    Button btn_CANCEL = (Button) layout.findViewById(R.id.btn_CANCEL);
                    btn_YES.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.36.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v2) {
                            ELCamActivity.this.setRectangleFrame();
                            alertDialog.dismiss();
                            ELCamActivity.this.frameLayout.removeView(ELCamActivity.this.cropFrameLayout);
                            ELCamActivity.this.cropFrameLayout = null;
                            ELCamActivity.this.MotionDetectionObjects = null;
                            ELCamActivity.this.isAddMotionDetection = false;
                            ELCamActivity.this.seekBarFrameLayout.setVisibility(0);
                            ELCamActivity.this.linearLayoutSideControls.setVisibility(0);
                            ELCamActivity.this.showSettingDialogs();
                        }
                    });
                    btn_NO.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.36.2
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v2) {
                            alertDialog.dismiss();
                            ELCamActivity.this.frameLayout.removeView(ELCamActivity.this.cropFrameLayout);
                            ELCamActivity.this.cropFrameLayout = null;
                            ELCamActivity.this.MotionDetectionObjects = null;
                            ELCamActivity.this.isAddMotionDetection = false;
                            ELCamActivity.this.seekBarFrameLayout.setVisibility(0);
                            ELCamActivity.this.linearLayoutSideControls.setVisibility(0);
                            ELCamActivity.this.showSettingDialogs();
                        }
                    });
                    btn_CANCEL.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.36.3
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v2) {
                            alertDialog.dismiss();
                            ELCamActivity.this.frameLayout.removeView(ELCamActivity.this.cropFrameLayout);
                            ELCamActivity.this.cropFrameLayout = null;
                            ELCamActivity.this.MotionDetectionObjects = null;
                            ELCamActivity.this.isAddMotionDetection = false;
                            ELCamActivity.this.seekBarFrameLayout.setVisibility(0);
                            ELCamActivity.this.linearLayoutSideControls.setVisibility(0);
                            ELCamActivity.this.showSettingDialogs();
                        }
                    });
                    alertDialog.setTitle(ELCamActivity.this.getString(R.string.save_motion_set));
                    alertDialog.show();
                }
            });
            this.cropFrameLayout.addView(this.mImageView);
            this.cropFrameLayout.addView(btn_ok);
            this.MotionDetectionObjects = objects2;
            this.mImageView.MotionDetectionObjects = this.MotionDetectionObjects;
            Thread t = new Thread(null, this.mRunFaceDetection, "AddRectangle");
            t.start();
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            this.frameLayout.addView(this.cropFrameLayout);
        }
    }

    public void getAllSongs() {
        File path;
        File[] list;
        Uri allsongsuri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        Cursor cursor = managedQuery(allsongsuri, null, "is_music != 0", null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    String song_name = cursor.getString(cursor.getColumnIndex("_display_name"));
                    if (song_name.endsWith(".mp3")) {
                        this.allSong.add(song_name);
                        String fullpath = cursor.getString(cursor.getColumnIndex("_data"));
                        this.fullsongpath.add(fullpath);
                        File file = new File(fullpath);
                        long length = file.length();
                        this.allBytes.add(String.valueOf(String.valueOf(length)) + " bytes");
                        String artist_name = cursor.getString(cursor.getColumnIndex("artist"));
                        this.allArtist.add(artist_name);
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        int i = 0;
        while (i < this.allBytes.size()) {
            int targetBytes = Integer.valueOf(this.allBytes.get(i).split(" ")[0]).intValue();
            if (targetBytes > 5242880) {
                this.allBytes.remove(i);
                this.fullsongpath.remove(i);
                this.allSong.remove(i);
                this.allArtist.remove(i);
                i--;
            }
            i++;
        }
        if (this.allSong.size() == 0 && (list = (path = new File("/kugou/download")).listFiles()) != null) {
            for (int i2 = 0; i2 < path.listFiles().length; i2++) {
                String songName = list[i2].getName();
                String songFullPath = list[i2].getPath();
                this.allSong.add(songName);
                this.fullsongpath.add(songFullPath);
                File file2 = new File(songFullPath);
                long length2 = file2.length();
                this.allBytes.add(String.valueOf(String.valueOf(length2)) + " bytes");
            }
        }
    }

    public void uploadMP3ButtonOnClick(View v) {
        this.isUploadToPlay = true;
        uploadMP3();
    }

    public void uploadMP3() {
        this.allSong.clear();
        this.allBytes.clear();
        this.fullsongpath.clear();
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.choosemp3dialog, (ViewGroup) findViewById(R.id.mp3ChooseLayout));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        ArrayList<HashMap<String, String>> mList = new ArrayList<>();
        ListView mp3List = (ListView) layout.findViewById(R.id.mp3List);
        getAllSongs();
        for (int i = 0; i < this.allSong.size(); i++) {
            HashMap<String, String> item = new HashMap<>();
            item.put("Track", this.allSong.get(i));
            item.put("Bytes", this.allBytes.get(i));
            mList.add(item);
        }
        SimpleAdapter sAdapter = new SimpleAdapter(this, mList, R.layout.mp3cell, new String[]{"Track", "Bytes"}, new int[]{R.id.songTextView, R.id.mp3ByteCell});
        mp3List.setAdapter((ListAdapter) sAdapter);
        sAdapter.notifyDataSetChanged();
        mp3List.setTextFilterEnabled(true);
        mp3List.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.37
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                if (!ELCamActivity.this.isAudioRecording) {
                    ELCamActivity.this.isAudioRecording = true;
                }
                if (ELCamActivity.this.shouldPlayAudio) {
                    ELCamActivity.this.shouldPlayAudio = false;
                } else {
                    ELCamActivity.this.shouldPlayAudio = true;
                }
                try {
                    ELCamActivity.this.handleTalkAudioAction();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                ArrayList<String> extraHeaderFields = null;
                ArrayList<String> extraHeaderValues = null;
                if (ELCamActivity.this.m_httpAuthorizationString != null) {
                    extraHeaderFields = new ArrayList<>();
                    extraHeaderValues = new ArrayList<>();
                    extraHeaderFields.add("Authorization");
                    extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                }
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (ELCamActivity.this.isUploadToPlay) {
                    ELCamActivity.this.startHttpPostFile("http://" + ELCamActivity.this.m_IPString + "/audio.upload?format=mp3", false, ELCamActivity.this.getString(R.string.upload_mp3), ELCamActivity.this.getString(R.string.upload), ELCamActivity.this.fullsongpath.get(arg2), extraHeaderFields, extraHeaderValues);
                } else {
                    ELCamActivity.this.startHttpPostFile("http://" + ELCamActivity.this.m_IPString + "/audio.upload?format=file_mp3", true, ELCamActivity.this.getString(R.string.upload_mp3), ELCamActivity.this.getString(R.string.upload), ELCamActivity.this.fullsongpath.get(arg2), extraHeaderFields, extraHeaderValues);
                }
                alertDialog.dismiss();
            }
        });
        DialogInterface.OnClickListener CLOSEClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.38
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (!ELCamActivity.this.isUploadToPlay) {
                    ELCamActivity.this.showSettingDialogs();
                }
            }
        };
        DialogInterface.OnClickListener StopClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.39
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ArrayList<String> extraHeaderFields = null;
                ArrayList<String> extraHeaderValues = null;
                if (ELCamActivity.this.m_httpAuthorizationString != null) {
                    extraHeaderFields = new ArrayList<>();
                    extraHeaderValues = new ArrayList<>();
                    extraHeaderFields.add("Authorization");
                    extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                }
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/ioctl.cgi?action=stop_mp3", false, "", "", extraHeaderFields, extraHeaderValues);
                alertDialog.dismiss();
            }
        };
        alertDialog.setButton(getString(R.string.close), CLOSEClick);
        if (this.isUploadToPlay) {
            alertDialog.setButton2(getString(R.string.stop_mp3), StopClick);
        }
        alertDialog.setTitle("");
        alertDialog.show();
    }

    public void BtnTimerSet(boolean update) {
        if (update) {
            nightLightTimer = nightLightTimerCGI;
        }
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.light_timer, (ViewGroup) findViewById(R.id.lightTimerLayout));
        final RadioButton radio5min = (RadioButton) layout.findViewById(R.id.rb5min);
        final RadioButton radio10min = (RadioButton) layout.findViewById(R.id.rb10min);
        final RadioButton radio15min = (RadioButton) layout.findViewById(R.id.rb15min);
        final RadioButton radio20min = (RadioButton) layout.findViewById(R.id.rb20min);
        final RadioButton radio25min = (RadioButton) layout.findViewById(R.id.rb25min);
        final RadioButton radio30min = (RadioButton) layout.findViewById(R.id.rb30min);
        if (nightLightTimer == 5) {
            radio5min.setChecked(true);
        } else if (nightLightTimer == 10) {
            radio10min.setChecked(true);
        } else if (nightLightTimer == 15) {
            radio15min.setChecked(true);
        } else if (nightLightTimer == 20) {
            radio20min.setChecked(true);
        } else if (nightLightTimer == 25) {
            radio25min.setChecked(true);
        } else if (nightLightTimer == 30) {
            radio30min.setChecked(true);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        DialogInterface.OnClickListener okClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.40
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (radio5min.isChecked()) {
                    ELCamActivity.nightLightTimer = 5;
                } else if (radio10min.isChecked()) {
                    ELCamActivity.nightLightTimer = 10;
                } else if (radio15min.isChecked()) {
                    ELCamActivity.nightLightTimer = 15;
                } else if (radio20min.isChecked()) {
                    ELCamActivity.nightLightTimer = 20;
                } else if (radio25min.isChecked()) {
                    ELCamActivity.nightLightTimer = 25;
                } else if (radio30min.isChecked()) {
                    ELCamActivity.nightLightTimer = 30;
                }
                alertDialog.dismiss();
                ELCamActivity.this.sendNightLightSettingCGI();
                ELCamActivity.this.showNightLightSettingDialog(false);
            }
        };
        DialogInterface.OnClickListener cancelClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.41
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                alertDialog.dismiss();
                ELCamActivity.this.showNightLightSettingDialog(false);
            }
        };
        alertDialog.setButton(getString(R.string.button_ok), okClick);
        alertDialog.setButton2(getString(R.string.button_cancel), cancelClick);
        alertDialog.show();
    }

    public void showNightLightColorSelect(View v, boolean update) {
        this.llNightLight = (LinearLayout) v.findViewById(R.id.LinearLayoutNightLightColorSet);
        this.ivNLFocus = (ImageView) v.findViewById(R.id.ivNightLightFocus);
        if (update) {
            nightLightStatus = nightLightStatusCGI;
        }
        if (nightLightStatus == 4) {
            this.ivNLFocus.setImageResource(R.drawable.blue_focus);
        } else if (nightLightStatus == 3) {
            this.ivNLFocus.setImageResource(R.drawable.yellow_focus);
        } else if (nightLightStatus == 2) {
            this.ivNLFocus.setImageResource(R.drawable.purple_focus);
        } else if (nightLightStatus == 1) {
            this.ivNLFocus.setImageResource(R.drawable.green_focus);
        } else if (nightLightStatus == 0) {
            this.ivNLFocus.setImageResource(R.drawable.red_focus);
        }
        this.ivBlue = (ImageView) v.findViewById(R.id.ivNightLightBlue);
        if (this.ivBlue == null) {
            Log.d("ELCamActivity", "showNightLightColorSelect : (ImageView)ivBlue = null");
            return;
        }
        this.bmpBlue = ((BitmapDrawable) this.ivBlue.getDrawable()).getBitmap();
        final int bmpBlueW = this.bmpBlue.getWidth();
        final int bmpBlueH = this.bmpBlue.getHeight();
        this.ivBlue.setOnTouchListener(new View.OnTouchListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.42
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v2, MotionEvent event) {
                int llWidth_Blue = ELCamActivity.this.llNightLight.getWidth();
                int bmpBlueX = (int) (event.getX() - ((llWidth_Blue - bmpBlueW) / 2));
                int bmpBlueY = (int) event.getY();
                if (bmpBlueX >= 0 && bmpBlueX < bmpBlueW && bmpBlueY >= 0 && bmpBlueY < bmpBlueH) {
                    if (ELCamActivity.this.bmpBlue.getPixel(bmpBlueX, bmpBlueY) != 0) {
                        Log.d("ELCamActivity", "[ivBlue:onTouch] bmpBlue transparent area");
                        ELCamActivity.this.ivNLFocus.setImageResource(R.drawable.blue_focus);
                        ELCamActivity.nightLightStatus = 4;
                        ELCamActivity.this.sendNightLightSettingCGI();
                        return false;
                    }
                    return false;
                }
                Log.d("ELCamActivity", "[ivBlue:onTouch] over imageview range");
                return false;
            }
        });
        this.ivYellow = (ImageView) v.findViewById(R.id.ivNightLightYellow);
        if (this.ivYellow == null) {
            Log.d("ELCamActivity", "showNightLightColorSelect : (ImageView)ivYellow = null");
            return;
        }
        this.bmpYellow = ((BitmapDrawable) this.ivYellow.getDrawable()).getBitmap();
        final int bmpYellowW = this.bmpYellow.getWidth();
        final int bmpYellowH = this.bmpYellow.getHeight();
        this.ivYellow.setOnTouchListener(new View.OnTouchListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.43
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v2, MotionEvent event) {
                int llWidth_Yellow = ELCamActivity.this.llNightLight.getWidth();
                int bmpYellowX = (int) (event.getX() - ((llWidth_Yellow - bmpYellowW) / 2));
                int bmpYellowY = (int) event.getY();
                if (bmpYellowX >= 0 && bmpYellowX < bmpYellowW && bmpYellowY >= 0 && bmpYellowY < bmpYellowH) {
                    if (ELCamActivity.this.bmpYellow.getPixel(bmpYellowX, bmpYellowY) != 0) {
                        Log.d("ELCamActivity", "[ivYellow:onTouch] bmpYellow transparent area");
                        ELCamActivity.this.ivNLFocus.setImageResource(R.drawable.yellow_focus);
                        ELCamActivity.nightLightStatus = 3;
                        ELCamActivity.this.sendNightLightSettingCGI();
                        return false;
                    }
                    return false;
                }
                Log.d("ELCamActivity", "[ivYellow:onTouch] over imageview range");
                return false;
            }
        });
        this.ivPurple = (ImageView) v.findViewById(R.id.ivNightLightPurple);
        if (this.ivPurple == null) {
            Log.d("ELCamActivity", "showNightLightColorSelect : (ImageView)ivPurple = null");
            return;
        }
        this.bmpPurple = ((BitmapDrawable) this.ivPurple.getDrawable()).getBitmap();
        final int bmpPurpleW = this.bmpPurple.getWidth();
        final int bmpPurpleH = this.bmpPurple.getHeight();
        this.ivPurple.setOnTouchListener(new View.OnTouchListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.44
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v2, MotionEvent event) {
                int llWidth_Purple = ELCamActivity.this.llNightLight.getWidth();
                int bmpPurpleX = (int) (event.getX() - ((llWidth_Purple - bmpPurpleW) / 2));
                int bmpPurpleY = (int) event.getY();
                if (bmpPurpleX >= 0 && bmpPurpleX < bmpPurpleW && bmpPurpleY >= 0 && bmpPurpleY < bmpPurpleH) {
                    if (ELCamActivity.this.bmpPurple.getPixel(bmpPurpleX, bmpPurpleY) != 0) {
                        Log.d("ELCamActivity", "[ivPurple:onTouch] bmpPurple transparent area");
                        ELCamActivity.this.ivNLFocus.setImageResource(R.drawable.purple_focus);
                        ELCamActivity.nightLightStatus = 2;
                        ELCamActivity.this.sendNightLightSettingCGI();
                        return false;
                    }
                    return false;
                }
                Log.d("ELCamActivity", "[ivPurple:onTouch] over imageview range");
                return false;
            }
        });
        this.ivGreen = (ImageView) v.findViewById(R.id.ivNightLightGreen);
        if (this.ivGreen == null) {
            Log.d("ELCamActivity", "showNightLightColorSelect : (ImageView)ivGreen = null");
            return;
        }
        this.bmpGreen = ((BitmapDrawable) this.ivGreen.getDrawable()).getBitmap();
        final int bmpGreenW = this.bmpGreen.getWidth();
        final int bmpGreenH = this.bmpGreen.getHeight();
        this.ivGreen.setOnTouchListener(new View.OnTouchListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.45
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v2, MotionEvent event) {
                int llWidth_Green = ELCamActivity.this.llNightLight.getWidth();
                int bmpGreenX = (int) (event.getX() - ((llWidth_Green - bmpGreenW) / 2));
                int bmpGreenY = (int) event.getY();
                if (bmpGreenX >= 0 && bmpGreenX < bmpGreenW && bmpGreenY >= 0 && bmpGreenY < bmpGreenH) {
                    if (ELCamActivity.this.bmpGreen.getPixel(bmpGreenX, bmpGreenY) != 0) {
                        Log.d("ELCamActivity", "[ivGreen:onTouch] bmpGreen transparent area");
                        ELCamActivity.this.ivNLFocus.setImageResource(R.drawable.green_focus);
                        ELCamActivity.nightLightStatus = 1;
                        ELCamActivity.this.sendNightLightSettingCGI();
                        return false;
                    }
                    return false;
                }
                Log.d("ELCamActivity", "[ivGreen:onTouch] over imageview range");
                return false;
            }
        });
        this.ivRed = (ImageView) v.findViewById(R.id.ivNightLightRed);
        if (this.ivRed == null) {
            Log.d("ELCamActivity", "showNightLightColorSelect : (ImageView)ivRed = null");
            return;
        }
        this.bmpRed = ((BitmapDrawable) this.ivRed.getDrawable()).getBitmap();
        final int bmpRedW = this.bmpRed.getWidth();
        final int bmpRedH = this.bmpRed.getHeight();
        this.ivRed.setOnTouchListener(new View.OnTouchListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.46
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v2, MotionEvent event) {
                int llWidth_Red = ELCamActivity.this.llNightLight.getWidth();
                int bmpRedX = (int) (event.getX() - ((llWidth_Red - bmpRedW) / 2));
                int bmpRedY = (int) event.getY();
                if (bmpRedX >= 0 && bmpRedX < bmpRedW && bmpRedY >= 0 && bmpRedY < bmpRedH) {
                    if (ELCamActivity.this.bmpRed.getPixel(bmpRedX, bmpRedY) != 0) {
                        Log.d("ELCamActivity", "[ivRed:onTouch] bmpRed transparent area");
                        ELCamActivity.this.ivNLFocus.setImageResource(R.drawable.red_focus);
                        ELCamActivity.nightLightStatus = 0;
                        ELCamActivity.this.sendNightLightSettingCGI();
                    }
                } else {
                    Log.d("ELCamActivity", "[ivRed:onTouch] over imageview range");
                }
                return false;
            }
        });
    }

    public void showNightLightDetailSet(View v, boolean update) {
        if (update) {
            isNightLight = isNightLightCGI;
            isBreathingLight = isBreathingLightCGI;
        }
        RadioGroup rgNightLightSwitch = (RadioGroup) v.findViewById(R.id.rgNightLightSwitch);
        final RadioGroup rgBreathingLightSwitch = (RadioGroup) v.findViewById(R.id.rgBreathingLightSwitch);
        final RadioButton rbBreathingLightOn = (RadioButton) v.findViewById(R.id.rbBreathingLightOn);
        final RadioButton rbBreathingLightOff = (RadioButton) v.findViewById(R.id.rbBreathingLightOff);
        final Button bTimer = (Button) v.findViewById(R.id.btTimerSet);
        if (isNightLight) {
            rgNightLightSwitch.check(R.id.rbNightLightOn);
            this.ivBlue.setVisibility(0);
            this.ivYellow.setVisibility(0);
            this.ivPurple.setVisibility(0);
            this.ivGreen.setVisibility(0);
            this.ivRed.setVisibility(0);
            rbBreathingLightOn.setEnabled(true);
            rbBreathingLightOff.setEnabled(true);
            bTimer.setEnabled(true);
        } else {
            rgNightLightSwitch.check(R.id.rbNightLightOff);
            this.ivBlue.setVisibility(4);
            this.ivYellow.setVisibility(4);
            this.ivPurple.setVisibility(4);
            this.ivGreen.setVisibility(4);
            this.ivRed.setVisibility(4);
            rgBreathingLightSwitch.check(R.id.rbBreathingLightOff);
            rbBreathingLightOn.setEnabled(false);
            rbBreathingLightOff.setEnabled(false);
            bTimer.setEnabled(false);
            isBreathingLight = false;
        }
        if (isBreathingLight) {
            rgBreathingLightSwitch.check(R.id.rbBreathingLightOn);
            if (isNightLight) {
                this.ivBlue.setVisibility(4);
                this.ivYellow.setVisibility(4);
                this.ivPurple.setVisibility(4);
                this.ivGreen.setVisibility(4);
                this.ivRed.setVisibility(4);
            }
        } else {
            rgBreathingLightSwitch.check(R.id.rbBreathingLightOff);
            if (isNightLight) {
                this.ivBlue.setVisibility(0);
                this.ivYellow.setVisibility(0);
                this.ivPurple.setVisibility(0);
                this.ivGreen.setVisibility(0);
                this.ivRed.setVisibility(0);
            }
        }
        rgNightLightSwitch.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.47
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbNightLightOn) {
                    ELCamActivity.isNightLight = true;
                    ELCamActivity.this.ivBlue.setVisibility(0);
                    ELCamActivity.this.ivYellow.setVisibility(0);
                    ELCamActivity.this.ivPurple.setVisibility(0);
                    ELCamActivity.this.ivGreen.setVisibility(0);
                    ELCamActivity.this.ivRed.setVisibility(0);
                    rbBreathingLightOn.setEnabled(true);
                    rbBreathingLightOff.setEnabled(true);
                    bTimer.setEnabled(true);
                    ELCamActivity.this.sendNightLightSettingCGI();
                } else if (checkedId == R.id.rbNightLightOff) {
                    ELCamActivity.isNightLight = false;
                    ELCamActivity.this.ivBlue.setVisibility(4);
                    ELCamActivity.this.ivYellow.setVisibility(4);
                    ELCamActivity.this.ivPurple.setVisibility(4);
                    ELCamActivity.this.ivGreen.setVisibility(4);
                    ELCamActivity.this.ivRed.setVisibility(4);
                    rgBreathingLightSwitch.check(R.id.rbBreathingLightOff);
                    rbBreathingLightOn.setEnabled(false);
                    rbBreathingLightOff.setEnabled(false);
                    bTimer.setEnabled(false);
                    ELCamActivity.isBreathingLight = false;
                    ELCamActivity.this.sendNightLightSettingCGI();
                }
            }
        });
        rgBreathingLightSwitch.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.48
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbBreathingLightOn) {
                    ELCamActivity.isBreathingLight = true;
                    if (ELCamActivity.isNightLight) {
                        ELCamActivity.this.ivBlue.setVisibility(4);
                        ELCamActivity.this.ivYellow.setVisibility(4);
                        ELCamActivity.this.ivPurple.setVisibility(4);
                        ELCamActivity.this.ivGreen.setVisibility(4);
                        ELCamActivity.this.ivRed.setVisibility(4);
                        ELCamActivity.this.sendNightLightSettingCGI();
                    }
                } else if (checkedId == R.id.rbBreathingLightOff) {
                    ELCamActivity.isBreathingLight = false;
                    if (ELCamActivity.isNightLight) {
                        ELCamActivity.this.ivBlue.setVisibility(0);
                        ELCamActivity.this.ivYellow.setVisibility(0);
                        ELCamActivity.this.ivPurple.setVisibility(0);
                        ELCamActivity.this.ivGreen.setVisibility(0);
                        ELCamActivity.this.ivRed.setVisibility(0);
                        ELCamActivity.this.sendNightLightSettingCGI();
                    }
                }
            }
        });
    }

    public void showNightLightSettingDialog(final boolean update) {
        Rect displayRectangle = new Rect();
        Window window = getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        int MinWidth = (int) (displayRectangle.width() * 0.9f);
        int MinHeight = (int) (displayRectangle.height() * 0.9f);
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.nightlight_setting_dialog, (ViewGroup) null);
        layout.setMinimumWidth(MinWidth);
        layout.setMinimumHeight(MinHeight);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        showNightLightColorSelect(layout, update);
        showNightLightDetailSet(layout, update);
        final AlertDialog volumeTimeIntervalDialog = builder.create();
        volumeTimeIntervalDialog.setCanceledOnTouchOutside(false);
        volumeTimeIntervalDialog.setButton(-2, getString(R.string.button_cancel), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.49
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ELCamActivity.this.initNightLightSettingParam();
                ELCamActivity.this.showSettingDialogs();
            }
        });
        Button TimerBtn = (Button) layout.findViewById(R.id.btTimerSet);
        if (update) {
            TimerBtn.setText(String.valueOf(Integer.toString(nightLightTimerCGI)) + "min");
        } else {
            TimerBtn.setText(String.valueOf(Integer.toString(nightLightTimer)) + "min");
        }
        TimerBtn.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.50
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                volumeTimeIntervalDialog.dismiss();
                ELCamActivity.this.BtnTimerSet(update);
            }
        });
        volumeTimeIntervalDialog.show();
    }

    public void initNightLightSettingParam() {
        nightLightStatus = 4;
        isBreathingLight = false;
        isNightLight = false;
        nightLightTimer = 5;
    }

    public void sendNightLightSettingCGI() {
        int lightEnable = isNightLight ? 1 : 0;
        int breathEnable = isBreathingLight ? 1 : 0;
        String comandSring = "/param.cgi?action=update&Root.ColorLight.Enabled=" + lightEnable + "&Root.ColorLight.Color=" + nightLightStatus + "&Root.ColorLight.BreathingLightEnabled=" + breathEnable + "&Root.ColorLight.Timer=" + nightLightTimer;
        startHttpGet("http://" + this.m_IPString + comandSring, true, getString(R.string.please_wait), getString(R.string.setting), null, null);
    }

    public ArrayList<HashMap<String, String>> queryRecordedVideoList() {
        File[] list;
        String getName;
        this.fullVideoPathArray.clear();
        ArrayList<HashMap<String, String>> resultList = new ArrayList<>();
        File targetFolderPath = new File(Environment.getExternalStorageDirectory() + "/" + RecordVideoFolderName);
        FileUtil.createFolder(Environment.getExternalStorageDirectory() + "/" + RecordVideoFolderName);
        if (!FileUtil.checkSDCard()) {
            list = new File[0];
            Toast.makeText(this, getString(R.string.not_find_memory_card), 1).show();
        } else {
            list = targetFolderPath.listFiles();
        }
        Arrays.sort(list, new Comparator<File>() { // from class: com.es.nuk.ibabyview.ELCamActivity.51
            @Override // java.util.Comparator
            public int compare(File f1, File f2) {
                return f1.getName().compareToIgnoreCase(f2.getName()) * (-1);
            }
        });
        for (int i = 0; i < list.length; i++) {
            if (list[i].toString().contains("m4v") || list[i].toString().contains("avi")) {
                String fileName = list[i].getName();
                String videoFullPath = list[i].getPath();
                this.fullVideoPathArray.add(videoFullPath);
                if (fileName.endsWith(".avi") || fileName.endsWith(".m4v")) {
                    HashMap<String, String> item = new HashMap<>();
                    if (fileName.endsWith(".avi")) {
                        getName = fileName.replace(".avi", "");
                    } else {
                        getName = fileName.replace(".m4v", "");
                    }
                    item.put("Name", getName);
                    item.put("Size", String.valueOf(String.valueOf(list[i].length())) + " bytes");
                    resultList.add(item);
                }
            }
        }
        return resultList;
    }

    class VideoFileListAdapter extends ArrayAdapter<HashMap<String, String>> {
        public Activity activity;
        public ArrayList<HashMap<String, String>> items;

        public VideoFileListAdapter(Activity listActivity, int textViewResourceId, ArrayList<HashMap<String, String>> items) {
            super(listActivity, textViewResourceId, items);
            this.items = items;
            this.activity = listActivity;
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                LayoutInflater vi = (LayoutInflater) getContext().getSystemService("layout_inflater");
                v = vi.inflate(R.layout.videofilecell, (ViewGroup) null);
            }
            HashMap<String, String> targetItem = this.items.get(position);
            if (targetItem != null) {
                TextView fileNameTextView = (TextView) v.findViewById(R.id.textViewFileName);
                TextView sizeTextView = (TextView) v.findViewById(R.id.textViewFileSize);
                fileNameTextView.setText(targetItem.get("Name"));
                sizeTextView.setText(targetItem.get("Size"));
                ImageButton deleteBtn = (ImageButton) v.findViewById(R.id.imageButtonDelete);
                deleteBtn.setFocusable(false);
                deleteBtn.setVisibility(0);
                deleteBtn.setTag(Integer.valueOf(position));
                deleteBtn.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.VideoFileListAdapter.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(final View v2) {
                        AlertDialog.Builder dialog = new AlertDialog.Builder(ELCamActivity.this);
                        dialog.setTitle(ELCamActivity.this.getString(R.string.warning));
                        dialog.setMessage(ELCamActivity.this.getString(R.string.delete_file));
                        dialog.setPositiveButton(ELCamActivity.this.getString(R.string.yes), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.VideoFileListAdapter.1.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog2, int id) {
                                Integer nTargetIndex = (Integer) v2.getTag();
                                File file = new File(ELCamActivity.this.fullVideoPathArray.get(nTargetIndex.intValue()));
                                file.delete();
                                dialog2.cancel();
                                if (ELCamActivity.this.currentVideoFileListDialog != null) {
                                    ELCamActivity.this.currentVideoFileListDialog.cancel();
                                    ELCamActivity.this.currentVideoFileListDialog = null;
                                }
                            }
                        });
                        dialog.setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.VideoFileListAdapter.1.2
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog2, int id) {
                                dialog2.cancel();
                            }
                        });
                        dialog.show();
                    }
                });
            }
            return v;
        }
    }

    public void playRecordedButtonOnClick(View v) {
        final ImageButton playRecordButton = (ImageButton) findViewById(R.id.playRecordButton);
        if (isPlayingRecordVideoFile()) {
            onStopPlayingRecordedFile();
            return;
        }
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.playrecordeddialog, (ViewGroup) findViewById(R.id.videoChooseLayout));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        ArrayList<HashMap<String, String>> mList = queryRecordedVideoList();
        ListView videoList = (ListView) layout.findViewById(R.id.videoList);
        if (mList.size() <= 0 && FileUtil.checkSDCard()) {
            Toast.makeText(this, "No recorded file existed!", 0).show();
            return;
        }
        if (mList.size() > 0) {
            VideoFileListAdapter sAdapter = new VideoFileListAdapter(this, R.layout.videofilecell, mList);
            videoList.setAdapter((ListAdapter) sAdapter);
            sAdapter.notifyDataSetChanged();
            videoList.setTextFilterEnabled(true);
            videoList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.52
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                    if (ELCamActivity.this.isRecording()) {
                        ELCamActivity.this.recordButtonOnClick(null);
                        Toast.makeText(ELCamActivity.this, "Current Recording is stopped due to start playing record file.", 1).show();
                    }
                    ELCamActivity.this.startPlayingRecordedFile(ELCamActivity.this.fullVideoPathArray.get(arg2));
                    playRecordButton.setImageResource(R.drawable.stop_2);
                    ELCamActivity.this.enableOtherButton(false);
                    alertDialog.dismiss();
                    LinearLayout sideButtonsLayout1 = (LinearLayout) ELCamActivity.this.findViewById(R.id.sideButtonsLayout1);
                    LinearLayout sideButtonsLayout3 = (LinearLayout) ELCamActivity.this.findViewById(R.id.sideButtonsLayout3);
                    LinearLayout sideButtonsLayout4 = (LinearLayout) ELCamActivity.this.findViewById(R.id.sideButtonsLayout4);
                    LinearLayout sideButtonsLayout5 = (LinearLayout) ELCamActivity.this.findViewById(R.id.sideButtonsLayout5);
                    LinearLayout sideButtonsLayout7 = (LinearLayout) ELCamActivity.this.findViewById(R.id.sideButtonsLayout7);
                    ImageButton recordButton = (ImageButton) ELCamActivity.this.findViewById(R.id.recordButton);
                    FrameLayout sliderfamelayout = (FrameLayout) ELCamActivity.this.findViewById(R.id.cameraFrameLayout);
                    sideButtonsLayout1.setVisibility(4);
                    sideButtonsLayout3.setVisibility(4);
                    sideButtonsLayout4.setVisibility(4);
                    sideButtonsLayout5.setVisibility(4);
                    sideButtonsLayout7.setVisibility(4);
                    recordButton.setVisibility(4);
                    sliderfamelayout.setVisibility(4);
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2);
                    lp.gravity = 80;
                    DisplayMetrics dm = new DisplayMetrics();
                    ELCamActivity.this.getWindowManager().getDefaultDisplay().getMetrics(dm);
                    lp.leftMargin = (int) (10.0f * dm.density);
                    lp.bottomMargin = (int) (10.0f * dm.scaledDensity);
                    ELCamActivity.this.recordVideoFileTextView.setLayoutParams(lp);
                    Toast.makeText(ELCamActivity.this, ELCamActivity.this.getString(R.string.video_play_back_start), 1).show();
                }
            });
            DialogInterface.OnClickListener CLOSEClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.53
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    ELCamActivity.this.currentVideoFileListDialog = null;
                }
            };
            alertDialog.setButton(getString(R.string.close), CLOSEClick);
            alertDialog.setTitle("");
            alertDialog.show();
            this.currentVideoFileListDialog = alertDialog;
        }
    }

    public class timerTask extends TimerTask {
        public timerTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            ELCamActivity.this.i++;
            ELCamActivity.this.runOnUiThread(new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.timerTask.1
                @Override // java.lang.Runnable
                public void run() {
                }
            });
        }
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void onConnectingDevice() {
        super.onConnectingDevice();
        this.mViewFlipper.setDisplayedChild(1);
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void onConnectedDevice(int NewDisplayMode) {
        super.onConnectedDevice(NewDisplayMode);
        Log.i("ELCamActivity", "onConnectedDevice.");
        this.mViewFlipper.setDisplayedChild(0);
        new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.54
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_TempQ_E, false, null, null, null, null);
            }
        };
        if (this.m_SourceType == 1) {
            this.tmpHandler.sendEmptyMessageDelayed(0, 1000L);
        }
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void onDisConnectedDevice() {
        super.onDisConnectedDevice();
        this.mViewFlipper.setDisplayedChild(1);
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void onWillSwitchDisplayMode(int NewDisplayMode) {
        super.onWillSwitchDisplayMode(NewDisplayMode);
        if (NewDisplayMode == 1) {
            this.mViewFlipper.setDisplayedChild(1);
        } else if (NewDisplayMode == 0) {
            this.mViewFlipper.setDisplayedChild(0);
        } else if (NewDisplayMode == 3) {
            this.mViewFlipper.setDisplayedChild(3);
        }
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void onUpdateLightStatus(boolean lightIsOn) {
        if (this.m_SourceType != 1 && this.lastLightIsOn != lightIsOn) {
            this.lastLightIsOn = lightIsOn;
            ImageButton lightButton = (ImageButton) findViewById(R.id.lightButton);
            if (this.lastLightIsOn) {
                lightButton.setImageResource(R.drawable.ir_on);
            } else {
                lightButton.setImageResource(R.drawable.ir_off);
            }
        }
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void onShouldDoSnapshotFromRemote() {
        try {
            snapshotButtonOnClick(null);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void onUpdateEBikeInfo(EPayloadInfo UpdatedInfo) {
        super.onUpdateEBikeInfo(UpdatedInfo);
    }

    void changeBatImage(int BatType, Boolean isChargeing) {
        if (isChargeing.booleanValue()) {
            this.j++;
            if (this.j % 2 == 1) {
                if (BatType != 0) {
                    int i = BatType - 1;
                } else {
                    int i2 = BatType + 1;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queryWifiSettingsFromCamera(boolean showProgressDialog) {
        ArrayList<String> extraHeaderFields = null;
        ArrayList<String> extraHeaderValues = null;
        if (this.m_httpAuthorizationString != null) {
            extraHeaderFields = new ArrayList<>();
            extraHeaderValues = new ArrayList<>();
            extraHeaderFields.add("Authorization");
            extraHeaderValues.add(this.m_httpAuthorizationString);
        }
        startHttpGet("http://" + this.m_IPString + "/param.cgi?action=list&group=Root.Network.Interface1.WiFi", showProgressDialog, getString(R.string.connecting_), getString(R.string.please_wait), extraHeaderFields, extraHeaderValues);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queryHomeAPsFromCamera() throws InterruptedException {
        ArrayList<String> extraHeaderFields = null;
        ArrayList<String> extraHeaderValues = null;
        if (this.m_httpAuthorizationString != null) {
            extraHeaderFields = new ArrayList<>();
            extraHeaderValues = new ArrayList<>();
            extraHeaderFields.add("Authorization");
            extraHeaderValues.add(this.m_httpAuthorizationString);
        }
        if (En_p2pMode()) {
            startHttpGet("http://" + this.m_IPString + "/ioctl.cgi?action=do_site_survey", true, getString(R.string.querying_), getString(R.string.please_wait), extraHeaderFields, extraHeaderValues);
            this.handler.postDelayed(new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.55
                @Override // java.lang.Runnable
                public void run() {
                    ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/ioctl.cgi?action=return_site_survey", false, null, null, null, null);
                }
            }, 10000L);
            return;
        }
        try {
            Log.v("ELCamActivity", "m_IPString : " + this.m_IPString);
            String cgi_data0 = test_run.getCmd(this.m_IPString, "/ioctl.cgi?action=return_site_survey");
            test_run.getCmd(this.m_IPString, "/ioctl.cgi?action=do_site_survey");
            Log.v("ELCamActivity", "after do_site_survey");
            Thread.sleep(3500L);
            String cgi_data1 = test_run.getCmd(this.m_IPString, "/ioctl.cgi?action=return_site_survey");
            if (cgi_data1 != null) {
                launchSiteSurveyDialog(cgi_data1);
            } else if (cgi_data0 != null) {
                launchSiteSurveyDialog(cgi_data0);
            } else {
                launchSiteSurveyDialog("NumberOfSiteString=0");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queryUIDFromCamera() {
        ArrayList<String> extraHeaderFields = null;
        ArrayList<String> extraHeaderValues = null;
        if (this.m_httpAuthorizationString != null) {
            extraHeaderFields = new ArrayList<>();
            extraHeaderValues = new ArrayList<>();
            extraHeaderFields.add("Authorization");
            extraHeaderValues.add(this.m_httpAuthorizationString);
        }
        startHttpGet("http://" + this.m_IPString + "/param.cgi?action=list&group=Root.Properties.System.SerialNumber", true, getString(R.string.querying_), getString(R.string.please_wait), extraHeaderFields, extraHeaderValues);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queryImageSourceProfileFromCamera() {
        if (this.m_SourceType == 0) {
            ArrayList<String> extraHeaderFields = null;
            ArrayList<String> extraHeaderValues = null;
            if (this.m_httpAuthorizationString != null) {
                extraHeaderFields = new ArrayList<>();
                extraHeaderValues = new ArrayList<>();
                extraHeaderFields.add("Authorization");
                extraHeaderValues.add(this.m_httpAuthorizationString);
            }
            startHttpGet("http://" + this.m_IPString + "/param.cgi?action=list&group=DvrEncChannelParam", true, "Connecting...", getString(R.string.please_wait), extraHeaderFields, extraHeaderValues);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCameraDetailSettings() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.camera_detailsetting_dialog, (ViewGroup) findViewById(R.id.hzLayout));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        builder.setCancelable(false);
        startHttpGet("http://" + this.m_IPString + "/param.cgi?action=list&group=Root.ImageSource.Sub1Enable", false, null, null, null, null);
        if (currentFrameRatePair.size() != 0) {
            currentFrameRatePair.clear();
        }
        RadioGroup rg = (RadioGroup) layout.findViewById(R.id.RadioGroup1);
        for (int i = 0; i < this.availableImageProfileArray.size(); i++) {
            if (this.availableImageProfileArray.get(i).intValue() == this.currentImageProfile) {
                currentFrameRatePair.add(this.availableImageProfileArray.get(i));
                if (this.fakeFPS == 0) {
                    rg.check(R.id.RadioButton15fps);
                }
                if (this.fakeFPS == 1) {
                    rg.check(R.id.RadioButton25fps);
                }
            }
        }
        rg.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.56
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.RadioButton15fps) {
                    if (ELCamActivity.currentFrameRatePair.size() != 0) {
                        ELCamActivity.currentFrameRatePair.clear();
                    }
                    for (int i2 = 0; i2 < ELCamActivity.this.availableImageProfileArray.size(); i2++) {
                        if (((Integer) ELCamActivity.this.availableImageProfileArray.get(i2)).intValue() == ELCamActivity.this.currentImageProfile) {
                            ELCamActivity.currentFrameRatePair.add((Integer) ELCamActivity.this.availableImageProfileArray.get(i2));
                        }
                    }
                    ELCamActivity.currentFrameRatePair.add(15);
                    ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_FPS15, true, ELCamActivity.this.getString(R.string.please_wait), ELCamActivity.this.getString(R.string.setting), null, null);
                } else if (checkedId == R.id.RadioButton25fps) {
                    if (ELCamActivity.currentFrameRatePair.size() != 0) {
                        ELCamActivity.currentFrameRatePair.clear();
                    }
                    for (int i3 = 0; i3 < ELCamActivity.this.availableImageProfileArray.size(); i3++) {
                        if (((Integer) ELCamActivity.this.availableImageProfileArray.get(i3)).intValue() == ELCamActivity.this.currentImageProfile) {
                            ELCamActivity.currentFrameRatePair.add((Integer) ELCamActivity.this.availableImageProfileArray.get(i3));
                        }
                    }
                    ELCamActivity.currentFrameRatePair.add(25);
                    ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_FPS25, true, ELCamActivity.this.getString(R.string.please_wait), ELCamActivity.this.getString(R.string.setting), null, null);
                }
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/param.cgi?action=list&group=Root.ImageSource.Sub1Enable", false, null, null, null, null);
            }
        });
        boolean hasMPEG4 = false;
        boolean hasH264 = false;
        final RadioButton ra_QVGA = (RadioButton) layout.findViewById(R.id.RadioButtonQVGA);
        RadioGroup rg_v = (RadioGroup) layout.findViewById(R.id.RadioGroupV);
        for (int i2 = 0; i2 < this.availableImageProfileArray.size(); i2++) {
            int tmpType = this.availableImageProfileArray.get(i2).intValue();
            if (tmpType == 0 || tmpType == 1) {
                hasMPEG4 = true;
            } else if (tmpType == 2 || tmpType == 3) {
                hasH264 = true;
            }
        }
        if (!((!hasMPEG4) & hasH264)) {
            if (!((!hasH264) & hasMPEG4)) {
            }
        }
        if (this.currentImageProfile == 0 || this.currentImageProfile == 1) {
        }
        if (this.currentImageProfile == 0 || this.currentImageProfile == 2) {
            rg_v.check(R.id.RadioButtonQVGA);
        } else {
            rg_v.check(R.id.RadioButtonVGA);
        }
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        sdf.format(new Date());
        new Timer();
        builder.setPositiveButton(getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.57
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                int newImageProfile;
                if (ra_QVGA.isChecked()) {
                    newImageProfile = 2;
                } else {
                    newImageProfile = 3;
                }
                if (newImageProfile != ELCamActivity.this.currentImageProfile) {
                    if (ELCamActivity.this.isRecording()) {
                        ELCamActivity.this.recordButtonOnClick(null);
                        Toast.makeText(ELCamActivity.this, "Current Recording is stopped due to Video Profile is changed.", 1).show();
                    }
                    ELCamActivity.this.currentImageProfile = newImageProfile;
                    ELCamActivity.this.setPreferenceString("currentImageProfile", String.valueOf(ELCamActivity.this.currentImageProfile));
                    ELCamActivity.this.cameraView.setImageSourceProfile(ELCamActivity.this.currentImageProfile, ((Integer) ELCamActivity.this.imageProfileFPSArray.get(ELCamActivity.this.currentImageProfile - 2)).intValue());
                }
                DBforCameraList dbHelper = new DBforCameraList(ELCamActivity.this);
                ArrayList<BaseCameraObj> channels = dbHelper.getAllCameraObjsFromDB();
                if (ELCamActivity.this.currentImageProfile != 2) {
                    if (ELCamActivity.this.currentImageProfile == 3) {
                        if (channels.size() <= 0) {
                            dbHelper.create(ELCamActivity.this.currentP2PUIDString, ELCamActivity.this.currentWPAPSK, "", new StringBuilder(String.valueOf(ELCamActivity.this.currentImageProfile)).toString(), "N");
                        } else {
                            for (int i3 = 0; i3 < channels.size(); i3++) {
                                BaseCameraObj targetCamera = channels.get(i3);
                                if (targetCamera.sUID.equals(ELCamActivity.this.currentP2PUIDString)) {
                                    String currentDescription = targetCamera.sDescription;
                                    dbHelper.update(targetCamera.sUniqueID, ELCamActivity.this.currentP2PUIDString, ELCamActivity.this.currentWPAPSK, currentDescription, new StringBuilder(String.valueOf(ELCamActivity.this.currentImageProfile)).toString(), targetCamera.sNotification);
                                }
                            }
                        }
                    }
                } else if (channels.size() <= 0) {
                    dbHelper.create(ELCamActivity.this.currentP2PUIDString, ELCamActivity.this.currentWPAPSK, "", new StringBuilder(String.valueOf(ELCamActivity.this.currentImageProfile)).toString(), "N");
                } else {
                    for (int i4 = 0; i4 < channels.size(); i4++) {
                        BaseCameraObj targetCamera2 = channels.get(i4);
                        if (targetCamera2.sUID.equals(ELCamActivity.this.currentP2PUIDString)) {
                            String currentDescription2 = targetCamera2.sDescription;
                            dbHelper.update(targetCamera2.sUniqueID, ELCamActivity.this.currentP2PUIDString, ELCamActivity.this.currentWPAPSK, currentDescription2, new StringBuilder(String.valueOf(ELCamActivity.this.currentImageProfile)).toString(), targetCamera2.sNotification);
                        }
                    }
                }
                ELCamActivity.this.showSettingDialogs();
            }
        }).show();
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity
    public void didFinishWithGetRequest(String requestString, String resultString, Header[] respondHeaders) {
        int targetVolumeNotinumber;
        boolean bIsH264Mode = false;
        boolean bIsVGAMode = false;
        int resultProfileType;
        int resultProfileType2;
        if (requestString != null && resultString != null) {
            if (requestString.equals("http://" + this.m_IPString + "/record/" + this.recordDirectory + "/" + this.recordHour + "/" + this.recordMinute)) {
                if (resultString.contains("404 NOT") || resultString.contains("Version")) {
                    NotFound404();
                } else {
                    obj = RecordHTMLParser.parseRecordFile(resultString, requestString);
                    if (obj.size() == 0) {
                        new AlertDialog.Builder(this.context).setMessage(getString(R.string.no_record)).setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null).show();
                        return;
                    }
                    ListView list = new ListView(this);
                    list.setAdapter((ListAdapter) new RecordListAdapter(this, this, obj));
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setView(list);
                    final AlertDialog alertDialog = builder.create();
                    DialogInterface.OnClickListener CloseClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.58
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                        }
                    };
                    alertDialog.setButton(getString(R.string.close), CloseClick);
                    alertDialog.show();
                    list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.59
                        /* JADX WARN: Type inference failed for: r3v24, types: [com.es.nuk.ibabyview.ELCamActivity$59$1] */
                        @Override // android.widget.AdapterView.OnItemClickListener
                        public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                            String[] temp;
                            if (((String) ((ArrayList) ELCamActivity.obj.get(0)).get(0)).contains("jpg")) {
                                temp = ((String) ((ArrayList) ELCamActivity.obj.get(0)).get(1)).split("/");
                                ELCamActivity.this.targetURL = (String) ((ArrayList) ELCamActivity.obj.get(0)).get(1);
                            } else {
                                temp = ((String) ((ArrayList) ELCamActivity.obj.get(0)).get(0)).split("/");
                                ELCamActivity.this.targetURL = (String) ((ArrayList) ELCamActivity.obj.get(0)).get(0);
                            }
                            File directory = new File(Environment.getExternalStorageDirectory(), ELCamActivity.FromCamera);
                            if (!directory.exists()) {
                                directory.mkdir();
                            }
                            final File file = new File(directory, temp[7]);
                            ELCamActivity.this.dialog = ProgressDialog.show(ELCamActivity.this.context, ELCamActivity.this.getString(R.string.querying_), ELCamActivity.this.getString(R.string.please_wait));
                            if (!file.exists()) {
                                new Thread() { // from class: com.es.nuk.ibabyview.ELCamActivity.59.1
                                    @Override // java.lang.Thread, java.lang.Runnable
                                    public void run() {
                                        try {
                                            ELCamActivity.this.downloadMP4(ELCamActivity.this.targetURL, file);
                                        } catch (java.io.IOException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                }.start();
                            } else {
                                ELCamActivity.this.downliadSucceed(file.toString());
                            }
                            alertDialog.dismiss();
                        }
                    });
                }
            }
            if (requestString.equals("http://" + this.m_IPString + "/record/" + this.recordDirectory + "/" + this.recordHour)) {
                if (resultString.contains("404 NOT") || resultString.contains("Version")) {
                    NotFound404();
                } else {
                    objects = RecordHTMLParser.parseRecordListHour(resultString);
                    if (objects.isEmpty()) {
                        new AlertDialog.Builder(this.context).setMessage(getString(R.string.no_record)).setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null).show();
                        return;
                    }
                    ListView recordList = new ListView(this);
                    ArrayAdapter<String> recordAdapter = new ArrayAdapter<>(this, android.R.layout.simple_expandable_list_item_1, objects);
                    recordList.setAdapter((ListAdapter) recordAdapter);
                    AlertDialog.Builder builder2 = new AlertDialog.Builder(this);
                    builder2.setView(recordList);
                    final AlertDialog alertDialog2 = builder2.create();
                    DialogInterface.OnClickListener CloseClick2 = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.60
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                        }
                    };
                    alertDialog2.setButton(getString(R.string.close), CloseClick2);
                    alertDialog2.show();
                    recordList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.61
                        @Override // android.widget.AdapterView.OnItemClickListener
                        public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                            ELCamActivity.this.recordMinute = (String) ELCamActivity.objects.get(arg2);
                            alertDialog2.dismiss();
                            ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/record/" + ELCamActivity.this.recordDirectory + "/" + ELCamActivity.this.recordHour + "/" + ELCamActivity.this.recordMinute, true, ELCamActivity.this.getString(R.string.querying_), ELCamActivity.this.getString(R.string.please_wait), null, null);
                        }
                    });
                }
            }
            if (requestString.equals("http://" + this.m_IPString + "/record/" + this.recordDirectory)) {
                if (resultString.contains("404 NOT") || resultString.contains("Version")) {
                    NotFound404();
                } else {
                    objects = RecordHTMLParser.parseRecordListHour(resultString);
                    if (objects.isEmpty()) {
                        new AlertDialog.Builder(this.context).setMessage(getString(R.string.no_record)).setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null).show();
                        return;
                    }
                    ListView recordList2 = new ListView(this);
                    ArrayAdapter<String> recordAdapter2 = new ArrayAdapter<>(this, android.R.layout.simple_expandable_list_item_1, objects);
                    recordList2.setAdapter((ListAdapter) recordAdapter2);
                    AlertDialog.Builder builder3 = new AlertDialog.Builder(this);
                    builder3.setView(recordList2);
                    final AlertDialog alertDialog3 = builder3.create();
                    DialogInterface.OnClickListener CloseClick3 = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.62
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                        }
                    };
                    alertDialog3.setButton(getString(R.string.close), CloseClick3);
                    alertDialog3.show();
                    recordList2.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.63
                        @Override // android.widget.AdapterView.OnItemClickListener
                        public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                            ELCamActivity.this.recordHour = (String) ELCamActivity.objects.get(arg2);
                            alertDialog3.dismiss();
                            ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/record/" + ELCamActivity.this.recordDirectory + "/" + ELCamActivity.this.recordHour, true, ELCamActivity.this.getString(R.string.querying_), ELCamActivity.this.getString(R.string.please_wait), null, null);
                        }
                    });
                }
            }
            if (requestString.equals("http://" + this.m_IPString + "/record")) {
                if (resultString.contains("404 NOT") || resultString.contains("Version")) {
                    NotFound404();
                } else {
                    objects = RecordHTMLParser.parseRecordList(resultString);
                    if (objects.isEmpty()) {
                        new AlertDialog.Builder(this.context).setMessage(getString(R.string.no_record)).setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null).show();
                        return;
                    }
                    ListView recordList3 = new ListView(this);
                    ArrayAdapter<String> recordAdapter3 = new ArrayAdapter<>(this, android.R.layout.simple_expandable_list_item_1, objects);
                    recordList3.setAdapter((ListAdapter) recordAdapter3);
                    AlertDialog.Builder builder4 = new AlertDialog.Builder(this);
                    builder4.setView(recordList3);
                    final AlertDialog alertDialog4 = builder4.create();
                    DialogInterface.OnClickListener CloseClick4 = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.64
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                        }
                    };
                    alertDialog4.setButton(getString(R.string.close), CloseClick4);
                    alertDialog4.show();
                    recordList3.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.65
                        @Override // android.widget.AdapterView.OnItemClickListener
                        public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                            ELCamActivity.this.recordDirectory = (String) ELCamActivity.objects.get(arg2);
                            alertDialog4.dismiss();
                            ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/record/" + ELCamActivity.this.recordDirectory, true, ELCamActivity.this.getString(R.string.querying_), ELCamActivity.this.getString(R.string.please_wait), null, null);
                        }
                    });
                }
            }
            if (requestString.contains("schedule_record.asp")) {
                this.scheduleObjects = ScheduleHtmlParser.parse(resultString);
                ListView scheduleView = new ListView(this);
                this.scheduleAdapter = new ScheduleAdapter(this.context, R.layout.schedule_cell, this.scheduleObjects, this.m_IPString);
                scheduleView.setAdapter((ListAdapter) this.scheduleAdapter);
                new AlertDialog.Builder(this.context).setView(scheduleView).setNeutralButton(getString(R.string.done), (DialogInterface.OnClickListener) null).show();
            }
            requestString.contains("ScheduleRecord.Rule");
            if (requestString.contains("/ioctl.cgi?action=factory_default")) {
                String[] itemsStringArray = resultString.split("\n");
                ArrayList<String> itemsArrayList = new ArrayList<>();
                for (String str : itemsStringArray) {
                    itemsArrayList.add(str);
                }
                String defaultWifiName = getItemValueWith("Root.Network.Interface1.WiFi.SSID", itemsArrayList);
                String defaultWifiPassword = getItemValueWith("Root.Network.Interface1.WiFi.WPAPSK", itemsArrayList);
                updateCurrentWifiConfiguration(defaultWifiName, defaultWifiPassword, this.currentWPAPSK);
                popAlert_ToSetting();
                return;
            }
            if (resultString.contains("Root.AudioVolume")) {
                String[] itemsStringArray2 = resultString.split("\n");
                ArrayList<String> itemsArrayList2 = new ArrayList<>();
                for (String str2 : itemsStringArray2) {
                    itemsArrayList2.add(str2);
                }
                if (!this.checkVDB) {
                    String max = getItemValueWith("Root.AudioVolume.MaxDB", itemsArrayList2);
                    String min = getItemValueWith("Root.AudioVolume.MinDB", itemsArrayList2);
                    if (max != null) {
                        this.cVolMax = Integer.valueOf(max).intValue();
                    }
                    if (min != null) {
                        this.cVolMin = Integer.valueOf(min).intValue();
                    }
                    if (this.cVolMax > 0 && this.cVolMin > 0 && this.cVolMax > this.cVolMin) {
                        this.checkVDB = true;
                    }
                }
                runOnUiThread(new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.66
                    @Override // java.lang.Runnable
                    public void run() {
                        ELCamActivity.this.setVolumeNotiNumberUI(ELCamActivity.this.finalTargetVolumDetectNum);
                    }
                });
            }
            if (requestString.contains("AudioVolume") && requestString.contains(".Mic")) {
                if (resultString.length() != 0) {
                    String targetString = resultString.replaceAll("\n", "");
                    this.currentVolum = Integer.valueOf(targetString.split("=")[1]).intValue();
                    launchMicroPhoneVolumeDialog();
                    if (this.volumSeekBar != null) {
                        this.volumSeekBar.setProgress(this.currentVolum);
                        return;
                    }
                    return;
                }
                return;
            }
            if (requestString.contains("AudioVolume") && requestString.contains(".Spk")) {
                if (resultString.length() != 0) {
                    String targetString2 = resultString.replaceAll("\n", "");
                    this.currentSpeakerVolum = Integer.valueOf(targetString2.split("=")[1]).intValue();
                    launchSpeakerVolumeDialog();
                    if (this.speakerVolumSeekBar != null) {
                        this.speakerVolumSeekBar.setProgress(this.currentSpeakerVolum);
                        return;
                    }
                    return;
                }
                return;
            }
            if (requestString.contains("action=list&group=Root.Network.Interface1.WiFi")) {
                String[] itemsStringArray3 = resultString.split("\n");
                this.currentSSID = null;
                this.currentWPAPSK = null;
                for (String tmpString : itemsStringArray3) {
                    if (tmpString.startsWith("Root.Network.Interface1.WiFi.SSID=") && this.currentSSID == null) {
                        this.currentSSID = tmpString.replace("Root.Network.Interface1.WiFi.SSID=", "");
                    }
                    if (tmpString.startsWith("Root.Network.Interface1.WiFi.WPAPSK=") && this.currentWPAPSK == null) {
                        this.currentWPAPSK = tmpString.replace("Root.Network.Interface1.WiFi.WPAPSK=", "");
                        if (this.m_SourceType == 1) {
                            showPasswordDialog();
                        }
                    }
                    if (this.currentSSID != null && this.currentWPAPSK != null) {
                        break;
                    }
                }
                if (this.bQuerySSIDOnly) {
                    if (this.currentSSID != null) {
                        TextView wifiName = (TextView) findViewById(R.id.textViewCameraName);
                        if ((getApplicationInfo().flags & 2) != 0) {
                        }
                        wifiName.setText(this.currentSSID);
                        return;
                    }
                    return;
                }
                if (this.currentSSID != null && this.currentWPAPSK != null) {
                    launchWifiSettingDialog();
                } else {
                    AlertDialog.Builder builder5 = new AlertDialog.Builder(this);
                    builder5.setMessage(getString(R.string.can_not_query_camera_setting));
                    builder5.setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
                    builder5.show();
                }
            }
            if (requestString.contains("action=list&group=DvrEncChannelParam")) {
                this.availableImageProfileArray.clear();
                this.imageProfileFPSArray.clear();
                boolean hasMPEG4 = false;
                boolean hasH264 = false;
                String[] allItemsStringArray = resultString.split("\n");
                ArrayList<String> currentProfileItemsArray = new ArrayList<>();
                for (int i = 0; i < 6; i++) {
                    currentProfileItemsArray.clear();
                    String targetProfilePrefix = "DvrEncChannelParam.Sub" + String.valueOf(i);
                    for (String tmpString2 : allItemsStringArray) {
                        if (tmpString2.startsWith(targetProfilePrefix)) {
                            currentProfileItemsArray.add(tmpString2);
                        }
                    }
                    if (isItemMatchedWith(String.valueOf(targetProfilePrefix) + ".Enabled", "DVR_ENC_EBST_ENABLE", currentProfileItemsArray).booleanValue()) {
                        if (isItemMatchedWith(String.valueOf(targetProfilePrefix) + ".EncType", "ENC_TYPE_H264", currentProfileItemsArray).booleanValue()) {
                            bIsH264Mode = true;
                            hasH264 = true;
                        } else if (isItemMatchedWith(String.valueOf(targetProfilePrefix) + ".EncType", "ENC_TYPE_MPEG", currentProfileItemsArray).booleanValue()) {
                            bIsH264Mode = false;
                            hasMPEG4 = true;
                        }
                        if (isItemMatchedWith(String.valueOf(targetProfilePrefix) + ".Dim.Width", "640", currentProfileItemsArray).booleanValue()) {
                            bIsVGAMode = true;
                        } else if (isItemMatchedWith(String.valueOf(targetProfilePrefix) + ".Dim.Width", "320", currentProfileItemsArray).booleanValue()) {
                            bIsVGAMode = false;
                        }
                        String fpsString = getItemValueWith(String.valueOf(targetProfilePrefix) + ".Enc.FrameRate", currentProfileItemsArray);
                        if (!bIsH264Mode) {
                            if (!bIsVGAMode) {
                                resultProfileType2 = 0;
                            } else {
                                resultProfileType2 = 1;
                            }
                            this.availableImageProfileArray.add(Integer.valueOf(resultProfileType2));
                            if (fpsString != null) {
                                this.imageProfileFPSArray.add(Integer.valueOf(fpsString));
                            } else {
                                this.imageProfileFPSArray.add(15);
                            }
                        } else {
                            if (!bIsVGAMode) {
                                resultProfileType = 2;
                            } else {
                                resultProfileType = 3;
                            }
                            this.availableImageProfileArray.add(Integer.valueOf(resultProfileType));
                            if (fpsString != null) {
                                this.imageProfileFPSArray.add(Integer.valueOf(fpsString));
                            } else {
                                this.imageProfileFPSArray.add(15);
                            }
                        }
                    }
                }
                String profileSettingsInPreference = getPreferenceString("currentImageProfile");
                if (profileSettingsInPreference == null || profileSettingsInPreference.length() == 0) {
                    if (this.availableImageProfileArray.size() <= 0 || this.availableImageProfileArray.contains(2)) {
                        this.currentImageProfile = 2;
                    } else if (this.availableImageProfileArray.contains(3)) {
                        this.currentImageProfile = 3;
                    } else if (this.availableImageProfileArray.contains(0)) {
                        this.currentImageProfile = 0;
                    } else if (this.availableImageProfileArray.contains(1)) {
                        this.currentImageProfile = 1;
                    }
                    setPreferenceString("currentImageProfile", String.valueOf(this.currentImageProfile));
                } else {
                    this.currentImageProfile = Integer.valueOf(profileSettingsInPreference).intValue();
                }
                Integer.valueOf(25);
                if ((!hasMPEG4) && hasH264) {
                    if (this.currentImageProfile == 0 || this.currentImageProfile == 2) {
                        this.currentImageProfile = 2;
                    } else {
                        this.currentImageProfile = 3;
                    }
                } else if ((!hasH264) & hasMPEG4) {
                    if (this.currentImageProfile == 0 || this.currentImageProfile == 2) {
                        this.currentImageProfile = 0;
                    } else {
                        this.currentImageProfile = 1;
                    }
                }
                Integer targetProfileIndex = Integer.valueOf(this.availableImageProfileArray.indexOf(Integer.valueOf(this.currentImageProfile)));
                if (targetProfileIndex.intValue() == -1) {
                    Log.i("ray", "use imageProfileFPSArray too early...do it again");
                    queryImageSourceProfileFromCamera();
                    return;
                } else {
                    Log.i("ray", "pass stage,target targetProfileIndex =  " + targetProfileIndex);
                    Integer targetFPS = this.imageProfileFPSArray.get(targetProfileIndex.intValue());
                    this.cameraView.setImageSourceProfile(this.currentImageProfile, targetFPS.intValue());
                    queryWifiSettingsFromCamera(true);
                }
            }
            if (requestString.contains("action=list&group=Root.ImageSource.Sub1Enable")) {
                String[] itemsStringArray4 = resultString.split("\n");
                ArrayList<String> itemsArrayList3 = new ArrayList<>();
                for (String str3 : itemsStringArray4) {
                    itemsArrayList3.add(str3);
                }
                String result = getItemValueWith("Root.ImageSource.Sub1Enable", itemsArrayList3);
                if (result != null && !result.equals("")) {
                    this.fakeFPS = Integer.parseInt(result);
                }
            }
            requestString.contains("action=do_site_survey");
            if (requestString.contains("action=return_site_survey")) {
                launchSiteSurveyDialog(resultString);
            }
            if (requestString.contains("action=list&group=Root.Properties.System.SerialNumber")) {
                this.currentP2PUIDString = getItemValueOfKey("Root.Properties.System.SerialNumber", resultString.split("\n"));
                if (!this.isCameraSetting) {
                    try {
                        queryHomeAPsFromCamera();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                this.isCameraSetting = false;
            }
            if (requestString.contains(CommBaseActivity.r_CamSSID)) {
                String[] itemsStringArray5 = resultString.split("\n");
                ArrayList<String> itemsArrayList4 = new ArrayList<>();
                for (String str4 : itemsStringArray5) {
                    itemsArrayList4.add(str4);
                }
                String name = getItemValueWith("Interface1.WiFi.SSID", itemsArrayList4);
                if (name != null) {
                    this.currentSSID = name;
                }
            }
            if (resultString.contains("Root.Properties.GUI")) {
                this.showPTZ = false;
                this.hasPTZ = false;
                if (resultString.contains("Root.Properties.GUI.PTZEnabled=1")) {
                    this.hasPTZ = true;
                    this.ptz_sw.setVisibility(0);
                }
                this.hasColorNight = false;
                if (resultString.contains("Root.Properties.GUI.PTZColorNightEnabled=1")) {
                    this.hasColorNight = true;
                }
            }
            if (resultString.contains("ImageSource.I0.LightBand=")) {
                String targetHzCode = resultString.replace("ImageSource.I0.LightBand=", "");
                this.currentHz = Integer.valueOf(targetHzCode.replace("\n", "").trim()).intValue();
                openFrequencyDialog();
                this.settingAlertView.dismiss();
            }
            if (requestString.contains(CommBaseActivity.r_CamVersion)) {
                String[] itemsStringArray6 = resultString.split("\n");
                ArrayList<String> itemsArrayList5 = new ArrayList<>();
                for (String str5 : itemsStringArray6) {
                    itemsArrayList5.add(str5);
                }
                String BuildDateString = getItemValueWith("Root.Properties.Firmware.BuildDate", itemsArrayList5);
                String versionString = getItemValueWith("Root.Properties.Firmware.Version", itemsArrayList5);
                String ModelString = getItemValueWith("Root.Properties.Firmware.Model", itemsArrayList5);
                String NumberString = getItemValueWith("Root.Properties.Firmware.CodeNumber", itemsArrayList5);
                if (isNumeric(NumberString)) {
                    currentNumber = Integer.valueOf(NumberString.trim()).intValue();
                }
                if (BuildDateString != null) {
                    this.currentBTime = BuildDateString;
                }
                if (ModelString != null) {
                    currentModel = ModelString;
                    this.defaultCameraName = test_run.get_MapDESCRIPT(currentModel);
                }
                if (versionString != null) {
                    currentVersion = versionString;
                }
                GetVersionUpgradeUrl();
                try {
                    if (this.hasRunDef) {
                        openOptionsDialog();
                    } else {
                        this.hasRunDef = true;
                        if (this.m_SourceType == 0 && !apMode && currentVersion != null) {
                            if (test_run.isSupportOTA(currentModel)) {
                                if (Url_Upgrafe != null && New_Firmware != null) {
                                    openOptionsDialog();
                                }
                            } else if (currentVersion.equals(CommBaseActivity.VERSION_SP)) {
                                openOptionsDialog();
                            }
                        }
                    }
                } catch (android.content.pm.PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
            }
            if (requestString.contains(CommBaseActivity.r_VolumQ)) {
                if (resultString == null || resultString.length() == 0) {
                    VerticalSeekBar volumeSeekBar = (VerticalSeekBar) findViewById(R.id.MseekBarVDT);
                    volumeSeekBar.setEnabled(false);
                    volumeSeekBar.setThumb(getResources().getDrawable(R.drawable.thumb_gray));
                    hasVolume = false;
                    return;
                }
                if (!resultString.contains("Error")) {
                    String[] targetStrings = resultString.split("\n");
                    if (targetStrings.length >= 2) {
                        String tempTarget = targetStrings[1];
                        String[] tempArray = tempTarget.split("=");
                        if (tempArray.length >= 2) {
                            try {
                                targetVolumeNotinumber = Integer.valueOf(tempArray[1]).intValue();
                            } catch (Exception e) {
                                Log.i("ray", "decice dont support volume detct set now");
                                targetVolumeNotinumber = 0;
                            }
                            this.finalTargetVolumDetectNum = targetVolumeNotinumber;
                            hasVolume = true;
                            runOnUiThread(new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.67
                                @Override // java.lang.Runnable
                                public void run() {
                                    ELCamActivity.this.setVolumeNotiNumberUI(ELCamActivity.this.finalTargetVolumDetectNum);
                                }
                            });
                        } else {
                            return;
                        }
                    } else {
                        return;
                    }
                } else {
                    return;
                }
            }
            if (requestString.contains("param.cgi?action=list&group=Root.Motion")) {
                ArrayList<MotionDetectionObject> objects2 = MotionDetectionHtmlParser.parse(resultString);
                addRectangleFrame(objects2);
            }
            if (requestString.contains(CommBaseActivity.r_MotionQ)) {
                String[] itemsStringArray7 = resultString.split("\n");
                ArrayList<String> itemsArrayList6 = new ArrayList<>();
                for (String str6 : itemsStringArray7) {
                    itemsArrayList6.add(str6);
                }
                String MOTION_DURATION = getItemValueWith("Motion.TriggeredDuration", itemsArrayList6);
                String MOTION_SENSITIVITY = getItemValueWith("Motion.Sensitivity", itemsArrayList6);
                launchMotionTimeInterval(Integer.parseInt(MOTION_DURATION), Integer.parseInt(MOTION_SENSITIVITY));
            }
            if (resultString.contains("VolumeDetection")) {
                int volumeDuration = 20;
                int volumeThreshold = 20;
                String[] itemsStringArray8 = resultString.split("\n");
                ArrayList<String> itemsArrayList7 = new ArrayList<>();
                for (String str7 : itemsStringArray8) {
                    itemsArrayList7.add(str7);
                }
                String s_volumeDuration = getItemValueWith("VolumeDetection.TriggeredDuration", itemsArrayList7);
                String s_volumeThreshold = getItemValueWith("VolumeDetection.Threshold", itemsArrayList7);
                if (isNumeric(s_volumeDuration)) {
                    volumeDuration = Integer.valueOf(s_volumeDuration).intValue();
                }
                if (isNumeric(s_volumeThreshold)) {
                    Log.i("r_VolumQ", "Threshold: ---->" + s_volumeThreshold);
                    volumeThreshold = Integer.valueOf(s_volumeThreshold).intValue();
                    this.finalTargetVolumDetectNum = volumeThreshold;
                    runOnUiThread(new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.68
                        @Override // java.lang.Runnable
                        public void run() {
                            ELCamActivity.this.setVolumeNotiNumberUI(ELCamActivity.this.finalTargetVolumDetectNum);
                        }
                    });
                } else {
                    Log.i("r_VolumQ", "Threshold null !!");
                }
                if (this.isFistTimeVolumQuery) {
                    launchVolumeTimeInterval(volumeDuration, volumeThreshold);
                } else {
                    this.isFistTimeVolumQuery = true;
                }
            }
            if (requestString.contains(CommBaseActivity.r_TempQ)) {
                String[] tempStr = resultString.split("\n");
                String[] thresholdHi = tempStr[1].split("=");
                String[] thresholdLow = tempStr[2].split("=");
                String[] duration = tempStr[3].split("=");
                int tempDuration = 0;
                int tempThresholdHi = 40;
                int tempThresholdLow = 0;
                if (tempStr.length >= 3) {
                    try {
                        tempDuration = Integer.valueOf(duration[1]).intValue();
                        tempThresholdHi = Integer.valueOf(thresholdHi[1]).intValue();
                        tempThresholdLow = Integer.valueOf(thresholdLow[1]).intValue();
                    } catch (Exception e2) {
                        tempDuration = 0;
                        tempThresholdHi = 40;
                        tempThresholdLow = 0;
                    }
                }
                launchTemperatureTimeInterval(tempDuration, tempThresholdHi, tempThresholdLow);
            }
            if (requestString.contains(CommBaseActivity.r_CamLight)) {
                String[] itemsStringArray9 = resultString.split("\n");
                ArrayList<String> itemsArrayList8 = new ArrayList<>();
                for (String str8 : itemsStringArray9) {
                    itemsArrayList8.add(str8);
                }
                String s_lightEnable = getItemValueWith("ColorLight.Enabled", itemsArrayList8);
                if (s_lightEnable != null) {
                    if (s_lightEnable.equals("1")) {
                        isNightLightCGI = true;
                    } else {
                        isNightLightCGI = false;
                    }
                }
                String s_color = getItemValueWith("ColorLight.Color", itemsArrayList8);
                if (s_color != null) {
                    if (s_color.equals("0")) {
                        nightLightStatusCGI = 0;
                    } else if (s_color.equals("1")) {
                        nightLightStatusCGI = 1;
                    } else if (s_color.equals("2")) {
                        nightLightStatusCGI = 2;
                    } else if (s_color.equals("3")) {
                        nightLightStatusCGI = 3;
                    } else if (s_color.equals("4")) {
                        nightLightStatusCGI = 4;
                    } else {
                        nightLightStatusCGI = 4;
                    }
                }
                String s_breathEnable = getItemValueWith("ColorLight.BreathingLightEnabled", itemsArrayList8);
                if (s_breathEnable != null) {
                    if (s_breathEnable.equals("1")) {
                        isBreathingLightCGI = true;
                    } else {
                        isBreathingLightCGI = false;
                    }
                }
                String s_timer = getItemValueWith("ColorLight.Timer", itemsArrayList8);
                if (isNumeric(s_timer)) {
                    nightLightTimerCGI = Integer.valueOf(s_timer).intValue();
                }
                showNightLightSettingDialog(true);
            }
            if (this.m_SourceType == 1 && requestString.contains("action=update&Motion.M0")) {
                startHttpGet(this.command2, false, null, null, null, null);
            }
        }
    }

    private Boolean isItemMatchedWith(String targetItemPrefix, String targetValue, ArrayList<String> sourceProfileItemsArray) {
        String targetString = String.valueOf(targetItemPrefix) + "=" + targetValue;
        Iterator<String> it = sourceProfileItemsArray.iterator();
        while (it.hasNext()) {
            String tmpString = it.next();
            if (tmpString.equalsIgnoreCase(targetString)) {
                return true;
            }
        }
        return false;
    }

    private String getItemValueWith(String targetItemPrefix, ArrayList<String> sourceProfileItemsArray) {
        String targetString = String.valueOf(targetItemPrefix) + "=";
        Iterator<String> it = sourceProfileItemsArray.iterator();
        while (it.hasNext()) {
            String tmpString = it.next();
            String tmpUpperString = tmpString.toUpperCase();
            if (tmpUpperString.startsWith(targetString.toUpperCase())) {
                String[] seperateStrings = tmpString.split("=");
                if (seperateStrings.length == 2) {
                    return seperateStrings[1];
                }
                return null;
            }
        }
        return null;
    }

    private void launchSiteSurveyDialog(String resultString) {
        String[] allItemsStringArray = resultString.split("\n");
        String NumberOfSiteString = getItemValueOfKey("NbrOfSite", allItemsStringArray);
        int TotalSites = 0;
        if (NumberOfSiteString != null) {
            TotalSites = Integer.valueOf(NumberOfSiteString).intValue();
        }
        Log.i("SiteSurvey", "Total Sites:" + String.valueOf(TotalSites));
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.sitesurveydialog, (ViewGroup) findViewById(R.id.siteSurveyLayout));
        ListView osdItemList = (ListView) layout.findViewById(R.id.listViewSiteSurvey);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        final ArrayList<WifiSiteInfo> sitesInfoArray = new ArrayList<>();
        for (int i = 0; i < TotalSites; i++) {
            String SSIDString = getItemValueOfKey("Site" + String.valueOf(i) + ".SSID", allItemsStringArray);
            String AuthModeString = getItemValueOfKey("Site" + String.valueOf(i) + ".AuthMode", allItemsStringArray);
            String EncrypTypeString = getItemValueOfKey("Site" + String.valueOf(i) + ".EncrypType", allItemsStringArray);
            String ChannelString = getItemValueOfKey("Site" + String.valueOf(i) + ".Channel", allItemsStringArray);
            String SignalString = getItemValueOfKey("Site" + String.valueOf(i) + ".Signal", allItemsStringArray);
            if (SignalString == null) {
                SignalString = getItemValueOfKey("Site" + String.valueOf(i) + ".Siganl", allItemsStringArray);
            }
            if (SSIDString != null) {
                WifiSiteInfo tmpInfo = new WifiSiteInfo();
                tmpInfo.sSSID = SSIDString;
                tmpInfo.sAuthMode = AuthModeString;
                tmpInfo.sEncrypType = EncrypTypeString;
                tmpInfo.sChannel = ChannelString;
                tmpInfo.sSignal = SignalString;
                sitesInfoArray.add(tmpInfo);
            }
        }
        WifiSiteListAdapter m_adapter = new WifiSiteListAdapter(this, R.layout.sitesurveylistcell, sitesInfoArray);
        osdItemList.setAdapter((ListAdapter) m_adapter);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        DialogInterface.OnClickListener okClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.69
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                alertDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
            }
        };
        DialogInterface.OnClickListener refreshClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.70
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                alertDialog.dismiss();
                try {
                    ELCamActivity.this.queryHomeAPsFromCamera();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };
        alertDialog.setTitle(getString(R.string.site_survey));
        alertDialog.setButton(getString(R.string.cancel), okClick);
        alertDialog.setButton2(getString(R.string.refresh), refreshClick);
        alertDialog.show();
        osdItemList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.71
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                WifiSiteInfo targetSite = (WifiSiteInfo) sitesInfoArray.get(position);
                alertDialog.dismiss();
                ELCamActivity.this.confirmJoinWithWifiSiteInfo(targetSite);
            }
        });
    }

    class WifiSiteListAdapter extends ArrayAdapter<WifiSiteInfo> {
        public Activity activity;
        public ArrayList<WifiSiteInfo> items;

        public WifiSiteListAdapter(Activity listActivity, int textViewResourceId, ArrayList<WifiSiteInfo> items) {
            super(listActivity, textViewResourceId, items);
            this.items = items;
            this.activity = listActivity;
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                LayoutInflater vi = (LayoutInflater) getContext().getSystemService("layout_inflater");
                v = vi.inflate(R.layout.sitesurveylistcell, (ViewGroup) null);
            }
            WifiSiteInfo siteInfo = this.items.get(position);
            if (siteInfo != null) {
                TextView itemTextView = (TextView) v.findViewById(R.id.textViewSiteItem);
                ImageView itemLocked = (ImageView) v.findViewById(R.id.imageViewSiteLocked);
                ImageView itemSignal = (ImageView) v.findViewById(R.id.imageViewSignal);
                if (itemTextView != null) {
                    itemTextView.setText(siteInfo.sSSID);
                }
                if (itemLocked != null) {
                    if (siteInfo.sAuthMode.equalsIgnoreCase("NONE") || siteInfo.sAuthMode.equalsIgnoreCase("OPEN")) {
                        itemLocked.setVisibility(4);
                    } else {
                        itemLocked.setVisibility(0);
                    }
                }
                if (itemSignal != null) {
                    int nSignal = Integer.valueOf(siteInfo.sSignal).intValue();
                    if (nSignal >= 75) {
                        itemSignal.setImageResource(R.drawable.signal_1);
                    } else if (nSignal >= 50) {
                        itemSignal.setImageResource(R.drawable.signal_2);
                    } else if (nSignal >= 25) {
                        itemSignal.setImageResource(R.drawable.signal_3);
                    } else if (nSignal >= 0) {
                        itemSignal.setImageResource(R.drawable.signal_4);
                    }
                }
            }
            return v;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmJoinWithWifiSiteInfo(final WifiSiteInfo theTargetSite) {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.joinsitedialog, (ViewGroup) findViewById(R.id.joinSiteLayout));
        TextView textViewSSID = (TextView) layout.findViewById(R.id.textViewSSID);
        TextView textViewSignal = (TextView) layout.findViewById(R.id.textViewSignal);
        TextView textViewSecurity = (TextView) layout.findViewById(R.id.textViewSecurity);
        final EditText editTextPassword = (EditText) layout.findViewById(R.id.editTextPassword);
        final RadioButton radioButtonOpen = (RadioButton) layout.findViewById(R.id.radioOpen);
        CheckBox checkBoxShowPassword = (CheckBox) layout.findViewById(R.id.checkBoxShowPassword);
        LinearLayout layoutPassword = (LinearLayout) layout.findViewById(R.id.layoutPassword);
        LinearLayout layoutShowPassword = (LinearLayout) layout.findViewById(R.id.layoutShowPassword);
        LinearLayout layoutAuthMode = (LinearLayout) layout.findViewById(R.id.layoutAuthType);
        textViewSSID.setText(theTargetSite.sSSID);
        textViewSignal.setText(String.valueOf(theTargetSite.sSignal) + "%");
        textViewSecurity.setText(theTargetSite.sEncrypType);
        checkBoxShowPassword.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.72
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    editTextPassword.setInputType(1);
                } else {
                    editTextPassword.setInputType(129);
                }
            }
        });
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        DialogInterface.OnClickListener cancelClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.73
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                alertDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
            }
        };
        DialogInterface.OnClickListener submitClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.74
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                String encryptTypeString;
                String authModeString;
                String encodedString;
                String inputedPassword = editTextPassword.getText().toString();
                if (!theTargetSite.sAuthMode.equalsIgnoreCase("OPEN") && !theTargetSite.sAuthMode.equalsIgnoreCase("NONE") && inputedPassword.length() == 0) {
                    AlertDialog.Builder builder2 = new AlertDialog.Builder(ELCamActivity.this);
                    builder2.setTitle(ELCamActivity.this.getString(R.string.input_password));
                    builder2.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.74.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int which2) {
                            try {
                                ELCamActivity.this.queryHomeAPsFromCamera();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                    });
                    AlertDialog alert = builder2.create();
                    alert.show();
                    return;
                }
                if (theTargetSite.sAuthMode.equalsIgnoreCase("NONE") || theTargetSite.sAuthMode.equalsIgnoreCase("OPEN")) {
                    inputedPassword = "NONE";
                }
                if (theTargetSite.sEncrypType.contains("AES")) {
                    encryptTypeString = "AES";
                } else if (theTargetSite.sEncrypType.contains("TKIP")) {
                    encryptTypeString = "TKIP";
                } else if (theTargetSite.sEncrypType.contains("WEP")) {
                    encryptTypeString = "WEP";
                } else if (theTargetSite.sEncrypType.contains("NONE")) {
                    encryptTypeString = "NONE";
                } else {
                    encryptTypeString = theTargetSite.sEncrypType;
                }
                String keyTypeString = null;
                if (theTargetSite.sAuthMode.contains("WPAPSKWPA2PSK") || theTargetSite.sAuthMode.contains("WPA2PSK")) {
                    authModeString = "WPA2PSK";
                } else if (theTargetSite.sAuthMode.contains("WPA1PSK")) {
                    authModeString = "WPA1PSK";
                } else if (theTargetSite.sAuthMode.contains("WPAPSK")) {
                    authModeString = "WPAPSK";
                } else if (theTargetSite.sAuthMode.contains("WPANONE")) {
                    authModeString = "WPANONE";
                } else if (theTargetSite.sAuthMode.contains("WEPAUTO")) {
                    authModeString = "WEPAUTO";
                } else if (theTargetSite.sAuthMode.contains("WEP")) {
                    authModeString = "WEP";
                } else if (theTargetSite.sAuthMode.contains("SHARED")) {
                    authModeString = "SHARED";
                } else if (theTargetSite.sAuthMode.contains("OPEN")) {
                    authModeString = "OPEN";
                } else if (theTargetSite.sAuthMode.contains("NONE")) {
                    authModeString = "NONE";
                } else if (theTargetSite.sAuthMode.contains("WPA1PSKWPA2PSK")) {
                    authModeString = "WPA2PSK";
                } else {
                    authModeString = theTargetSite.sAuthMode;
                }
                if (theTargetSite.sAuthMode.contains("WEPAUTO") || theTargetSite.sAuthMode.contains("WEP")) {
                    if (radioButtonOpen.isChecked()) {
                        authModeString = "OPEN";
                    } else {
                        authModeString = "SHARED";
                    }
                    if (inputedPassword.length() == 5 || inputedPassword.length() == 13) {
                        keyTypeString = "&WiFi_Infra.Key1Type=1";
                    } else if (inputedPassword.length() == 10 || inputedPassword.length() == 26) {
                        keyTypeString = "&WiFi_Infra.Key1Type=0";
                    } else {
                        AlertDialog.Builder builder3 = new AlertDialog.Builder(ELCamActivity.this);
                        builder3.setTitle("Incorrect password length.");
                        builder3.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.74.2
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog2, int which2) {
                                try {
                                    ELCamActivity.this.queryHomeAPsFromCamera();
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                        AlertDialog alert2 = builder3.create();
                        alert2.show();
                        return;
                    }
                    encryptTypeString = "WEP";
                }
                if ((theTargetSite.sAuthMode.contains("WPAPSKWPA2PSK") || theTargetSite.sAuthMode.contains("WPA2PSK") || theTargetSite.sAuthMode.contains("WPA1PSK") || theTargetSite.sAuthMode.contains("WPAPSK") || theTargetSite.sAuthMode.contains("WPANONE")) && (inputedPassword.length() < 8 || inputedPassword.length() > 63)) {
                    AlertDialog.Builder builder4 = new AlertDialog.Builder(ELCamActivity.this);
                    builder4.setTitle("Incorrect password length.");
                    builder4.setNegativeButton(ELCamActivity.this.getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.74.3
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int which2) {
                            try {
                                ELCamActivity.this.queryHomeAPsFromCamera();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                    });
                    AlertDialog alert3 = builder4.create();
                    alert3.show();
                    return;
                }
                String str = theTargetSite.sSSID;
                try {
                    encodedString = URLEncoder.encode(theTargetSite.sSSID, "utf-8");
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                    encodedString = theTargetSite.sSSID;
                }
                String commandString = "http://" + ELCamActivity.this.m_IPString + "/param.cgi?action=update&WiFi_Infra.SSID=" + encodedString + "&WiFi_Infra.WPAPSK=" + inputedPassword + "&WiFi_Infra.Key1Str=" + inputedPassword + "&WiFi_Infra.AuthMode=" + authModeString + "&WiFi_Infra.EncrypType=" + encryptTypeString;
                if (keyTypeString != null) {
                    commandString = String.valueOf(commandString) + keyTypeString;
                }
                Log.i("ELCamActivity", "Join Home AP Command:" + commandString);
                ArrayList<String> extraHeaderFields = null;
                ArrayList<String> extraHeaderValues = null;
                if (ELCamActivity.this.m_httpAuthorizationString != null) {
                    extraHeaderFields = new ArrayList<>();
                    extraHeaderValues = new ArrayList<>();
                    extraHeaderFields.add("Authorization");
                    extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                }
                ELCamActivity.this.startHttpGet(commandString, true, "Setting to Camera...", ELCamActivity.this.getString(R.string.please_wait), extraHeaderFields, extraHeaderValues);
                alertDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
                DialogInterface.OnClickListener okClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.74.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog2, int which2) throws SQLException {
                        dialog2.dismiss();
                        DBforCameraList dbHelper = new DBforCameraList(ELCamActivity.this);
                        ArrayList<BaseCameraObj> channels = dbHelper.getAllCameraObjsFromDB();
                        for (int i = 0; i < channels.size(); i++) {
                            BaseCameraObj targetCamera = channels.get(i);
                            if (targetCamera.sUID.equals(ELCamActivity.this.currentP2PUIDString)) {
                                dbHelper.delete(targetCamera.sUniqueID);
                            }
                        }
                        dbHelper.create(ELCamActivity.this.currentP2PUIDString, ELCamActivity.this.currentWPAPSK, ELCamActivity.this.defaultCameraName, new StringBuilder(String.valueOf(ELCamActivity.this.currentImageProfile)).toString(), "N");
                        dbHelper.closeDB();
                    }
                };
                AlertDialog.Builder builder5 = new AlertDialog.Builder(ELCamActivity.this);
                builder5.setTitle(ELCamActivity.this.getString(R.string.registered_AP_switch_link));
                builder5.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), okClick);
                AlertDialog alert4 = builder5.create();
                alert4.show();
            }
        };
        alertDialog.setTitle(getString(R.string.join_wifi));
        if (theTargetSite.sAuthMode.equalsIgnoreCase("NONE") || theTargetSite.sAuthMode.equalsIgnoreCase("OPEN")) {
            alertDialog.setTitle(getString(R.string.join_wifi));
            layoutPassword.setVisibility(8);
            layoutShowPassword.setVisibility(8);
            layoutAuthMode.setVisibility(8);
        } else if (theTargetSite.sAuthMode.equalsIgnoreCase("WEPAUTO") || theTargetSite.sAuthMode.equalsIgnoreCase("WEP")) {
            layoutAuthMode.setVisibility(0);
        } else {
            layoutAuthMode.setVisibility(8);
        }
        alertDialog.setButton(getString(R.string.button_cancel), cancelClick);
        alertDialog.setButton2(getString(R.string.join), submitClick);
        alertDialog.show();
    }

    private String getItemValueOfKey(String keyString, String[] sourceItemsArray) {
        for (String tmpString : sourceItemsArray) {
            if (tmpString.startsWith(String.valueOf(keyString) + "=")) {
                String[] keyAndValueArray = tmpString.split("=");
                if (keyAndValueArray.length == 2) {
                    return keyAndValueArray[1];
                }
                return null;
            }
        }
        return null;
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity
    public void didFailWithGetRequest(String requestString) {
        if (requestString.contains("action=update") || requestString.contains("action=restart")) {
            if (requestString.contains("action=update&Sub0.Enc.FrameRate=")) {
                startHttpGet("http://" + this.m_IPString + CommBaseActivity.COMMAND_COMFIRM, true, getString(R.string.please_wait), getString(R.string.change_framerate), null, null);
            }
            if (requestString.contains("action=restart_codec")) {
                this.cameraView.setImageSourceProfile(currentFrameRatePair.get(0).intValue(), currentFrameRatePair.get(1).intValue());
                Toast.makeText(this, String.valueOf(getString(R.string.framerate_change_to)) + currentFrameRatePair.get(1), 1).show();
                for (int i = 0; i < this.availableImageProfileArray.size(); i++) {
                    this.imageProfileFPSArray.remove(i);
                    this.imageProfileFPSArray.add(i, currentFrameRatePair.get(1));
                }
            }
        }
        if (this.m_SourceType == 1 && requestString.contains("action=update&Motion.M0")) {
            startHttpGet(this.command2, false, null, null, null, null);
        }
        if (requestString != null && requestString.contains("action=list") && this.m_SourceType != 1) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage(getString(R.string.can_not_connect_camera_check_wifi));
            builder.setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
            builder.show();
        }
    }

    private void launchtemperatureIntervalDialog() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.temperature_setting_dialog, (ViewGroup) findViewById(R.id.layout_root));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog temperatureIntervalDialog = builder.create();
        SeekBar maxSeekBar = (SeekBar) layout.findViewById(R.id.SeekBarMax);
        SeekBar minSeekBar = (SeekBar) layout.findViewById(R.id.SeekBarMin);
        maxSeekBar.setMax(5);
        minSeekBar.setMax(5);
        Button tempertureOkBtn = (Button) layout.findViewById(R.id.btn_tempertureOK);
        tempertureOkBtn.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.75
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                temperatureIntervalDialog.dismiss();
            }
        });
        temperatureIntervalDialog.show();
    }

    public void launchTimeIntervalDialog() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.time_interval_dialog, (ViewGroup) findViewById(R.id.layout_root));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog timeIntervalDialog = builder.create();
        timeIntervalDialog.setCanceledOnTouchOutside(false);
        Button btn_MotionDetection = (Button) layout.findViewById(R.id.btn_MotionDetection);
        Button btn_TemperatureDetection = (Button) layout.findViewById(R.id.btn_TemperatureDetection);
        Button btn_VolumDetection = (Button) layout.findViewById(R.id.btn_VolumDetection);
        if (hasTemperature) {
            btn_TemperatureDetection.setVisibility(0);
        } else {
            btn_TemperatureDetection.setVisibility(8);
        }
        btn_MotionDetection.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.76
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                timeIntervalDialog.dismiss();
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_MotionQ, true, null, ELCamActivity.this.getString(R.string.querying_), null, null);
            }
        });
        btn_TemperatureDetection.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.77
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                timeIntervalDialog.dismiss();
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_TempQ, true, null, ELCamActivity.this.getString(R.string.querying_), null, null);
            }
        });
        btn_VolumDetection.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.78
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                timeIntervalDialog.dismiss();
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.r_VolumQ, true, null, ELCamActivity.this.getString(R.string.querying_), null, null);
            }
        });
        timeIntervalDialog.setTitle(getString(R.string.timeInterval));
        timeIntervalDialog.setButton(-2, getString(R.string.button_cancel), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.79
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                timeIntervalDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
            }
        });
        timeIntervalDialog.show();
    }

    private void launchMotionTimeInterval(int duration, int sensitivity) {
        Rect displayRectangle = new Rect();
        Window window = getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.time_interval_motion_dialog, (ViewGroup) null);
        layout.setMinimumWidth((int) (displayRectangle.width() * 0.9f));
        layout.setMinimumHeight((int) (displayRectangle.height() * 0.8f));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog motionTimeIntervalDialog = builder.create();
        motionTimeIntervalDialog.setCanceledOnTouchOutside(false);
        final TextView tv = (TextView) layout.findViewById(R.id.tv_motionDuration);
        tv.setText(new StringBuilder().append(duration).toString());
        SeekBar skBar = (SeekBar) layout.findViewById(R.id.seekBar_motion);
        skBar.setProgress(duration - 3);
        skBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.80
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tv.setText(Integer.toString(progress + 3));
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        RadioGroup Motion_Group = (RadioGroup) layout.findViewById(R.id.rb_motion_sensitive_group);
        if (sensitivity == 2) {
            Motion_Group.check(R.id.rb_motion_sen_high);
            motion_sensitivity = 2;
        } else if (sensitivity == 1) {
            Motion_Group.check(R.id.rb_motion_sen_medium);
            motion_sensitivity = 1;
        } else {
            Motion_Group.check(R.id.rb_motion_sen_low);
            motion_sensitivity = 0;
        }
        Motion_Group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.81
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rb_motion_sen_low) {
                    ELCamActivity.motion_sensitivity = 0;
                } else if (checkedId == R.id.rb_motion_sen_medium) {
                    ELCamActivity.motion_sensitivity = 1;
                } else if (checkedId == R.id.rb_motion_sen_high) {
                    ELCamActivity.motion_sensitivity = 2;
                }
            }
        });
        motionTimeIntervalDialog.setButton(-2, getString(R.string.button_cancel), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.82
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                motionTimeIntervalDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
            }
        });
        motionTimeIntervalDialog.setButton(-1, getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.83
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.SET_DURATION_OF_MOTION + tv.getText().toString() + "&Motion.Sensitivity=" + ELCamActivity.motion_sensitivity, true, ELCamActivity.this.getString(R.string.please_wait), ELCamActivity.this.getString(R.string.setting), null, null);
                ELCamActivity.this.showSettingDialogs();
            }
        });
        motionTimeIntervalDialog.show();
    }

    private void launchVolumeTimeInterval(int duration, int threshold) {
        int rTag;
        Rect displayRectangle = new Rect();
        Window window = getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.time_interval_volume_dialog, (ViewGroup) null);
        layout.setMinimumWidth((int) (displayRectangle.width() * 0.9f));
        layout.setMinimumHeight((int) (displayRectangle.height() * 0.9f));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog volumeTimeIntervalDialog = builder.create();
        volumeTimeIntervalDialog.setCanceledOnTouchOutside(false);
        final TextView tv = (TextView) layout.findViewById(R.id.tv_volumeDuration);
        tv.setText(new StringBuilder().append(duration).toString());
        SeekBar skBar = (SeekBar) layout.findViewById(R.id.seekBar_volume);
        skBar.setProgress(duration - 3);
        skBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.84
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tv.setText(Integer.toString(progress + 3));
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        final SeekBar skBarThreshold = (SeekBar) layout.findViewById(R.id.seekBarVDT);
        final ProgressBar volumeProgressInDialog = (ProgressBar) layout.findViewById(R.id.progressBarVDT);
        if (this.cVolMax > 0 && this.cVolMin > 0 && this.cVolMax > this.cVolMin) {
            int rVol = this.cVolMax - this.cVolMin;
            if (threshold < this.cVolMin) {
                rTag = 0;
            } else if (threshold > this.cVolMax) {
                rTag = this.cVolMax;
            } else {
                rTag = threshold - this.cVolMin;
            }
            volumeProgressInDialog.setMax(rVol);
            skBarThreshold.setMax(rVol);
            skBarThreshold.setProgress(rTag);
        } else {
            volumeProgressInDialog.setMax(91);
            skBarThreshold.setMax(91);
            skBarThreshold.setProgress(91 - threshold);
        }
        final Runnable gettingVolumeRunnableInDialog = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.85
            @Override // java.lang.Runnable
            public void run() {
                int sVol;
                int vol = (int) ELCamActivity.this.getVolume();
                if (ELCamActivity.this.cVolMax > 0 && ELCamActivity.this.cVolMin > 0 && ELCamActivity.this.cVolMax > ELCamActivity.this.cVolMin) {
                    if (vol >= ELCamActivity.this.cVolMin) {
                        if (vol > ELCamActivity.this.cVolMax) {
                            sVol = ELCamActivity.this.cVolMax;
                        } else {
                            sVol = vol - ELCamActivity.this.cVolMin;
                        }
                    } else {
                        sVol = 0;
                    }
                } else {
                    sVol = 91 - vol;
                }
                volumeProgressInDialog.setProgress(sVol);
                ELCamActivity.this.handler.postDelayed(this, 300L);
            }
        };
        this.handler.postDelayed(gettingVolumeRunnableInDialog, 500L);
        skBarThreshold.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.86
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (ELCamActivity.this.cVolMax > 0 && ELCamActivity.this.cVolMin > 0 && ELCamActivity.this.cVolMax > ELCamActivity.this.cVolMin) {
                    skBarThreshold.setProgress(progress);
                } else if (progress == 0) {
                    skBarThreshold.setProgress(1);
                } else if (progress == 91) {
                    skBarThreshold.setProgress(90);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        volumeTimeIntervalDialog.setButton(-2, getString(R.string.button_cancel), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.87
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                volumeTimeIntervalDialog.dismiss();
                ELCamActivity.this.handler.removeCallbacks(gettingVolumeRunnableInDialog);
                ELCamActivity.this.showSettingDialogs();
            }
        });
        volumeTimeIntervalDialog.setButton(-1, getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.88
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                int thresholdValue;
                String enable = "&VolumeDetection.Enabled=1";
                ELCamActivity.this.handler.removeCallbacks(gettingVolumeRunnableInDialog);
                skBarThreshold.getProgress();
                if (ELCamActivity.this.cVolMax > 0 && ELCamActivity.this.cVolMin > 0 && ELCamActivity.this.cVolMax > ELCamActivity.this.cVolMin) {
                    thresholdValue = skBarThreshold.getProgress() + ELCamActivity.this.cVolMin;
                    if (thresholdValue >= ELCamActivity.this.cVolMax) {
                        enable = "&VolumeDetection.Enabled=0";
                    }
                } else {
                    thresholdValue = 91 - skBarThreshold.getProgress();
                }
                String comandSring = "/param.cgi?action=update&VolumeDetection.Threshold=" + thresholdValue + "&VolumeDetection.TriggeredDuration=" + tv.getText().toString() + enable;
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + comandSring, true, ELCamActivity.this.getString(R.string.please_wait), ELCamActivity.this.getString(R.string.setting), null, null);
                ELCamActivity.this.setVolumeNotiNumberUI(thresholdValue);
                ELCamActivity.this.showSettingDialogs();
            }
        });
        volumeTimeIntervalDialog.show();
    }

    private void launchTemperatureTimeInterval(int tempDuration, int tempThresholdHi, int tempThresholdLow) {
        Rect displayRectangle = new Rect();
        Window window = getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.time_interval_temperature_dialog, (ViewGroup) null);
        layout.setMinimumWidth((int) (displayRectangle.width() * 0.9f));
        layout.setMinimumHeight((int) (displayRectangle.height() * 0.9f));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog volumeTimeIntervalDialog = builder.create();
        final TextView tv = (TextView) layout.findViewById(R.id.tv_tempDuration);
        tv.setText(new StringBuilder().append(tempDuration).toString());
        SeekBar skBar = (SeekBar) layout.findViewById(R.id.seekBar_temp);
        skBar.setProgress(tempDuration - 3);
        skBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.89
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tv.setText(Integer.toString(progress + 3));
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        final TextView tv_max = (TextView) layout.findViewById(R.id.tv_maxTemp);
        tv_max.setText(new StringBuilder().append(tempThresholdHi).toString());
        SeekBar skBarThresholdHi = (SeekBar) layout.findViewById(R.id.seekBar2);
        Log.v("", "tempThresholdHi:" + tempThresholdHi + " theSeekBarThresholdHiMinValue:26");
        skBarThresholdHi.setProgress(tempThresholdHi - 26);
        skBarThresholdHi.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.90
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tv_max.setText(Integer.toString(progress + 26));
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        final TextView tv_min = (TextView) layout.findViewById(R.id.tv_minTemp);
        tv_min.setText(new StringBuilder().append(tempThresholdLow).toString());
        SeekBar skBarThresholdLow = (SeekBar) layout.findViewById(R.id.seekBar1);
        skBarThresholdLow.setProgress(tempThresholdLow + 10);
        skBarThresholdLow.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.91
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tv_min.setText(Integer.toString(progress - 10));
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        RangeSeekBar<Integer> roomT_range = new RangeSeekBar<>(0, 50, this.context);
        roomT_range.setSelectedMinValue(Integer.valueOf(tempThresholdLow + 10));
        roomT_range.setSelectedMaxValue(Integer.valueOf(tempThresholdHi + 10));
        roomT_range.setOnRangeSeekBarChangeListener(new RangeSeekBar.OnRangeSeekBarChangeListener<Integer>() { // from class: com.es.nuk.ibabyview.ELCamActivity.92
            @Override // com.es.nuk.ibabyview.RangeSeekBar.OnRangeSeekBarChangeListener
            public /* bridge */ /* synthetic */ void onRangeSeekBarValuesChanged(RangeSeekBar rangeSeekBar, Integer num, Integer num2) {
                onRangeSeekBarValuesChanged2((RangeSeekBar<?>) rangeSeekBar, num, num2);
            }

            /* renamed from: onRangeSeekBarValuesChanged, reason: avoid collision after fix types in other method */
            public void onRangeSeekBarValuesChanged2(RangeSeekBar<?> bar, Integer minValue, Integer maxValue) {
                String rMin;
                String rMax;
                if (minValue.intValue() >= 10) {
                    rMin = Integer.toString(minValue.intValue() - 10);
                } else {
                    rMin = "-" + Integer.toString(10 - minValue.intValue());
                }
                if (maxValue.intValue() >= 10) {
                    rMax = Integer.toString(maxValue.intValue() - 10);
                } else {
                    rMax = "-" + Integer.toString(10 - maxValue.intValue());
                }
                tv_min.setText(rMin);
                tv_max.setText(rMax);
            }
        });
        LinearLayout layout_range = (LinearLayout) layout.findViewById(R.id.seekBarT);
        layout_range.removeAllViews();
        layout_range.addView(roomT_range);
        volumeTimeIntervalDialog.setButton(-2, getString(R.string.button_cancel), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.93
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                volumeTimeIntervalDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
            }
        });
        volumeTimeIntervalDialog.setButton(-1, getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.94
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                String comandSring = "/param.cgi?action=update&TemperatureDetection.ThresholdHi=" + tv_max.getText().toString() + "&TemperatureDetection.ThresholdLow=" + tv_min.getText().toString() + "&TemperatureDetection.TriggeredDuration=" + tv.getText().toString();
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + comandSring, true, ELCamActivity.this.getString(R.string.please_wait), ELCamActivity.this.getString(R.string.setting), null, null);
                ELCamActivity.this.showSettingDialogs();
            }
        });
        volumeTimeIntervalDialog.show();
    }

    private void frameRateOptionDialog() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.video_setting_dialog, (ViewGroup) findViewById(R.id.layout_root));
        final Spinner spinner_fps_options = (Spinner) layout.findViewById(R.id.spinnerImageSourceProfile);
        TextView view_fps = (TextView) layout.findViewById(R.id.textView1);
        view_fps.setText("Current Framerate");
        Log.i("currentMode", String.valueOf(this.currentImageProfile));
        String[] spinnerFpsDropdownOption = {"15 fps", "25 fps"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinnerFpsDropdownOption);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner_fps_options.setAdapter((SpinnerAdapter) adapter);
        if (currentFrameRatePair.size() != 0) {
            currentFrameRatePair.clear();
        }
        for (int i = 0; i < this.availableImageProfileArray.size(); i++) {
            if (this.availableImageProfileArray.get(i).intValue() == this.currentImageProfile) {
                currentFrameRatePair.add(this.availableImageProfileArray.get(i));
                if (this.imageProfileFPSArray.get(i).intValue() == 15) {
                    spinner_fps_options.setSelection(0);
                }
                if (this.imageProfileFPSArray.get(i).intValue() == 25) {
                    spinner_fps_options.setSelection(1);
                }
            }
        }
        new AlertDialog.Builder(this).setView(layout).setPositiveButton(getString(R.string.button_ok), new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.95
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (spinner_fps_options.getSelectedItemPosition() == 0) {
                    ELCamActivity.currentFrameRatePair.add(15);
                    ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_FPS15, true, ELCamActivity.this.getString(R.string.please_wait), ELCamActivity.this.getString(R.string.setting), null, null);
                } else if (spinner_fps_options.getSelectedItemPosition() == 1) {
                    ELCamActivity.currentFrameRatePair.add(25);
                    ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + CommBaseActivity.COMMAND_FPS25, true, ELCamActivity.this.getString(R.string.please_wait), ELCamActivity.this.getString(R.string.setting), null, null);
                }
            }
        }).setNegativeButton(getString(R.string.button_cancel), (DialogInterface.OnClickListener) null).show();
    }

    private void launchVideoSettingDialog() {
        String resultString;
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.video_setting_dialog, (ViewGroup) findViewById(R.id.layout_root));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        ArrayList<String> profilesArray = new ArrayList<>();
        int nSelectedIndex = 0;
        for (int i = 0; i < this.availableImageProfileArray.size(); i++) {
            int tmpType = this.availableImageProfileArray.get(i).intValue();
            switch (tmpType) {
                case 0:
                    resultString = "MPEG4 QVGA";
                    break;
                case 1:
                    resultString = "MPEG4 VGA";
                    break;
                case 2:
                    resultString = "H264 QVGA";
                    break;
                case 3:
                    resultString = "H264 VGA";
                    break;
                default:
                    resultString = "Unknown";
                    break;
            }
            if (tmpType == this.currentImageProfile) {
                nSelectedIndex = i;
            }
            profilesArray.add(resultString);
        }
        final Spinner videoProfileSpinner = (Spinner) layout.findViewById(R.id.spinnerImageSourceProfile);
        ArrayAdapter<String> videoProfileAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, profilesArray);
        videoProfileAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        videoProfileSpinner.setAdapter((SpinnerAdapter) videoProfileAdapter);
        videoProfileSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.96
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        videoProfileSpinner.setSelection(nSelectedIndex);
        DialogInterface.OnClickListener OKClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.97
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                int newImageProfile = ((Integer) ELCamActivity.this.availableImageProfileArray.get(videoProfileSpinner.getSelectedItemPosition())).intValue();
                if (newImageProfile != ELCamActivity.this.currentImageProfile) {
                    if (ELCamActivity.this.isRecording()) {
                        ELCamActivity.this.recordButtonOnClick(null);
                        Toast.makeText(ELCamActivity.this, "Current Recording is stopped due to Video Profile is changed.", 1).show();
                    }
                    ELCamActivity.this.currentImageProfile = newImageProfile;
                    ELCamActivity.this.setPreferenceString("currentImageProfile", String.valueOf(ELCamActivity.this.currentImageProfile));
                    ELCamActivity.this.cameraView.setImageSourceProfile(ELCamActivity.this.currentImageProfile, ((Integer) ELCamActivity.this.imageProfileFPSArray.get(videoProfileSpinner.getSelectedItemPosition())).intValue());
                }
                alertDialog.dismiss();
            }
        };
        DialogInterface.OnClickListener CancelClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.98
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        };
        alertDialog.setButton(getString(R.string.button_ok), OKClick);
        alertDialog.setButton2(getString(R.string.button_cancel), CancelClick);
        alertDialog.setTitle("");
        alertDialog.show();
    }

    private void launchWifiSettingDialog() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.wifi_setting_dialog, (ViewGroup) findViewById(R.id.layout_root));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        EditText editTextSSID = (EditText) layout.findViewById(R.id.editTextSSID);
        editTextSSID.setText(this.currentSSID);
        DialogInterface.OnClickListener OKClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.99
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        };
        DialogInterface.OnClickListener CancelClick = new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.100
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ELCamActivity.this.showSettingDialogs();
            }
        };
        alertDialog.setButton(getString(R.string.button_ok), OKClick);
        alertDialog.setButton2(getString(R.string.button_cancel), CancelClick);
        alertDialog.setTitle("");
        alertDialog.show();
        View button = alertDialog.getButton(-1);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.101
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                EditText editTextSSID2 = (EditText) alertDialog.findViewById(R.id.editTextSSID);
                EditText editTextNewPassword1 = (EditText) alertDialog.findViewById(R.id.editTextNewPassword1);
                EditText editTextNewPassword2 = (EditText) alertDialog.findViewById(R.id.editTextNewPassword2);
                if (editTextSSID2.getText().toString().length() == 0) {
                    AlertDialog.Builder builder2 = new AlertDialog.Builder(ELCamActivity.this);
                    builder2.setMessage(ELCamActivity.this.getString(R.string.input_ssid));
                    builder2.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
                    builder2.show();
                    return;
                }
                if (editTextNewPassword1.getText().toString().length() == 0 && editTextNewPassword2.getText().toString().length() > 0) {
                    AlertDialog.Builder builder3 = new AlertDialog.Builder(ELCamActivity.this);
                    builder3.setMessage(ELCamActivity.this.getString(R.string.input_new_password));
                    builder3.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
                    builder3.show();
                    return;
                }
                if (editTextNewPassword2.getText().toString().length() == 0 && editTextNewPassword1.getText().toString().length() > 0) {
                    AlertDialog.Builder builder4 = new AlertDialog.Builder(ELCamActivity.this);
                    builder4.setMessage(ELCamActivity.this.getString(R.string.input_confirm_password));
                    builder4.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
                    builder4.show();
                    return;
                }
                if (editTextNewPassword1.getText().toString().length() == 0 && editTextNewPassword2.getText().toString().length() == 0) {
                    AlertDialog.Builder builder5 = new AlertDialog.Builder(ELCamActivity.this);
                    builder5.setMessage(ELCamActivity.this.getString(R.string.input_password));
                    builder5.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
                    builder5.show();
                    return;
                }
                if (editTextNewPassword2.getText().toString().length() > 0 && editTextNewPassword1.getText().toString().length() > 0) {
                    if (!editTextNewPassword1.getText().toString().equals(editTextNewPassword2.getText().toString())) {
                        AlertDialog.Builder builder6 = new AlertDialog.Builder(ELCamActivity.this);
                        builder6.setMessage(ELCamActivity.this.getString(R.string.new_password_not_match_confirm));
                        builder6.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
                        builder6.show();
                        return;
                    }
                    if (editTextNewPassword1.getText().toString().length() != 8) {
                        AlertDialog.Builder builder7 = new AlertDialog.Builder(ELCamActivity.this);
                        builder7.setMessage(ELCamActivity.this.getString(R.string.new_password_length_8char));
                        builder7.setNeutralButton(ELCamActivity.this.getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
                        builder7.show();
                        return;
                    }
                }
                alertDialog.dismiss();
                ELCamActivity.this.showSettingDialogs();
                String newPassword = editTextNewPassword1.getText().toString();
                if (newPassword.length() < 8 || newPassword.length() > 32) {
                    newPassword = null;
                }
                String encodedString = "";
                try {
                    encodedString = URLEncoder.encode(editTextSSID2.getText().toString(), "utf-8");
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                ELCamActivity.this.updateCurrentWifiConfiguration(encodedString.replaceAll("\\+", "%20"), newPassword, ELCamActivity.this.currentWPAPSK);
                DBforCameraList dbHelper = new DBforCameraList(ELCamActivity.this);
                ArrayList<BaseCameraObj> channels = dbHelper.getAllCameraObjsFromDB();
                for (int i = 0; i < channels.size(); i++) {
                    BaseCameraObj targetCamera = channels.get(i);
                    if (targetCamera.sUID.equals(ELCamActivity.this.m_targetUID)) {
                        dbHelper.update(targetCamera.sUniqueID, targetCamera.sUID, newPassword, targetCamera.sDescription, targetCamera.sQuality, targetCamera.sNotification);
                    }
                }
                ELCamActivity.this.finish();
            }
        });
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x00c6  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    void updateCurrentWifiConfiguration(java.lang.String r18, java.lang.String r19, java.lang.String r20) {
        /*
            Method dump skipped, instructions count: 333
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.es.nuk.ibabyview.ELCamActivity.updateCurrentWifiConfiguration(java.lang.String, java.lang.String, java.lang.String):void");
    }

    void addWepConfig() {
        WifiManager wifi = (WifiManager) getSystemService("wifi");
        WifiConfiguration wc = new WifiConfiguration();
        wc.SSID = "\"SSID_NAME\"";
        wc.hiddenSSID = true;
        wc.status = 1;
        wc.priority = 40;
        wc.allowedKeyManagement.set(0);
        wc.allowedProtocols.set(1);
        wc.allowedProtocols.set(0);
        wc.allowedAuthAlgorithms.set(0);
        wc.allowedAuthAlgorithms.set(1);
        wc.allowedPairwiseCiphers.set(2);
        wc.allowedPairwiseCiphers.set(1);
        wc.allowedGroupCiphers.set(0);
        wc.allowedGroupCiphers.set(1);
        wc.wepKeys[0] = "\"aaabbb1234\"";
        wc.wepTxKeyIndex = 0;
        WifiManager wifiManag = (WifiManager) getSystemService("wifi");
        wifiManag.setWifiEnabled(true);
        int res = wifi.addNetwork(wc);
        Log.d("WifiPreference", "add Network returned " + res);
        boolean es = wifi.saveConfiguration();
        Log.d("WifiPreference", "saveConfiguration returned " + es);
        boolean b = wifi.enableNetwork(res, true);
        Log.d("WifiPreference", "enableNetwork returned " + b);
    }

    public void ptzButtonOnClick(View v) {
        if (this.hasPTZ) {
            if (this.showPTZ) {
                this.showPTZ = false;
            } else {
                this.showPTZ = true;
            }
            if (this.showPTZ) {
                this.ptz_sw.setImageResource(R.drawable.ptz_on);
                this.View_PTZ.setVisibility(0);
            } else {
                this.ptz_sw.setImageResource(R.drawable.ptz_off);
                this.View_PTZ.setVisibility(4);
            }
        }
    }

    public void videoButtonOnClick(View v) {
        setShowVedioButtonImageAndValue();
        if (bShowVideo) {
            this.cameraCoverView.setVisibility(4);
            this.fpsTextView.setVisibility(0);
            if (hasTemperature) {
                this.tempIcon.setVisibility(0);
            }
            findViewById(R.id.btn_info).setVisibility(0);
            return;
        }
        this.cameraCoverView.setVisibility(0);
        this.fpsTextView.setVisibility(4);
        this.tempIcon.setVisibility(4);
        findViewById(R.id.btn_info).setVisibility(4);
    }

    private void setShowVedioButtonImageAndValue() {
        ImageButton videoButton = (ImageButton) findViewById(R.id.videoButton);
        if (bShowVideo) {
            bShowVideo = false;
        } else {
            bShowVideo = true;
        }
        if (bShowVideo) {
            videoButton.setImageResource(R.drawable.video_off);
        } else {
            videoButton.setImageResource(R.drawable.video_on);
        }
    }

    public void audioButtonOnClick(View v) throws InterruptedException {
        if (!this.isAudioRecording) {
            this.isAudioRecording = true;
        }
        handleTalkAudioAction();
    }

    private void tryToPlayAudioWithDurationTime(double d) {
    }

    private void playAudioFromCamera() {
        RunAudioThreads();
    }

    void RunAudioThreads() {
        this.mStopAudioThreads = false;
        this.mSampleThread = new Thread(this.mSamples);
        this.mSampleThread.start();
    }

    void StopAudioThreads() throws InterruptedException {
        this.mStopAudioThreads = true;
        try {
            this.mSampleThread.join();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTalkAudioAction() throws InterruptedException {
        if (this.shouldPlayAudio) {
            this.shouldPlayAudio = false;
        } else {
            this.shouldPlayAudio = true;
        }
        if (this.isAudioRecording) {
            this.isAudioRecording = false;
        } else {
            this.isAudioRecording = true;
        }
        updateAudioButtonImage();
        updateTalkButtonImage();
        if (this.shouldPlayAudio) {
            if (canplayAudio()) {
                playAudioFromCamera();
            } else {
                tryToPlayAudioWithDurationTime(0.1d);
            }
        } else {
            StopAudioThreads();
        }
        if (this.m_SourceType != 1) {
            if (this.isAudioRecording) {
                if (this.m_httpAuthorizationString != null) {
                    ArrayList<String> extraHeaderFields = new ArrayList<>();
                    ArrayList<String> extraHeaderValues = new ArrayList<>();
                    extraHeaderFields.add("Authorization");
                    extraHeaderValues.add(this.m_httpAuthorizationString);
                }
                Runnable theRunnable = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.102
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            if (ELCamActivity.this.m_SourceType == 1) {
                                ELCamActivity.this.m_DP2PInstance.avTalkStart(30L);
                                ELCamActivity.this.p2pTalkProcess();
                            } else {
                                ELCamActivity.this.talkProcess();
                            }
                        } catch (Throwable t) {
                            Log.e("Voice Rcording", t.getMessage());
                        }
                    }
                };
                Thread thread = new Thread(null, theRunnable, "MagentoBackground");
                thread.start();
                return;
            }
            if (this.m_SourceType == 1) {
                this.m_DP2PInstance.avTalkStop();
            }
        }
    }

    private void updateAudioButtonImage() {
        ImageButton audioButton = (ImageButton) findViewById(R.id.audioButton);
        if (this.shouldPlayAudio) {
            audioButton.setImageResource(R.drawable.audio_zz);
        } else {
            audioButton.setImageResource(R.drawable.audio_on);
        }
    }

    private void updateTalkButtonImage() {
        ImageButton talkButton = (ImageButton) findViewById(R.id.talkButton);
        if (this.isAudioRecording) {
            talkButton.setImageResource(R.drawable.talk_off);
        } else {
            talkButton.setImageResource(R.drawable.talk_on);
        }
    }

    private boolean canplayAudio() {
        return isAudioAvailalbe();
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onLowMemory() {
        Log.i("onLowMemory", "onLowMemory");
    }

    public void onMicrophoneClick(View v) {
        querySpkVolumeValue();
    }

    private void launchMicroPhoneVolumeDialog() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.volumdialog, (ViewGroup) findViewById(R.id.volumLayout));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        ImageView headImage = (ImageView) layout.findViewById(R.id.Volum_head_Image);
        headImage.setImageResource(R.drawable.volumbtn);
        alertDialog.show();
        SeekBar d_volumSeekBar = (SeekBar) layout.findViewById(R.id.volumSeekBar);
        this.volumSeekBar = d_volumSeekBar;
        Button volumOkBtn = (Button) layout.findViewById(R.id.volumOkBtn);
        d_volumSeekBar.setMax(10);
        d_volumSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.103
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                ArrayList<String> extraHeaderFields = null;
                ArrayList<String> extraHeaderValues = null;
                if (ELCamActivity.this.m_httpAuthorizationString != null) {
                    extraHeaderFields = new ArrayList<>();
                    extraHeaderValues = new ArrayList<>();
                    extraHeaderFields.add("Authorization");
                    extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                }
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/param.cgi?action=update&AudioVolume.Mic=" + String.valueOf(seekBar.getProgress()), false, null, null, extraHeaderFields, extraHeaderValues);
            }
        });
        volumOkBtn.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.104
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ELCamActivity.this.volumSeekBar = null;
                alertDialog.dismiss();
            }
        });
    }

    public void volumBtnOnClick(View v) {
        queryMicVolumeValue();
    }

    private void launchSpeakerVolumeDialog() {
        LayoutInflater inflater = (LayoutInflater) getSystemService("layout_inflater");
        View layout = inflater.inflate(R.layout.volumdialog, (ViewGroup) findViewById(R.id.volumLayout));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(layout);
        final AlertDialog alertDialog = builder.create();
        alertDialog.setCanceledOnTouchOutside(false);
        ImageView headImage = (ImageView) layout.findViewById(R.id.Volum_head_Image);
        headImage.setImageResource(R.drawable.microphone);
        alertDialog.show();
        final SeekBar d_volumSeekBar = (SeekBar) layout.findViewById(R.id.volumSeekBar);
        this.speakerVolumSeekBar = d_volumSeekBar;
        Button volumOkBtn = (Button) layout.findViewById(R.id.volumOkBtn);
        d_volumSeekBar.setMax(10);
        d_volumSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.105
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                ArrayList<String> extraHeaderFields = null;
                ArrayList<String> extraHeaderValues = null;
                if (ELCamActivity.this.m_httpAuthorizationString != null) {
                    extraHeaderFields = new ArrayList<>();
                    extraHeaderValues = new ArrayList<>();
                    extraHeaderFields.add("Authorization");
                    extraHeaderValues.add(ELCamActivity.this.m_httpAuthorizationString);
                }
                ELCamActivity.this.startHttpGet("http://" + ELCamActivity.this.m_IPString + "/param.cgi?action=update&AudioVolume.Spk=" + String.valueOf(d_volumSeekBar.getProgress()), false, null, null, extraHeaderFields, extraHeaderValues);
            }
        });
        volumOkBtn.setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ELCamActivity.106
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ELCamActivity.this.volumSeekBar = null;
                alertDialog.dismiss();
            }
        });
    }

    public void talkButtonOnClick(View v) throws InterruptedException {
        if (!this.isAudioRecording && !this.shouldPlayAudio) {
            this.shouldPlayAudio = true;
        }
        handleTalkAudioAction();
    }

    public void p2pTalkProcess() throws IllegalStateException, IOException {
        int bufferSize = AudioRecord.getMinBufferSize(22050, 2, 2) * 4;
        byte[] buffer = new byte[bufferSize];
        AudioRecord audioRecord = new AudioRecord(0, 22050, 2, 2, bufferSize);
        audioRecord.startRecording();
        while (true) {
            int len = audioRecord.read(buffer, 0, bufferSize);
            if (len == -1 || !this.isAudioRecording) {
                break;
            }
            byte[] pcmBuffer = new byte[256];
            int pcmStartIndex = 0;
            while (pcmStartIndex < len && this.isAudioRecording) {
                int targetLength = 256;
                if (pcmStartIndex + 256 > len) {
                    targetLength = len - pcmStartIndex;
                }
                byte[] adpcmBuffer = new byte[targetLength / 4];
                System.arraycopy(buffer, pcmStartIndex, pcmBuffer, 0, targetLength);
                this.cameraView.pcmToAdpcmConvert(pcmBuffer, targetLength, adpcmBuffer);
                this.m_DP2PInstance.sendAudioToTalkSession(adpcmBuffer);
                pcmStartIndex += targetLength;
            }
        }
        audioRecord.stop();
        audioRecord.release();
        this.isAudioRecording = false;
    }

    public void talkProcess() throws IllegalStateException, IOException {
        byte[] after = ("\r\n-----------------------------7db1c523809b2--\r\n").getBytes("UTF-8");
        StringBuilder before = new StringBuilder();
        Socket socket = new Socket(this.m_IPString, this.m_ServPort);
        OutputStream out = socket.getOutputStream();
        AudioTrack.getNativeOutputSampleRate(1);
        int bufferSize = AudioRecord.getMinBufferSize(44100, 3, 2) * 4;
        byte[] buffer = new byte[bufferSize];
        AudioRecord audioRecord = new AudioRecord(0, 44100, 3, 2, bufferSize);
        audioRecord.startRecording();
        before.append("POST /audio.upload?format=g711 HTTP/1.1\r\n");
        before.append("Host: " + this.m_IPString + ":" + this.m_ServPort + "\r\n");
        before.append("Keep-Alive: 115\r\n");
        before.append("Connection: keep-alive\r\n");
        before.append("Referer: http://" + this.m_IPString + "/upload.html\r\n");
        before.append("Content-Type: multipart/form-data; boundary=---------------------------7db1c523809b2\r\n");
        before.append("\r\n");
        before.append("-----------------------------7db1c523809b2\r\n");
        before.append("Content-Disposition: form-data; name=\"file\"; filename=\"test.pcm\"\r\n");
        before.append("Content-Type: application/octet-stream\r\n");
        before.append("\r\n");
        out.write(before.toString().getBytes("UTF-8"));
        while (true) {
            int len = audioRecord.read(buffer, 0, bufferSize);
            if (len == -1 || !this.isAudioRecording) {
                break;
            } else {
                out.write(buffer, 0, len);
            }
        }
        out.write(after);
        audioRecord.stop();
        audioRecord.release();
        out.close();
        socket.close();
        this.isAudioRecording = false;
    }

    public void snapshotButtonOnClick(View v) throws IllegalStateException, IOException, IllegalArgumentException {
        if (getExternalStorageFreeSpace() < 1.073741824E9d) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage(getString(R.string.free_space_less_1024M_snapshot));
            builder.setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
            AlertDialog alert = builder.create();
            alert.show();
            return;
        }
        if (v != null) {
            v.setClickable(false);
        }
        Toast.makeText(this, getString(R.string.saving_image), 1).show();
        AssetFileDescriptor afd = null;
        try {
            afd = getAssets().openFd("snapshot.mp3");
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        if (afd != null) {
            MediaPlayer player = new MediaPlayer();
            try {
                player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                player.prepare();
                player.start();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (IllegalArgumentException e2) {
                e2.printStackTrace();
            } catch (IllegalStateException e3) {
                e3.printStackTrace();
            }
        }
        Bitmap tmpBitmap = this.cameraView.getSnapshot();
        if (tmpBitmap != null) {
            if (!FileUtil.checkSDCard()) {
                Toast.makeText(this, getString(R.string.not_find_memory_card), 1).show();
                v.setClickable(true);
                return;
            }
            String _folderPath = Environment.getExternalStorageDirectory() + "/NUK Multi/";
            String _fileName = String.valueOf(FileUtil.getTimeName()) + ".jpg";
            FileUtil.createFolder(_folderPath);
            if (tmpBitmap != null) {
                try {
                    FileUtil.saveBitmap(_folderPath, tmpBitmap, _fileName);
                    File file = new File(String.valueOf(_folderPath) + _fileName);
                    new SingleMediaScanner(this, file);
                    Toast.makeText(this, getString(R.string.image_save_album), 1).show();
                } catch (IOException e4) {
                    e4.printStackTrace();
                    Toast.makeText(this, new StringBuilder().append(e4).toString(), 1).show();
                }
            }
        }
        if (v != null) {
            v.setClickable(true);
        }
    }

    public void browsePhotoButtonOnClick(View v) {
        if (!FileUtil.checkSDCard()) {
            Toast.makeText(this, getString(R.string.not_find_memory_card), 1).show();
            v.setClickable(true);
            return;
        }
        Intent intent = new Intent("android.intent.action.MAIN");
        intent.setFlags(268435456);
        intent.setClassName(this, "com.android.camera.ImageGallery");
        startActivity(intent);
        finish();
    }

    public void lightButtonOnClick(View v) {
        if (this.m_SourceType == 1) {
            ImageButton lightButton = (ImageButton) findViewById(R.id.lightButton);
            if (this.isLedOn) {
                this.isLedOn = false;
                lightButton.setImageResource(R.drawable.ir_on);
                Toast.makeText(this, "Turning light OFF.", 1).show();
                return;
            } else {
                this.isLedOn = true;
                lightButton.setImageResource(R.drawable.ir_off);
                Toast.makeText(this, "Turning light ON.", 1).show();
                return;
            }
        }
        if (this.lastLightIsOn) {
            Toast.makeText(this, "Turning light ON.", 1).show();
            ArrayList<String> extraHeaderFields = null;
            ArrayList<String> extraHeaderValues = null;
            if (this.m_httpAuthorizationString != null) {
                extraHeaderFields = new ArrayList<>();
                extraHeaderValues = new ArrayList<>();
                extraHeaderFields.add("Authorization");
                extraHeaderValues.add(this.m_httpAuthorizationString);
            }
            startHttpGet("http://" + this.m_IPString + "/output.cgi?action=5:/", false, null, null, extraHeaderFields, extraHeaderValues);
            return;
        }
        Toast.makeText(this, "Turning light OFF.", 1).show();
        ArrayList<String> extraHeaderFields2 = null;
        ArrayList<String> extraHeaderValues2 = null;
        if (this.m_httpAuthorizationString != null) {
            extraHeaderFields2 = new ArrayList<>();
            extraHeaderValues2 = new ArrayList<>();
            extraHeaderFields2.add("Authorization");
            extraHeaderValues2.add(this.m_httpAuthorizationString);
        }
        startHttpGet("http://" + this.m_IPString + "/output.cgi?action=5:%5C", false, null, null, extraHeaderFields2, extraHeaderValues2);
    }

    public void queryMicVolumeValue() {
        ArrayList<String> extraHeaderFields = null;
        ArrayList<String> extraHeaderValues = null;
        if (this.m_httpAuthorizationString != null) {
            extraHeaderFields = new ArrayList<>();
            extraHeaderValues = new ArrayList<>();
            extraHeaderFields.add("Authorization");
            extraHeaderValues.add(this.m_httpAuthorizationString);
        }
        startHttpGet("http://" + this.m_IPString + "/param.cgi?action=list&group=AudioVolume.Mic", true, getString(R.string.query_setting), getString(R.string.please_wait), extraHeaderFields, extraHeaderValues);
    }

    public void querySpkVolumeValue() {
        ArrayList<String> extraHeaderFields = null;
        ArrayList<String> extraHeaderValues = null;
        if (this.m_httpAuthorizationString != null) {
            extraHeaderFields = new ArrayList<>();
            extraHeaderValues = new ArrayList<>();
            extraHeaderFields.add("Authorization");
            extraHeaderValues.add(this.m_httpAuthorizationString);
        }
        startHttpGet("http://" + this.m_IPString + "/param.cgi?action=list&group=AudioVolume.Spk", true, getString(R.string.query_setting), getString(R.string.please_wait), extraHeaderFields, extraHeaderValues);
    }

    public void irBtnOnClick(View v) {
    }

    private void popAlert_ToSetting() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(getString(R.string.can_not_connect_camera_check_wifi));
        builder.setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
        builder.show();
    }

    @SuppressLint({"SimpleDateFormat"})
    public static class FileUtil {
        public static boolean checkSDCard() {
            return Environment.getExternalStorageState().equals("mounted");
        }

        public static boolean createFolder(String pFolderPath) {
            File _file = new File(pFolderPath);
            if (_file.exists()) {
                return false;
            }
            _file.mkdirs();
            return true;
        }

        public static void saveBitmap(String pFolderPath, Bitmap pBitmap, String pFileName) throws IOException {
            String _folderPath = pFolderPath;
            if (_folderPath.lastIndexOf("/") == -1) {
                _folderPath = String.valueOf(_folderPath) + "/";
            }
            File _file = new File(String.valueOf(_folderPath) + pFileName);
            OutputStream _outStream = new FileOutputStream(_file);
            pBitmap.compress(Bitmap.CompressFormat.JPEG, 90, _outStream);
            _outStream.flush();
            _outStream.close();
        }

        public static String getTimeName() {
            Date _date = new Date(System.currentTimeMillis());
            SimpleDateFormat _sdf = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss");
            Random _random = new Random();
            return String.valueOf(_sdf.format(_date)) + _random.nextInt(999);
        }
    }

    public class SingleMediaScanner implements MediaScannerConnection.MediaScannerConnectionClient {
        private File mFile;
        private MediaScannerConnection mMs;

        public SingleMediaScanner(Context context, File f) {
            this.mFile = f;
            this.mMs = new MediaScannerConnection(context, this);
            this.mMs.connect();
        }

        @Override // android.media.MediaScannerConnection.MediaScannerConnectionClient
        public void onMediaScannerConnected() {
            this.mMs.scanFile(this.mFile.getAbsolutePath(), null);
        }

        @Override // android.media.MediaScannerConnection.OnScanCompletedListener
        public void onScanCompleted(String path, Uri uri) {
            this.mMs.disconnect();
        }
    }

    public void recordButtonOnClick(View v) {
        if (isPlayingRecordVideoFile()) {
            playRecordedButtonOnClick(null);
            Toast.makeText(this, getString(R.string.video_play_back_stop_due_to_record), 1).show();
        }
        ImageButton recordButton = (ImageButton) findViewById(R.id.recordButton);
        if (isRecording()) {
            stopRecord();
            recordButton.setImageResource(R.drawable.record_2);
            Toast.makeText(this, getString(R.string.vide_record_stop), 1).show();
        } else if (getExternalStorageFreeSpace() > 1.073741824E9d) {
            startRecord();
            recordButton.setImageResource(R.drawable.stop_2);
            Toast.makeText(this, getString(R.string.vide_record_start), 1).show();
        } else {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage(getString(R.string.free_space_less_1024M_video_record));
            builder.setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
            AlertDialog alert = builder.create();
            alert.show();
        }
    }

    public void enableOtherButton(boolean enable) {
        ImageButton settingBtn = (ImageButton) findViewById(R.id.imageButton11);
        ImageButton uploadMP3Button = (ImageButton) findViewById(R.id.uploadMP3Button);
        ImageButton videoButton = (ImageButton) findViewById(R.id.videoButton);
        ImageButton audioButton = (ImageButton) findViewById(R.id.audioButton);
        ImageButton talkButton = (ImageButton) findViewById(R.id.talkButton);
        ImageButton lightButton = (ImageButton) findViewById(R.id.lightButton);
        ImageButton ImageButtonSnapshot = (ImageButton) findViewById(R.id.ImageButtonSnapshot);
        ImageButton recordButton = (ImageButton) findViewById(R.id.recordButton);
        ImageView volumBtn = (ImageView) findViewById(R.id.volumBtn);
        ImageButton micBtn = (ImageButton) findViewById(R.id.imageButton6);
        settingBtn.setEnabled(enable);
        uploadMP3Button.setEnabled(enable);
        videoButton.setEnabled(enable);
        audioButton.setEnabled(enable);
        talkButton.setEnabled(enable);
        lightButton.setEnabled(enable);
        ImageButtonSnapshot.setEnabled(enable);
        recordButton.setEnabled(enable);
        volumBtn.setEnabled(enable);
        micBtn.setEnabled(enable);
    }

    @Override // com.es.nuk.ibabyview.BaseActivity
    public void onStopPlayingRecordedFile() {
        super.onStopPlayingRecordedFile();
        LinearLayout sideButtonsLayout1 = (LinearLayout) findViewById(R.id.sideButtonsLayout1);
        LinearLayout sideButtonsLayout3 = (LinearLayout) findViewById(R.id.sideButtonsLayout3);
        LinearLayout sideButtonsLayout4 = (LinearLayout) findViewById(R.id.sideButtonsLayout4);
        LinearLayout sideButtonsLayout5 = (LinearLayout) findViewById(R.id.sideButtonsLayout5);
        LinearLayout sideButtonsLayout7 = (LinearLayout) findViewById(R.id.sideButtonsLayout7);
        ImageButton recordButton = (ImageButton) findViewById(R.id.recordButton);
        FrameLayout sliderfamelayout = (FrameLayout) findViewById(R.id.cameraFrameLayout);
        sideButtonsLayout1.setVisibility(0);
        sideButtonsLayout3.setVisibility(0);
        sideButtonsLayout4.setVisibility(0);
        sideButtonsLayout5.setVisibility(0);
        sideButtonsLayout7.setVisibility(0);
        recordButton.setVisibility(0);
        sliderfamelayout.setVisibility(0);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2);
        lp.gravity = 80;
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        lp.leftMargin = (int) (50.0f * dm.density);
        lp.bottomMargin = (int) (10.0f * dm.scaledDensity);
        this.recordVideoFileTextView.setLayoutParams(lp);
        ImageButton playRecordButton = (ImageButton) findViewById(R.id.playRecordButton);
        playRecordButton.setImageResource(R.drawable.playback_2);
        this.cameraView.restartCameraVideo(this.m_SourceType);
        enableOtherButton(true);
        Toast.makeText(this, getString(R.string.vide_playback_stop), 1).show();
    }

    protected void getHzInfo() {
        ArrayList<String> extraHeaderFields = new ArrayList<>();
        ArrayList<String> extraHeaderValues = new ArrayList<>();
        extraHeaderFields.add("Authorization");
        extraHeaderValues.add(this.m_httpAuthorizationString);
        startHttpGet("http://" + this.m_IPString + "/param.cgi?action=list&group=ImageSource.I0.LightBand", false, null, null, extraHeaderFields, extraHeaderValues);
    }

    private void getCurrentVersion() {
        ArrayList<String> extraHeaderFields = new ArrayList<>();
        ArrayList<String> extraHeaderValues = new ArrayList<>();
        extraHeaderFields.add("Authorization");
        extraHeaderValues.add(this.m_httpAuthorizationString);
        startHttpGet("http://" + this.m_IPString + CommBaseActivity.r_CamVersion, false, null, null, extraHeaderFields, extraHeaderValues);
    }

    public void setSechdule(ArrayList<String> days, String time, String command, int index) throws SQLException {
        String daysString = "";
        for (int i = 0; i < days.size(); i++) {
            if (i == 0) {
                String daysString2 = days.get(i);
                daysString = daysString2;
            } else {
                daysString = String.valueOf(daysString) + "," + days.get(i);
            }
        }
        String targetIndex = String.valueOf(index);
        startHttpGet("http://" + this.m_IPString + "/param.cgi?action=update&ScheduleRecord.Rule" + targetIndex + ".Week=" + daysString + "&ScheduleRecord.Rule" + targetIndex + ".Time=" + time + "&ScheduleRecord.Rule" + targetIndex + ".Command=" + command + "&ScheduleRecord.Rule" + targetIndex + ".Enabled=1", true, getString(R.string.setting), null, null, null);
        DBForChannelStroage db = new DBForChannelStroage(this);
        Cursor cursor = db.getAll();
        for (int n = 0; n < cursor.getCount(); n++) {
            cursor.moveToPosition(n);
            String IndexString = cursor.getString(1);
            if (IndexString.equals(targetIndex)) {
                int targetID = cursor.getInt(0);
                db.delete(targetID);
            }
        }
        db.create(targetIndex, daysString, time, command, "Able");
        db.close();
        cursor.close();
        Runnable rr = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.107
            @Override // java.lang.Runnable
            public void run() {
                ELCamActivity.this.updateScheduleTable();
            }
        };
        this.handler.postDelayed(rr, 100L);
    }

    public void updateScheduleTable() {
        DBForChannelStroage db = new DBForChannelStroage(this);
        Cursor cursor = db.getAll();
        for (int i = 0; i < cursor.getCount(); i++) {
            cursor.moveToPosition(i);
            String IndexString = cursor.getString(1);
            String timeString = cursor.getString(3);
            String commandString = cursor.getString(4);
            String enable = cursor.getString(5);
            String dayss = cursor.getString(2);
            ArrayList<String> dayssString = new ArrayList<>();
            String[] daysBasic = dayss.split(",");
            for (String str : daysBasic) {
                dayssString.add(str);
            }
            RecordObject targetRecordObject = new RecordObject(IndexString, timeString, commandString, enable);
            targetRecordObject.days = dayssString;
            this.record_record.set(Integer.valueOf(targetRecordObject.index).intValue() - 1, targetRecordObject);
        }
        db.close();
        cursor.close();
        this.m_adapter.notifyDataSetChanged();
    }

    public void backToCameraLayout(View v) {
        setContentView(R.layout.main);
    }

    private void setCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
        String currentDateandTime = sdf.format(new Date());
        Log.i("bird", "http://" + this.m_IPString + "/date.cgi?action=set&time=" + currentDateandTime);
        startHttpGet("http://" + this.m_IPString + "/date.cgi?action=set&time=" + currentDateandTime, false, null, null, null, null);
    }

    public class RecordAdapter extends ArrayAdapter<RecordObject> {
        public Activity activity;
        public ArrayList<RecordObject> items;
        GlobalApplication theApplication;

        public RecordAdapter(Activity listActivity, int textViewResourceId, ArrayList<RecordObject> items) {
            super(listActivity, textViewResourceId, items);
            this.theApplication = (GlobalApplication) ELCamActivity.this.getApplication();
            this.items = items;
            this.activity = listActivity;
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                LayoutInflater vi = (LayoutInflater) getContext().getSystemService("layout_inflater");
                v = vi.inflate(R.layout.record_layout, (ViewGroup) null);
            }
            this.items.get(position);
            return v;
        }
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

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        seekBar.setProgress(progress);
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStopTrackingTouch(SeekBar seekBar) {
        setVolumeNotiNumber(seekBar.getProgress());
    }

    private void setVolumeNotiNumber(int targetVolume) {
        int realTargetVolume;
        if (targetVolume >= 91) {
            targetVolume = 90;
        }
        if (this.cVolMax > 0 && this.cVolMin > 0 && this.cVolMax > this.cVolMin) {
            realTargetVolume = targetVolume + this.cVolMin;
        } else {
            realTargetVolume = 91 - targetVolume;
        }
        String targetUrl = "http://" + this.m_IPString + "/param.cgi?action=update&VolumeDetection.Threshold=" + realTargetVolume;
        startHttpGet(targetUrl, true, null, null, null, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getCurrentVolumeNotiNumber() {
        String targetUrl = "http://" + this.m_IPString + CommBaseActivity.r_VolumQ;
        startHttpGet(targetUrl, false, null, null, null, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setVolumeNotiNumberUI(int targetValue) {
        VerticalSeekBar volumeSeekBar = (VerticalSeekBar) findViewById(R.id.MseekBarVDT);
        if (this.cVolMax > 0 && this.cVolMin > 0 && this.cVolMax > this.cVolMin) {
            volumeSeekBar.setMax(this.cVolMax - this.cVolMin);
            volumeSeekBar.setProgressAndThumb(targetValue - this.cVolMin);
            Log.i("setVolumeNotiNumberUI", "------------>(1)" + targetValue);
        } else {
            volumeSeekBar.setMax(91);
            volumeSeekBar.setProgressAndThumb(91 - targetValue);
            Log.i("setVolumeNotiNumberUI", "------------>(2)" + targetValue);
        }
    }

    private void NotFound404() {
        new AlertDialog.Builder(this.context).setTitle(getString(R.string.error_occurred)).setMessage(getString(R.string.check_sd_card)).setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null).show();
    }

    @Override // android.media.MediaPlayer.OnErrorListener
    public boolean onError(MediaPlayer arg0, int arg1, int arg2) {
        Log.i("record", "error occured");
        return false;
    }

    @Override // android.media.MediaPlayer.OnPreparedListener
    public void onPrepared(MediaPlayer arg0) {
        this.recordBar.setVisibility(8);
        this.recordText.setVisibility(8);
        Log.i("record", "preparing video");
    }

    @Override // android.media.MediaPlayer.OnCompletionListener
    public void onCompletion(MediaPlayer arg0) {
        Log.i("record", "preparing complete");
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity
    public void downliadSucceed(String path) {
        if (this.dialog.isShowing()) {
            this.dialog.dismiss();
        }
        if (isRecording()) {
            Toast.makeText(this, getString(R.string.action_stop_due_to_record), 1).show();
            return;
        }
        if (isPlayingRecordVideoFile() || isRecording()) {
            Toast.makeText(this, getString(R.string.action_stop_due_to_playback), 1).show();
            return;
        }
        Intent intent = new Intent(this, (Class<?>) VideoActivity.class);
        intent.putExtra("VIDEO", path);
        startActivity(intent);
        if (this.shouldPlayAudio) {
            this.shouldPlayAudio = this.shouldPlayAudio ? false : true;
        }
        ImageButton audioButton = (ImageButton) findViewById(R.id.audioButton);
        audioButton.setImageResource(R.drawable.audio_on);
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity
    public void downloadFailed(String url) {
        if (this.dialog.isShowing()) {
            this.dialog.dismiss();
        }
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity
    public void didFinishWithPostRequest(String requestString, String resultString, Header[] respondHeaders) {
        Log.i("data2", "post successed");
        if (requestString.endsWith("file_mp3")) {
            AlertDialog.Builder dialog = new AlertDialog.Builder(this);
            dialog.setMessage(getString(R.string.music_transmit_success));
            dialog.setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
            dialog.show();
        }
    }

    @Override // com.es.nuk.ibabyview.CommBaseActivity
    public void didFailWithPostRequest(String requestString) {
        Log.i("data2", "post failed");
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle(getString(R.string.warning));
        dialog.setMessage(getString(R.string.music_transmit_fail));
        dialog.setNeutralButton(getString(R.string.button_ok), (DialogInterface.OnClickListener) null);
        dialog.show();
    }

    private static class Updater extends TimerTask {
        private final Button subject;

        public Updater(Button subject) {
            this.subject = subject;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            this.subject.post(new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.Updater.1
                @Override // java.lang.Runnable
                public void run() {
                    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
                    String currentDateandTime = sdf.format(new Date());
                    Updater.this.subject.setText(currentDateandTime);
                }
            });
        }
    }

    public class RealyCounter extends CountDownTimer {
        public RealyCounter(long millisInFuture, long countDownInterval) {
            super(millisInFuture, countDownInterval);
        }

        @Override // android.os.CountDownTimer
        public void onFinish() {
            Log.i("RealyMode", "End .....................");
            if (ELCamActivity.this.isRecording()) {
                ELCamActivity.this.recordButtonOnClick(null);
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            ELCamActivity.this.finish();
        }

        @Override // android.os.CountDownTimer
        public void onTick(long millisUntilFinished) {
            ELCamActivity.this.count_sec++;
            CustomToast toast = ELCamActivity.this.new CustomToast();
            if (ELCamActivity.this.count_sec >= 228 && ELCamActivity.this.count_sec < 235) {
                toast.showToastShort(ELCamActivity.this, ELCamActivity.this.getString(R.string.video_session_end), 0);
            }
            if (ELCamActivity.this.count_sec == 235) {
                toast.showToastLong(ELCamActivity.this, ELCamActivity.this.getString(R.string.video_session_end), 1);
            }
        }
    }

    public class CustomToast {
        private Handler handler = new Handler();
        private Runnable runnable = new Runnable() { // from class: com.es.nuk.ibabyview.ELCamActivity.CustomToast.1
            @Override // java.lang.Runnable
            public void run() {
                CustomToast.this.toast.cancel();
            }
        };
        private Toast toast;

        public CustomToast() {
        }

        public void showToastShort(Context context, String message, int duration) {
            this.handler.removeCallbacks(this.runnable);
            if (this.toast != null) {
                this.toast.setText(message);
            } else {
                this.toast = Toast.makeText(context, message, duration);
            }
            this.handler.postDelayed(this.runnable, 600L);
            this.toast.show();
        }

        public void showToastLong(Context context, String message, int duration) {
            this.handler.removeCallbacks(this.runnable);
            if (this.toast != null) {
                this.toast.setText(message);
            } else {
                this.toast = Toast.makeText(context, message, duration);
            }
            this.handler.postDelayed(this.runnable, 3000L);
            this.toast.show();
        }
    }
}
