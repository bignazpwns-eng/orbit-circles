package com.orbitcircles.widget;

import java.util.Locale;

/* loaded from: classes.dex */
final class DialDetails {
    static final String[] WEATHER_NAMES = {"Daily high / low", "Feels like", "Humidity", "Wind speed", "Today's max precipitation chance", "Weather age", "Next hour forecast", "Daily UV index", "Sunrise", "Sunset", "US air quality index (modelled)"};
    static final String[] BATTERY_NAMES = {"Battery / charging status", "Battery temperature", "Battery voltage", "Time until full (if available)"};
    static final String[] CLOCK_FORMATS = {"Device time format", "12-hour", "24-hour"};
    static final String[] CLOCK_TAPS = {"Open alarms", "Open timers", "Open calendar", "Customize widget"};
    static final String[] WEATHER_TAPS = {"Open weather app", "Refresh in Orbit Circles", "Customize widget"};
    static final String[] BATTERY_TAPS = {"Open battery settings", "Open battery saver", "Open Orbit Circles", "Customize widget"};

    DialDetails() {
    }

    static String temperature(int i, boolean z) {
        if (i == 999) {
            return "—";
        }
        if (z) {
            i = Math.round(((i - 32) * 5.0f) / 9.0f);
        }
        return i + "°";
    }

    static String weather(int i, int i2, int i3, int i4, int i5, int i6, int i7, long j, long j2, boolean z) {
        StringBuilder append;
        StringBuilder append2;
        String str;
        switch (i) {
            case 1:
                append = new StringBuilder().append("Feels ").append(temperature(i4, z));
                break;
            case 2:
                return i5 < 0 ? "Humidity —" : "Humidity " + i5 + "%";
            case 3:
                if (i6 < 0) {
                    return "Wind —";
                }
                if (z) {
                    append2 = new StringBuilder().append(Math.round(i6 * 1.609344f));
                    str = " km/h";
                } else {
                    append2 = new StringBuilder().append(i6);
                    str = " mph";
                }
                return "Wind " + append2.append(str).toString();
            case 4:
                return i7 < 0 ? "Precip. —" : "Precip. " + i7 + "%";
            case 5:
                return age(j, j2);
            default:
                append = new StringBuilder().append("H: ").append(temperature(i2, z)).append("  L: ").append(temperature(i3, z));
                break;
        }
        return append.toString();
    }

    static String age(long j, long j2) {
        StringBuilder append;
        String str;
        if (j <= 0) {
            return "Not updated";
        }
        long max = Math.max(0L, (j2 - j) / 60000);
        if (max == 0) {
            return "Updated now";
        }
        if (max < 60) {
            append = new StringBuilder().append(max);
            str = " min ago";
        } else if (max < 1440) {
            append = new StringBuilder().append(max / 60);
            str = " h ago";
        } else {
            append = new StringBuilder().append(max / 1440);
            str = " d ago";
        }
        return append.append(str).toString();
    }

    static String battery(int i, int i2, boolean z, boolean z2, boolean z3, int i3, int i4, long j) {
        StringBuilder sb;
        switch (i) {
            case 1:
                return i3 == Integer.MIN_VALUE ? "Temp —" : String.format(Locale.US, "%.0f°C", Float.valueOf(i3 / 10.0f));
            case 2:
                return i4 <= 0 ? "Voltage —" : String.format(Locale.US, "%.2f V", Float.valueOf(i4 / 1000.0f));
            case 3:
                if (z2 || i2 == 100) {
                    return "Full";
                }
                if (!z || j < 0) {
                    return z ? "No estimate" : "Not charging";
                }
                long max = Math.max(1L, (j + 59999) / 60000);
                if (max >= 60) {
                    long j2 = max / 60;
                    max %= 60;
                    sb = new StringBuilder().append(j2).append("h ");
                } else {
                    sb = new StringBuilder();
                }
                return sb.append(max).append("m left").toString();
            default:
                if (z2) {
                    return "Full";
                }
                return z ? "Charging" : z3 ? "Connected" : "Battery";
        }
    }
}
