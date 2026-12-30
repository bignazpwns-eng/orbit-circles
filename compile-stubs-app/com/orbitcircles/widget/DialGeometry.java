package com.orbitcircles.widget;

import com.orbitcircles.widget.FreeLayout;

/* loaded from: classes.dex */
final class DialGeometry {
    int trio;
    final float batteryY;
    final boolean compact;
    final FreeLayout.Resolved[] custom;
    final float cx;
    final float h;
    final float left;
    final float rBattery;
    final float rSmall;
    final float rTop;
    final float rWeather;
    final int resolvedLayout;
    final float right;
    final float smallY;
    final float topY;
    final float u;
    final float w;
    final float weatherY;

    DialGeometry(float f, float f2, int i) {
        this(f, f2, i, 100);
    }

    DialGeometry(float f, float f2, int i, int i2) {
        this(f, f2, i, i2, false);
    }

    DialGeometry(float f, float f2, int i, int i2, boolean z) {
        this(f, f2, i, i2, z, CircleOptions.defaults(), CircleOptions.defaults(), CircleOptions.defaults());
    }

    DialGeometry(float f, float f2, int i, int i2, boolean z, CircleOptions circleOptions, CircleOptions circleOptions2, CircleOptions circleOptions3) {
        float f3;
        float f4;
        float f5;
        float f6;
        this.w = f;
        this.h = f2;
        this.compact = z;
        this.custom = null;
        float f7 = f / 2.0f;
        int i3 = 0;
        if (i != 3) {
            i3 = WidgetStyle.clamp(i, 0, 2);
        } else if (f / f2 >= 1.75f) {
            i3 = 2;
        } else if (f2 / f >= 1.34f) {
            i3 = 1;
        }
        this.resolvedLayout = i3;
        float clamp = WidgetStyle.clamp(i2, 60, 100) / 100.0f;
        if (z) {
            this.cx = f7;
            this.rTop = Math.min(f, f2) * 0.47f * clamp;
            this.u = this.rTop / 0.55f;
            float f8 = f2 / 2.0f;
            this.batteryY = f8;
            this.weatherY = f8;
            this.smallY = f8;
            this.topY = f8;
            this.left = this.cx - (this.rTop * 0.36f);
            this.right = this.cx + (this.rTop * 0.36f);
            this.rBattery = 0.0f;
            this.rWeather = 0.0f;
            this.rSmall = 0.0f;
            return;
        }
        if (this.resolvedLayout == 2) {
            this.u = Math.min(f / 3.1f, f2 / 1.16f) * clamp;
            f6 = f2 / 2.0f;
            float f9 = f7 - (this.u * 1.075f);
            f4 = (this.u * 1.075f) + f7;
            f3 = f9;
            f5 = f6;
        } else if (this.resolvedLayout == 1) {
            this.u = Math.min(f / 1.96f, f2 / 2.02f) * clamp;
            float f10 = (f2 - (this.u * 2.02f)) / 2.0f;
            float f11 = (this.u * 0.57f) + f10;
            float f12 = f10 + (this.u * 1.55f);
            f3 = f7 - (this.u * 0.49f);
            f4 = (this.u * 0.49f) + f7;
            f5 = f12;
            f6 = f11;
        } else {
            this.u = Math.min(f / 1.96f, f2 / 1.67f) * clamp;
            float f13 = (f2 - (this.u * 1.67f)) / 2.0f;
            float f14 = (this.u * 0.57f) + f13;
            float f15 = f13 + (this.u * 1.205f);
            f3 = f7 - (this.u * 0.49f);
            f4 = (this.u * 0.49f) + f7;
            f5 = f15;
            f6 = f14;
        }
        this.rTop = ((this.u * 0.55f) * circleOptions.size) / 100.0f;
        this.rSmall = this.u * 0.435f;
        this.rWeather = (this.rSmall * circleOptions2.size) / 100.0f;
        this.rBattery = (this.rSmall * circleOptions3.size) / 100.0f;
        this.cx = clamp(((circleOptions.x * this.u) / 100.0f) + f7, this.rTop, f - this.rTop);
        this.topY = clamp(f6 + ((circleOptions.y * this.u) / 100.0f), this.rTop, f2 - this.rTop);
        this.smallY = f5;
        this.left = clamp(f3 + ((circleOptions2.x * this.u) / 100.0f), this.rWeather, (f7 - this.rWeather) - (this.u * 0.005f));
        this.right = clamp(f4 + ((circleOptions3.x * this.u) / 100.0f), f7 + this.rBattery + (this.u * 0.005f), f - this.rBattery);
        this.weatherY = clamp(((circleOptions2.y * this.u) / 100.0f) + f5, this.rWeather, f2 - this.rWeather);
        this.batteryY = clamp(f5 + ((circleOptions3.y * this.u) / 100.0f), this.rBattery, f2 - this.rBattery);
    }

    DialGeometry(float f, float f2, FreeLayout freeLayout) {
        this(f, f2, freeLayout, false);
    }

    DialGeometry(float f, float f2, FreeLayout freeLayout, boolean z) {
        this(f, f2, freeLayout.resolve(f, f2, z));
    }

    DialGeometry(float f, float f2, FreeLayout.Resolved[] resolvedArr) {
        this.w = f;
        this.h = f2;
        this.compact = false;
        this.resolvedLayout = 4;
        this.custom = resolvedArr;
        FreeLayout.Resolved role = role(11);
        FreeLayout.Resolved role2 = role(12);
        FreeLayout.Resolved role3 = role(13);
        this.cx = role.x;
        this.topY = role.y;
        this.rTop = role.r;
        this.u = this.rTop / 0.55f;
        this.left = role2.x;
        this.weatherY = role2.y;
        this.rWeather = role2.r;
        this.right = role3.x;
        this.batteryY = role3.y;
        this.rBattery = role3.r;
        this.smallY = (this.weatherY + this.batteryY) / 2.0f;
        this.rSmall = (this.rWeather + this.rBattery) / 2.0f;
    }

    private int roleIndex(int i) {
        if (this.custom == null) {
            return -1;
        }
        for (int i2 = 0; i2 < this.custom.length; i2++) {
            if (this.custom[i2].type == i) {
                return i2;
            }
        }
        return -1;
    }

    private FreeLayout.Resolved role(int i) {
        int roleIndex = roleIndex(i);
        FreeLayout.Resolved[] resolvedArr = this.custom;
        if (roleIndex < 0) {
            roleIndex = 0;
        }
        return resolvedArr[roleIndex];
    }

    CircleOptions nodeStyle(int i) {
        int roleIndex = roleIndex(i);
        if (roleIndex < 0) {
            return null;
        }
        return this.custom[roleIndex].style;
    }

    boolean hasClock() {
        return this.custom == null || roleIndex(11) >= 0;
    }

    boolean hasWeather() {
        return this.custom == null || roleIndex(12) >= 0;
    }

    boolean hasCarousel() {
        return this.custom == null || roleIndex(13) >= 0;
    }

    int extraCount() {
        if (this.custom == null) {
            return 0;
        }
        int i = 0;
        for (FreeLayout.Resolved resolved : this.custom) {
            if (!FreeLayout.special(resolved.type)) {
                i++;
            }
        }
        return i;
    }

    private static float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }

    float clockUnit() {
        return this.rTop / 0.55f;
    }

    float weatherUnit() {
        return this.rWeather / 0.435f;
    }

    float batteryUnit() {
        return this.rBattery / 0.435f;
    }

    float timeSize(int i) {
        float min;
        float clockUnit;
        if (this.compact) {
            min = Math.min(0.48f, (i * 0.46f) / 100.0f);
            clockUnit = this.rTop;
        } else {
            min = Math.min(0.414f, (i * 0.4f) / 100.0f);
            clockUnit = clockUnit();
        }
        return min * clockUnit;
    }

    float timeHeight() {
        float f;
        float clockUnit;
        if (this.compact) {
            f = 0.48f;
            clockUnit = this.rTop;
        } else {
            f = 0.44f;
            clockUnit = clockUnit();
        }
        return clockUnit * f;
    }

    float timeTop(boolean z) {
        float f;
        float f2;
        float clockUnit;
        if (this.compact) {
            f = this.topY;
            f2 = z ? 0.58f : 0.49f;
            clockUnit = this.rTop;
        } else {
            f = this.topY;
            f2 = z ? 0.3f : 0.22f;
            clockUnit = clockUnit();
        }
        return f - (f2 * clockUnit);
    }

    float dateSize(int i) {
        float min;
        float clockUnit;
        if (this.compact) {
            min = Math.min(0.14f, (i * 0.135f) / 100.0f);
            clockUnit = this.rTop;
        } else {
            min = Math.min(0.108f, (i * 0.098f) / 100.0f);
            clockUnit = clockUnit();
        }
        return min * clockUnit;
    }

    float dateHeight() {
        float f;
        float clockUnit;
        if (this.compact) {
            f = 0.18f;
            clockUnit = this.rTop;
        } else {
            f = 0.125f;
            clockUnit = clockUnit();
        }
        return clockUnit * f;
    }

    float dateTop() {
        return this.compact ? this.topY - (this.rTop * 0.1f) : this.topY + (clockUnit() * 0.09f);
    }

    float toggleY() {
        return this.topY - ((this.compact ? 0.72f : 0.78f) * this.rTop);
    }

    float toggleWidth() {
        return Math.min(this.w, Math.min(48.0f, Math.min(this.rTop * 1.38f, Math.max(34.0f, this.rTop * 0.74f))));
    }

    float toggleHeight() {
        return Math.min(this.h, Math.min(42.0f, Math.min(this.rTop * 0.9f, Math.max(24.0f, this.rTop * 0.48f))));
    }

    float toggleLeft() {
        return Math.max(0.0f, Math.min(this.w - toggleWidth(), this.cx - (toggleWidth() / 2.0f)));
    }

    float toggleTop() {
        return Math.max(0.0f, Math.min(this.h - toggleHeight(), toggleY() - (toggleHeight() / 2.0f)));
    }

    float batteryNavY() {
        float f;
        float batteryUnit;
        if (this.compact) {
            f = this.topY;
            batteryUnit = this.rTop;
        } else {
            f = this.batteryY;
            batteryUnit = batteryUnit();
        }
        return f + (batteryUnit * 0.23f);
    }

    float batteryNavX(int i) {
        float f;
        float f2;
        float batteryUnit;
        if (this.compact) {
            f = this.right;
            f2 = i * 0.275f;
            batteryUnit = this.rTop;
        } else {
            f = this.right;
            f2 = i * 0.175f;
            batteryUnit = batteryUnit();
        }
        return f + (f2 * batteryUnit);
    }

    float batteryNavWidth() {
        float batteryUnit;
        float f;
        if (this.compact) {
            batteryUnit = this.rTop * 0.23f;
            f = 38.0f;
        } else {
            batteryUnit = batteryUnit() * 0.29f;
            f = 45.0f;
        }
        return Math.min(f, batteryUnit);
    }

    float batteryNavHeight() {
        float batteryUnit;
        float f;
        if (this.compact) {
            batteryUnit = this.rTop * 0.35f;
            f = 40.0f;
        } else {
            batteryUnit = batteryUnit() * 0.3f;
            f = 42.0f;
        }
        return Math.min(f, batteryUnit);
    }

    float batteryNavLeft(int i) {
        return batteryNavX(i) - (batteryNavWidth() / 2.0f);
    }

    float batteryNavTop() {
        return batteryNavY() - (batteryNavHeight() / 2.0f);
    }

    int circleHit(float f, float f2) {
        if (this.compact) {
            return Math.hypot((double) (f - this.cx), (double) (f2 - this.topY)) <= ((double) this.rTop) ? 0 : -1;
        }
        if (this.custom == null) {
            if (Math.hypot(f - this.right, f2 - this.batteryY) <= this.rBattery) {
                return 2;
            }
            if (Math.hypot(f - this.left, f2 - this.weatherY) <= this.rWeather) {
                return 1;
            }
            return Math.hypot((double) (f - this.cx), (double) (f2 - this.topY)) <= ((double) this.rTop) ? 0 : -1;
        }
        for (int length = this.custom.length - 1; length >= 0; length--) {
            FreeLayout.Resolved resolved = this.custom[length];
            if (Math.hypot(f - resolved.x, f2 - resolved.y) <= resolved.r) {
                return length;
            }
        }
        return -1;
    }

    boolean toggleHit(float f, float f2) {
        return f >= toggleLeft() && f <= toggleLeft() + toggleWidth() && f2 >= toggleTop() && f2 <= toggleTop() + toggleHeight();
    }

    boolean batteryHit(float f, float f2) {
        if (hasCarousel()) {
            return this.compact ? f >= this.cx && f <= this.cx + compactTouchHalfWidth() && f2 >= this.topY && f2 <= compactTouchBottom() : Math.hypot((double) (f - this.right), (double) (f2 - this.batteryY)) <= ((double) this.rBattery);
        }
        return false;
    }

    float compactTouchTop() {
        return this.topY + (this.rTop * 0.085f);
    }

    float compactTouchBottom() {
        return this.topY + (this.rTop * 0.75f);
    }

    float compactTouchHalfWidth() {
        return this.rTop * 0.74f;
    }
}
