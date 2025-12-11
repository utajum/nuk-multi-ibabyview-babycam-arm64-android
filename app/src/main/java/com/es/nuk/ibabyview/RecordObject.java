package com.es.nuk.ibabyview;

import java.util.ArrayList;

/* loaded from: classes.dex */
public class RecordObject {
    public String command;
    public ArrayList<String> days;
    public String enable;
    public String index;
    public String time;

    public RecordObject(String index, String time, String command, String enable) {
        ArrayList<String> defaultArray = new ArrayList<>();
        defaultArray.add("-");
        this.index = index;
        this.days = defaultArray;
        this.time = time;
        this.command = command;
        this.enable = enable;
    }
}
