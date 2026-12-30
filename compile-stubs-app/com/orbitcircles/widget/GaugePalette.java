package com.orbitcircles.widget;

import java.util.Locale;

/* loaded from: classes.dex */
final class GaugePalette {
    static final int DEFAULT_END = -11092501;
    static final int DEFAULT_START = -8588359;
    static final int GRADIENT = 2;
    static final String[] NAMES = {"Sea glass", "Ice blue", "Spring green", "Warm amber"};
    static final int PRESET = 0;
    static final int SOLID = 1;

    GaugePalette() {
    }

    static int opaque(int i) {
        return i | (-16777216);
    }

    static int[] colors(int i, int i2, int i3, int i4, boolean z, int i5) {
        int i6;
        int i7;
        int i8;
        if (z && i5 >= 0 && i5 <= 15) {
            return new int[]{-24415, -35724, -1029021};
        }
        if (z && i5 >= 0 && i5 <= 30) {
            return new int[]{-6494, -14742, -23714};
        }
        int opaque = opaque(i3);
        int opaque2 = opaque(i4);
        if (i == SOLID) {
            return new int[]{opaque, opaque, opaque};
        }
        if (i == GRADIENT) {
            return new int[]{opaque, mix(opaque, opaque2, 0.5f), opaque2};
        }
        switch (i2) {
            case SOLID /* 1 */:
                i6 = -10110209;
                i7 = -10191631;
                i8 = -5968641;
                break;
            case GRADIENT /* 2 */:
                i6 = -8790616;
                i7 = -12207973;
                i8 = -3804531;
                break;
            case 3:
                i6 = -16789;
                i7 = -554888;
                i8 = -8030;
                break;
            default:
                i6 = -11085607;
                i7 = DEFAULT_END;
                i8 = DEFAULT_START;
                break;
        }
        return new int[]{i8, i6, i7};
    }

    static int mix(int i, int i2, float f) {
        float max = Math.max(0.0f, Math.min(1.0f, f));
        float f2 = 1.0f - max;
        return Math.round(((i & 255) * f2) + ((i2 & 255) * max)) | (-16777216) | (Math.round((((i >> 16) & 255) * f2) + (((i2 >> 16) & 255) * max)) << 16) | (Math.round((((i >> 8) & 255) * f2) + (((i2 >> 8) & 255) * max)) << 8);
    }

    static String hex(int i) {
        return String.format(Locale.US, "#%06X", Integer.valueOf(i & 16777215));
    }

    static Integer parse(String str) {
        if (str == null) {
            return null;
        }
        String trim = str.trim();
        if (trim.startsWith("#")) {
            trim = trim.substring(SOLID);
        }
        if (trim.matches("[0-9a-fA-F]{6}")) {
            return Integer.valueOf(Integer.parseInt(trim, 16) | (-16777216));
        }
        return null;
    }

    static int contrast(int i) {
        return ((((double) ((i >> 16) & 255)) * 0.2126d) + (((double) ((i >> 8) & 255)) * 0.7152d)) + (((double) (i & 255)) * 0.0722d) > 155.0d ? -16117477 : -1;
    }
}
