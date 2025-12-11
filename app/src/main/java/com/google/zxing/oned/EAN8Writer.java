package com.google.zxing.oned;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import java.util.Hashtable;

/* loaded from: classes.dex */
public final class EAN8Writer extends UPCEANWriter {
    private static final int codeWidth = 67;

    @Override // com.google.zxing.oned.UPCEANWriter, com.google.zxing.Writer
    public BitMatrix encode(String contents, BarcodeFormat format, int width, int height, Hashtable hints) throws WriterException {
        if (format != BarcodeFormat.EAN_8) {
            throw new IllegalArgumentException(new StringBuffer().append("Can only encode EAN_8, but got ").append(format).toString());
        }
        return super.encode(contents, format, width, height, hints);
    }

    @Override // com.google.zxing.oned.UPCEANWriter
    public byte[] encode(String contents) throws NumberFormatException {
        if (contents.length() != 8) {
            throw new IllegalArgumentException(new StringBuffer().append("Requested contents should be 8 digits long, but got ").append(contents.length()).toString());
        }
        byte[] result = new byte[codeWidth];
        int pos = 0 + appendPattern(result, 0, UPCEANReader.START_END_PATTERN, 1);
        for (int i = 0; i <= 3; i++) {
            int digit = Integer.parseInt(contents.substring(i, i + 1));
            pos += appendPattern(result, pos, UPCEANReader.L_PATTERNS[digit], 0);
        }
        int pos2 = pos + appendPattern(result, pos, UPCEANReader.MIDDLE_PATTERN, 0);
        for (int i2 = 4; i2 <= 7; i2++) {
            int digit2 = Integer.parseInt(contents.substring(i2, i2 + 1));
            pos2 += appendPattern(result, pos2, UPCEANReader.L_PATTERNS[digit2], 1);
        }
        int iAppendPattern = pos2 + appendPattern(result, pos2, UPCEANReader.START_END_PATTERN, 1);
        return result;
    }
}
