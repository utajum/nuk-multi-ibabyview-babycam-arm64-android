package com.google.zxing.oned.rss.expanded.decoders;

import com.google.zxing.NotFoundException;

/* loaded from: classes.dex */
final class FieldParser {
    private static final Object VARIABLE_LENGTH = new Object();
    private static final Object[][] TWO_DIGIT_DATA_LENGTH = {new Object[]{"00", new Integer(18)}, new Object[]{"01", new Integer(14)}, new Object[]{"02", new Integer(14)}, new Object[]{"10", VARIABLE_LENGTH, new Integer(20)}, new Object[]{"11", new Integer(6)}, new Object[]{"12", new Integer(6)}, new Object[]{"13", new Integer(6)}, new Object[]{"15", new Integer(6)}, new Object[]{"17", new Integer(6)}, new Object[]{"20", new Integer(2)}, new Object[]{"21", VARIABLE_LENGTH, new Integer(20)}, new Object[]{"22", VARIABLE_LENGTH, new Integer(29)}, new Object[]{"30", VARIABLE_LENGTH, new Integer(8)}, new Object[]{"37", VARIABLE_LENGTH, new Integer(8)}, new Object[]{"90", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"91", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"92", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"93", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"94", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"95", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"96", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"97", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"98", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"99", VARIABLE_LENGTH, new Integer(30)}};
    private static final Object[][] THREE_DIGIT_DATA_LENGTH = {new Object[]{"240", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"241", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"242", VARIABLE_LENGTH, new Integer(6)}, new Object[]{"250", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"251", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"253", VARIABLE_LENGTH, new Integer(17)}, new Object[]{"254", VARIABLE_LENGTH, new Integer(20)}, new Object[]{"400", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"401", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"402", new Integer(17)}, new Object[]{"403", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"410", new Integer(13)}, new Object[]{"411", new Integer(13)}, new Object[]{"412", new Integer(13)}, new Object[]{"413", new Integer(13)}, new Object[]{"414", new Integer(13)}, new Object[]{"420", VARIABLE_LENGTH, new Integer(20)}, new Object[]{"421", VARIABLE_LENGTH, new Integer(15)}, new Object[]{"422", new Integer(3)}, new Object[]{"423", VARIABLE_LENGTH, new Integer(15)}, new Object[]{"424", new Integer(3)}, new Object[]{"425", new Integer(3)}, new Object[]{"426", new Integer(3)}};
    private static final Object[][] THREE_DIGIT_PLUS_DIGIT_DATA_LENGTH = {new Object[]{"310", new Integer(6)}, new Object[]{"311", new Integer(6)}, new Object[]{"312", new Integer(6)}, new Object[]{"313", new Integer(6)}, new Object[]{"314", new Integer(6)}, new Object[]{"315", new Integer(6)}, new Object[]{"316", new Integer(6)}, new Object[]{"320", new Integer(6)}, new Object[]{"321", new Integer(6)}, new Object[]{"322", new Integer(6)}, new Object[]{"323", new Integer(6)}, new Object[]{"324", new Integer(6)}, new Object[]{"325", new Integer(6)}, new Object[]{"326", new Integer(6)}, new Object[]{"327", new Integer(6)}, new Object[]{"328", new Integer(6)}, new Object[]{"329", new Integer(6)}, new Object[]{"330", new Integer(6)}, new Object[]{"331", new Integer(6)}, new Object[]{"332", new Integer(6)}, new Object[]{"333", new Integer(6)}, new Object[]{"334", new Integer(6)}, new Object[]{"335", new Integer(6)}, new Object[]{"336", new Integer(6)}, new Object[]{"340", new Integer(6)}, new Object[]{"341", new Integer(6)}, new Object[]{"342", new Integer(6)}, new Object[]{"343", new Integer(6)}, new Object[]{"344", new Integer(6)}, new Object[]{"345", new Integer(6)}, new Object[]{"346", new Integer(6)}, new Object[]{"347", new Integer(6)}, new Object[]{"348", new Integer(6)}, new Object[]{"349", new Integer(6)}, new Object[]{"350", new Integer(6)}, new Object[]{"351", new Integer(6)}, new Object[]{"352", new Integer(6)}, new Object[]{"353", new Integer(6)}, new Object[]{"354", new Integer(6)}, new Object[]{"355", new Integer(6)}, new Object[]{"356", new Integer(6)}, new Object[]{"357", new Integer(6)}, new Object[]{"360", new Integer(6)}, new Object[]{"361", new Integer(6)}, new Object[]{"362", new Integer(6)}, new Object[]{"363", new Integer(6)}, new Object[]{"364", new Integer(6)}, new Object[]{"365", new Integer(6)}, new Object[]{"366", new Integer(6)}, new Object[]{"367", new Integer(6)}, new Object[]{"368", new Integer(6)}, new Object[]{"369", new Integer(6)}, new Object[]{"390", VARIABLE_LENGTH, new Integer(15)}, new Object[]{"391", VARIABLE_LENGTH, new Integer(18)}, new Object[]{"392", VARIABLE_LENGTH, new Integer(15)}, new Object[]{"393", VARIABLE_LENGTH, new Integer(18)}, new Object[]{"703", VARIABLE_LENGTH, new Integer(30)}};
    private static final Object[][] FOUR_DIGIT_DATA_LENGTH = {new Object[]{"7001", new Integer(13)}, new Object[]{"7002", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"7003", new Integer(10)}, new Object[]{"8001", new Integer(14)}, new Object[]{"8002", VARIABLE_LENGTH, new Integer(20)}, new Object[]{"8003", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"8004", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"8005", new Integer(6)}, new Object[]{"8006", new Integer(18)}, new Object[]{"8007", VARIABLE_LENGTH, new Integer(30)}, new Object[]{"8008", VARIABLE_LENGTH, new Integer(12)}, new Object[]{"8018", new Integer(18)}, new Object[]{"8020", VARIABLE_LENGTH, new Integer(25)}, new Object[]{"8100", new Integer(6)}, new Object[]{"8101", new Integer(10)}, new Object[]{"8102", new Integer(2)}, new Object[]{"8110", VARIABLE_LENGTH, new Integer(30)}};

    private FieldParser() {
    }

    static String parseFieldsInGeneralPurpose(String rawInformation) throws NotFoundException {
        if (rawInformation.length() == 0) {
            return "";
        }
        if (rawInformation.length() < 2) {
            throw NotFoundException.getNotFoundInstance();
        }
        String firstTwoDigits = rawInformation.substring(0, 2);
        for (int i = 0; i < TWO_DIGIT_DATA_LENGTH.length; i++) {
            if (TWO_DIGIT_DATA_LENGTH[i][0].equals(firstTwoDigits)) {
                if (TWO_DIGIT_DATA_LENGTH[i][1] == VARIABLE_LENGTH) {
                    return processVariableAI(2, ((Integer) TWO_DIGIT_DATA_LENGTH[i][2]).intValue(), rawInformation);
                }
                return processFixedAI(2, ((Integer) TWO_DIGIT_DATA_LENGTH[i][1]).intValue(), rawInformation);
            }
        }
        if (rawInformation.length() < 3) {
            throw NotFoundException.getNotFoundInstance();
        }
        String firstThreeDigits = rawInformation.substring(0, 3);
        for (int i2 = 0; i2 < THREE_DIGIT_DATA_LENGTH.length; i2++) {
            if (THREE_DIGIT_DATA_LENGTH[i2][0].equals(firstThreeDigits)) {
                if (THREE_DIGIT_DATA_LENGTH[i2][1] == VARIABLE_LENGTH) {
                    return processVariableAI(3, ((Integer) THREE_DIGIT_DATA_LENGTH[i2][2]).intValue(), rawInformation);
                }
                return processFixedAI(3, ((Integer) THREE_DIGIT_DATA_LENGTH[i2][1]).intValue(), rawInformation);
            }
        }
        for (int i3 = 0; i3 < THREE_DIGIT_PLUS_DIGIT_DATA_LENGTH.length; i3++) {
            if (THREE_DIGIT_PLUS_DIGIT_DATA_LENGTH[i3][0].equals(firstThreeDigits)) {
                if (THREE_DIGIT_PLUS_DIGIT_DATA_LENGTH[i3][1] == VARIABLE_LENGTH) {
                    return processVariableAI(4, ((Integer) THREE_DIGIT_PLUS_DIGIT_DATA_LENGTH[i3][2]).intValue(), rawInformation);
                }
                return processFixedAI(4, ((Integer) THREE_DIGIT_PLUS_DIGIT_DATA_LENGTH[i3][1]).intValue(), rawInformation);
            }
        }
        if (rawInformation.length() < 4) {
            throw NotFoundException.getNotFoundInstance();
        }
        String firstFourDigits = rawInformation.substring(0, 4);
        for (int i4 = 0; i4 < FOUR_DIGIT_DATA_LENGTH.length; i4++) {
            if (FOUR_DIGIT_DATA_LENGTH[i4][0].equals(firstFourDigits)) {
                if (FOUR_DIGIT_DATA_LENGTH[i4][1] == VARIABLE_LENGTH) {
                    return processVariableAI(4, ((Integer) FOUR_DIGIT_DATA_LENGTH[i4][2]).intValue(), rawInformation);
                }
                return processFixedAI(4, ((Integer) FOUR_DIGIT_DATA_LENGTH[i4][1]).intValue(), rawInformation);
            }
        }
        throw NotFoundException.getNotFoundInstance();
    }

    private static String processFixedAI(int aiSize, int fieldSize, String rawInformation) throws NotFoundException {
        if (rawInformation.length() < aiSize) {
            throw NotFoundException.getNotFoundInstance();
        }
        String ai = rawInformation.substring(0, aiSize);
        if (rawInformation.length() < aiSize + fieldSize) {
            throw NotFoundException.getNotFoundInstance();
        }
        String field = rawInformation.substring(aiSize, aiSize + fieldSize);
        String remaining = rawInformation.substring(aiSize + fieldSize);
        return new StringBuffer().append('(').append(ai).append(')').append(field).append(parseFieldsInGeneralPurpose(remaining)).toString();
    }

    private static String processVariableAI(int aiSize, int variableFieldSize, String rawInformation) throws NotFoundException {
        int maxSize;
        String ai = rawInformation.substring(0, aiSize);
        if (rawInformation.length() < aiSize + variableFieldSize) {
            maxSize = rawInformation.length();
        } else {
            maxSize = aiSize + variableFieldSize;
        }
        String field = rawInformation.substring(aiSize, maxSize);
        String remaining = rawInformation.substring(maxSize);
        return new StringBuffer().append('(').append(ai).append(')').append(field).append(parseFieldsInGeneralPurpose(remaining)).toString();
    }
}
