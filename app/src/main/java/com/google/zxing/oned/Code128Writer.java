package com.google.zxing.oned;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

/* loaded from: classes.dex */
public final class Code128Writer extends UPCEANWriter {
    private static final int CODE_CODE_B = 100;
    private static final int CODE_CODE_C = 99;
    private static final int CODE_START_B = 104;
    private static final int CODE_START_C = 105;
    private static final int CODE_STOP = 106;

    @Override // com.google.zxing.oned.UPCEANWriter, com.google.zxing.Writer
    public BitMatrix encode(String contents, BarcodeFormat format, int width, int height, Hashtable hints) throws WriterException {
        if (format != BarcodeFormat.CODE_128) {
            throw new IllegalArgumentException(new StringBuffer().append("Can only encode CODE_128, but got ").append(format).toString());
        }
        return super.encode(contents, format, width, height, hints);
    }

    @Override // com.google.zxing.oned.UPCEANWriter
    public byte[] encode(String contents) throws NumberFormatException {
        int newCodeSet;
        int patternIndex;
        int length = contents.length();
        if (length < 1 || length > 80) {
            throw new IllegalArgumentException(new StringBuffer().append("Contents length should be between 1 and 80 characters, but got ").append(length).toString());
        }
        for (int i = 0; i < length; i++) {
            char c = contents.charAt(i);
            if (c < ' ' || c > '~') {
                throw new IllegalArgumentException("Contents should only contain characters between ' ' and '~'");
            }
        }
        Vector patterns = new Vector();
        int checkSum = 0;
        int checkWeight = 1;
        int codeSet = 0;
        int position = 0;
        while (position < length) {
            int requiredDigitCount = codeSet == CODE_CODE_C ? 2 : 4;
            if (length - position >= requiredDigitCount && isDigits(contents, position, requiredDigitCount)) {
                newCodeSet = CODE_CODE_C;
            } else {
                newCodeSet = CODE_CODE_B;
            }
            if (newCodeSet == codeSet) {
                if (codeSet == CODE_CODE_B) {
                    patternIndex = contents.charAt(position) - ' ';
                    position++;
                } else {
                    patternIndex = Integer.parseInt(contents.substring(position, position + 2));
                    position += 2;
                }
            } else {
                if (codeSet == 0) {
                    if (newCodeSet == CODE_CODE_B) {
                        patternIndex = CODE_START_B;
                    } else {
                        patternIndex = CODE_START_C;
                    }
                } else {
                    patternIndex = newCodeSet;
                }
                codeSet = newCodeSet;
            }
            patterns.addElement(Code128Reader.CODE_PATTERNS[patternIndex]);
            checkSum += patternIndex * checkWeight;
            if (position != 0) {
                checkWeight++;
            }
        }
        patterns.addElement(Code128Reader.CODE_PATTERNS[checkSum % 103]);
        patterns.addElement(Code128Reader.CODE_PATTERNS[CODE_STOP]);
        int codeWidth = 0;
        Enumeration patternEnumeration = patterns.elements();
        while (patternEnumeration.hasMoreElements()) {
            int[] pattern = (int[]) patternEnumeration.nextElement();
            for (int i2 : pattern) {
                codeWidth += i2;
            }
        }
        byte[] result = new byte[codeWidth];
        Enumeration patternEnumeration2 = patterns.elements();
        int pos = 0;
        while (patternEnumeration2.hasMoreElements()) {
            pos += appendPattern(result, pos, (int[]) patternEnumeration2.nextElement(), 1);
        }
        return result;
    }

    private static boolean isDigits(String value, int start, int length) {
        int end = start + length;
        for (int i = start; i < end; i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
