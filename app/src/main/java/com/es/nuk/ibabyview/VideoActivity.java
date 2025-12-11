package com.es.nuk.ibabyview;

import android.app.Activity;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.MediaController;
import java.util.List;

/* loaded from: classes.dex */
public class VideoActivity extends Activity implements MediaPlayer.OnCompletionListener, MediaPlayer.OnPreparedListener, MediaPlayer.OnErrorListener {
    private List<String> extraHttpGetHeaderNameArray = null;
    private List<String> extraHttpGetHeaderValueArray = null;
    private LinearLayout layout;
    private Uri uri;
    private FullScreenVideo video;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(1);
        getWindow().setFlags(DP2PContext.MAX_SIZE_IOCTRL_BUF, DP2PContext.MAX_SIZE_IOCTRL_BUF);
        setContentView(R.layout.video_activity);
        this.video = (FullScreenVideo) findViewById(R.id.fullScreenVideo1);
        this.layout = (LinearLayout) findViewById(R.id.linearLayout);
        Bundle extra = getIntent().getExtras();
        if (extra != null) {
            String path = extra.getString("VIDEO");
            this.uri = Uri.parse(path);
            this.video.setMediaController(new MediaController(this));
            this.video.setOnCompletionListener(this);
            this.video.setOnPreparedListener(this);
            this.video.setOnErrorListener(this);
        }
        GlobalApplication theApplication = (GlobalApplication) getApplication();
        theApplication.isBackFromVideoActivity = true;
    }

    @Override // android.app.Activity
    protected void onStart() {
        super.onStart();
        this.video.setVideoURI(this.uri);
        this.video.requestFocus();
        this.video.start();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.video.stopPlayback();
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this.video != null) {
            this.video.stopPlayback();
            this.video = null;
        }
    }

    @Override // android.media.MediaPlayer.OnErrorListener
    public boolean onError(MediaPlayer arg0, int arg1, int arg2) {
        Log.i("video", "Error code: " + String.valueOf(arg1) + " reason code: " + String.valueOf(arg2));
        return false;
    }

    @Override // android.media.MediaPlayer.OnPreparedListener
    public void onPrepared(MediaPlayer arg0) {
        this.layout.setVisibility(8);
    }

    @Override // android.media.MediaPlayer.OnCompletionListener
    public void onCompletion(MediaPlayer arg0) {
        finish();
    }

    public void doneOnClick(View view) {
        finish();
    }
}
