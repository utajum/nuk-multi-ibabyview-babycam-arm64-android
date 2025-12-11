package com.es.nuk.ibabyview;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.opengl.GLSurfaceView;
import android.os.Environment;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.MotionEvent;
import com.es.nuk.ibabyview.ELCamActivity;
import com.estagreen.GestureBaseView.GestureBaseView;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class VideoGLSurfaceView extends GestureBaseView {
    private Object JNIControlLock;
    private boolean bHandlingP2PAudio;
    private boolean bIsSettingImageSourceProfile;
    private boolean bShouldInitGL;
    private boolean bTheFirstAudio;
    private boolean bTheFirstRender;
    private byte[] currentAudioBuffer;
    private byte[] currentPayLoadBuffer;
    private Bitmap currentSnapshotBitmap;
    private DP2PContext m_DP2PInstance;
    private int m_SourceType;
    private String m_httpAuthorizationString;
    private String m_server_ip;
    private int m_server_port;
    private String m_targetLogin;
    private String m_targetPassword;
    private String m_targetUID;
    private String playbackTargetFilePathname;
    private GLRenderer renderer;
    private Activity theContextActivity;
    DP2P_Client theP2PClient;

    native void native_destroy();

    native void native_getAudioData(byte[] bArr);

    native void native_getCurrentPayLoad(byte[] bArr);

    native int native_getFPS();

    native int native_getImageSourceProfile();

    native void native_getSnapshot(Bitmap bitmap);

    native int native_getTemperature();

    native double native_getVolume();

    native double native_getVolumeTriggered();

    native void native_gl_render();

    native void native_gl_resize(int i, int i2);

    native void native_init(String str, String str2, int i, String str3);

    native boolean native_isAudioDataAvailable();

    native boolean native_isConnected();

    native boolean native_isLightOn();

    native boolean native_isPlayingRecordVideoFile();

    native boolean native_isRecording();

    native void native_pcmToAdpcmConvert(byte[] bArr, int i, byte[] bArr2);

    native boolean native_setImageSourceProfile(int i, int i2);

    native void native_setP2PFrameData(int i, byte[] bArr);

    native boolean native_setZoomParamters(float f, float f2, float f3);

    native boolean native_shouldDoSnapshot();

    native void native_start();

    native void native_startRecord(String str);

    native void native_stopRecord();

    public class SourceType {
        public static final int SOURCE_TYPE_LOCALLAN = 0;
        public static final int SOURCE_TYPE_P2P = 1;
        public static final int SOURCE_TYPE_RECORDVIDEOPLAYBACK = 2;
        public static final int SOURCE_TYPE_UNKNOWN = -1;

        public SourceType() {
        }
    }

    static {
        System.loadLibrary("ffmpeg");
    }

    public VideoGLSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.m_server_ip = null;
        this.m_SourceType = -1;
        this.m_targetUID = null;
        this.m_targetLogin = null;
        this.m_targetPassword = null;
        this.m_httpAuthorizationString = null;
        this.currentPayLoadBuffer = new byte[DP2PContext.MAX_SIZE_IOCTRL_BUF];
        this.currentAudioBuffer = new byte[4096];
        this.bShouldInitGL = false;
        this.JNIControlLock = new Object();
        this.bIsSettingImageSourceProfile = false;
        this.theP2PClient = null;
        this.m_DP2PInstance = null;
        this.bTheFirstRender = true;
        this.bTheFirstAudio = true;
        this.bHandlingP2PAudio = false;
    }

    public VideoGLSurfaceView(Context context) {
        super(context);
        this.m_server_ip = null;
        this.m_SourceType = -1;
        this.m_targetUID = null;
        this.m_targetLogin = null;
        this.m_targetPassword = null;
        this.m_httpAuthorizationString = null;
        this.currentPayLoadBuffer = new byte[DP2PContext.MAX_SIZE_IOCTRL_BUF];
        this.currentAudioBuffer = new byte[4096];
        this.bShouldInitGL = false;
        this.JNIControlLock = new Object();
        this.bIsSettingImageSourceProfile = false;
        this.theP2PClient = null;
        this.m_DP2PInstance = null;
        this.bTheFirstRender = true;
        this.bTheFirstAudio = true;
        this.bHandlingP2PAudio = false;
    }

    /* JADX WARN: Type inference failed for: r0v6, types: [com.es.nuk.ibabyview.VideoGLSurfaceView$1] */
    public VideoGLSurfaceView(Activity context, int sourceType, String server_ip, int server_port, String targetUID, String targetLogin, String targetPassword, String httpAuthorizationString, DP2PContext DP2PInstance) {
        super(context);
        this.m_server_ip = null;
        this.m_SourceType = -1;
        this.m_targetUID = null;
        this.m_targetLogin = null;
        this.m_targetPassword = null;
        this.m_httpAuthorizationString = null;
        this.currentPayLoadBuffer = new byte[DP2PContext.MAX_SIZE_IOCTRL_BUF];
        this.currentAudioBuffer = new byte[4096];
        this.bShouldInitGL = false;
        this.JNIControlLock = new Object();
        this.bIsSettingImageSourceProfile = false;
        this.theP2PClient = null;
        this.m_DP2PInstance = null;
        this.bTheFirstRender = true;
        this.bTheFirstAudio = true;
        this.bHandlingP2PAudio = false;
        this.theContextActivity = context;
        this.playbackTargetFilePathname = null;
        this.m_SourceType = sourceType;
        this.m_server_ip = server_ip;
        this.m_server_port = server_port;
        this.m_targetUID = targetUID;
        this.m_targetLogin = targetLogin;
        this.m_targetPassword = targetPassword;
        this.m_httpAuthorizationString = httpAuthorizationString;
        this.m_DP2PInstance = DP2PInstance;
        new Thread() { // from class: com.es.nuk.ibabyview.VideoGLSurfaceView.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                VideoGLSurfaceView.this.native_start();
            }
        }.start();
        setRenderer(new GLRenderer());
    }

    public void destroyView() {
        super.onPause();
        if (this.theP2PClient != null) {
            this.theP2PClient.stop();
        }
        this.bIsSettingImageSourceProfile = true;
        synchronized (this.JNIControlLock) {
            native_destroy();
        }
        this.bIsSettingImageSourceProfile = false;
        if (this.currentSnapshotBitmap != null && !this.currentSnapshotBitmap.isRecycled()) {
            this.currentSnapshotBitmap.recycle();
            this.currentSnapshotBitmap = null;
        }
    }

    private void setSourceType(int sourceType) {
        this.m_SourceType = sourceType;
    }

    public boolean isConnected() {
        return this.m_SourceType == 1 ? getP2PStatus() == 2 : native_isConnected();
    }

    public int getP2PStatus() {
        if (this.theP2PClient == null) {
            return 0;
        }
        return DP2P_Client.currentStatus;
    }

    public int getTemperature() {
        if (this.m_SourceType == 1) {
            return DP2P_Client.currentTemperature;
        }
        return native_getTemperature();
    }

    public double getVolume() {
        return this.m_SourceType == 1 ? DP2P_Client.currentVolume : native_getVolume();
    }

    public boolean getVolumeTriggered() {
        int i = (int) _getVolumeTriggered();
        Log.i("bird", "notification launched! for volume" + i);
        return ((double) i) == 1.0d;
    }

    private double _getVolumeTriggered() {
        return (int) native_getVolumeTriggered();
    }

    public boolean isLightOn() {
        return native_isLightOn();
    }

    public boolean shouldDoSnapshot() {
        return native_shouldDoSnapshot();
    }

    public byte[] getCurrentPayLoad() {
        native_getCurrentPayLoad(this.currentPayLoadBuffer);
        return this.currentPayLoadBuffer;
    }

    public boolean isAudioDataAvailable() {
        int bufferSize;
        if (this.m_SourceType != 1) {
            return native_isAudioDataAvailable();
        }
        if (this.bHandlingP2PAudio) {
            return false;
        }
        synchronized (DP2P_Client.audioFrameBuffer) {
            bufferSize = DP2P_Client.audioFrameBuffer.size();
        }
        return bufferSize >= 4;
    }

    public byte[] getAudioData() {
        byte[] targetFrame;
        if (this.m_SourceType == 1) {
            if (DP2P_Client.audioFrameBuffer.size() >= 4) {
                this.bHandlingP2PAudio = true;
                synchronized (DP2P_Client.audioFrameBuffer) {
                    if (DP2P_Client.audioFrameBuffer.size() < 4) {
                        this.bHandlingP2PAudio = false;
                        return null;
                    }
                    for (int i = 0; i < 4; i++) {
                        if (this.bTheFirstAudio) {
                            byte[] targetFrame2 = DP2P_Client.audioFrameBuffer.get(0);
                            targetFrame = targetFrame2;
                            DP2P_Client.audioFrameBuffer.remove(0);
                            this.bTheFirstAudio = false;
                        } else {
                            byte[] targetFrame3 = DP2P_Client.audioFrameBuffer.get(0);
                            targetFrame = targetFrame3;
                            DP2P_Client.audioFrameBuffer.remove(0);
                        }
                        System.arraycopy(targetFrame, 0, this.currentAudioBuffer, i * DP2PContext.MAX_SIZE_IOCTRL_BUF, targetFrame.length);
                    }
                    this.bHandlingP2PAudio = false;
                    return this.currentAudioBuffer;
                }
            }
            return this.currentAudioBuffer;
        }
        native_getAudioData(this.currentAudioBuffer);
        return this.currentAudioBuffer;
    }

    public Bitmap getSnapshot() {
        this.bIsSettingImageSourceProfile = true;
        synchronized (this.JNIControlLock) {
            native_getSnapshot(this.currentSnapshotBitmap);
        }
        this.bIsSettingImageSourceProfile = false;
        return this.currentSnapshotBitmap;
    }

    public void setImageSourceProfile(int targetProfile, int targetFPS) {
        this.bIsSettingImageSourceProfile = true;
        synchronized (this.JNIControlLock) {
            native_destroy();
            native_setImageSourceProfile(targetProfile, targetFPS);
            this.bShouldInitGL = true;
        }
        this.bIsSettingImageSourceProfile = false;
    }

    public void restartCameraVideo(int SourceType2) {
        this.bIsSettingImageSourceProfile = true;
        synchronized (this.JNIControlLock) {
            setSourceType(SourceType2);
            native_destroy();
            this.bShouldInitGL = true;
        }
        this.bIsSettingImageSourceProfile = false;
    }

    public boolean isRecording() {
        return native_isRecording();
    }

    public void startRecord() {
        String targetFolderPath = Environment.getExternalStorageDirectory() + "/" + ELCamActivity.RecordVideoFolderName;
        ELCamActivity.FileUtil.createFolder(targetFolderPath);
        native_startRecord(targetFolderPath);
    }

    public void stopRecord() {
        native_stopRecord();
    }

    public boolean isPlayingRecordVideoFile() {
        return native_isPlayingRecordVideoFile();
    }

    public int getFPS() {
        return native_getFPS();
    }

    public void startPlayingRecordedFile(String targetFilePathName) {
        this.bIsSettingImageSourceProfile = true;
        synchronized (this.JNIControlLock) {
            setSourceType(2);
            native_destroy();
            this.playbackTargetFilePathname = targetFilePathName;
            this.bShouldInitGL = true;
        }
        this.bIsSettingImageSourceProfile = false;
    }

    public void stopPlayingRecordedFile() {
        this.bIsSettingImageSourceProfile = true;
        synchronized (this.JNIControlLock) {
            native_destroy();
            this.playbackTargetFilePathname = null;
            this.bShouldInitGL = true;
        }
        this.bIsSettingImageSourceProfile = false;
    }

    public void pcmToAdpcmConvert(byte[] inputArray, int input_buff_size, byte[] outputArray) {
        native_pcmToAdpcmConvert(inputArray, input_buff_size, outputArray);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doInitJob() {
        DisplayMetrics dm = new DisplayMetrics();
        this.theContextActivity.getWindowManager().getDefaultDisplay().getMetrics(dm);
        int i = dm.densityDpi;
        Display display = this.theContextActivity.getWindowManager().getDefaultDisplay();
        int displayHeight = display.getHeight();
        int displayWidth = display.getWidth();
        if (displayHeight >= 800 || displayWidth >= 800) {
        }
        native_init(this.playbackTargetFilePathname, this.m_server_ip, this.m_SourceType, this.m_httpAuthorizationString);
        if (this.playbackTargetFilePathname != null) {
            this.playbackTargetFilePathname = null;
        }
        if (this.currentSnapshotBitmap != null && !this.currentSnapshotBitmap.isRecycled()) {
            this.currentSnapshotBitmap.recycle();
            this.currentSnapshotBitmap = null;
        }
        int nCurrentImageSoureProfile = native_getImageSourceProfile();
        if (nCurrentImageSoureProfile == 3 || nCurrentImageSoureProfile == 1) {
            this.currentSnapshotBitmap = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888);
        } else {
            this.currentSnapshotBitmap = Bitmap.createBitmap(320, 240, Bitmap.Config.ARGB_8888);
        }
        this.bTheFirstRender = true;
        this.bTheFirstAudio = true;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        return true;
    }

    class GLRenderer implements GLSurfaceView.Renderer {
        GLRenderer() {
        }

        @Override // android.opengl.GLSurfaceView.Renderer
        public void onDrawFrame(GL10 gl) {
            byte[] targetFrame;
            if (!VideoGLSurfaceView.this.bIsSettingImageSourceProfile) {
                synchronized (VideoGLSurfaceView.this.JNIControlLock) {
                    if (!VideoGLSurfaceView.this.bShouldInitGL) {
                        float adjustedScale = VideoGLSurfaceView.this.scale * VideoGLSurfaceView.this.scaleAdjust;
                        VideoGLSurfaceView.this.native_setZoomParamters(adjustedScale, VideoGLSurfaceView.this.x, VideoGLSurfaceView.this.y);
                        if (VideoGLSurfaceView.this.m_SourceType == 1) {
                            if (DP2P_Client.videoFrameBuffer.size() > 0) {
                                synchronized (DP2P_Client.videoFrameBuffer) {
                                    if (VideoGLSurfaceView.this.bTheFirstRender) {
                                        targetFrame = DP2P_Client.videoFrameBuffer.get(DP2P_Client.videoFrameBuffer.size() - 1);
                                        DP2P_Client.videoFrameBuffer.clear();
                                        synchronized (DP2P_Client.audioFrameBuffer) {
                                            DP2P_Client.audioFrameBuffer.clear();
                                        }
                                        VideoGLSurfaceView.this.bTheFirstRender = false;
                                    } else {
                                        targetFrame = DP2P_Client.videoFrameBuffer.get(0);
                                        DP2P_Client.videoFrameBuffer.remove(0);
                                    }
                                }
                                if (targetFrame != null) {
                                    VideoGLSurfaceView.this.native_setP2PFrameData(targetFrame.length, targetFrame);
                                    VideoGLSurfaceView.this.native_gl_render();
                                } else {
                                    VideoGLSurfaceView.this.native_setP2PFrameData(0, null);
                                    VideoGLSurfaceView.this.native_gl_render();
                                }
                            } else {
                                VideoGLSurfaceView.this.native_setP2PFrameData(0, null);
                                VideoGLSurfaceView.this.native_gl_render();
                            }
                        } else {
                            VideoGLSurfaceView.this.native_gl_render();
                        }
                    } else {
                        VideoGLSurfaceView.this.doInitJob();
                        VideoGLSurfaceView.this.bShouldInitGL = false;
                    }
                }
            }
        }

        @Override // android.opengl.GLSurfaceView.Renderer
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            VideoGLSurfaceView.this.native_gl_resize(width, height);
        }

        @Override // android.opengl.GLSurfaceView.Renderer
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            if (VideoGLSurfaceView.this.m_SourceType == 1) {
                VideoGLSurfaceView.this.theP2PClient = new DP2P_Client(VideoGLSurfaceView.this.m_DP2PInstance);
                Runnable P2PJobRunnable = new Runnable() { // from class: com.es.nuk.ibabyview.VideoGLSurfaceView.GLRenderer.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            VideoGLSurfaceView.this.theP2PClient.start(VideoGLSurfaceView.this.m_targetUID, VideoGLSurfaceView.this.m_targetLogin, VideoGLSurfaceView.this.m_targetPassword);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                };
                Thread p2pThread = new Thread(P2PJobRunnable, "P2P Thread");
                p2pThread.start();
                VideoGLSurfaceView.this.bShouldInitGL = true;
            }
        }
    }
}
