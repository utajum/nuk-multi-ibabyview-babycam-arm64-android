package com.google.zxing.client.result;

import com.google.zxing.Result;

/* loaded from: classes.dex */
final class EmailDoCoMoResultParser extends AbstractDoCoMoResultParser {
    private static final char[] ATEXT_SYMBOLS = {'@', '.', '!', '#', '$', '%', '&', '\'', '*', '+', '-', '/', '=', '?', '^', '_', '`', '{', '|', '}', '~'};

    EmailDoCoMoResultParser() {
    }

    public static EmailAddressParsedResult parse(Result result) {
        String[] rawTo;
        String rawText = result.getText();
        if (rawText == null || !rawText.startsWith("MATMSG:") || (rawTo = matchDoCoMoPrefixedField("TO:", rawText, true)) == null) {
            return null;
        }
        String to = rawTo[0];
        if (!isBasicallyValidEmailAddress(to)) {
            return null;
        }
        String subject = matchSingleDoCoMoPrefixedField("SUB:", rawText, false);
        String body = matchSingleDoCoMoPrefixedField("BODY:", rawText, false);
        return new EmailAddressParsedResult(to, subject, body, new StringBuffer().append("mailto:").append(to).toString());
    }

    static boolean isBasicallyValidEmailAddress(String email) {
        if (email == null) {
            return false;
        }
        boolean atFound = false;
        for (int i = 0; i < email.length(); i++) {
            char c = email.charAt(i);
            if ((c < 'a' || c > 'z') && ((c < 'A' || c > 'Z') && ((c < '0' || c > '9') && !isAtextSymbol(c)))) {
                return false;
            }
            if (c == '@') {
                if (atFound) {
                    return false;
                }
                atFound = true;
            }
        }
        return atFound;
    }

    private static boolean isAtextSymbol(char c) {
        for (int i = 0; i < ATEXT_SYMBOLS.length; i++) {
            if (c == ATEXT_SYMBOLS[i]) {
                return true;
            }
        }
        return false;
    }
}
