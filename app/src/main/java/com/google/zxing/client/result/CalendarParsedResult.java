package com.google.zxing.client.result;

/* loaded from: classes.dex */
public final class CalendarParsedResult extends ParsedResult {
    private final String attendee;
    private final String description;
    private final String end;
    private final double latitude;
    private final String location;
    private final double longitude;
    private final String start;
    private final String summary;

    public CalendarParsedResult(String summary, String start, String end, String location, String attendee, String description) {
        this(summary, start, end, location, attendee, description, Double.NaN, Double.NaN);
    }

    public CalendarParsedResult(String summary, String start, String end, String location, String attendee, String description, double latitude, double longitude) {
        super(ParsedResultType.CALENDAR);
        if (start == null) {
            throw new IllegalArgumentException();
        }
        validateDate(start);
        if (end == null) {
            end = start;
        } else {
            validateDate(end);
        }
        this.summary = summary;
        this.start = start;
        this.end = end;
        this.location = location;
        this.attendee = attendee;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getSummary() {
        return this.summary;
    }

    public String getStart() {
        return this.start;
    }

    public String getEnd() {
        return this.end;
    }

    public String getLocation() {
        return this.location;
    }

    public String getAttendee() {
        return this.attendee;
    }

    public String getDescription() {
        return this.description;
    }

    public double getLatitude() {
        return this.latitude;
    }

    public double getLongitude() {
        return this.longitude;
    }

    @Override // com.google.zxing.client.result.ParsedResult
    public String getDisplayResult() {
        StringBuffer result = new StringBuffer(100);
        maybeAppend(this.summary, result);
        maybeAppend(this.start, result);
        maybeAppend(this.end, result);
        maybeAppend(this.location, result);
        maybeAppend(this.attendee, result);
        maybeAppend(this.description, result);
        return result.toString();
    }

    private static void validateDate(String date) {
        if (date != null) {
            int length = date.length();
            if (length != 8 && length != 15 && length != 16) {
                throw new IllegalArgumentException();
            }
            for (int i = 0; i < 8; i++) {
                if (!Character.isDigit(date.charAt(i))) {
                    throw new IllegalArgumentException();
                }
            }
            if (length > 8) {
                if (date.charAt(8) != 'T') {
                    throw new IllegalArgumentException();
                }
                for (int i2 = 9; i2 < 15; i2++) {
                    if (!Character.isDigit(date.charAt(i2))) {
                        throw new IllegalArgumentException();
                    }
                }
                if (length == 16 && date.charAt(15) != 'Z') {
                    throw new IllegalArgumentException();
                }
            }
        }
    }
}
