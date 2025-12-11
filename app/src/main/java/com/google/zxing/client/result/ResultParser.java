package com.google.zxing.client.result;

import com.google.zxing.Result;
import java.util.Hashtable;
import java.util.Vector;

/* loaded from: classes.dex */
public abstract class ResultParser {
    public static ParsedResult parseResult(Result theResult) {
        ParsedResult result = BookmarkDoCoMoResultParser.parse(theResult);
        if (result != null) {
            return result;
        }
        ParsedResult result2 = AddressBookDoCoMoResultParser.parse(theResult);
        if (result2 != null) {
            return result2;
        }
        ParsedResult result3 = EmailDoCoMoResultParser.parse(theResult);
        if (result3 != null) {
            return result3;
        }
        ParsedResult result4 = AddressBookAUResultParser.parse(theResult);
        if (result4 != null) {
            return result4;
        }
        ParsedResult result5 = VCardResultParser.parse(theResult);
        if (result5 != null) {
            return result5;
        }
        ParsedResult result6 = BizcardResultParser.parse(theResult);
        if (result6 != null) {
            return result6;
        }
        ParsedResult result7 = VEventResultParser.parse(theResult);
        if (result7 != null) {
            return result7;
        }
        ParsedResult result8 = EmailAddressResultParser.parse(theResult);
        if (result8 != null) {
            return result8;
        }
        ParsedResult result9 = SMTPResultParser.parse(theResult);
        if (result9 != null) {
            return result9;
        }
        ParsedResult result10 = TelResultParser.parse(theResult);
        if (result10 != null) {
            return result10;
        }
        ParsedResult result11 = SMSMMSResultParser.parse(theResult);
        if (result11 != null) {
            return result11;
        }
        ParsedResult result12 = SMSTOMMSTOResultParser.parse(theResult);
        if (result12 != null) {
            return result12;
        }
        ParsedResult result13 = GeoResultParser.parse(theResult);
        if (result13 != null) {
            return result13;
        }
        ParsedResult result14 = WifiResultParser.parse(theResult);
        if (result14 != null) {
            return result14;
        }
        ParsedResult result15 = URLTOResultParser.parse(theResult);
        if (result15 != null) {
            return result15;
        }
        ParsedResult result16 = URIResultParser.parse(theResult);
        if (result16 != null) {
            return result16;
        }
        ParsedResult result17 = ISBNResultParser.parse(theResult);
        if (result17 != null) {
            return result17;
        }
        ParsedResult result18 = ProductResultParser.parse(theResult);
        if (result18 != null) {
            return result18;
        }
        ParsedResult result19 = ExpandedProductResultParser.parse(theResult);
        return result19 != null ? result19 : new TextParsedResult(theResult.getText(), null);
    }

    protected static void maybeAppend(String value, StringBuffer result) {
        if (value != null) {
            result.append('\n');
            result.append(value);
        }
    }

    protected static void maybeAppend(String[] value, StringBuffer result) {
        if (value != null) {
            for (String str : value) {
                result.append('\n');
                result.append(str);
            }
        }
    }

    protected static String[] maybeWrap(String value) {
        if (value == null) {
            return null;
        }
        return new String[]{value};
    }

    protected static String unescapeBackslash(String escaped) {
        int backslash;
        if (escaped != null && (backslash = escaped.indexOf(92)) >= 0) {
            int max = escaped.length();
            StringBuffer unescaped = new StringBuffer(max - 1);
            unescaped.append(escaped.toCharArray(), 0, backslash);
            boolean nextIsEscaped = false;
            for (int i = backslash; i < max; i++) {
                char c = escaped.charAt(i);
                if (nextIsEscaped || c != '\\') {
                    unescaped.append(c);
                    nextIsEscaped = false;
                } else {
                    nextIsEscaped = true;
                }
            }
            return unescaped.toString();
        }
        return escaped;
    }

    private static String urlDecode(String escaped) {
        if (escaped == null) {
            return null;
        }
        char[] escapedArray = escaped.toCharArray();
        int first = findFirstEscape(escapedArray);
        if (first >= 0) {
            int max = escapedArray.length;
            StringBuffer unescaped = new StringBuffer(max - 2);
            unescaped.append(escapedArray, 0, first);
            int i = first;
            while (i < max) {
                char c = escapedArray[i];
                switch (c) {
                    case '%':
                        if (i >= max - 2) {
                            unescaped.append('%');
                            break;
                        } else {
                            int i2 = i + 1;
                            int firstDigitValue = parseHexDigit(escapedArray[i2]);
                            i = i2 + 1;
                            int secondDigitValue = parseHexDigit(escapedArray[i]);
                            if (firstDigitValue < 0 || secondDigitValue < 0) {
                                unescaped.append('%');
                                unescaped.append(escapedArray[i - 1]);
                                unescaped.append(escapedArray[i]);
                            }
                            unescaped.append((char) ((firstDigitValue << 4) + secondDigitValue));
                            break;
                        }
                    case '+':
                        unescaped.append(' ');
                        break;
                    default:
                        unescaped.append(c);
                        break;
                }
                i++;
            }
            return unescaped.toString();
        }
        return escaped;
    }

    private static int findFirstEscape(char[] escapedArray) {
        int max = escapedArray.length;
        int i = 0;
        while (i < max) {
            char c = escapedArray[i];
            if (c != '+' && c != '%') {
                i++;
            } else {
                return i;
            }
        }
        return -1;
    }

    private static int parseHexDigit(char c) {
        if (c >= 'a') {
            if (c <= 'f') {
                return (c - 'a') + 10;
            }
        } else if (c >= 'A') {
            if (c <= 'F') {
                return (c - 'A') + 10;
            }
        } else if (c >= '0' && c <= '9') {
            return c - '0';
        }
        return -1;
    }

    protected static boolean isStringOfDigits(String value, int length) {
        if (value == null) {
            return false;
        }
        int stringLength = value.length();
        if (length != stringLength) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    protected static boolean isSubstringOfDigits(String value, int offset, int length) {
        if (value == null) {
            return false;
        }
        int stringLength = value.length();
        int max = offset + length;
        if (stringLength < max) {
            return false;
        }
        for (int i = offset; i < max; i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    static Hashtable parseNameValuePairs(String uri) {
        int paramStart = uri.indexOf(63);
        if (paramStart < 0) {
            return null;
        }
        Hashtable result = new Hashtable(3);
        int paramStart2 = paramStart + 1;
        while (true) {
            int paramEnd = uri.indexOf(38, paramStart2);
            if (paramEnd >= 0) {
                appendKeyValue(uri, paramStart2, paramEnd, result);
                paramStart2 = paramEnd + 1;
            } else {
                appendKeyValue(uri, paramStart2, uri.length(), result);
                return result;
            }
        }
    }

    private static void appendKeyValue(String uri, int paramStart, int paramEnd, Hashtable result) {
        int separator = uri.indexOf(61, paramStart);
        if (separator >= 0) {
            String key = uri.substring(paramStart, separator);
            String value = uri.substring(separator + 1, paramEnd);
            result.put(key, urlDecode(value));
        }
    }

    static String[] matchPrefixedField(String prefix, String rawText, char endChar, boolean trim) {
        Vector matches = null;
        int i = 0;
        int max = rawText.length();
        while (i < max) {
            int i2 = rawText.indexOf(prefix, i);
            if (i2 < 0) {
                break;
            }
            i = i2 + prefix.length();
            boolean done = false;
            while (!done) {
                int i3 = rawText.indexOf(endChar, i);
                if (i3 < 0) {
                    i = rawText.length();
                    done = true;
                } else if (rawText.charAt(i3 - 1) == '\\') {
                    i = i3 + 1;
                } else {
                    if (matches == null) {
                        matches = new Vector(3);
                    }
                    String element = unescapeBackslash(rawText.substring(i, i3));
                    if (trim) {
                        element = element.trim();
                    }
                    matches.addElement(element);
                    i = i3 + 1;
                    done = true;
                }
            }
        }
        if (matches == null || matches.isEmpty()) {
            return null;
        }
        return toStringArray(matches);
    }

    static String matchSinglePrefixedField(String prefix, String rawText, char endChar, boolean trim) {
        String[] matches = matchPrefixedField(prefix, rawText, endChar, trim);
        if (matches == null) {
            return null;
        }
        return matches[0];
    }

    static String[] toStringArray(Vector strings) {
        int size = strings.size();
        String[] result = new String[size];
        for (int j = 0; j < size; j++) {
            result[j] = (String) strings.elementAt(j);
        }
        return result;
    }
}
