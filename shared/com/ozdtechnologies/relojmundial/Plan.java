package com.ozdtechnologies.relojmundial;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * How the widget lays out for a size W x H in dp. The same numbers are used by the Android layouts
 * (16 from the edges, 8 between plates, words 12 inside them or 8 when small) and by the desktop preview.
 */
public final class Plan {
    public static final int FLAT = 0, STACK = 1, ROWS = 2;
    public static final float EDGE = 16, GAP = 8, NAME = 15, META = 13, BOX_START = 10, BOX_END = 6, BOX_V = 4, LINE = 1.32f, UTC = 11, UTC_GAP = 4;

    /** Width of serif text of size dp (already scaled by the font scale), bold or not. */
    public interface Measure { float width(String s, float size, boolean bold); }

    public int kind; public float W, H, fs, cellW, cellH, padH, padV, T, nameSize, side, timeW, boxW, boxH;
    public boolean is12, fits = true, utcShown = true, utcBelow, code, dateShown, dateBeside, note, bar; public int notes; public String widest;
    public String[] labels = new String[3], utc = new String[3]; public float[] labelW = new float[3]; public float utcW;
    public Sun.City[] cities;

    public float line(float size) { return size * fs * LINE; }
    public float inner() { return cellW - 2 * padH; }
    public float textCol() { return inner() - side; }

    public static String pattern(boolean is12) { return is12 ? "h:mm a" : "HH:mm"; }

    /** The widest time of the day in this language, so that the box round it never changes size. */
    public static String widest(Measure m, boolean is12, Locale locale) {
        SimpleDateFormat f = new SimpleDateFormat(pattern(is12), locale); f.setTimeZone(TimeZone.getTimeZone("UTC"));
        Calendar k = Calendar.getInstance(TimeZone.getTimeZone("UTC")); String best = "00:00"; float bw = -1;
        for (int h = 0; h < 24; h++) for (int mi : new int[]{0, 8, 48}) {
            k.set(2026, 0, 1, h, mi, 0); String s = f.format(k.getTime()); float w = m.width(s, 10, true);
            if (w > bw) { bw = w; best = s; }
        }
        return best;
    }

    public static Plan make(float W, float H, float fs, Measure m, boolean is12, Locale locale, Sun.City[] cities, long now) {
        Plan p = new Plan(); p.W = W; p.H = H; p.fs = fs; p.is12 = is12; p.widest = widest(m, is12, locale); p.cities = cities;
        for (int i = 0; i < 3; i++) { p.utc[i] = Cities.utc(cities[i], now); p.utcW = Math.max(p.utcW, m.width(p.utc[i], UTC * fs, false)); }
        if (H < 160) p.flat(m); else if (!p.stack(m)) p.rows(m);
        // Where a time with a.m. or p.m. has too little room, the widget keeps 24 hours.
        if (!p.fits && is12) return make(W, H, fs, m, false, locale, cities, now);
        return p;
    }

    float tw(Measure m, float size) { return m.width(widest, size * fs, true); }
    float nw(Measure m, String s, float size) { return m.width(s, size * fs, false); }
    float namesW(Measure m, float size, boolean codes) { float w = 0; for (Sun.City c : cities) w = Math.max(w, nw(m, codes ? c.code : c.name, size)); return w; }
    void box(Measure m, float size) { T = size; timeW = tw(m, size); boxW = timeW + BOX_START + BOX_END; boxH = line(size) + 2 * BOX_V; }
    void labels(Measure m) { for (int i = 0; i < 3; i++) { labels[i] = code ? cities[i].code : cities[i].name; labelW[i] = nw(m, labels[i], nameSize); } }

    void flat(Measure m) {
        kind = FLAT; padH = 8; padV = 4; cellW = (W - 2 * EDGE - 2 * GAP) / 3; cellH = H - 2 * EDGE; nameSize = NAME;
        float room = inner(), u = utcW + UTC_GAP; code = namesW(m, NAME, false) + u > room;
        // The UTC beside the name, or under the time where the name leaves no room.
        utcBelow = namesW(m, NAME, code) + u > room; if (utcBelow) code = namesW(m, NAME, false) > room;
        for (float s : new float[]{32, 26, 22, 20, 18, 17, 15}) {
            box(m, s);
            fits = boxW <= room && line(NAME) + 2 + boxH + (utcBelow ? line(UTC) : 0) <= cellH - 2 * padV;
            if (fits) break;
        }
        labels(m);
    }

    boolean stack(Measure m) {
        kind = STACK; padH = 12; padV = 8; cellW = W - 2 * EDGE; cellH = (H - 2 * EDGE - 2 * GAP) / 3; nameSize = NAME;
        side = cellW >= 260 ? (cellW >= 308 ? 88 : 60) : 0;
        float cw = textCol(), ch = cellH - 2 * padV; boolean ok = false;
        for (float s : new float[]{32, 26, 22, 20}) { box(m, s); if (boxW + UTC_GAP + utcW <= cw && line(NAME) + 2 + boxH <= ch) { ok = true; break; } }
        if (!ok || namesW(m, NAME, false) > cw) return false;
        code = false; labels(m); dateShown = true;
        float dateW = m.width("mié. 30", META * fs, false) * 1.05f;
        dateBeside = namesW(m, NAME, false) + 10 + dateW <= cw;
        float rest = ch - (line(NAME) + 2 + boxH), noteH = line(META) + 2, barH = 20;
        if (!dateBeside) { if (rest < line(META)) dateShown = false; else rest -= line(META); }
        String one = "Ocaso 10:00 p. m.", two = "Alba 10:00 a. m. · Ocaso 10:00 p. m.";
        note = rest >= noteH && nw(m, one, META) * 1.04f <= cw;
        notes = note && nw(m, two, META) * 1.04f <= cw && cellW >= 300 ? 2 : 1;
        if (note) rest -= noteH;
        bar = rest >= barH;
        return true;
    }

    void rows(Measure m) {
        kind = ROWS; padH = W < 200 ? 8 : 12; padV = 4;
        if ((H - 2 * EDGE - 2 * GAP) / 3 < 48) padV = 2; cellW = W - 2 * EDGE; cellH = (H - 2 * EDGE - 2 * GAP) / 3; nameSize = NAME; side = 0;
        float room = inner(); boolean found = false;
        for (float s : new float[]{26, 22, 20, 17, 15}) {
            box(m, s);
            if (boxH > cellH - 2 * padV) continue;
            for (boolean c : new boolean[]{false, true}) { if (namesW(m, NAME, c) + 8 + utcW + UTC_GAP + 6 + boxW <= room) { code = c; found = true; utcBelow = false; break; } }
            // Else the UTC under the name.
            if (!found) for (boolean c : new boolean[]{false, true}) {
                if (namesW(m, NAME, c) + 8 + Math.max(0, utcW - namesW(m, NAME, c)) + boxW <= room && line(NAME) + line(UTC) <= cellH - 2 * padV) { code = c; found = true; utcBelow = true; break; }
            }
            if (found) break;
        }
        if (!found && !is12) {
            // Without the UTC: the time first, the UTC only where it still fits.
            for (float s : new float[]{22, 20, 17, 15}) { box(m, s); if (boxH <= cellH - 2 * padV && namesW(m, NAME, true) + 8 + boxW <= room) { code = true; found = true; utcShown = false; break; } }
        }
        if (!found) { box(m, 15); code = true; fits = false; utcShown = false; }
        labels(m);
        dateShown = !utcBelow && line(NAME) + line(META) + 2 <= cellH - 2 * padV;
        dateBeside = false;
    }

    /** The room that the words leave for a picture on the plate of city i. */
    public Art.Zone zone(int i) {
        if (kind == STACK) return side > 0 ? new Art.Zone(Art.Zone.SIDE, cellW - side - 4, cellW, cellH) : null;
        if (kind == FLAT) { float x0 = padH + labelW[i] + 5 + (utcShown && !utcBelow ? utcW + UTC_GAP : 0); return cellW - x0 < 18 ? null : new Art.Zone(Art.Zone.CORNER, x0, cellW, padV + line(NAME)); }
        float x0 = padH + Math.max(labelW[i], utcShown && utcBelow ? utcW : 0) + 10, x1 = cellW - padH - boxW - 6 - (utcShown && !utcBelow ? utcW + UTC_GAP + 6 : 0);
        return x1 - x0 < 24 ? null : new Art.Zone(Art.Zone.CREST, x0, x1, dateShown ? cellH * 0.54f : cellH * 0.8f);
    }

    /** The lozenges between plates: {x, y, size}. */
    public float[][] seams() {
        if (kind == FLAT) return new float[][]{{EDGE + cellW + GAP / 2, H / 2, 2.4f}, {EDGE + 2 * cellW + 1.5f * GAP, H / 2, 2.4f}};
        return new float[][]{{W / 2, EDGE + cellH + GAP / 2, 2.6f}, {W / 2, EDGE + 2 * cellH + 1.5f * GAP, 2.6f}};
    }

    /** The next sunrise and sunset, sunrise first; one or two. */
    public static String sunNote(long now, Sun.City c, int count, boolean is12, Locale locale) {
        SimpleDateFormat f = new SimpleDateFormat(pattern(is12), locale); f.setTimeZone(TimeZone.getTimeZone(c.zone));
        String[] out = new String[count]; int n = 0; long s = now;
        for (int i = 0; i < count; i++) {
            s = Sun.nextFlip(s, c); if (s < 0) break;
            out[n++] = (Sun.isDay(s - 1000, c) ? "Ocaso " : "Alba ") + f.format(new java.util.Date(s)); s += 1000;
        }
        if (n == 2 && out[0].startsWith("Ocaso")) { String t = out[0]; out[0] = out[1]; out[1] = t; }
        return n == 0 ? "" : n == 1 ? out[0] : out[0] + " · " + out[1];
    }
}
