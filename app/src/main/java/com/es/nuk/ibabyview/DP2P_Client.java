package com.es.nuk.ibabyview;

import android.util.Log;
import com.tutk.IOTC.AVAPIs;
import java.nio.ByteBuffer;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class DP2P_Client {
    public static final int MAX_AUDIOBUFFER_SIZE = 6;
    public static ArrayList<byte[]> videoFrameBuffer = new ArrayList<>();
    public static ArrayList<byte[]> audioFrameBuffer = new ArrayList<>();
    private static Boolean bShouldStop = false;
    public static int currentStatus = 0;
    public static int lastError = 0;
    public static int lastCGICommandError = 0;
    private static DP2PContext m_DP2PInstance = null;
    public static double currentVolume = 0.0d;
    public static int currentTemperature = 0;
    int repeat_count = 0;
    boolean isRepeat = false;

    public class P2PStatus {
        public static final int STATUS_CONNECTED = 2;
        public static final int STATUS_CONNECTING = 1;
        public static final int STATUS_DISCONNECTED = 3;
        public static final int STATUS_FAIL_TO_CONNECTED = 4;
        public static final int STATUS_STOPPING = 5;
        public static final int STATUS_UNKNOWN = 0;

        public P2PStatus() {
        }
    }

    public DP2P_Client(DP2PContext theDP2PInstance) {
        m_DP2PInstance = theDP2PInstance;
    }

    public void stop() {
        bShouldStop = true;
    }

    public void start(String uid, String login, String password) throws InterruptedException {
        bShouldStop = false;
        currentStatus = 1;
        if (m_DP2PInstance.startStreaming()) {
            Thread videoThread = new Thread(new VideoThread(), "Video Thread");
            Thread audioThread = new Thread(new AudioThread(), "Audio Thread");
            Thread eventThread = new Thread(new EventThread(), "Event Thread");
            videoThread.start();
            audioThread.start();
            eventThread.start();
            try {
                videoThread.join();
                try {
                    audioThread.join();
                } catch (InterruptedException e) {
                    System.out.println(e.getMessage());
                    return;
                }
            } catch (InterruptedException e2) {
                System.out.println(e2.getMessage());
                return;
            }
        }
        if (!bShouldStop.booleanValue()) {
            currentStatus = 3;
        } else {
            currentStatus = 5;
        }
        m_DP2PInstance.avClientStop();
        System.out.printf("avClientStop OK\n", new Object[0]);
        m_DP2PInstance.Session_Close();
        System.out.printf("IOTC_Session_Close OK\n", new Object[0]);
        m_DP2PInstance.DeInitialize();
        System.out.printf("StreamClient exit...\n", new Object[0]);
    }

    public static class VideoThread implements Runnable {
        static final int FRAME_INFO_SIZE = 16;
        static final int VIDEO_BUF_SIZE = 200000;

        public static int byteToUnsignedInt(byte b) {
            return b & 255;
        }

        @Override // java.lang.Runnable
        public void run() {
            boolean need_wait_for_I_picture = true;
            int pre_seq_num = 0;
            System.out.printf("[%s] Start\n", Thread.currentThread().getName());
            byte[] frameInfo = new byte[16];
            byte[] videoBuffer = new byte[VIDEO_BUF_SIZE];
            Boolean bNeedBypassworkaround = false;
            while (true) {
                if (DP2P_Client.bShouldStop.booleanValue()) {
                    break;
                }
                int[] frameNumber = new int[1];
                int ret = DP2P_Client.m_DP2PInstance.avRecvFrameData(videoBuffer, VIDEO_BUF_SIZE, frameInfo, 16, frameNumber);
                if (ret == -20012) {
                    try {
                        Thread.sleep(30L);
                    } catch (InterruptedException e) {
                        System.out.println(e.getMessage());
                    }
                } else if (ret == -20014) {
                    System.out.printf("[%s] Lost video frame number[%d]\n", Thread.currentThread().getName(), Integer.valueOf(frameNumber[0]));
                } else if (ret == -20013) {
                    System.out.printf("[%s] Incomplete video frame number[%d]\n", Thread.currentThread().getName(), Integer.valueOf(frameNumber[0]));
                } else {
                    if (DP2P_Client.currentStatus != 2) {
                        DP2P_Client.currentStatus = 2;
                    }
                    int frame_type = byteToUnsignedInt(frameInfo[2]);
                    int seq_num = byteToUnsignedInt(frameInfo[5]);
                    if (frame_type == 1) {
                        need_wait_for_I_picture = false;
                        pre_seq_num = seq_num;
                    }
                    if (need_wait_for_I_picture) {
                        continue;
                    } else {
                        if (frame_type != 1 && seq_num != (pre_seq_num + 1) % 256) {
                            need_wait_for_I_picture = true;
                        }
                        if (ret == -20015) {
                            System.out.printf("[%s] AV_ER_SESSION_CLOSE_BY_REMOTE\n", Thread.currentThread().getName());
                            DP2P_Client.lastError = ret;
                            break;
                        }
                        if (ret == -20016) {
                            System.out.printf("[%s] AV_ER_REMOTE_TIMEOUT_DISCONNECT\n", Thread.currentThread().getName());
                            DP2P_Client.lastError = ret;
                            break;
                        }
                        if (ret == -20010) {
                            System.out.printf("[%s] Session cant be used anymore\n", Thread.currentThread().getName());
                            DP2P_Client.lastError = ret;
                            break;
                        }
                        pre_seq_num = seq_num;
                        DP2P_Client.fourBytesToLong(frameInfo[15], frameInfo[14], frameInfo[13], frameInfo[12]);
                        if (!bNeedBypassworkaround.booleanValue()) {
                            byte[] frameVideoBuffer = new byte[ret];
                            System.arraycopy(videoBuffer, 0, frameVideoBuffer, 0, ret);
                            synchronized (DP2P_Client.videoFrameBuffer) {
                                DP2P_Client.videoFrameBuffer.add(frameVideoBuffer);
                            }
                            bNeedBypassworkaround = false;
                        } else {
                            bNeedBypassworkaround = false;
                        }
                        try {
                            Thread.sleep(20L);
                        } catch (InterruptedException e2) {
                            e2.printStackTrace();
                        }
                    }
                }
            }
            System.out.printf("[%s] Exit\n", Thread.currentThread().getName());
        }
    }

    public static class AudioThread implements Runnable {
        static final int AUDIO_BUF_SIZE = 1024;
        static final int FRAME_INFO_SIZE = 16;

        @Override // java.lang.Runnable
        public void run() {
            System.out.printf("[%s] Start\n", Thread.currentThread().getName());
            byte[] frameInfo = new byte[16];
            byte[] audioBuffer = new byte[1024];
            while (true) {
                if (DP2P_Client.bShouldStop.booleanValue()) {
                    break;
                }
                int ret = DP2P_Client.m_DP2PInstance.avCheckAudioBuf();
                if (ret < 0) {
                    System.out.printf("[%s] avCheckAudioBuf() failed: %d\n", Thread.currentThread().getName(), Integer.valueOf(ret));
                    break;
                }
                if (ret < 3) {
                    try {
                        Thread.sleep(120L);
                    } catch (InterruptedException e) {
                        System.out.println(e.getMessage());
                    }
                } else {
                    int[] frameNumber = new int[1];
                    int ret2 = DP2P_Client.m_DP2PInstance.avRecvAudioData(audioBuffer, 1024, frameInfo, 16, frameNumber);
                    if (ret2 == -20015) {
                        System.out.printf("[%s] AV_ER_SESSION_CLOSE_BY_REMOTE\n", Thread.currentThread().getName());
                        DP2P_Client.lastError = ret2;
                        break;
                    }
                    if (ret2 == -20016) {
                        System.out.printf("[%s] AV_ER_REMOTE_TIMEOUT_DISCONNECT\n", Thread.currentThread().getName());
                        DP2P_Client.lastError = ret2;
                        break;
                    }
                    if (ret2 == -20010) {
                        System.out.printf("[%s] Session cant be used anymore\n", Thread.currentThread().getName());
                        DP2P_Client.lastError = ret2;
                        break;
                    }
                    if (ret2 != -20014) {
                        DP2P_Client.fourBytesToLong(frameInfo[15], frameInfo[14], frameInfo[13], frameInfo[12]);
                        if (ret2 > 0) {
                            byte[] frameAudioBuffer = new byte[ret2];
                            System.arraycopy(audioBuffer, 0, frameAudioBuffer, 0, ret2);
                            synchronized (DP2P_Client.audioFrameBuffer) {
                                DP2P_Client.audioFrameBuffer.add(frameAudioBuffer);
                                if (DP2P_Client.audioFrameBuffer.size() > 6) {
                                    DP2P_Client.audioFrameBuffer.remove(0);
                                }
                            }
                        }
                        try {
                            Thread.sleep(10L);
                        } catch (InterruptedException e2) {
                            e2.printStackTrace();
                        }
                    } else {
                        continue;
                    }
                }
            }
            System.out.printf("[%s] Exit\n", Thread.currentThread().getName());
        }
    }

    public static class EventThread implements Runnable {
        static final int EVENT_BUF_SIZE = 1024;
        static final int FRAME_INFO_SIZE = 16;

        @Override // java.lang.Runnable
        public void run() {
            System.out.printf("[%s] Start\n", Thread.currentThread().getName());
            byte[] frameInfo = new byte[16];
            byte[] eventBuffer = new byte[1024];
            int eventIndex = DP2P_Client.m_DP2PInstance.avEventStart(15L);
            while (true) {
                if (DP2P_Client.bShouldStop.booleanValue() || eventIndex < 0) {
                    break;
                }
                int[] frameNumber = new int[1];
                int ret = DP2P_Client.m_DP2PInstance.avRecvEventData(eventBuffer, 1024, frameInfo, 16, frameNumber);
                if (ret == -20015) {
                    System.out.printf("[%s] AV_ER_SESSION_CLOSE_BY_REMOTE\n", Thread.currentThread().getName());
                    DP2P_Client.lastError = ret;
                    break;
                }
                if (ret == -20016) {
                    System.out.printf("[%s] AV_ER_REMOTE_TIMEOUT_DISCONNECT\n", Thread.currentThread().getName());
                    DP2P_Client.lastError = ret;
                    break;
                }
                if (ret == -20010) {
                    System.out.printf("[%s] Session cant be used anymore\n", Thread.currentThread().getName());
                    DP2P_Client.lastError = ret;
                    break;
                } else if (ret != -20014) {
                    if (ret == -20012) {
                        try {
                            Thread.sleep(120L);
                        } catch (InterruptedException e) {
                            System.out.println(e.getMessage());
                        }
                    } else {
                        DP2P_Client.parseEventBuffer(eventBuffer, ret);
                        try {
                            Thread.sleep(10L);
                        } catch (InterruptedException e2) {
                            e2.printStackTrace();
                        }
                    }
                }
            }
            DP2P_Client.m_DP2PInstance.avEventStop();
            System.out.printf("[%s] Exit\n", Thread.currentThread().getName());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long fourBytesToLong(byte b1, byte b2, byte b3, byte b4) {
        int temp0 = b1 & 255;
        int temp1 = b2 & 255;
        int temp2 = b3 & 255;
        int temp3 = b4 & 255;
        return (temp0 << 24) + (temp1 << 16) + (temp2 << 8) + temp3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void parseEventBuffer(byte[] eventBuffer, int availableBufferSize) {
        while (availableBufferSize >= 12) {
            char event_typeChar = (char) eventBuffer[0];
            long payloadSize = fourBytesToLong(eventBuffer[11], eventBuffer[10], eventBuffer[9], eventBuffer[8]);
            if (payloadSize == 0) {
                byte[] event_valueBytes = {eventBuffer[7], eventBuffer[6], eventBuffer[5], eventBuffer[4]};
                ByteBuffer event_valueBuffer = ByteBuffer.wrap(event_valueBytes);
                if (event_typeChar == 'V') {
                    currentVolume = event_valueBuffer.getFloat();
                } else if (event_typeChar == 'T') {
                    currentTemperature = (int) event_valueBuffer.getFloat();
                }
            }
            int restBufferLength = (int) ((availableBufferSize - 12) - payloadSize);
            if (restBufferLength > 12) {
                byte[] newEventBuffer = new byte[restBufferLength];
                System.arraycopy(eventBuffer, (int) (12 + payloadSize), newEventBuffer, 0, restBufferLength);
                eventBuffer = newEventBuffer;
            }
            availableBufferSize = (int) (availableBufferSize - (12 + payloadSize));
        }
    }

    public int getLastCGICode() {
        return lastCGICommandError;
    }

    public String sendCGICommand(String commandString) throws InterruptedException {
        if (currentStatus != 2) {
            lastError = AVAPIs.AV_ER_DATA_NOREADY;
            lastCGICommandError = AVAPIs.AV_ER_DATA_NOREADY;
            return null;
        }
        if (commandString.contains(CommBaseActivity.COMMAND_PTZ_UP) || commandString.contains(CommBaseActivity.COMMAND_PTZ_DOWN) || commandString.contains(CommBaseActivity.COMMAND_PTZ_LEFT) || commandString.contains(CommBaseActivity.COMMAND_PTZ_RIGHT)) {
            this.isRepeat = true;
            this.repeat_count = 0;
        }
        int ret = m_DP2PInstance.sendCGICommand(commandString);
        if (ret != 0) {
            lastError = ret;
            lastCGICommandError = ret;
            if (this.isRepeat && (commandString.contains(CommBaseActivity.COMMAND_PTZ_VERTICAL) || commandString.contains(CommBaseActivity.COMMAND_PTZ_HORIZONTAL))) {
                if (this.repeat_count <= 15) {
                    this.repeat_count++;
                    Thread.sleep(50L);
                    sendCGICommand(commandString);
                } else {
                    this.repeat_count = 0;
                }
            }
            return null;
        }
        lastCGICommandError = ret;
        if (commandString.contains(CommBaseActivity.COMMAND_PTZ_VERTICAL) || commandString.contains(CommBaseActivity.COMMAND_PTZ_HORIZONTAL)) {
            this.isRepeat = false;
        }
        try {
            Thread.sleep(100L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        String reStr = m_DP2PInstance.waitCGICommandResult();
        if (reStr != null) {
            Log.i("DP2P_Client", ">>>>>>>> P2P: Result: [\n" + reStr + "\n]");
            if (reStr.equals("")) {
                return null;
            }
            return reStr;
        }
        return reStr;
    }
}
