package com.es.nuk.ibabyview;

import android.util.SparseArray;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class RecordHTMLParser {
    public static ArrayList<String> parseRecordList(String html) {
        String[] temp = html.split("<TR><TD></TD><TD><A HREF=\"");
        ArrayList<String> objects = new ArrayList<>();
        for (int i = 0; i < temp.length; i++) {
            if (!temp[i].startsWith(".") && !temp[i].startsWith("putty") && !temp[i].startsWith("<")) {
                String target = String.valueOf(temp[i].substring(0, 4)) + temp[i].substring(4, 6) + temp[i].substring(6, 8);
                objects.add(target);
            }
        }
        return objects;
    }

    public static ArrayList<String> parseRecordListHour(String html) {
        String[] temp = html.split("<TR><TD></TD><TD><A HREF=\"");
        ArrayList<String> objects = new ArrayList<>();
        for (int i = 0; i < temp.length; i++) {
            if (!temp[i].startsWith(".") && !temp[i].startsWith("<")) {
                String target = temp[i].substring(0, 2);
                objects.add(target);
            }
        }
        return objects;
    }

    public static SparseArray<ArrayList<String>> parseRecordFile(String html, String url) {
        String[] temp = html.split("<TR><TD></TD><TD><A HREF=\"");
        ArrayList<String> objects = new ArrayList<>();
        for (int i = 0; i < temp.length; i++) {
            if (!temp[i].startsWith(".") && !temp[i].startsWith("<")) {
                String target = String.valueOf(url) + "/" + temp[i].substring(0, 21);
                objects.add(target);
            }
        }
        SparseArray<ArrayList<String>> obj = new SparseArray<>();
        obj.append(0, objects);
        return obj;
    }
}
