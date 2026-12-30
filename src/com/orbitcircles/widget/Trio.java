package com.orbitcircles.widget;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.*;
import android.location.Address;
import android.location.Geocoder;
import android.text.format.DateFormat;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RemoteViews;
import android.widget.TextView;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** "Trio dial": large clock in front, weather and battery dials tucked behind it. */
final class Trio {
    static final int LAYOUT = 4;
    static final int RIM = 0xFF383B3B;
    static final int[] FONTS = {0x7f080000, 0x7f080001, 0x7f080002};      // light, medium, bold
    /** [font][clock format] */
    static final int[] LAYOUTS = {0x7f040032, 0x7f040035, 0x7f040038};
    private static final Typeface[] FACES = new Typeface[3];
    private static final ThreadLocal<Boolean> LOOSE = new ThreadLocal<>();
    private static String lookingUp = "";

    private Trio() {}

    // ------------------------------------------------------------------- design

    /** The design for a display profile: a saved Trio or freeform layout, otherwise the built-in arrangement. */
    static FreeLayout designFor(State s, float w, float h, int profile) {
        FreeLayout own = profile == 2 ? s.landscapeLayout : profile == 1 ? s.foldLayout : s.freeLayout;
        if (own != null || s.layout != LAYOUT) return s.designForBase(w, h, profile);
        return design(w, h, profile == 1 ? new int[]{14, 15, 16} : new int[0], s);
    }

    /** Starting point for the editor when nothing has been saved for that display yet. */
    static FreeLayout editorDefault(State s, int profile) {
        if (s.layout != LAYOUT) return profile == 2 ? FoldPolicy.landscapeDesign() : FoldPolicy.defaultDesign(600f, 360f);
        return profile == 2 ? design(480f, 260f, new int[0], s) : design(600f, 360f, new int[]{14, 15, 16}, s);
    }

    private static FreeLayout design(float w, float h, int[] extras, State s) {
        float[][] p = solve(w, h, extras.length);
        if (extras.length > 0 && p[3][2] < 24f) {           // too small to read: give the room to the main dials
            extras = new int[0];
            p = solve(w, h, 0);
        }
        FreeLayout l = new FreeLayout(w, h);
        l.trio = true;
        float k = s.widgetScale / 100f, u = p[0][2] * k / .55f;
        int[] types = {12, 13, 11};
        int[] slot = {1, 2, 0};
        for (int i = 0; i < 3; i++) {
            float[] q = p[slot[i]];
            CircleOptions o = s.circles[types[i] - 11];
            float r = q[2] * k * o.size / 100f;
            l.nodes.add(node(l, w / 2f + (q[0] - w / 2f) * k + o.x * u / 100f,
                    h / 2f + (q[1] - h / 2f) * k + o.y * u / 100f, r, types[i]));
            if (i == 1) for (int e = 0; e < extras.length; e++) {
                float[] x = p[3 + e];
                l.nodes.add(node(l, w / 2f + (x[0] - w / 2f) * k, h / 2f + (x[1] - h / 2f) * k, x[2] * k, extras[e]));
            }
        }
        return l;
    }

    private static FreeLayout.Node node(FreeLayout l, float x, float y, float r, int type) {
        return new FreeLayout.Node(Math.max(r, Math.min(l.w - r, x)), Math.max(r, Math.min(l.h - r, y)), r, type);
    }

    /** Centre and radius of clock, left, right and up to three extra circles, always in a row underneath. */
    static float[][] solve(float w, float h, int n) {
        float r = Math.min(w / 3.60f, h / (n > 0 ? 3.03f : 2.03f));
        float e = n > 0 ? Math.max(.46f, Math.min(.54f, (h / r - 2.11f) / 2f)) : 0f;
        float cx = w / 2f, cy = h / 2f - (n > 0 ? (.04f + e) * r : 0f);
        float[][] p = new float[3 + n][];
        p[0] = new float[]{cx, cy, r};
        p[1] = new float[]{cx - 1.055f * r, cy + .03f * r, .73f * r};
        p[2] = new float[]{cx + 1.055f * r, cy + .03f * r, .73f * r};
        for (int i = 0; i < n; i++) {
            float x = (i - (n - 1) / 2f) * (n == 2 ? 1.2f : 1.13f);
            float y = 1.06f + e - (n == 3 && i != 1 ? .15f : 0f);
            p[3 + i] = new float[]{cx + x * r, cy + y * r, e * r};
        }
        return p;
    }

    /** "Auto arrange" and "Add circle" keep the overlapping design instead of a grid. */
    static void arrange(FreeLayout l) {
        int n = l.nodes.size();
        float[][] p = solve(l.w, l.h, Math.max(0, n - 3));
        FreeLayout.Node[] slot = new FreeLayout.Node[n];
        int[] role = {11, 12, 13};
        java.util.ArrayList<FreeLayout.Node> rest = new java.util.ArrayList<>(l.nodes);
        for (int i = 0; i < 3; i++) for (FreeLayout.Node q : l.nodes) if (q.type == role[i] && slot[i] == null) {
            slot[i] = q;
            rest.remove(q);
        }
        for (int i = 0; i < n; i++) {
            if (slot[i] == null) slot[i] = rest.remove(0);
            slot[i].x = p[i][0];
            slot[i].y = p[i][1];
            slot[i].r = p[i][2];
        }
    }

    static boolean add(FreeLayout l) {
        if (l.nodes.size() >= 6) return false;
        l.nodes.add(new FreeLayout.Node(l.w / 2f, l.h / 2f, l.h * .16f, l.newType()));
        arrange(l);
        return true;
    }

    /** Trio circles may overlap; they only have to stay on the canvas. */
    static boolean loose(FreeLayout l) { return l.trio || Boolean.TRUE.equals(LOOSE.get()); }

    static boolean fits(FreeLayout l, float x, float y, float r) {
        return x - r >= -.1f && x + r <= l.w + .1f && y - r >= -.1f && y + r <= l.h + .1f;
    }

    /** A saved Trio layout is scaled as a group so it fills whatever size the launcher gives it. */
    static FreeLayout.Resolved[] resolve(FreeLayout l, float w, float h) {
        float a = 0f, b = 0f, k = 1f, x0 = 0f, y0 = 0f;
        if (Math.abs(w - l.w) > .5f || Math.abs(h - l.h) > .5f) {
            float x1 = 0f, y1 = 0f;
            x0 = l.w;
            y0 = l.h;
            for (FreeLayout.Node n : l.nodes) {
                x0 = Math.min(x0, n.x - n.r);
                y0 = Math.min(y0, n.y - n.r);
                x1 = Math.max(x1, n.x + n.r);
                y1 = Math.max(y1, n.y + n.r);
            }
            k = Math.min(w / Math.max(1f, x1 - x0), h / Math.max(1f, y1 - y0)) * .985f;
            a = (w - (x1 - x0) * k) / 2f;
            b = (h - (y1 - y0) * k) / 2f;
        }
        FreeLayout.Resolved[] out = new FreeLayout.Resolved[l.nodes.size()];
        for (int i = 0; i < out.length; i++) {
            FreeLayout.Node n = l.nodes.get(i);
            out[i] = new FreeLayout.Resolved(a + (n.x - x0) * k, b + (n.y - y0) * k, n.r * k, n.type, n.style, n.action);
        }
        return out;
    }

    // Wrappers that carry the Trio mark through copying and saving.
    static String encode(FreeLayout l) { return l.trio ? "T" + l.encodeBase() : l.encodeBase(); }

    static FreeLayout decode(String t) {
        if (t == null || !t.startsWith("T")) return FreeLayout.decodeBase(t);
        LOOSE.set(true);
        try {
            FreeLayout l = FreeLayout.decodeBase(t.substring(1));
            if (l != null) l.trio = true;
            return l;
        } finally {
            LOOSE.remove();
        }
    }

    static FreeLayout copy(FreeLayout l) {
        FreeLayout c = l.copyBase();
        c.trio = l.trio;
        return c;
    }

    static FreeLayout reCanvas(FreeLayout l, float w, float h) {
        if (!l.trio) return l.reCanvasBase(w, h);
        FreeLayout c = new FreeLayout(w, h);
        c.trio = true;
        for (FreeLayout.Node n : l.nodes) c.nodes.add(n.copy());
        arrange(c);
        return c;
    }

    static FreeLayout fromGeometry(DialGeometry g) {
        FreeLayout l = FreeLayout.fromGeometryBase(g);
        l.trio = is(g);
        return l;
    }

    // ---------------------------------------------------------------- geometry

    /** 0 = another theme, 1 = Trio, 2 = Trio collapsed to the clock. */
    static void tag(DialGeometry g, FreeLayout l) { g.trio = l.trio ? 1 : 0; }

    static DialGeometry same(DialGeometry g, DialGeometry like) {
        g.trio = is(like) ? 1 : 0;
        return g;
    }

    static DialGeometry compact(State s, float w, float h, int profile) {
        FreeLayout own = profile == 2 ? s.landscapeLayout : profile == 1 ? s.foldLayout : s.freeLayout;
        if (own != null ? !own.trio : s.layout != LAYOUT) return null;
        CircleOptions style = null;
        if (own != null) for (FreeLayout.Node n : own.nodes) if (n.type == 11) style = n.style;
        float r = Math.min(w, h) * .485f * s.widgetScale / 100f;
        DialGeometry g = new DialGeometry(w, h, new FreeLayout.Resolved[]{
                new FreeLayout.Resolved(w / 2f, h / 2f, r, 11, style)});
        g.trio = 2;
        return g;
    }

    static boolean is(DialGeometry g) { return g.trio != 0; }

    static float timeSize(DialGeometry g, int scale) { return g.rTop * .575f * scale / 100f; }
    static float timeHeight(DialGeometry g) { return g.rTop * .86f; }
    static float timeTop(DialGeometry g) { return g.topY - g.rTop * .385f; }
    static float dateSize(DialGeometry g, int scale) { return g.rTop * .102f * scale / 100f; }
    static float dateHeight(DialGeometry g) { return g.rTop * .28f; }
    static float dateTop(DialGeometry g) { return g.topY + g.rTop * .355f; }
    static float toggleY(DialGeometry g) { return g.topY + g.rTop * .865f; }
    static float navX(DialGeometry g, int side) {
        return g.trio == 2 ? g.cx + g.rTop * .46f * side : g.right + g.rBattery * (.37f + .33f * side);
    }
    static float navY(DialGeometry g) { return g.trio == 2 ? g.topY + g.rTop * .645f : g.batteryY - g.rBattery * .45f; }

    static int layout(DialGeometry g, State s, int normal) {
        return is(g) ? LAYOUTS[clockFont(g, s)] + s.clockFormat : normal;
    }

    private static int clockFont(DialGeometry g, State s) {
        CircleOptions o = g.nodeStyle(11);
        return Math.max(0, Math.min(2, o == null ? s.clockFont : o.font(s.clockFont)));
    }

    // ---------------------------------------------------------- live home screen

    static void finish(Context c, RemoteViews v, DialGeometry g, State s, int id) {
        if (!is(g)) return;
        Look clock = new Look(s, 11, g.nodeStyle(11));
        v.setTextColor(0x7f030004, clock.soft);
        v.setContentDescription(0x7f030009, g.trio == 2 ? "Expand circles" : "Collapse into one circle");
        for (FreeLayout.Resolved n : g.custom) {
            if (n.type == 12) shortcut(c, v, 0x7f030023, id,
                    new Intent(c, MainActivity.class).setAction("com.orbitcircles.widget.TRIO_LOCATION"),
                    n.x - .10f * n.r, n.y + .765f * n.r, n.r, "Weather location");
            if (n.type == 13) shortcut(c, v, 0x7f030024, id,
                    new Intent(c, TapActivity.class).setAction("com.orbitcircles.widget.TRIO.studio")
                            .putExtra("appWidgetId", id),
                    n.x + .12f * n.r, n.y + .765f * n.r, n.r, "Customize widget");
        }
    }

    private static void shortcut(Context c, RemoteViews v, int view, int id, Intent i, float x, float y,
                                 float r, String label) {
        float w = r * .62f, h = r * .44f;
        v.setViewLayoutWidth(view, w, 1);
        v.setViewLayoutHeight(view, h, 1);
        v.setViewLayoutMargin(view, 0, x - w / 2f, 1);
        v.setViewLayoutMargin(view, 1, y - h / 2f, 1);
        v.setViewVisibility(view, 0);
        v.setContentDescription(view, label);
        v.setOnClickPendingIntent(view, PendingIntent.getActivity(c, id, i, 0x0C000000));
    }

    // ------------------------------------------------------------- customize page

    /** Hides the options that have no meaning for this design, and brings them back for the others. */
    static void tidy(View root, State s) {
        if (root == null) return;
        FreeLayout own = s.freeLayout;
        walk(root.getRootView(), own == null ? s.layout == LAYOUT : own.trio);
    }

    private static final String[] HIDE = {"Wide-screen arrangement", "Wide-screen scale", "For a wide widget", "Auto adapts to"};

    private static void walk(View v, boolean trio) {
        if (!(v instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c instanceof TextView) {
                String t = String.valueOf(((TextView) c).getText());
                if (t.startsWith("Show rim accent")) c.setVisibility(trio ? 8 : 0);
                if (t.equals("Show date and AM/PM") && trio) ((TextView) c).setText("Show date");
                if (t.equals("Show date") && !trio) ((TextView) c).setText("Show date and AM/PM");
                for (int k = 0; k < HIDE.length; k++) if (t.startsWith(HIDE[k])) {
                    c.setVisibility(trio ? 8 : 0);
                    if (k < 2 && i + 1 < g.getChildCount()) g.getChildAt(i + 1).setVisibility(trio ? 8 : 0);
                }
            } else walk(c, trio);
        }
    }

    // ----------------------------------------------------------------- painting

    /** Colours and text for one circle: its own style first, then the shared settings. */
    private static final class Look {
        final int tint, rim, rimEnd, text, soft, finish, shadow;
        final float opacity, rimOpacity, scale;
        final CircleOptions own;

        Look(State s, int type, CircleOptions o) {
            int role = FreeLayout.styleRole(type);
            own = o;
            tint = o == null ? s.circleTint(role) : o.tint;
            rim = o == null ? s.circleRim(role) : o.rim;
            rimEnd = o == null ? 0 : o.rimEnd;
            int op = o == null ? s.circleOpacity(role) : o.opacity;
            opacity = op <= 58 ? op / 58f * .88f : .88f + (op - 58) / 42f * .12f;   // near solid at the default 58%
            rimOpacity = Math.min(1f, (o == null ? s.circleRimOpacity(role) : o.rimOpacity) / 65f);
            text = o == null ? s.textColor : o.text(s.textColor);
            soft = GaugePalette.mix(text, 0xFF50565E, .46f) | 0xFF000000;
            scale = (o == null ? s.textScale : o.scale(s.textScale)) / 100f;
            finish = o == null ? s.glassEffect : o.finish(s.glassEffect);
            shadow = o == null ? 0 : o.shadow;
        }

        int[] gauge(State s, boolean utility, int level) {
            boolean warn = s.ringWarnings && !utility;
            int[] c = s.colors(warn, level);
            return own == null ? c : own.gauge(c, warn, level);
        }
    }

    static void paint(Context c, Canvas k, DialGeometry g, State s, boolean time, boolean toggle) {
        Paint p = new Paint(3 | 64 | 128);               // linear + subpixel text: even letter spacing at small sizes
        Typeface f = font(c, 1);
        FreeLayout.Resolved clock = null;
        for (FreeLayout.Resolved n : g.custom) if (n.type == 11) clock = n;
        for (FreeLayout.Resolved n : g.custom) {
            if (n == clock) continue;
            k.save();
            if (clock != null) {                            // glass in front: keep other dials from showing through it
                Path front = new Path();
                front.addCircle(clock.x, clock.y, clock.r * .97f, Path.Direction.CW);
                k.clipOutPath(front);
            }
            if (n.type == 12) left(k, p, f, n, s);
            else if (n.type == 13) right(k, p, f, g, n, s);
            else extra(k, p, f, n, s, s.extraPage(n.type));
            k.restore();
        }
        if (clock != null) clock(c, k, p, f, g, clock, s, time, toggle && !s.tabletopRendering);
    }

    private static float rim(State s, float base) { return Math.min(.13f, base * s.outlineWidth / 12f); }

    /** Darker foot across the lower part of a side dial, where its shortcut sits. */
    private static void foot(Canvas k, Paint p, float x, float y, float r, float rim, Look o) {
        float in = r * (1 - rim), a = (float) Math.toDegrees(Math.asin(.53f * r / in));
        fill(p, mul(0x30000000, o.opacity));
        k.drawArc(new RectF(x - in, y - in, x + in, y + in), a, 180 - 2 * a, false, p);
    }

    private static void left(Canvas k, Paint p, Typeface f, FreeLayout.Resolved n, State s) {
        float x = n.x, y = n.y, r = n.r, w = rim(s, .075f);
        Look o = new Look(s, n.type, n.style);
        dial(k, p, x, y, r, w, s, o, 0f);
        foot(k, p, x, y, r, w, o);
        int text = s.stale ? o.soft : o.text;
        float fs = r * .175f * o.scale;
        if (s.showHiLo && s.weatherDetail == 0) {
            boolean none = s.high == 999 || s.low == 999;
            text(k, p, f, none ? "—°" : s.temperature(s.high), x - .53f * r, y - .135f * r, fs, text, r * .5f);
            text(k, p, f, none ? "—°" : s.temperature(s.low), x - .53f * r, y + .175f * r, fs, text, r * .5f);
            triangle(k, p, x - .14f * r, y - .145f * r, r * .075f, -1, text);
            triangle(k, p, x - .14f * r, y + .165f * r, r * .075f, 1, text);
        } else if (s.showHiLo) {
            String[] t = split(s.weatherDetailText());
            float cx = x - .42f * r, fit = r * .84f;
            if (t[0].isEmpty()) text(k, p, f, t[1], cx, y, fs, text, fit);
            else {
                text(k, p, f, t[0], cx, y - .17f * r, fs * .72f, o.soft, fit);
                text(k, p, f, t[1], cx, y + .09f * r, fs * 1.2f, text, fit);
            }
            if (!t[2].isEmpty()) text(k, p, f, t[2], cx, y + .33f * r, fs * .66f, o.soft, fit);
        }
        pin(k, p, x - .10f * r, y + .765f * r, r * .10f, o.soft);
    }

    /** "Humidity 70%" becomes a label, a value and an optional note. */
    static String[] split(String t) {
        int cut = -1;
        for (int i = 1; i < t.length() && cut < 0; i++) {
            char c = t.charAt(i);
            boolean minus = c == '-' && i + 1 < t.length() && Character.isDigit(t.charAt(i + 1));
            if (t.charAt(i - 1) == ' ' && (Character.isDigit(c) || c == '—' || minus)) cut = i;
        }
        if (Character.isDigit(t.isEmpty() ? ' ' : t.charAt(0))) {             // "12 min ago"
            return new String[]{"Updated", t, ""};
        }
        if (cut < 0) {                                                         // "Forecast unavailable"
            int gap = t.lastIndexOf(' ');
            return gap < 0 ? new String[]{"", t, ""} : new String[]{t.substring(0, gap), t.substring(gap + 1), ""};
        }
        String value = t.substring(cut), note = "";
        int more = value.indexOf(" · ");
        if (more > 0) {
            note = value.substring(more + 3);
            value = value.substring(0, more);
        } else if ((more = value.indexOf(" (")) > 0) {
            note = value.substring(more + 2).replace(")", "");
            value = value.substring(0, more);
        }
        return new String[]{t.substring(0, cut).trim(), value, note};
    }

    private static void right(Canvas k, Paint p, Typeface f, DialGeometry g, FreeLayout.Resolved n, State s) {
        float x = n.x, y = n.y, r = n.r, w = rim(s, .075f);
        Look o = new Look(s, n.type, n.style);
        dial(k, p, x, y, r, w, s, o, 0f);
        foot(k, p, x, y, r, w, o);
        float fs = r * .175f * o.scale, bx = x + .37f * r;
        BatterySources.Page page = s.selectedBattery();
        String note = note(s, page);
        float up = note.isEmpty() ? 0f : -.055f * r;
        if (page.phone()) battery(k, p, bx, y - .11f * r + up, r * .11f, page.level, s.charging, o.text, o);
        else text(k, p, f, page.name, bx, y - .10f * r + up, fs * .72f, o.soft, r * .78f);
        text(k, p, f, page.text(), bx, y + .185f * r + up, fs, o.text, r * .80f);
        if (!note.isEmpty()) text(k, p, f, note, bx, y + .375f * r, fs * .66f, o.soft, r * .72f);
        if (s.multipleBatteries()) {
            arrows(k, p, g, r * .045f, o.soft);
            text(k, p, f, (s.batteryPageIndex + 1) + "/" + s.batteryPages.size(), bx, navY(g), fs * .6f, o.soft, r * .4f);
        }
        palette(k, p, x + .12f * r, y + .765f * r, r * .095f, o.soft);
    }

    private static String note(State s, BatterySources.Page page) {
        if (page.phone()) {
            String t = s.showBatteryLabel ? s.batteryDetailText() : "";
            return t.equals("Battery") ? "" : t;
        }
        return page.detail.isEmpty() && page.level < 0 && !page.utility ? "Unavailable" : page.detail;
    }

    private static void arrows(Canvas k, Paint p, DialGeometry g, float u, int color) {
        stroke(p, color, Math.max(1f, u * .5f));
        for (int d = -1; d <= 1; d += 2) {
            float x = navX(g, d), y = navY(g);
            Path q = new Path();
            q.moveTo(x - d * u * .6f, y - u);
            q.lineTo(x + d * u * .6f, y);
            q.lineTo(x - d * u * .6f, y + u);
            k.drawPath(q, p);
        }
    }

    private static void extra(Canvas k, Paint p, Typeface f, FreeLayout.Resolved n, State s, BatterySources.Page page) {
        float x = n.x, y = n.y, r = n.r, w = rim(s, .075f);
        Look o = new Look(s, n.type, n.style);
        dial(k, p, x, y, r, w, s, o, 0f);
        if (page.level >= 0) ring(k, p, x, y, r * (1 - w - .035f), r * .05f * s.gaugeWidth / 14f, page.level,
                o.gauge(s, page.utility, page.level), -90f, 360f);
        String note = page.detail;
        if (note.isEmpty()) note = page.phone() ? note(s, page) : page.accessory() && !page.available() ? "Unavailable" : "";
        if (note.equals(page.name)) note = "";
        float up = note.isEmpty() ? .08f * r : 0f;
        text(k, p, f, page.name, x, y - .42f * r + up, r * .185f * o.scale, o.soft, r * 1.30f);
        text(k, p, f, page.text(), x, y - .02f * r + up, r * .40f * o.scale, o.text, r * 1.46f);
        if (!note.isEmpty()) text(k, p, f, note, x, y + .39f * r, r * .175f * o.scale, o.soft, r * 1.30f);
    }

    private static void clock(Context c, Canvas k, Paint p, Typeface f, DialGeometry g, FreeLayout.Resolved n,
                              State s, boolean time, boolean toggle) {
        float x = n.x, y = n.y, r = n.r, rim = rim(s, .062f);
        Look o = new Look(s, n.type, n.style);
        dial(k, p, x, y, r, rim, s, o, .17f);
        tab(k, p, x, y, r);
        int level = s.displayedBattery();
        ring(k, p, x, y, r * (1 - rim - .018f), r * .034f * s.gaugeWidth / 14f, level,
                o.gauge(s, s.selectedBattery().utility, level), 110f, 320f);

        int soft = o.soft;
        if (s.temp != 999) weather(k, p, x, y - .635f * r, r * .15f, s.weatherCode, s.isDay, s.stale ? alpha(soft, .55f) : soft);
        String place = s.showZip ? place(c, s) : "";
        String now = s.temp == 999 ? (place.isEmpty() ? s.condition() : "—°") : s.temperature(s.temp);
        String line = s.stale && s.temp != 999 ? now + "  ·  " + DialDetails.age(s.updated, System.currentTimeMillis())
                : place.isEmpty() ? now : place + "  |  " + now;
        text(k, p, f, line, x, y - .375f * r, r * .108f * o.scale, soft, r * 1.35f);
        if (time) {
            boolean h24 = s.clockFormat == 2 || (s.clockFormat == 0 && DateFormat.is24HourFormat(c));
            Date d = new Date();
            int size = Math.round(o.scale * 100);
            text(k, p, font(c, clockFont(g, s)), DateFormat.format(h24 ? "HH:mm" : "h:mm", d).toString(), x,
                    timeTop(g) + timeHeight(g) / 2f, timeSize(g, size), o.text, r * 1.6f);
            if (s.showDate) date(k, p, f, d, x, dateTop(g) + dateHeight(g) / 2f, dateSize(g, size), soft);
        }
        if (g.trio == 2) {
            BatterySources.Page page = s.selectedBattery();
            text(k, p, f, (page.phone() ? "" : page.name + "  ") + page.text(), x, navY(g), r * .088f, soft, r * .74f);
            if (s.multipleBatteries()) arrows(k, p, g, r * .034f, soft);
        } else if (!s.calendarLine.isEmpty()) {
            text(k, p, f, s.calendarLine, x, y + .655f * r, r * .066f, soft, r * .95f);
        }
        if (toggle) {
            float u = r * .052f;
            stroke(p, 0xFF96999B, Math.max(1.2f, r * .017f));
            k.drawLine(x - u, toggleY(g), x + u, toggleY(g), p);
            if (g.trio == 2) k.drawLine(x, toggleY(g) - u, x, toggleY(g) + u, p);
        }
    }

    /** Track plus filled part, solid or as a gradient that spans the filled part. */
    private static void ring(Canvas k, Paint p, float x, float y, float q, float w, int level, int[] c, float from, float sweep) {
        RectF box = new RectF(x - q, y - q, x + q, y + q);
        stroke(p, 0xFF77797A, w);
        p.setStrokeCap(Paint.Cap.BUTT);
        k.drawArc(box, from, sweep, false, p);
        if (level <= 0) return;
        float part = sweep * Math.min(100, level) / 100f, end = Math.min(1f, part / 360f);
        p.setColor(c[1] | 0xFF000000);
        if (c[0] != c[1] || c[1] != c[2]) {
            SweepGradient fade = new SweepGradient(x, y, new int[]{c[0], c[1], c[2], c[2]},
                    new float[]{0f, end / 2f, Math.min(.999f, end), 1f});
            Matrix turn = new Matrix();
            turn.setRotate(from, x, y);
            fade.setLocalMatrix(turn);
            p.setShader(fade);
        }
        k.drawArc(box, from, part, false, p);
        p.setShader(null);
    }

    private static void date(Canvas k, Paint p, Typeface f, Date d, float x, float y, float size, int color) {
        String a = DateFormat.format("EEE", d).toString().toUpperCase(Locale.getDefault());
        String b = DateFormat.format("d", d).toString();
        String e = DateFormat.format("MMM", d).toString().toUpperCase(Locale.getDefault());
        fill(p, color);
        p.setTypeface(f);
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(size);
        float wa = p.measureText(a), we = p.measureText(e), gap = size * .8f;
        p.setTextSize(size * 1.6f);
        float wb = p.measureText(b), base = y + size * .55f, l = x - (wa + wb + we + 2 * gap) / 2f;
        k.drawText(b, l + wa + gap, base, p);
        p.setTextSize(size);
        k.drawText(a, l, base, p);
        k.drawText(e, l + wa + wb + 2 * gap, base, p);
    }

    /** Rim, face, inner shadow and the chosen glass finish. */
    private static void dial(Canvas k, Paint p, float x, float y, float r, float rimShare, State s, Look l, float depth) {
        float o = l.opacity, rim = r * rimShare, in = r - rim;
        int base = l.tint, edge = l.own == null && l.rim == WidgetStyle.OUTLINE_COLOR ? RIM : l.rim;
        float top = l.finish == 1 ? .30f : l.finish == 2 ? .75f : .55f, mid = l.finish == 1 ? .15f : .35f;
        fill(p, -1);
        p.setShader(new LinearGradient(x, y - in, x, y + in,
                new int[]{alpha(GaugePalette.mix(base, 0xFF4C525C, Math.max(.1f, top - depth * 2)), o),
                        alpha(GaugePalette.mix(base, 0xFF2E3136, mid + depth * 3), o),
                        alpha(GaugePalette.mix(base, 0xFF4A4D51, top), o)},
                new float[]{0f, .55f, 1f}, Shader.TileMode.CLAMP));
        k.drawCircle(x, y, in + rim * .2f, p);
        p.setShader(null);
        if (l.finish != 1 || l.shadow > 0) {
            int dark = Math.round(0x55 + (0xD0 - 0x55) * l.shadow / 100f) << 24;
            p.setShader(new RadialGradient(x, y, in, new int[]{0, 0, mul(dark, o)},
                    new float[]{0f, l.shadow > 0 ? .74f : .86f, 1f}, Shader.TileMode.CLAMP));
            k.drawCircle(x, y, in, p);
        }
        if (l.finish == 2) {                               // crystal: light caught along the upper edge
            float h = in * .965f;
            stroke(p, mul(0x70FFFFFF, o), Math.max(.8f, r * .014f));
            k.drawArc(new RectF(x - h, y - h, x + h, y + h), 205f, 95f, false, p);
        }
        stroke(p, alpha(edge, l.rimOpacity), rim);
        if (l.rimEnd != 0) p.setShader(new LinearGradient(x - r, y - r, x + r, y + r,
                new int[]{alpha(edge, l.rimOpacity), alpha(l.rimEnd, l.rimOpacity)}, null, Shader.TileMode.CLAMP));
        k.drawCircle(x, y, r - rim / 2f, p);
        p.setShader(null);
    }

    /** Raised tab at the foot of the clock: a small disc cut off by the dial's edge. */
    private static void tab(Canvas k, Paint p, float x, float y, float r) {
        Path disc = new Path(), bump = new Path();
        disc.addCircle(x, y, r, Path.Direction.CW);
        bump.addCircle(x, y + 1.125f * r, .395f * r, Path.Direction.CW);
        bump.op(disc, Path.Op.INTERSECT);
        fill(p, -1);
        p.setShader(new LinearGradient(x, y + .72f * r, x, y + r, new int[]{0xFF505354, 0xFF424546}, null,
                Shader.TileMode.CLAMP));
        k.drawPath(bump, p);
        p.setShader(null);
        stroke(p, 0x30000000, Math.max(.8f, r * .010f));
        k.drawPath(bump, p);
    }

    // -------------------------------------------------------------------- icons

    private static void triangle(Canvas k, Paint p, float x, float y, float u, int dir, int color) {
        fill(p, color);
        Path q = new Path();
        q.moveTo(x - u, y - dir * u * .5f);
        q.lineTo(x + u, y - dir * u * .5f);
        q.lineTo(x, y + dir * u * .5f);
        q.close();
        k.drawPath(q, p);
    }

    private static void battery(Canvas k, Paint p, float x, float y, float u, int level, boolean charging,
                                int color, Look o) {
        fill(p, alpha(color, .38f));
        k.drawRoundRect(x - u * .38f, y - u * .98f, x + u * .38f, y - u * .60f, u * .1f, u * .1f, p);
        k.drawRoundRect(x - u * .72f, y - u * .72f, x + u * .72f, y + u, u * .14f, u * .14f, p);
        float top = y + u - 1.72f * u * Math.max(0, Math.min(100, level)) / 100f;
        fill(p, color);
        if (level > 0) k.drawRoundRect(x - u * .72f, top, x + u * .72f, y + u, u * .14f, u * .14f, p);
        if (!charging) return;
        fill(p, GaugePalette.mix(o.tint, 0xFF000000, .35f));
        Path q = new Path();
        q.moveTo(x + u * .16f, y - u * .52f);
        q.lineTo(x - u * .40f, y + u * .26f);
        q.lineTo(x - u * .04f, y + u * .26f);
        q.lineTo(x - u * .16f, y + u * .84f);
        q.lineTo(x + u * .40f, y + u * .04f);
        q.lineTo(x + u * .04f, y + u * .04f);
        q.close();
        k.drawPath(q, p);
    }

    private static void pin(Canvas k, Paint p, float x, float y, float u, int color) {
        Path q = new Path(), hole = new Path(), point = new Path();
        q.addCircle(x, y - u * .28f, u * .68f, Path.Direction.CW);
        point.moveTo(x - u * .62f, y);
        point.lineTo(x + u * .62f, y);
        point.lineTo(x, y + u);
        point.close();
        hole.addCircle(x, y - u * .28f, u * .27f, Path.Direction.CW);
        q.op(point, Path.Op.UNION);
        q.op(hole, Path.Op.DIFFERENCE);
        fill(p, color);
        k.drawPath(q, p);
    }

    private static void palette(Canvas k, Paint p, float x, float y, float u, int color) {
        Path q = new Path(), cut = new Path();
        q.addCircle(x, y, u, Path.Direction.CW);
        cut.addCircle(x + u * .62f, y + u * .72f, u * .46f, Path.Direction.CW);
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(168 + i * 52);
            cut.addCircle(x + (float) Math.cos(a) * u * .56f, y + (float) Math.sin(a) * u * .56f, u * .17f,
                    Path.Direction.CW);
        }
        q.op(cut, Path.Op.DIFFERENCE);
        fill(p, color);
        k.drawPath(q, p);
    }

    private static Path cloud(float x, float y, float u) {
        Path q = new Path(), a = new Path();
        q.addCircle(x - u * .52f, y + u * .16f, u * .36f, Path.Direction.CW);
        a.addCircle(x - u * .02f, y - u * .14f, u * .50f, Path.Direction.CW);
        q.op(a, Path.Op.UNION);
        a = new Path();
        a.addCircle(x + u * .55f, y + u * .14f, u * .38f, Path.Direction.CW);
        q.op(a, Path.Op.UNION);
        a = new Path();
        a.addRect(x - u * .52f, y, x + u * .55f, y + u * .52f, Path.Direction.CW);
        q.op(a, Path.Op.UNION);
        return q;
    }

    private static void sun(Canvas k, Paint p, float x, float y, float u) {
        k.drawCircle(x, y, u * .5f, p);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            float cs = (float) Math.cos(a), sn = (float) Math.sin(a);
            k.drawLine(x + cs * u * .78f, y + sn * u * .78f, x + cs * u, y + sn * u, p);
        }
    }

    private static Path moon(float x, float y, float u) {
        Path q = new Path(), a = new Path();
        q.addCircle(x, y, u * .72f, Path.Direction.CW);
        a.addCircle(x + u * .42f, y - u * .26f, u * .62f, Path.Direction.CW);
        q.op(a, Path.Op.DIFFERENCE);
        return q;
    }

    /** Line icons for WMO weather codes. */
    static void weather(Canvas k, Paint p, float x, float y, float u, int code, boolean day, int color) {
        stroke(p, color, Math.max(1f, u * .085f));
        if (code == 0) {
            if (day) sun(k, p, x, y, u * .85f); else k.drawPath(moon(x, y, u), p);
            return;
        }
        if (code == 1 || code == 2 || code == 3) {
            // second shape peeks out from behind the cloud, with the hidden part removed
            float cx = x - u * .16f, cy = y + u * .14f;
            Path front = cloud(cx, cy, u * .92f);
            k.save();
            k.clipOutPath(front);
            if (code == 3) k.drawPath(cloud(x + u * .42f, y - u * .26f, u * .72f), p);
            else if (day) sun(k, p, x + u * .42f, y - u * .34f, u * .66f);
            else k.drawPath(moon(x + u * .46f, y - u * .34f, u * .74f), p);
            k.restore();
            k.drawPath(front, p);
            return;
        }
        boolean fog = code == 45 || code == 48, storm = code >= 95;
        boolean snow = (code >= 71 && code <= 77) || code == 85 || code == 86;
        float cy = y - u * .22f;
        k.drawPath(cloud(x, cy, u * .95f), p);
        float t = cy + u * .72f;
        if (fog) {
            k.drawLine(x - u * .7f, t, x + u * .7f, t, p);
            k.drawLine(x - u * .45f, t + u * .24f, x + u * .45f, t + u * .24f, p);
        } else if (storm) {
            Path q = new Path();
            q.moveTo(x + u * .10f, t - u * .04f);
            q.lineTo(x - u * .16f, t + u * .22f);
            q.lineTo(x + u * .12f, t + u * .22f);
            q.lineTo(x - u * .12f, t + u * .48f);
            k.drawPath(q, p);
        } else if (code >= 51) {
            for (int i = -1; i <= 1; i++) {
                float dx = x + i * u * .40f;
                if (snow) {
                    fill(p, color);
                    k.drawCircle(dx, t + u * (i == 0 ? .30f : .12f), u * .085f, p);
                } else k.drawLine(dx + u * .06f, t, dx - u * .08f, t + u * .32f, p);
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    /** City name; falls back to looking up the ZIP once, then to the ZIP itself. */
    private static String place(Context c, State s) {
        if (!s.city.isEmpty()) return s.city;
        if (s.zip.isEmpty()) return "";
        final String zip = s.zip, key = "trio_city_" + zip;
        String known = State.prefs(c).getString(key, "");
        if (!known.isEmpty()) return known;
        final Context app = c.getApplicationContext() == null ? c : c.getApplicationContext();
        synchronized (Trio.class) {
            if (!zip.equals(lookingUp) && Geocoder.isPresent()) {
                lookingUp = zip;
                new Thread(new Runnable() {
                    @Override public void run() {
                        try {
                            List<Address> hit = new Geocoder(app, Locale.US).getFromLocationName(zip + ", USA", 1);
                            String name = hit == null || hit.isEmpty() ? null : hit.get(0).getLocality();
                            if (name != null && !name.isEmpty()) {
                                State.prefs(app).edit().putString(key, name).apply();
                                OrbitWidget.updateAll(app);
                            }
                        } catch (Exception e) {
                            // offline: the ZIP stays on the dial
                        }
                    }
                }, "trio-city").start();
            }
        }
        return zip;
    }

    private static Typeface font(Context c, int weight) {
        if (FACES[weight] == null) {
            try {
                FACES[weight] = c.getResources().getFont(FONTS[weight]);
            } catch (Exception e) {
                FACES[weight] = Typeface.create(weight == 0 ? "sans-serif-light" : "sans-serif", weight == 2 ? 1 : 0);
            }
        }
        return FACES[weight];
    }

    private static void text(Canvas k, Paint p, Typeface f, String t, float x, float y, float size, int color, float max) {
        fill(p, color);
        p.setTypeface(f);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(size);
        float w = p.measureText(t);
        if (w > max) p.setTextSize(size * max / w);
        Paint.FontMetrics m = p.getFontMetrics();
        k.drawText(t, x, y - (m.ascent + m.descent) / 2f, p);
    }

    private static int alpha(int color, float a) { return (color & 0xFFFFFF) | (Math.round(255 * a) << 24); }
    private static int mul(int color, float a) { return (color & 0xFFFFFF) | (Math.round((color >>> 24) * a) << 24); }

    private static void fill(Paint p, int color) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
    }

    private static void stroke(Paint p, int color, float w) {
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(w);
        p.setColor(color);
    }
}
