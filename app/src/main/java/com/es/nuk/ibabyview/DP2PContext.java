package com.es.nuk.ibabyview;

import android.app.Application;
import android.util.Log;
import com.tutk.IOTC.AVAPIs;
import com.tutk.IOTC.IOTCAPIs;
import com.tutk.IOTC.St_SInfo;
import java.nio.ByteBuffer;

/* loaded from: classes.dex */
public class DP2PContext extends Application {
    public static final int AUDIO_CHANNEL_STERO = 1;
    public static final int AUDIO_DATABITS_16 = 1;
    public static final int AUDIO_SAMPLE_44K = 7;
    public static final int EVENT_CHANNEL_ID = 20;
    public static final int IOTYPE_USER_IPCAM_AUDIOSTART = 768;
    public static final int IOTYPE_USER_IPCAM_SPEAKERSTART = 848;
    public static final int IOTYPE_USER_IPCAM_SPEAKERSTOP = 849;
    public static final int IOTYPE_USER_IPCAM_START = 511;
    public static final int MAX_SIZE_IOCTRL_BUF = 1024;
    public static final byte MEDIA_CODEC_AUDIO_ADPCM = -117;
    private String m_NAT_mode;
    private int m_TalkSessionAVIndex;
    private AVAPIs m_av;
    private int m_avIndex;
    private int m_connection_status;
    private String m_device_IP;
    private int m_eventIndex;
    private St_SInfo m_info;
    private IOTCAPIs m_iotc;
    private String m_lastCGICommandResult;
    private int m_max_num_allowed;
    private String m_password;
    private String m_remote_WAN_IP;
    private int m_session_status;
    private int m_sid;
    private int m_talkChannekID;
    private String m_uid;
    private String m_username;
    private boolean talkSessionStopping;

    public DP2PContext() {
        this.m_lastCGICommandResult = null;
        this.m_info = null;
        this.m_iotc = null;
        this.m_av = null;
        this.m_username = null;
        this.m_password = null;
        this.m_connection_status = 0;
        this.m_session_status = 0;
        this.m_max_num_allowed = 0;
        this.m_uid = null;
        this.m_sid = -1;
        this.m_avIndex = -1;
        this.m_eventIndex = -1;
        this.m_device_IP = null;
        this.m_remote_WAN_IP = null;
        this.m_NAT_mode = null;
        this.m_talkChannekID = -1;
        this.m_TalkSessionAVIndex = -1;
        this.talkSessionStopping = false;
        this.m_info = new St_SInfo();
        this.m_iotc = new IOTCAPIs();
        this.m_av = new AVAPIs();
    }

    public DP2PContext(String UID) {
        this.m_lastCGICommandResult = null;
        this.m_info = null;
        this.m_iotc = null;
        this.m_av = null;
        this.m_username = null;
        this.m_password = null;
        this.m_connection_status = 0;
        this.m_session_status = 0;
        this.m_max_num_allowed = 0;
        this.m_uid = null;
        this.m_sid = -1;
        this.m_avIndex = -1;
        this.m_eventIndex = -1;
        this.m_device_IP = null;
        this.m_remote_WAN_IP = null;
        this.m_NAT_mode = null;
        this.m_talkChannekID = -1;
        this.m_TalkSessionAVIndex = -1;
        this.talkSessionStopping = false;
        this.m_uid = UID;
        this.m_info = new St_SInfo();
        this.m_iotc = new IOTCAPIs();
        this.m_av = new AVAPIs();
    }

    public boolean Initialize(int UDPPort, String P2PHostNamePrimary, String P2PHostNameSecondary, String P2PHostNameThird, String P2PHostNameFourth) {
        long[] verL = new long[1];
        IOTCAPIs.IOTC_Get_Version(verL);
        Log.d("avInitialize", "--------------------------- IOTC_Get_Version = " + verL[0] + "\n");
        int ver = AVAPIs.avGetAVApiVer();
        String verHex = Integer.toHexString(ver);
        Log.d("avInitialize", "--------------------------- avGetAVApiVer = " + verHex + "\n");
        this.m_connection_status = IOTCAPIs.IOTC_Initialize(UDPPort, P2PHostNamePrimary, P2PHostNameSecondary, P2PHostNameThird, P2PHostNameFourth);
        if (this.m_connection_status == 0 || this.m_connection_status == -3) {
            return true;
        }
        System.out.printf("Device connect exit...!!\n", new Object[0]);
        return false;
    }

    public int avInitialize(int nMaxNumAllowed) {
        this.m_max_num_allowed = nMaxNumAllowed;
        return AVAPIs.avInitialize(this.m_max_num_allowed);
    }

    public int Connect() {
        this.m_sid = IOTCAPIs.IOTC_Connect_ByUID(this.m_uid);
        return this.m_sid;
    }

    public int Connect_ByUID(String UID) {
        this.m_uid = UID;
        this.m_sid = IOTCAPIs.IOTC_Connect_ByUID(this.m_uid);
        return this.m_sid;
    }

    public int Session_Check() {
        this.m_session_status = IOTCAPIs.IOTC_Session_Check(this.m_sid, this.m_info);
        this.m_remote_WAN_IP = new String(this.m_info.RemoteIP).trim();
        if (this.m_info.Mode == 0 || this.m_info.Mode == 2) {
            this.m_device_IP = this.m_remote_WAN_IP;
        }
        return this.m_session_status;
    }

    public int avClientStart(String viewAcc, String viewPwd, long timeout_sec) {
        long[] pSrvType = new long[1];
        this.m_username = viewAcc;
        this.m_password = viewPwd;
        this.m_avIndex = AVAPIs.avClientStart(this.m_sid, this.m_username, this.m_password, timeout_sec, pSrvType, 0);
        return this.m_avIndex;
    }

    public int avEventStart(long timeout_sec) {
        long[] pSrvType = new long[1];
        this.m_eventIndex = AVAPIs.avClientStart(this.m_sid, this.m_username, this.m_password, timeout_sec, pSrvType, 20);
        return this.m_eventIndex;
    }

    public boolean startStreaming() {
        this.m_session_status = AVAPIs.avSendIOCtrl(this.m_avIndex, 255, new byte[2], 2);
        if (this.m_session_status < 0) {
            System.out.printf("start_ipcam_stream failed[%d]\n", Integer.valueOf(this.m_session_status));
            return false;
        }
        this.m_session_status = AVAPIs.avSendIOCtrl(this.m_avIndex, IOTYPE_USER_IPCAM_START, new byte[8], 8);
        if (this.m_session_status < 0) {
            System.out.printf("start_ipcam_stream failed[%d]\n", Integer.valueOf(this.m_session_status));
            return false;
        }
        this.m_session_status = AVAPIs.avSendIOCtrl(this.m_avIndex, IOTYPE_USER_IPCAM_AUDIOSTART, new byte[8], 8);
        if (this.m_session_status < 0) {
            System.out.printf("start_ipcam_stream failed[%d]\n", Integer.valueOf(this.m_session_status));
            return false;
        }
        byte[] bytes = ByteBuffer.allocate(4).putInt(20).array();
        byte[] ioMsg = {bytes[3], bytes[2], bytes[1], bytes[0], 0, 0, 0, 0};
        this.m_session_status = AVAPIs.avSendIOCtrl(this.m_avIndex, AVIOCTRL_MSGTYPE.IOTYPE_USER_IPCAM_EL_EVENT_START, ioMsg, 8);
        if (this.m_session_status >= 0) {
            return true;
        }
        System.out.printf("start_ipcam_stream failed[%d]\n", Integer.valueOf(this.m_session_status));
        return false;
    }

    public void avClientStop() {
        AVAPIs.avClientStop(this.m_avIndex);
        System.out.printf("avClientStop OK\n", new Object[0]);
    }

    public void avEventStop() {
        AVAPIs.avClientStop(this.m_eventIndex);
        this.m_eventIndex = -1;
        System.out.printf("avEventStop OK\n", new Object[0]);
    }

    public void Session_Close() {
        IOTCAPIs.IOTC_Session_Close(this.m_sid);
        System.out.printf("IOTC_Session_Close OK\n", new Object[0]);
    }

    public void DeInitialize() {
        IOTCAPIs.IOTC_DeInitialize();
        System.out.printf("StreamClient exit...\n", new Object[0]);
    }

    public void setUID(String UID) {
        this.m_uid = UID;
    }

    public int getConnectionMode() {
        return this.m_info.Mode;
    }

    public String getDeviceIP() {
        return this.m_device_IP;
    }

    public int getConnectionStatus() {
        return this.m_connection_status;
    }

    public int getSessionStatus() {
        return this.m_session_status;
    }

    public static byte[] intToByteArray(int a) {
        byte[] ret = {(byte) ((a >> 24) & 255), (byte) ((a >> 16) & 255), (byte) ((a >> 8) & 255), (byte) (a & 255)};
        return ret;
    }

    public String getDeviceIP_via_P2P() {
        int[] pioType = new int[1];
        byte[] ioCtrlBuf = new byte[MAX_SIZE_IOCTRL_BUF];
        String request_cmd = new String("/param.cgi?action=list&group=Interface1.Net.IPAddress");
        while (true) {
            int msg_len = request_cmd.length() + 1;
            byte[] sendBuf = new byte[msg_len + 8];
            sendBuf[0] = 0;
            sendBuf[1] = 0;
            sendBuf[2] = 0;
            sendBuf[3] = 0;
            byte[] byte2 = intToByteArray(msg_len);
            int wriet_pos = 0 + 4;
            for (int j = 0; j < 4; j++) {
                sendBuf[wriet_pos] = byte2[j];
                wriet_pos++;
            }
            byte[] payload = request_cmd.getBytes();
            for (int k = 0; k < msg_len - 1; k++) {
                sendBuf[wriet_pos] = payload[k];
                wriet_pos++;
            }
            sendBuf[wriet_pos] = 0;
            this.m_session_status = AVAPIs.avSendIOCtrl(this.m_avIndex, AVIOCTRL_MSGTYPE.IOTYPE_USER_IPCAM_EL_API_REQ, sendBuf, sendBuf.length);
            if (this.m_session_status >= 0) {
                this.m_session_status = AVAPIs.avRecvIOCtrl(this.m_avIndex, pioType, ioCtrlBuf, MAX_SIZE_IOCTRL_BUF, 2000);
                if (this.m_session_status >= 0) {
                    if (pioType[0] == 8193) {
                        String tmpString = new String(ioCtrlBuf).trim();
                        if (tmpString.startsWith("Interface1.Net.IPAddress=")) {
                            this.m_device_IP = tmpString.replace("Interface1.Net.IPAddress=", "");
                        }
                        System.out.printf("m_target_ip_address = %s\n", this.m_device_IP);
                    }
                } else if (this.m_session_status != -20011) {
                    System.out.printf("avRecvIOCtrl error, code[%d]\n", Integer.valueOf(this.m_session_status));
                    this.m_device_IP = null;
                    break;
                }
            } else {
                System.out.printf("start_ipcam_stream failed[%d]\n", Integer.valueOf(this.m_session_status));
                return null;
            }
        }
        return this.m_device_IP;
    }

    public int avRecvFrameData(byte[] buf, int bufMaxSize, byte[] pFrmInfo, int FrmInfoMaxSize, int[] pFrmNo) {
        int[] outBufSize = new int[1];
        int[] outFrmSize = new int[1];
        int[] outFrmInfoSize = new int[1];
        return AVAPIs.avRecvFrameData2(this.m_avIndex, buf, bufMaxSize, outBufSize, outFrmSize, pFrmInfo, FrmInfoMaxSize, outFrmInfoSize, pFrmNo);
    }

    public int avRecvAudioData(byte[] buf, int bufMaxSize, byte[] pFrmInfo, int FrmInfoMaxSize, int[] pFrmNo) {
        return AVAPIs.avRecvAudioData(this.m_avIndex, buf, bufMaxSize, pFrmInfo, FrmInfoMaxSize, pFrmNo);
    }

    public int avRecvEventData(byte[] buf, int bufMaxSize, byte[] pFrmInfo, int FrmInfoMaxSize, int[] pFrmNo) {
        int[] outBufSize = new int[1];
        int[] outFrmSize = new int[1];
        int[] outFrmInfoSize = new int[1];
        return AVAPIs.avRecvFrameData2(this.m_eventIndex, buf, bufMaxSize, outBufSize, outFrmSize, pFrmInfo, FrmInfoMaxSize, outFrmInfoSize, pFrmNo);
    }

    public int avCheckAudioBuf() {
        return AVAPIs.avCheckAudioBuf(this.m_avIndex);
    }

    public int avCheckEventBuf() {
        return AVAPIs.avCheckAudioBuf(this.m_eventIndex);
    }

    public int sendCGICommand(String commandString) {
        this.m_lastCGICommandResult = null;
        byte[] ctrlBuf = new byte[512];
        ctrlBuf[0] = 0;
        int commandStringLength = commandString.length();
        byte[] bytes = ByteBuffer.allocate(4).putInt(commandStringLength).array();
        ctrlBuf[4] = bytes[3];
        ctrlBuf[5] = bytes[2];
        ctrlBuf[6] = bytes[1];
        ctrlBuf[7] = bytes[0];
        System.arraycopy(commandString.getBytes(), 0, ctrlBuf, 8, commandStringLength);
        int ret = AVAPIs.avSendIOCtrl(this.m_avIndex, AVIOCTRL_MSGTYPE.IOTYPE_USER_IPCAM_EL_API_REQ, ctrlBuf, 512);
        if (ret < 0) {
            System.out.printf("Send CGI Command failed[%d]\n", Integer.valueOf(ret));
        }
        return ret;
    }

    public String waitCGICommandResult() {
        int[] pioType = new int[1];
        byte[] ioCtrlBuf = new byte[MAX_SIZE_IOCTRL_BUF];
        boolean bShouldFinished = false;
        String resultString = "";
        while (!bShouldFinished && this.m_session_status == 0) {
            int ret = AVAPIs.avRecvIOCtrl(this.m_avIndex, pioType, ioCtrlBuf, MAX_SIZE_IOCTRL_BUF, 30000);
            if (ret != 0) {
                if (ret <= 0) {
                    break;
                }
                if (pioType[0] == 8193) {
                    String tmpString = new String(ioCtrlBuf).trim();
                    resultString = String.valueOf(resultString) + tmpString;
                    if (ioCtrlBuf[ret - 1] == 0) {
                        bShouldFinished = true;
                        this.m_lastCGICommandResult = resultString;
                    }
                }
            }
        }
        return resultString;
    }

    public String getLastCGICommandResult() {
        return this.m_lastCGICommandResult;
    }

    public int avTalkStart(long timeout_sec) {
        long[] jArr = new long[1];
        int freeChannelID = IOTCAPIs.IOTC_Session_Get_Free_Channel(this.m_sid);
        byte[] bytes = ByteBuffer.allocate(4).putInt(freeChannelID).array();
        byte[] ioMsg = {bytes[3], bytes[2], bytes[1], bytes[0], 0, 0, 0, 0};
        this.m_session_status = AVAPIs.avSendIOCtrl(this.m_avIndex, IOTYPE_USER_IPCAM_SPEAKERSTART, ioMsg, 8);
        if (this.m_session_status < 0) {
            Log.e("DP2PContext", "IOTYPE_USER_IPCAM_SPEAKERSTART failed[" + String.valueOf(this.m_session_status) + "]\n");
            return -1;
        }
        this.m_TalkSessionAVIndex = AVAPIs.avServStart(this.m_sid, null, null, timeout_sec, 0L, freeChannelID);
        if (this.m_TalkSessionAVIndex < 0) {
            Log.e("DP2PContext", "avServStart failed[" + String.valueOf(this.m_TalkSessionAVIndex) + "]\n");
            return -1;
        }
        this.m_talkChannekID = freeChannelID;
        return this.m_talkChannekID;
    }

    public class FRAMEINFO_t {
        public byte cam_index;
        public short codec_id;
        public byte flags;
        public byte onlineNum;
        public byte[] reserve1 = new byte[3];
        public int reserve2;
        public int timestamp;

        public FRAMEINFO_t() {
        }
    }

    public boolean sendAudioToTalkSession(byte[] adpcmData) {
        if (this.talkSessionStopping || this.m_TalkSessionAVIndex == -1) {
            return false;
        }
        FRAMEINFO_t talkSessionFrameInfo = new FRAMEINFO_t();
        talkSessionFrameInfo.codec_id = (short) -117;
        talkSessionFrameInfo.flags = (byte) 31;
        talkSessionFrameInfo.timestamp = (int) System.nanoTime();
        talkSessionFrameInfo.reserve2 = 64;
        byte[] bytes = ByteBuffer.allocate(4).putInt(adpcmData.length).array();
        byte[] bytes2 = ByteBuffer.allocate(4).putInt((int) System.nanoTime()).array();
        byte[] talkSessionFrameInfoByteArray = {MEDIA_CODEC_AUDIO_ADPCM, 0, 31, 0, 0, 0, 0, 0, bytes[3], bytes[2], bytes[1], bytes[0], bytes2[3], bytes2[2], bytes2[1], bytes2[0]};
        int ret = AVAPIs.avSendAudioData(this.m_TalkSessionAVIndex, adpcmData, adpcmData.length, talkSessionFrameInfoByteArray, 16);
        if (ret >= 0) {
            return true;
        }
        Log.e("DP2PClientContext", "avSendAudioData fail,error code:[" + String.valueOf(ret) + "]");
        return false;
    }

    public boolean avTalkStop() {
        if (this.talkSessionStopping) {
            return false;
        }
        this.talkSessionStopping = true;
        AVAPIs.avServStop(this.m_TalkSessionAVIndex);
        this.m_TalkSessionAVIndex = -1;
        byte[] bytes = ByteBuffer.allocate(4).putInt(this.m_talkChannekID).array();
        byte[] ioMsg = {bytes[3], bytes[2], bytes[1], bytes[0], 0, 0, 0, 0};
        this.m_session_status = AVAPIs.avSendIOCtrl(this.m_avIndex, IOTYPE_USER_IPCAM_SPEAKERSTOP, ioMsg, 8);
        if (this.m_session_status < 0) {
            System.out.printf("IOTYPE_USER_IPCAM_SPEAKERSTOP failed[%d]\n", Integer.valueOf(this.m_session_status));
            return false;
        }
        this.m_talkChannekID = -1;
        this.talkSessionStopping = false;
        return true;
    }
}
