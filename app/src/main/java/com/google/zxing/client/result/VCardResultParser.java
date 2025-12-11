package com.google.zxing.client.result;

import com.google.zxing.Result;
import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.util.Vector;

/* loaded from: classes.dex */
final class VCardResultParser extends ResultParser {
    private VCardResultParser() {
    }

    public static AddressBookParsedResult parse(Result result) {
        String rawText = result.getText();
        if (rawText == null || !rawText.startsWith("BEGIN:VCARD")) {
            return null;
        }
        String[] names = matchVCardPrefixedField("FN", rawText, true);
        if (names == null) {
            names = matchVCardPrefixedField("N", rawText, true);
            formatNames(names);
        }
        String[] phoneNumbers = matchVCardPrefixedField("TEL", rawText, true);
        String[] emails = matchVCardPrefixedField("EMAIL", rawText, true);
        String note = matchSingleVCardPrefixedField("NOTE", rawText, false);
        String[] addresses = matchVCardPrefixedField("ADR", rawText, true);
        if (addresses != null) {
            for (int i = 0; i < addresses.length; i++) {
                addresses[i] = formatAddress(addresses[i]);
            }
        }
        String org = matchSingleVCardPrefixedField("ORG", rawText, true);
        String birthday = matchSingleVCardPrefixedField("BDAY", rawText, true);
        if (!isLikeVCardDate(birthday)) {
            birthday = null;
        }
        String title = matchSingleVCardPrefixedField("TITLE", rawText, true);
        String url = matchSingleVCardPrefixedField("URL", rawText, true);
        return new AddressBookParsedResult(names, null, phoneNumbers, emails, note, addresses, org, birthday, title, url);
    }

    private static String[] matchVCardPrefixedField(String prefix, String rawText, boolean trim) {
        int i;
        String element;
        Vector matches = null;
        int i2 = 0;
        int max = rawText.length();
        while (i2 < max) {
            int i3 = rawText.indexOf(prefix, i2);
            if (i3 < 0) {
                break;
            }
            if (i3 > 0 && rawText.charAt(i3 - 1) != '\n') {
                i2 = i3 + 1;
            } else {
                i2 = i3 + prefix.length();
                if (rawText.charAt(i2) == ':' || rawText.charAt(i2) == ';') {
                    int metadataStart = i2;
                    while (rawText.charAt(i2) != ':') {
                        i2++;
                    }
                    boolean quotedPrintable = false;
                    String quotedPrintableCharset = null;
                    if (i2 > metadataStart) {
                        for (int j = metadataStart + 1; j <= i2; j++) {
                            if (rawText.charAt(j) == ';' || rawText.charAt(j) == ':') {
                                String metadata = rawText.substring(metadataStart + 1, j);
                                int equals = metadata.indexOf(61);
                                if (equals >= 0) {
                                    String key = metadata.substring(0, equals);
                                    String value = metadata.substring(equals + 1);
                                    if ("ENCODING".equalsIgnoreCase(key)) {
                                        if ("QUOTED-PRINTABLE".equalsIgnoreCase(value)) {
                                            quotedPrintable = true;
                                        }
                                    } else if ("CHARSET".equalsIgnoreCase(key)) {
                                        quotedPrintableCharset = value;
                                    }
                                }
                                metadataStart = j;
                            }
                        }
                    }
                    int i4 = i2 + 1;
                    while (true) {
                        i = rawText.indexOf(10, i4);
                        if (i < 0) {
                            break;
                        }
                        if (i < rawText.length() - 1 && (rawText.charAt(i + 1) == ' ' || rawText.charAt(i + 1) == '\t')) {
                            i4 = i + 2;
                        } else {
                            if (!quotedPrintable || (rawText.charAt(i - 1) != '=' && rawText.charAt(i - 2) != '=')) {
                                break;
                            }
                            i4 = i + 1;
                        }
                    }
                    if (i < 0) {
                        i2 = max;
                    } else if (i > i4) {
                        if (matches == null) {
                            matches = new Vector(1);
                        }
                        if (rawText.charAt(i - 1) == '\r') {
                            i--;
                        }
                        String element2 = rawText.substring(i4, i);
                        if (trim) {
                            element2 = element2.trim();
                        }
                        if (quotedPrintable) {
                            element = decodeQuotedPrintable(element2, quotedPrintableCharset);
                        } else {
                            element = stripContinuationCRLF(element2);
                        }
                        matches.addElement(element);
                        i2 = i + 1;
                    } else {
                        i2 = i + 1;
                    }
                }
            }
        }
        if (matches == null || matches.isEmpty()) {
            return null;
        }
        return toStringArray(matches);
    }

    private static String stripContinuationCRLF(String value) {
        int length = value.length();
        StringBuffer result = new StringBuffer(length);
        boolean lastWasLF = false;
        for (int i = 0; i < length; i++) {
            if (lastWasLF) {
                lastWasLF = false;
            } else {
                char c = value.charAt(i);
                lastWasLF = false;
                switch (c) {
                    case '\n':
                        lastWasLF = true;
                        break;
                    case 11:
                    case '\f':
                    default:
                        result.append(c);
                        break;
                    case '\r':
                        break;
                }
            }
        }
        return result.toString();
    }

    private static String decodeQuotedPrintable(String value, String charset) {
        char nextChar;
        int length = value.length();
        StringBuffer result = new StringBuffer(length);
        ByteArrayOutputStream fragmentBuffer = new ByteArrayOutputStream();
        int i = 0;
        while (i < length) {
            char c = value.charAt(i);
            switch (c) {
                case '\n':
                case '\r':
                    break;
                case '=':
                    if (i < length - 2 && (nextChar = value.charAt(i + 1)) != '\r' && nextChar != '\n') {
                        char nextNextChar = value.charAt(i + 2);
                        try {
                            int encodedByte = (toHexValue(nextChar) * 16) + toHexValue(nextNextChar);
                            fragmentBuffer.write(encodedByte);
                        } catch (IllegalArgumentException e) {
                        }
                        i += 2;
                    }
                    break;
                default:
                    maybeAppendFragment(fragmentBuffer, charset, result);
                    result.append(c);
                    break;
            }
            i++;
        }
        maybeAppendFragment(fragmentBuffer, charset, result);
        return result.toString();
    }

    private static int toHexValue(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'A' && c <= 'F') {
            return (c - 'A') + 10;
        }
        if (c >= 'a' && c <= 'f') {
            return (c - 'a') + 10;
        }
        throw new IllegalArgumentException();
    }

    private static void maybeAppendFragment(ByteArrayOutputStream fragmentBuffer, String charset, StringBuffer result) {
        String fragment;
        if (fragmentBuffer.size() > 0) {
            byte[] fragmentBytes = fragmentBuffer.toByteArray();
            if (charset == null) {
                fragment = new String(fragmentBytes);
            } else {
                try {
                    fragment = new String(fragmentBytes, charset);
                } catch (UnsupportedEncodingException e) {
                    fragment = new String(fragmentBytes);
                }
            }
            fragmentBuffer.reset();
            result.append(fragment);
        }
    }

    static String matchSingleVCardPrefixedField(String prefix, String rawText, boolean trim) {
        String[] values = matchVCardPrefixedField(prefix, rawText, trim);
        if (values == null) {
            return null;
        }
        return values[0];
    }

    private static boolean isLikeVCardDate(String value) {
        if (value == null || isStringOfDigits(value, 8)) {
            return true;
        }
        return value.length() == 10 && value.charAt(4) == '-' && value.charAt(7) == '-' && isSubstringOfDigits(value, 0, 4) && isSubstringOfDigits(value, 5, 2) && isSubstringOfDigits(value, 8, 2);
    }

    private static String formatAddress(String address) {
        if (address == null) {
            return null;
        }
        int length = address.length();
        StringBuffer newAddress = new StringBuffer(length);
        for (int j = 0; j < length; j++) {
            char c = address.charAt(j);
            if (c == ';') {
                newAddress.append(' ');
            } else {
                newAddress.append(c);
            }
        }
        return newAddress.toString().trim();
    }

    private static void formatNames(String[] names) {
        if (names != null) {
            for (int i = 0; i < names.length; i++) {
                String name = names[i];
                String[] components = new String[5];
                int start = 0;
                int componentIndex = 0;
                while (componentIndex < 4) {
                    int end = name.indexOf(59, start);
                    if (end > 0) {
                        components[componentIndex] = name.substring(start, end);
                        componentIndex++;
                        start = end + 1;
                    } else {
                        break;
                    }
                }
                components[componentIndex] = name.substring(start);
                StringBuffer newName = new StringBuffer(100);
                maybeAppendComponent(components, 3, newName);
                maybeAppendComponent(components, 1, newName);
                maybeAppendComponent(components, 2, newName);
                maybeAppendComponent(components, 0, newName);
                maybeAppendComponent(components, 4, newName);
                names[i] = newName.toString().trim();
            }
        }
    }

    private static void maybeAppendComponent(String[] components, int i, StringBuffer newName) {
        if (components[i] != null) {
            newName.append(' ');
            newName.append(components[i]);
        }
    }
}
