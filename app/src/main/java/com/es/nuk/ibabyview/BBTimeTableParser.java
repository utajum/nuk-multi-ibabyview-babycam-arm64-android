package com.es.nuk.ibabyview;

import java.util.ArrayList;

/* loaded from: classes.dex */
public class BBTimeTableParser {
    public static ArrayList<BBTimeTableObj> parserTimeTable(String[] defaultStringArray) {
        ArrayList<BBTimeTableObj> retArray = new ArrayList<>();
        int allDataNum = (defaultStringArray.length - 1) / 4;
        for (int i = 0; i < allDataNum; i++) {
            BBTimeTableObj tempObj = new BBTimeTableObj();
            tempObj.ruleIndex = String.valueOf(i + 1);
            for (int j = (i * 4) + 1; j <= (i + 1) * 4; j++) {
                if (j == (i * 4) + 1) {
                    tempObj.ruleDays = defaultStringArray[j].replace("ScheduleRecord.Rule" + String.valueOf(i + 1) + ".Week=", "");
                }
                if (j == (i * 4) + 2) {
                    String targetTime = defaultStringArray[j].replace("ScheduleRecord.Rule" + String.valueOf(i + 1) + ".Time=", "");
                    if (targetTime.equals("*")) {
                        tempObj.ruleTime = "*";
                    } else {
                        String[] time = targetTime.split(":");
                        String hr = time[0];
                        String min = time[1];
                        if (Integer.valueOf(hr).intValue() < 10) {
                            hr = "0" + hr;
                        }
                        if (Integer.valueOf(min).intValue() < 10) {
                            min = "0" + min;
                        }
                        tempObj.ruleTime = String.valueOf(hr) + ":" + min;
                    }
                }
                if (j == (i * 4) + 3) {
                    tempObj.ruleCommand = defaultStringArray[j].replace("ScheduleRecord.Rule" + String.valueOf(i + 1) + ".Command=", "");
                }
                if (j == (i * 4) + 4) {
                    String targetFireUpString = defaultStringArray[j].replace("ScheduleRecord.Rule" + String.valueOf(i + 1) + ".Enabled=", "");
                    if (targetFireUpString.equals("1")) {
                        tempObj.fireUp = true;
                    } else {
                        tempObj.fireUp = false;
                    }
                }
            }
            retArray.add(tempObj);
        }
        return retArray;
    }
}
