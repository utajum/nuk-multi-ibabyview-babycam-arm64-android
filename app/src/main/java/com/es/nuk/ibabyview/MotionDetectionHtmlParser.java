package com.es.nuk.ibabyview;

import java.util.ArrayList;

/* loaded from: classes.dex */
public class MotionDetectionHtmlParser {
    public static ArrayList<MotionDetectionObject> parse(String html) {
        ArrayList<MotionDetectionObject> objects = new ArrayList<>();
        String[] htmlArray = html.split("\n");
        for (int j = 0; j < 4; j++) {
            MotionDetectionObject object = new MotionDetectionObject();
            for (int i = 0; i < htmlArray.length; i++) {
                if (htmlArray[i].contains("Root.Motion.M" + j)) {
                    String str = substringBetweene(htmlArray[i], "Root.Motion.M" + j, "=");
                    if (str.equals(".Enabled")) {
                        String[] temp = htmlArray[i].split("=");
                        object.setStatus(Integer.parseInt(temp[1]));
                    } else if (str.equals(".Name")) {
                        String[] temp2 = htmlArray[i].split("=Window");
                        object.setWindow(Integer.parseInt(temp2[1]));
                    } else if (!str.equals(".ImageSource")) {
                        if (str.equals(".X")) {
                            String[] temp3 = htmlArray[i].split("=");
                            object.setX(Integer.parseInt(temp3[1]));
                        } else if (str.equals(".Y")) {
                            String[] temp4 = htmlArray[i].split("=");
                            object.setY(Integer.parseInt(temp4[1]));
                        } else if (str.equals(".Width")) {
                            String[] temp5 = htmlArray[i].split("=");
                            object.setWidth(Integer.parseInt(temp5[1]));
                        } else if (str.equals(".Height")) {
                            String[] temp6 = htmlArray[i].split("=");
                            object.setHeight(Integer.parseInt(temp6[1]));
                        } else if (str.equals(".SensitivityThreshold")) {
                            String[] temp7 = htmlArray[i].split("=");
                            object.setThreshold(Integer.parseInt(temp7[1]));
                            objects.add(object);
                        }
                    }
                }
            }
        }
        return objects;
    }

    private static MotionDetectionObject parseContent(String target) {
        MotionDetectionObject object = new MotionDetectionObject();
        String[] items = target.split("</td>");
        for (int i = 0; i < items.length - 1; i++) {
            String temp = substringBetweene(items[i], "20px;\">", "<br>");
            switch (i) {
                case 1:
                    object.setX(Float.parseFloat(temp));
                    break;
                case 2:
                    object.setY(Float.parseFloat(temp));
                    break;
                case 3:
                    object.setWidth(Float.parseFloat(temp));
                    break;
                case 4:
                    object.setHeight(Float.parseFloat(temp));
                    break;
                case 5:
                    object.setThreshold(Integer.parseInt(temp));
                    break;
            }
        }
        return object;
    }

    public static String substringBetweene(String str, String open, String close) {
        int start;
        int end;
        if (str == null || open == null || close == null || (start = str.indexOf(open)) == -1 || (end = str.indexOf(close, open.length() + start)) == -1) {
            return null;
        }
        return str.substring(open.length() + start, end);
    }
}
