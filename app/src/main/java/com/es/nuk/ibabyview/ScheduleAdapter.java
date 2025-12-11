package com.es.nuk.ibabyview;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.ToggleButton;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class ScheduleAdapter extends ArrayAdapter<ScheduleObject> implements CompoundButton.OnCheckedChangeListener, View.OnClickListener, TimePicker.OnTimeChangedListener {
    private CommBaseActivity commBase;
    private String command;
    private String[] completeDayOfWeek;
    private Context context;
    private String[] dayOfWeek;
    private LayoutInflater inflater;
    private String m_IPString;
    private ArrayList<ScheduleObject> objects;
    private String url;

    public ScheduleAdapter(Context context, int resource, ArrayList<ScheduleObject> objects, String m_IPString) {
        super(context, resource, objects);
        this.dayOfWeek = new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        this.completeDayOfWeek = new String[]{"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        this.context = context;
        this.objects = objects;
        this.m_IPString = m_IPString;
        this.commBase = new CommBaseActivity();
        this.inflater = (LayoutInflater) context.getSystemService("layout_inflater");
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = this.inflater.inflate(R.layout.schedule_cell, (ViewGroup) null);
        }
        ((TextView) convertView.findViewById(R.id.textView2)).setText(this.objects.get(position).getTime());
        String[] week = this.objects.get(position).getWeek().split(",");
        String weekS = "";
        if (week[0].equals("*")) {
            ((TextView) convertView.findViewById(R.id.textView4)).setText(this.objects.get(position).getWeek());
        } else {
            for (String str : week) {
                weekS = String.valueOf(weekS) + this.dayOfWeek[Integer.parseInt(str)] + ", ";
            }
            ((TextView) convertView.findViewById(R.id.textView4)).setText(weekS.substring(0, weekS.length() - 2));
        }
        this.command = this.objects.get(position).getCommand();
        if (this.command.equals("start")) {
            this.command = "Start Record";
        } else {
            this.command = "Stop Record";
        }
        ((TextView) convertView.findViewById(R.id.textView5)).setText(this.command);
        ((CheckBox) convertView.findViewById(R.id.checkBox1)).setOnCheckedChangeListener(null);
        if (this.objects.get(position).getEnabled() == 1) {
            ((CheckBox) convertView.findViewById(R.id.checkBox1)).setChecked(true);
        } else {
            ((CheckBox) convertView.findViewById(R.id.checkBox1)).setChecked(false);
        }
        ((CheckBox) convertView.findViewById(R.id.checkBox1)).setTag(Integer.valueOf(position));
        ((CheckBox) convertView.findViewById(R.id.checkBox1)).setOnCheckedChangeListener(this);
        ((TableLayout) convertView.findViewById(R.id.tb)).setTag(Integer.valueOf(position));
        ((TableLayout) convertView.findViewById(R.id.tb)).setOnClickListener(this);
        return convertView;
    }

    @Override // android.widget.CompoundButton.OnCheckedChangeListener
    public void onCheckedChanged(CompoundButton arg0, boolean arg1) {
        Integer tag = (Integer) arg0.getTag();
        int enabled = 0;
        String command = "stop";
        if (arg1) {
            enabled = 1;
            command = "start";
        }
        if (arg0 instanceof CheckBox) {
            this.objects.get(tag.intValue()).setEnabled(enabled);
            sendCommand(this.objects.get(tag.intValue()));
        } else {
            this.objects.get(tag.intValue()).setCommand(command);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View arg0) {
        final Integer postion = (Integer) arg0.getTag();
        final View contentView = this.inflater.inflate(R.layout.schedule_setting_content, (ViewGroup) null);
        String[] week = this.objects.get(postion.intValue()).getWeek().split(",");
        String weekS = "";
        final boolean[] selection = new boolean[7];
        if (week[0].equals("*")) {
            ((TextView) contentView.findViewById(R.id.textView4)).setText(this.objects.get(postion.intValue()).getWeek());
        } else {
            for (int i = 0; i < week.length; i++) {
                weekS = String.valueOf(weekS) + this.dayOfWeek[Integer.parseInt(week[i])] + ", ";
                selection[Integer.parseInt(week[i])] = true;
            }
            ((TextView) contentView.findViewById(R.id.textView4)).setText(weekS.substring(0, weekS.length() - 2));
        }
        ((TableRow) contentView.findViewById(R.id.tableRow1)).setOnClickListener(new View.OnClickListener() { // from class: com.es.nuk.ibabyview.ScheduleAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View arg02) {
                AlertDialog.Builder builder = new AlertDialog.Builder(ScheduleAdapter.this.context);
                final boolean[] zArr = selection;
                final Integer num = postion;
                final View view = contentView;
                builder.setNeutralButton("OK", new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ScheduleAdapter.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        String temp = "";
                        String temp2 = "";
                        for (int i2 = 0; i2 < zArr.length; i2++) {
                            if (zArr[i2]) {
                                temp = String.valueOf(temp) + String.valueOf(i2) + ",";
                            }
                        }
                        if (!temp.equals("")) {
                            String temp3 = temp.substring(0, temp.length() - 1);
                            ((ScheduleObject) ScheduleAdapter.this.objects.get(num.intValue())).setWeek(temp3);
                            String[] teemo = temp3.split(",");
                            for (int i3 = 0; i3 < teemo.length; i3++) {
                                temp2 = String.valueOf(temp2) + ScheduleAdapter.this.dayOfWeek[i3] + ", ";
                            }
                            ((TextView) view.findViewById(R.id.textView4)).setText(temp2.substring(0, temp2.length() - 2));
                        }
                    }
                }).setMultiChoiceItems(ScheduleAdapter.this.completeDayOfWeek, selection, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.es.nuk.ibabyview.ScheduleAdapter.1.2
                    @Override // android.content.DialogInterface.OnMultiChoiceClickListener
                    public void onClick(DialogInterface arg03, int arg1, boolean arg2) {
                    }
                }).show();
            }
        });
        if (this.objects.get(postion.intValue()).getCommand().equals("start")) {
            ((ToggleButton) contentView.findViewById(R.id.toggleButton1)).toggle();
        }
        ((ToggleButton) contentView.findViewById(R.id.toggleButton1)).setTag(postion);
        ((ToggleButton) contentView.findViewById(R.id.toggleButton1)).setOnCheckedChangeListener(this);
        String[] time = this.objects.get(postion.intValue()).getTime().split(":");
        if (!time[0].equals("*")) {
            ((TimePicker) contentView.findViewById(R.id.timePicker1)).setCurrentHour(Integer.valueOf(time[0]));
            ((TimePicker) contentView.findViewById(R.id.timePicker1)).setCurrentMinute(Integer.valueOf(time[1]));
        }
        ((TimePicker) contentView.findViewById(R.id.timePicker1)).setTag(postion);
        ((TimePicker) contentView.findViewById(R.id.timePicker1)).setOnTimeChangedListener(this);
        new AlertDialog.Builder(this.context).setView(contentView).setNeutralButton("done", new DialogInterface.OnClickListener() { // from class: com.es.nuk.ibabyview.ScheduleAdapter.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ScheduleAdapter.this.sendCommand((ScheduleObject) ScheduleAdapter.this.objects.get(postion.intValue()));
                ScheduleAdapter.this.notifyDataSetChanged();
            }
        }).show();
    }

    @Override // android.widget.TimePicker.OnTimeChangedListener
    public void onTimeChanged(TimePicker arg0, int arg1, int arg2) {
        Integer position = (Integer) arg0.getTag();
        String hour = String.valueOf(arg1);
        String minute = String.valueOf(arg2);
        if (arg1 < 10) {
            hour = "0" + hour;
        }
        if (arg2 < 10) {
            minute = "0" + minute;
        }
        this.objects.get(position.intValue()).setTime(String.valueOf(hour) + ":" + minute);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendCommand(ScheduleObject object) {
        this.url = "http://" + this.m_IPString + "/param.cgi?action=update&ScheduleRecord.Rule" + object.getRule() + ".Week=" + object.getWeek() + "&ScheduleRecord.Rule" + object.getRule() + ".Time=" + object.getTime() + "&ScheduleRecord.Rule" + object.getRule() + ".Command=" + object.getCommand() + "&ScheduleRecord.Rule" + object.getRule() + ".Enabled=" + String.valueOf(object.getEnabled());
        this.commBase.startHttpGet(this.url, false, null, null, null, null);
    }
}
