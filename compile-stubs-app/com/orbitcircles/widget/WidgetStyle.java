package com.orbitcircles.widget;

/* loaded from: classes.dex */
final class WidgetStyle {
    static final int BATTERY_DETAIL = 0;
    static final int CLOCK_FONT = 0;
    static final int CLOCK_FORMAT = 0;
    static final int GAUGE_WIDTH = 14;
    static final int GLASS_COLOR = -13222072;
    static final int GLASS_OPACITY = 58;
    static final int LAYOUT = 0;
    static final int OUTLINE_COLOR = -3220765;
    static final int OUTLINE_OPACITY = 65;
    static final int OUTLINE_WIDTH = 12;
    static final int TEXT_COLOR = -656644;
    static final int TEXT_SCALE = 100;
    static final int WEATHER_DETAIL = 0;
    static final int WIDGET_SCALE = 100;
    static final String[] LAYOUT_NAMES = {"Overlapping circles", "Spaced circles", "Horizontal row", "Auto (adapts to screen)"};
    static final String[] FONT_NAMES = {"Light", "Regular", "Bold"};

    WidgetStyle() {
    }

    static int clamp(int i, int i2, int i3) {
        return Math.min(i3, Math.max(i2, i));
    }

    static int alpha(int i) {
        return Math.round((clamp(i, 0, 100) * 255) / 100.0f);
    }

    static int withAlpha(int i, int i2) {
        return (i & 16777215) | (clamp(i2, 0, 255) << 24);
    }

    static int[] glassStops(int i, int i2) {
        int alpha = alpha(i2);
        return new int[]{withAlpha(GaugePalette.mix(i, -1, 0.19f), alpha), withAlpha(i, alpha), withAlpha(GaugePalette.mix(i, -16777216, 0.57f), alpha)};
    }

    static int secondary(int i) {
        return withAlpha(i, 217);
    }
}
