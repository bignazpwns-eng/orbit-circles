package com.orbitcircles.widget;

/* loaded from: classes.dex */
final class CircleOptions {
    final int finish;
    final int font;
    final int gaugeEnd;
    final int gaugeStart;
    final int opacity;
    final boolean override;
    final int rim;
    final int rimEnd;
    final int rimOpacity;
    final int shadow;
    final int size;
    final int text;
    final int textSize;
    final int tint;
    final int x;
    final int y;
    static final String[] PREFIXES = {"clock_circle_", "weather_circle_", "battery_circle_"};
    static final String[] NAMES = {"Clock circle", "Weather circle", "Battery circle"};
    static final String[] GLASS = {"Classic glass", "Soft satin", "Crystal edge"};
    static final String[] DYNAMIC = {"Manual colors", "Day / night", "Weather conditions", "Phone battery", "Wallpaper palette", "Charging theme", "Day/night + charging"};
    static final String[] WIDE = {"Follow main arrangement", "Overlapping circles", "Spaced circles", "Horizontal row", "Auto"};

    CircleOptions(int i, int i2, int i3, boolean z, int i4, int i5, int i6, int i7) {
        this(i, i2, i3, z, i4, i5, i6, i7, 0, -1, 0, 0, 0, -1, 0, 0);
    }

    CircleOptions(int i, int i2, int i3, boolean z, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15) {
        this.text = i8 == 0 ? 0 : GaugePalette.opaque(i8);
        this.font = WidgetStyle.clamp(i9, -1, 2);
        this.textSize = i10 == 0 ? 0 : WidgetStyle.clamp(i10, 80, 112);
        this.gaugeStart = i11 == 0 ? 0 : GaugePalette.opaque(i11);
        this.gaugeEnd = i12 == 0 ? 0 : GaugePalette.opaque(i12);
        this.finish = WidgetStyle.clamp(i13, -1, 2);
        this.rimEnd = i14 == 0 ? 0 : GaugePalette.opaque(i14);
        this.shadow = WidgetStyle.clamp(i15, 0, 100);
        this.size = WidgetStyle.clamp(i, 70, 100);
        this.x = WidgetStyle.clamp(i2, -20, 20);
        this.y = WidgetStyle.clamp(i3, -20, 20);
        this.override = z;
        this.opacity = WidgetStyle.clamp(i4, 0, 100);
        this.tint = i5;
        this.rim = i6;
        this.rimOpacity = WidgetStyle.clamp(i7, 0, 100);
    }

    CircleOptions glass(int i, int i2, int i3, int i4) {
        return new CircleOptions(this.size, this.x, this.y, true, i, i2, i3, i4, this.text, this.font, this.textSize, this.gaugeStart, this.gaugeEnd, this.finish, this.rimEnd, this.shadow);
    }

    CircleOptions advanced(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        return new CircleOptions(this.size, this.x, this.y, true, this.opacity, this.tint, this.rim, this.rimOpacity, i, i2, i3, i4, i5, i6, i7, i8);
    }

    boolean advanced() {
        return (this.text == 0 && this.font == -1 && this.textSize == 0 && this.gaugeStart == 0 && this.gaugeEnd == 0 && this.finish == -1 && this.rimEnd == 0 && this.shadow == 0) ? false : true;
    }

    int text(int i) {
        return this.text == 0 ? i : this.text;
    }

    int font(int i) {
        return this.font < 0 ? i : this.font;
    }

    int scale(int i) {
        return this.textSize == 0 ? i : this.textSize;
    }

    int finish(int i) {
        return this.finish < 0 ? i : this.finish;
    }

    int[] gauge(int[] iArr, boolean z, int i) {
        return (this.gaugeStart == 0 || this.gaugeEnd == 0) ? iArr : (!z || i < 0 || i > 30) ? GaugePalette.colors(2, 0, this.gaugeStart, this.gaugeEnd, false, i) : iArr;
    }

    static CircleOptions defaults() {
        return new CircleOptions(100, 0, 0, false, 58, -13222072, -3220765, 65);
    }

    String key() {
        return this.size + "/" + this.x + "/" + this.y + "/" + this.override + "/" + this.opacity + "/" + this.tint + "/" + this.rim + "/" + this.rimOpacity + "/" + this.text + "/" + this.font + "/" + this.textSize + "/" + this.gaugeStart + "/" + this.gaugeEnd + "/" + this.finish + "/" + this.rimEnd + "/" + this.shadow;
    }

    static boolean wide(float f, float f2) {
        return f / f2 >= 1.6f;
    }
}
