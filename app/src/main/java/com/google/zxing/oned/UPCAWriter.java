package com.google.zxing.oned;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import java.util.Hashtable;

/* loaded from: classes.dex */
public class UPCAWriter implements Writer {
    private final EAN13Writer subWriter = new EAN13Writer();

    @Override // com.google.zxing.Writer
    public BitMatrix encode(String contents, BarcodeFormat format, int width, int height) throws WriterException {
        return encode(contents, format, width, height, null);
    }

    @Override // com.google.zxing.Writer
    public BitMatrix encode(String contents, BarcodeFormat format, int width, int height, Hashtable hints) throws WriterException {
        if (format != BarcodeFormat.UPC_A) {
            throw new IllegalArgumentException(new StringBuffer().append("Can only encode UPC-A, but got ").append(format).toString());
        }
        return this.subWriter.encode(preencode(contents), BarcodeFormat.EAN_13, width, height, hints);
    }

    private static String preencode(String contents) {
        int length = contents.length();
        if (length == 11) {
            int sum = 0;
            for (int i = 0; i < 11; i++) {
                sum += (i % 2 == 0 ? 3 : 1) * (contents.charAt(i) - '0');
            }
            contents = new StringBuffer().append(contents).append((1000 - sum) % 10).toString();
        } else if (length != 12) {
            throw new IllegalArgumentException(new StringBuffer().append("Requested contents should be 11 or 12 digits long, but got ").append(contents.length()).toString());
        }
        return new StringBuffer().append('0').append(contents).toString();
    }
}
