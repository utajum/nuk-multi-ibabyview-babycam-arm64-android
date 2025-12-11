package com.es.nuk.ibabyview;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class ImageLoaderUtils {
    public static void CopyStream(InputStream is, OutputStream os) throws IOException {
        try {
            byte[] bytes = new byte[DP2PContext.MAX_SIZE_IOCTRL_BUF];
            while (true) {
                int count = is.read(bytes, 0, DP2PContext.MAX_SIZE_IOCTRL_BUF);
                if (count != -1) {
                    os.write(bytes, 0, count);
                } else {
                    return;
                }
            }
        } catch (Exception e) {
        }
    }
}
