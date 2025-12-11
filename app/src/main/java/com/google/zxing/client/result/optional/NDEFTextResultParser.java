package com.google.zxing.client.result.optional;

import com.google.zxing.Result;
import com.google.zxing.client.result.TextParsedResult;

/* loaded from: classes.dex */
final class NDEFTextResultParser extends AbstractNDEFResultParser {
    NDEFTextResultParser() {
    }

    public static TextParsedResult parse(Result result) {
        NDEFRecord ndefRecord;
        byte[] bytes = result.getRawBytes();
        if (bytes == null || (ndefRecord = NDEFRecord.readRecord(bytes, 0)) == null || !ndefRecord.isMessageBegin() || !ndefRecord.isMessageEnd() || !ndefRecord.getType().equals(NDEFRecord.TEXT_WELL_KNOWN_TYPE)) {
            return null;
        }
        String[] languageText = decodeTextPayload(ndefRecord.getPayload());
        return new TextParsedResult(languageText[0], languageText[1]);
    }

    static String[] decodeTextPayload(byte[] payload) {
        byte statusByte = payload[0];
        boolean isUTF16 = (statusByte & 128) != 0;
        int languageLength = statusByte & 31;
        String language = bytesToString(payload, 1, languageLength, "US-ASCII");
        String encoding = isUTF16 ? "UTF-16" : "UTF8";
        String text = bytesToString(payload, languageLength + 1, (payload.length - languageLength) - 1, encoding);
        return new String[]{language, text};
    }
}
