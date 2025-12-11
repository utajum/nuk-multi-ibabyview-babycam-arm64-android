package com.google.zxing.pdf417.decoder;

import com.google.zxing.FormatException;
import com.google.zxing.common.DecoderResult;
import com.tutk.IOTC.AVAPIs;

/* loaded from: classes.dex */
final class DecodedBitStreamParser {
    private static final int AL = 28;
    private static final int ALPHA = 0;
    private static final int ALPHA_SHIFT = 4;
    private static final int AS = 27;
    private static final int BEGIN_MACRO_PDF417_CONTROL_BLOCK = 928;
    private static final int BEGIN_MACRO_PDF417_OPTIONAL_FIELD = 923;
    private static final int BYTE_COMPACTION_MODE_LATCH = 901;
    private static final int BYTE_COMPACTION_MODE_LATCH_6 = 924;
    private static final int LL = 27;
    private static final int LOWER = 1;
    private static final int MACRO_PDF417_TERMINATOR = 922;
    private static final int MAX_NUMERIC_CODEWORDS = 15;
    private static final int MIXED = 2;
    private static final int ML = 28;
    private static final int MODE_SHIFT_TO_BYTE_COMPACTION_MODE = 913;
    private static final int NUMERIC_COMPACTION_MODE_LATCH = 902;
    private static final int PAL = 29;
    private static final int PL = 25;
    private static final int PS = 29;
    private static final int PUNCT = 3;
    private static final int PUNCT_SHIFT = 5;
    private static final int TEXT_COMPACTION_MODE_LATCH = 900;
    private static final char[] PUNCT_CHARS = {';', '<', '>', '@', '[', '\\', '}', '_', '`', '~', '!', '\r', '\t', ',', ':', '\n', '-', '.', '$', '/', '\"', '|', '*', '(', ')', '?', '{', '}', '\''};
    private static final char[] MIXED_CHARS = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '&', '\r', '\t', ',', ':', '#', '-', '.', '$', '/', '+', '%', '*', '=', '^'};
    private static final String[] EXP900 = {"000000000000000000000000000000000000000000001", "000000000000000000000000000000000000000000900", "000000000000000000000000000000000000000810000", "000000000000000000000000000000000000729000000", "000000000000000000000000000000000656100000000", "000000000000000000000000000000590490000000000", "000000000000000000000000000531441000000000000", "000000000000000000000000478296900000000000000", "000000000000000000000430467210000000000000000", "000000000000000000387420489000000000000000000", "000000000000000348678440100000000000000000000", "000000000000313810596090000000000000000000000", "000000000282429536481000000000000000000000000", "000000254186582832900000000000000000000000000", "000228767924549610000000000000000000000000000", "205891132094649000000000000000000000000000000"};

    private DecodedBitStreamParser() {
    }

    static DecoderResult decode(int[] codewords) throws NumberFormatException, FormatException {
        int codeIndex;
        StringBuffer result = new StringBuffer(100);
        int codeIndex2 = 1 + 1;
        int code = codewords[1];
        while (true) {
            int codeIndex3 = codeIndex2;
            if (codeIndex3 < codewords[0]) {
                switch (code) {
                    case TEXT_COMPACTION_MODE_LATCH /* 900 */:
                        codeIndex = textCompaction(codewords, codeIndex3, result);
                        break;
                    case BYTE_COMPACTION_MODE_LATCH /* 901 */:
                        codeIndex = byteCompaction(code, codewords, codeIndex3, result);
                        break;
                    case NUMERIC_COMPACTION_MODE_LATCH /* 902 */:
                        codeIndex = numericCompaction(codewords, codeIndex3, result);
                        break;
                    case MODE_SHIFT_TO_BYTE_COMPACTION_MODE /* 913 */:
                        codeIndex = byteCompaction(code, codewords, codeIndex3, result);
                        break;
                    case BYTE_COMPACTION_MODE_LATCH_6 /* 924 */:
                        codeIndex = byteCompaction(code, codewords, codeIndex3, result);
                        break;
                    default:
                        codeIndex = textCompaction(codewords, codeIndex3 - 1, result);
                        break;
                }
                if (codeIndex < codewords.length) {
                    codeIndex2 = codeIndex + 1;
                    code = codewords[codeIndex];
                } else {
                    throw FormatException.getFormatInstance();
                }
            } else {
                return new DecoderResult(null, result.toString(), null, null);
            }
        }
    }

    private static int textCompaction(int[] codewords, int codeIndex, StringBuffer result) {
        int[] textCompactionData = new int[codewords[0] << 1];
        int[] byteCompactionData = new int[codewords[0] << 1];
        int index = 0;
        boolean end = false;
        while (codeIndex < codewords[0] && !end) {
            int codeIndex2 = codeIndex + 1;
            int code = codewords[codeIndex];
            if (code < TEXT_COMPACTION_MODE_LATCH) {
                textCompactionData[index] = code / 30;
                textCompactionData[index + 1] = code % 30;
                index += 2;
                codeIndex = codeIndex2;
            } else {
                switch (code) {
                    case TEXT_COMPACTION_MODE_LATCH /* 900 */:
                        codeIndex = codeIndex2 - 1;
                        end = true;
                        break;
                    case BYTE_COMPACTION_MODE_LATCH /* 901 */:
                        codeIndex = codeIndex2 - 1;
                        end = true;
                        break;
                    case NUMERIC_COMPACTION_MODE_LATCH /* 902 */:
                        codeIndex = codeIndex2 - 1;
                        end = true;
                        break;
                    case MODE_SHIFT_TO_BYTE_COMPACTION_MODE /* 913 */:
                        textCompactionData[index] = MODE_SHIFT_TO_BYTE_COMPACTION_MODE;
                        codeIndex = codeIndex2 + 1;
                        byteCompactionData[index] = codewords[codeIndex2];
                        index++;
                        break;
                    case BYTE_COMPACTION_MODE_LATCH_6 /* 924 */:
                        codeIndex = codeIndex2 - 1;
                        end = true;
                        break;
                    default:
                        codeIndex = codeIndex2;
                        break;
                }
            }
        }
        decodeTextCompaction(textCompactionData, byteCompactionData, index, result);
        return codeIndex;
    }

    private static void decodeTextCompaction(int[] textCompactionData, int[] byteCompactionData, int length, StringBuffer result) {
        int subMode = 0;
        int priorToShiftMode = 0;
        for (int i = 0; i < length; i++) {
            int subModeCh = textCompactionData[i];
            char ch = 0;
            switch (subMode) {
                case 0:
                    if (subModeCh < 26) {
                        ch = (char) (subModeCh + 65);
                        break;
                    } else if (subModeCh == 26) {
                        ch = ' ';
                        break;
                    } else if (subModeCh == 27) {
                        subMode = 1;
                        break;
                    } else if (subModeCh == 28) {
                        subMode = 2;
                        break;
                    } else if (subModeCh == 29) {
                        priorToShiftMode = subMode;
                        subMode = 5;
                        break;
                    } else if (subModeCh == MODE_SHIFT_TO_BYTE_COMPACTION_MODE) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    }
                    break;
                case 1:
                    if (subModeCh < 26) {
                        ch = (char) (subModeCh + 97);
                        break;
                    } else if (subModeCh == 26) {
                        ch = ' ';
                        break;
                    } else if (subModeCh == 27) {
                        priorToShiftMode = subMode;
                        subMode = 4;
                        break;
                    } else if (subModeCh == 28) {
                        subMode = 2;
                        break;
                    } else if (subModeCh == 29) {
                        priorToShiftMode = subMode;
                        subMode = 5;
                        break;
                    } else if (subModeCh == MODE_SHIFT_TO_BYTE_COMPACTION_MODE) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    }
                    break;
                case 2:
                    if (subModeCh < PL) {
                        ch = MIXED_CHARS[subModeCh];
                        break;
                    } else if (subModeCh == PL) {
                        subMode = 3;
                        break;
                    } else if (subModeCh == 26) {
                        ch = ' ';
                        break;
                    } else if (subModeCh == 27) {
                        subMode = 1;
                        break;
                    } else if (subModeCh == 28) {
                        subMode = 0;
                        break;
                    } else if (subModeCh == 29) {
                        priorToShiftMode = subMode;
                        subMode = 5;
                        break;
                    } else if (subModeCh == MODE_SHIFT_TO_BYTE_COMPACTION_MODE) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    }
                    break;
                case 3:
                    if (subModeCh < 29) {
                        ch = PUNCT_CHARS[subModeCh];
                        break;
                    } else if (subModeCh == 29) {
                        subMode = 0;
                        break;
                    } else if (subModeCh == MODE_SHIFT_TO_BYTE_COMPACTION_MODE) {
                        result.append((char) byteCompactionData[i]);
                        break;
                    }
                    break;
                case 4:
                    subMode = priorToShiftMode;
                    if (subModeCh < 26) {
                        ch = (char) (subModeCh + 65);
                        break;
                    } else if (subModeCh == 26) {
                        ch = ' ';
                        break;
                    }
                    break;
                case 5:
                    subMode = priorToShiftMode;
                    if (subModeCh < 29) {
                        ch = PUNCT_CHARS[subModeCh];
                        break;
                    } else if (subModeCh == 29) {
                        subMode = 0;
                        break;
                    }
                    break;
            }
            if (ch != 0) {
                result.append(ch);
            }
        }
    }

    private static int byteCompaction(int mode, int[] codewords, int codeIndex, StringBuffer result) {
        if (mode == BYTE_COMPACTION_MODE_LATCH) {
            int count = 0;
            long value = 0;
            char[] decodedData = new char[6];
            int[] byteCompactedCodewords = new int[6];
            boolean end = false;
            while (codeIndex < codewords[0] && !end) {
                int codeIndex2 = codeIndex + 1;
                int code = codewords[codeIndex];
                if (code < TEXT_COMPACTION_MODE_LATCH) {
                    byteCompactedCodewords[count] = code;
                    count++;
                    value = (900 * value) + code;
                    codeIndex = codeIndex2;
                } else if (code == TEXT_COMPACTION_MODE_LATCH || code == BYTE_COMPACTION_MODE_LATCH || code == NUMERIC_COMPACTION_MODE_LATCH || code == BYTE_COMPACTION_MODE_LATCH_6 || code == BEGIN_MACRO_PDF417_CONTROL_BLOCK || code == BEGIN_MACRO_PDF417_OPTIONAL_FIELD || code == MACRO_PDF417_TERMINATOR) {
                    codeIndex = codeIndex2 - 1;
                    end = true;
                } else {
                    codeIndex = codeIndex2;
                }
                if (count % 5 == 0 && count > 0) {
                    for (int j = 0; j < 6; j++) {
                        decodedData[5 - j] = (char) (value % 256);
                        value >>= 8;
                    }
                    result.append(decodedData);
                    count = 0;
                }
            }
            for (int i = (count / 5) * 5; i < count; i++) {
                result.append((char) byteCompactedCodewords[i]);
            }
        } else if (mode == BYTE_COMPACTION_MODE_LATCH_6) {
            int count2 = 0;
            long value2 = 0;
            boolean end2 = false;
            while (codeIndex < codewords[0] && !end2) {
                int codeIndex3 = codeIndex + 1;
                int code2 = codewords[codeIndex];
                if (code2 < TEXT_COMPACTION_MODE_LATCH) {
                    count2++;
                    value2 = (900 * value2) + code2;
                    codeIndex = codeIndex3;
                } else if (code2 == TEXT_COMPACTION_MODE_LATCH || code2 == BYTE_COMPACTION_MODE_LATCH || code2 == NUMERIC_COMPACTION_MODE_LATCH || code2 == BYTE_COMPACTION_MODE_LATCH_6 || code2 == BEGIN_MACRO_PDF417_CONTROL_BLOCK || code2 == BEGIN_MACRO_PDF417_OPTIONAL_FIELD || code2 == MACRO_PDF417_TERMINATOR) {
                    codeIndex = codeIndex3 - 1;
                    end2 = true;
                } else {
                    codeIndex = codeIndex3;
                }
                if (count2 % 5 == 0 && count2 > 0) {
                    char[] decodedData2 = new char[6];
                    for (int j2 = 0; j2 < 6; j2++) {
                        decodedData2[5 - j2] = (char) (255 & value2);
                        value2 >>= 8;
                    }
                    result.append(decodedData2);
                }
            }
        }
        return codeIndex;
    }

    private static int numericCompaction(int[] codewords, int codeIndex, StringBuffer result) throws NumberFormatException {
        int count = 0;
        boolean end = false;
        int[] numericCodewords = new int[MAX_NUMERIC_CODEWORDS];
        while (codeIndex < codewords[0] && !end) {
            int codeIndex2 = codeIndex + 1;
            int code = codewords[codeIndex];
            if (codeIndex2 == codewords[0]) {
                end = true;
            }
            if (code < TEXT_COMPACTION_MODE_LATCH) {
                numericCodewords[count] = code;
                count++;
                codeIndex = codeIndex2;
            } else if (code == TEXT_COMPACTION_MODE_LATCH || code == BYTE_COMPACTION_MODE_LATCH || code == BYTE_COMPACTION_MODE_LATCH_6 || code == BEGIN_MACRO_PDF417_CONTROL_BLOCK || code == BEGIN_MACRO_PDF417_OPTIONAL_FIELD || code == MACRO_PDF417_TERMINATOR) {
                codeIndex = codeIndex2 - 1;
                end = true;
            } else {
                codeIndex = codeIndex2;
            }
            if (count % MAX_NUMERIC_CODEWORDS == 0 || code == NUMERIC_COMPACTION_MODE_LATCH || end) {
                String s = decodeBase900toBase10(numericCodewords, count);
                result.append(s);
                count = 0;
            }
        }
        return codeIndex;
    }

    private static String decodeBase900toBase10(int[] codewords, int count) throws NumberFormatException {
        StringBuffer accum = null;
        for (int i = 0; i < count; i++) {
            StringBuffer value = multiply(EXP900[(count - i) - 1], codewords[i]);
            if (accum == null) {
                accum = value;
            } else {
                accum = add(accum.toString(), value.toString());
            }
        }
        String result = null;
        int i2 = 0;
        while (true) {
            if (i2 >= accum.length()) {
                break;
            }
            if (accum.charAt(i2) != '1') {
                i2++;
            } else {
                result = accum.toString().substring(i2 + 1);
                break;
            }
        }
        if (result == null) {
            String result2 = accum.toString();
            return result2;
        }
        return result;
    }

    private static StringBuffer multiply(String value1, int value2) throws NumberFormatException {
        StringBuffer result = new StringBuffer(value1.length());
        for (int i = 0; i < value1.length(); i++) {
            result.append('0');
        }
        int hundreds = value2 / 100;
        int tens = (value2 / 10) % 10;
        int ones = value2 % 10;
        for (int j = 0; j < ones; j++) {
            result = add(result.toString(), value1);
        }
        for (int j2 = 0; j2 < tens; j2++) {
            result = add(result.toString(), new StringBuffer().append(value1).append('0').toString().substring(1));
        }
        for (int j3 = 0; j3 < hundreds; j3++) {
            result = add(result.toString(), new StringBuffer().append(value1).append("00").toString().substring(2));
        }
        return result;
    }

    private static StringBuffer add(String value1, String value2) throws NumberFormatException {
        StringBuffer temp1 = new StringBuffer(5);
        StringBuffer temp2 = new StringBuffer(5);
        StringBuffer result = new StringBuffer(value1.length());
        for (int i = 0; i < value1.length(); i++) {
            result.append('0');
        }
        int carry = 0;
        for (int i2 = value1.length() - 3; i2 > -1; i2 -= 3) {
            temp1.setLength(0);
            temp1.append(value1.charAt(i2));
            temp1.append(value1.charAt(i2 + 1));
            temp1.append(value1.charAt(i2 + 2));
            temp2.setLength(0);
            temp2.append(value2.charAt(i2));
            temp2.append(value2.charAt(i2 + 1));
            temp2.append(value2.charAt(i2 + 2));
            int intValue1 = Integer.parseInt(temp1.toString());
            int intValue2 = Integer.parseInt(temp2.toString());
            int sumval = ((intValue1 + intValue2) + carry) % AVAPIs.TIME_SPAN_LOSED;
            carry = ((intValue1 + intValue2) + carry) / AVAPIs.TIME_SPAN_LOSED;
            result.setCharAt(i2 + 2, (char) ((sumval % 10) + 48));
            result.setCharAt(i2 + 1, (char) (((sumval / 10) % 10) + 48));
            result.setCharAt(i2, (char) ((sumval / 100) + 48));
        }
        return result;
    }
}
