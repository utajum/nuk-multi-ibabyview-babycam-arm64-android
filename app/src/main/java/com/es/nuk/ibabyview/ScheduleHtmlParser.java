package com.es.nuk.ibabyview;

import java.util.ArrayList;

/* loaded from: classes.dex */
public class ScheduleHtmlParser {
    public static ArrayList<ScheduleObject> parse(String html) {
        ArrayList<ScheduleObject> objects = new ArrayList<>();
        String[] table = html.split("<tbody>");
        String[] tr = table[2].split("<tr>");
        for (int i = 2; i < tr.length; i++) {
            tr[i] = tr[i].trim();
            objects.add(parseContent(tr[i]));
        }
        return objects;
    }

    private static ScheduleObject parseContent(String target) {
        ScheduleObject object = new ScheduleObject();
        String[] items = target.split("<td style=\"vertical-align: top; width: 90px; text-align: center;\">");
        for (int i = 1; i < items.length; i++) {
            if (i == 1) {
                ArrayList<String> temp = handleType(items[1]);
                object.setRule(Integer.parseInt(temp.get(0)));
                object.setWeek(temp.get(1));
            } else {
                String temp2 = items[i].replace("<br>\n      </td>\n      ", "");
                if (i == 2) {
                    object.setTime(temp2);
                }
                if (i == 3) {
                    object.setCommand(temp2);
                }
                if (i == 4) {
                    String[] enable = temp2.split("<br>\n      </td>\n    </tr>");
                    object.setEnabled(Integer.parseInt(enable[0]));
                }
            }
        }
        return object;
    }

    private static ArrayList<String> handleType(String target) {
        String[] temp = target.split("<td style=\"vertical-align: top; width: 462px;text-align: center;\">");
        String rule = temp[0];
        String rule2 = rule.replace("<br>\n      </td>\n      ", "");
        String week = temp[1];
        String week2 = week.replace("<br>\n      </td>\n      ", "");
        ArrayList<String> object = new ArrayList<>();
        object.add(rule2);
        object.add(week2);
        return object;
    }
}
