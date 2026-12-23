package com.ozdtechnologies.relojmundial;

import com.ozdtechnologies.relojmundial.Gfx.G;
import com.ozdtechnologies.relojmundial.Gfx.Ink;
import com.ozdtechnologies.relojmundial.Gfx.P;

import static com.ozdtechnologies.relojmundial.Gfx.fade;
import static com.ozdtechnologies.relojmundial.Gfx.rgb;

/**
 * The pictures of the widget, in dp: a black book with an interlaced band in emerald foil; each city a plate in
 * flat anime tones (by day a hill with an old tree on stone-grey paper, by night a black pine forest under the moon);
 * a slim emerald and black snake round Madrid's time; the city's daylight as a bar.
 */
public final class Art {
    private Art() {}

    public static final int COVER = rgb(0x0B100D), FOIL_FLAT = rgb(0x22B863);
    public static final int DAY_INK = rgb(0x07140D), DAY_SOFT = rgb(0x14301F), NIGHT_INK = rgb(0xF1F3EC), NIGHT_SOFT = rgb(0xC9DDD0);
    static final int[] FOIL = {rgb(0x0F7A41), rgb(0x2FE085), rgb(0x0E6A39), rgb(0x1DB863), rgb(0x2FE085), rgb(0x0F7A41)};
    static final int[] SNAKE = {rgb(0x0F7A41), rgb(0x25C46C), rgb(0x0E6A39), rgb(0x1DB863), rgb(0x0F7A41)};
    static final int[] LEAF = {rgb(0x0A4A2A), rgb(0x14904E), rgb(0x4FDB8E)};

    /** Where the words leave room for a picture: kind SIDE, CORNER or CREST, from x0 to x1, down to y1. */
    public static final class Zone {
        public static final int SIDE = 0, CORNER = 1, CREST = 2;
        public final int kind; public final float x0, x1, y1;
        public Zone(int kind, float x0, float x1, float y1) { this.kind = kind; this.x0 = x0; this.x1 = x1; this.y1 = y1; }
    }

    // ---- small helpers
    static final class Dice { long s; Dice(long seed) { s = seed; } double next() { s = (s * 16807) % 2147483647L; return s / 2147483647.0; } }
    static P all(float w, float h) { return new P().rect(0, 0, w, h); }
    static void disc(G d, int color, double x, double y, double r) { d.fill(new P().oval(x - r, y - r, x + r, y + r), Ink.of(color)); }
    static void puffs(G d, int color, double[][] list) {
        P p = new P();
        for (double[] o : list) { double q = o.length > 3 ? o[3] : o[2]; p.oval(o[0] - o[2], o[1] - q, o[0] + o[2], o[1] + q); }
        d.fill(p, Ink.of(color));
    }
    public static P roundRect(double x, double y, double w, double h, double r) {
        double c = r * 0.4477;
        return new P().moveTo(x + r, y).lineTo(x + w - r, y).cubicTo(x + w - c, y, x + w, y + c, x + w, y + r)
            .lineTo(x + w, y + h - r).cubicTo(x + w, y + h - c, x + w - c, y + h, x + w - r, y + h)
            .lineTo(x + r, y + h).cubicTo(x + c, y + h, x, y + h - c, x, y + h - r)
            .lineTo(x, y + r).cubicTo(x, y + c, x + c, y, x + r, y).close();
    }

    /** A line of hills or, with sharp, of peaks, from edge to edge. */
    static P ridge(float w, float h, double y, double amp, long seed, boolean sharp) {
        Dice r = new Dice(seed); int n = 5; P p = new P().moveTo(0, h).lineTo(0, y); double last = y;
        for (int i = 1; i <= n; i++) {
            double x = w * i / (double) n, to = y - amp * (i % 2 == 1 ? 0.55 + r.next() * 0.45 : r.next() * 0.35);
            if (sharp) p.lineTo(x - w / (double) n * r.next() * 0.4, to);
            else p.cubicTo(x - w / (double) n * 0.6, last, x - w / (double) n * 0.4, to, x, to);
            last = to;
        }
        return p.lineTo(w, last).lineTo(w, h).close();
    }

    static final double[][] PINE = {{0, 1}, {0.5, 0.64}, {0.26, 0.66}, {0.78, 0.32}, {0.44, 0.35}, {1, 0}}, FAR = {{0, 1}, {0.6, 0.45}, {0.36, 0.48}, {1, 0}};
    static void pine(P p, double x, double base, double high, double[][] form) {
        double q = high * 0.25;
        for (int i = 0; i < form.length; i++) { double px = Math.round(x + form[i][0] * q), py = Math.round(base - form[i][1] * high); if (i == 0) p.moveTo(px, py); else p.lineTo(px, py); }
        for (int i = form.length - 1; i > 0; i--) p.lineTo(Math.round(x - form[i - 1][0] * q), Math.round(base - form[i - 1][1] * high));
        p.close();
    }
    static P pines(float w, double base, double high, long seed, double step) {
        Dice r = new Dice(seed); int n = (int) Math.min(11, Math.ceil(w / step)); P p = new P();
        for (int i = 0; i <= n; i++) pine(p, w * (i + r.next() * 0.5 - 0.25) / n, base, high * (0.65 + r.next() * 0.35), FAR);
        return p;
    }

    static void crown(G d, double x, double y, double s, double[][] list) {
        double[] rx = {1, 0.84, 0.46}, ry = {0.9, 0.7, 0.32};
        for (int k = 0; k < 3; k++) {
            int n = Math.min(list.length, k == 2 ? 4 : 9); double[][] o = new double[n][];
            for (int i = 0; i < n; i++) { double[] v = list[i]; o[i] = new double[]{x + (v[0] - k * 2.5) * s, y - (v[1] + k * 3.5) * s, v[2] * rx[k] * s, v[2] * ry[k] * s}; }
            puffs(d, LEAF[k], o);
        }
    }

    /** An old tree bent by the wind, high dp from its foot. */
    static void tree(G d, double x, double y, double high) {
        double s = high / 100; int bark = rgb(0x23261F);
        P trunk = new P().moveTo(x - 10 * s, y + 2 * s)
            .cubicTo(x - 4 * s, y - 14 * s, x - 11 * s, y - 28 * s, x - 3 * s, y - 46 * s)
            .cubicTo(x + 2 * s, y - 56 * s, x + 10 * s, y - 62 * s, x + 18 * s, y - 76 * s)
            .lineTo(x + 24 * s, y - 74 * s)
            .cubicTo(x + 18 * s, y - 60 * s, x + 11 * s, y - 50 * s, x + 9 * s, y - 40 * s)
            .cubicTo(x + 7 * s, y - 26 * s, x + 7 * s, y - 12 * s, x + 13 * s, y + 2 * s).close();
        d.fill(trunk, Ink.of(bark));
        P bough = new P().moveTo(x - 5 * s, y - 34 * s).cubicTo(x - 12 * s, y - 46 * s, x - 20 * s, y - 50 * s, x - 26 * s, y - 62 * s)
            .lineTo(x - 21 * s, y - 64 * s).cubicTo(x - 15 * s, y - 56 * s, x - 6 * s, y - 52 * s, x, y - 46 * s).close();
        d.fill(bough, Ink.of(bark));
        crown(d, x, y, s, new double[][]{{-24, 66, 17}, {0, 80, 21}, {24, 80, 18}, {40, 68, 13}, {-8, 66, 15}, {14, 66, 16}});
    }

    static void birds(G d, double x, double y, double s) {
        double[][] list = {{0, 0, 1}, {11, 6, 0.7}};
        for (double[] v : list) {
            double a = v[0], b = v[1], k = v[2];
            P p = new P().moveTo(x + (a - 5 * k) * s, y + (b - 2 * k) * s).quadTo(x + (a - 1.5 * k) * s, y + (b - 3 * k) * s, x + a * s, y + b * s)
                .quadTo(x + (a + 1.5 * k) * s, y + (b - 3 * k) * s, x + (a + 5 * k) * s, y + (b - 2 * k) * s);
            d.stroke(p, Ink.of(rgb(0x14301F)), 1.4f, true, null);
        }
    }

    /** The plate's picture, w x h, with the room z that the words leave (or null). */
    static void scene(G d, Sun.City c, boolean day, boolean low, float w, float h, Zone z) {
        float zw = z != null ? z.x1 - z.x0 : 0; Dice r = new Dice(c.seed);
        if (day) {
            d.fill(all(w, h), Ink.lin(0, 0, 0, h, low ? new int[]{rgb(0xD3D2C4), rgb(0xF6E2B0)} : new int[]{rgb(0xC9CDC8), rgb(0xECEBE3)}));
            double b = h * 0.6, u = Math.min(h * 0.2, 26); double[] ks = {0.04, 0.15, 0.27, 0.39, 0.52, 0.64, 0.77, 0.89, 0.99};
            double[][] bank = new double[ks.length][], top = new double[ks.length][];
            for (int i = 0; i < ks.length; i++) { double s = 0.75 + r.next() * 0.55; bank[i] = new double[]{w * ks[i], b - u * r.next() * 0.5, Math.max(u, w / 12.0) * s, u * s}; }
            for (int i = 0; i < ks.length; i++) { double[] v = bank[i]; top[i] = new double[]{v[0] - v[2] * 0.1, v[1] - v[3] * 0.16, v[2] * 0.86, v[3] * 0.84}; }
            puffs(d, rgb(0xD6D9D3), bank); puffs(d, rgb(0xF8F8F2), top);
            d.fill(ridge(w, h, h * 0.66, h * 0.2 * c.peak, c.seed + 5, c.peak > 1), Ink.of(rgb(0xAFC6B6)));
            d.fill(ridge(w, h, h * 0.82, h * 0.16, c.seed + 9, false), Ink.of(rgb(0x7CC79A)));
            d.fill(all(w, h), Ink.of(fade(low ? 0xE6E0C6 : 0xDADDD6, 0.55)));
            if (z == null) return;
            if (z.kind == Zone.SIDE) {
                double q = Math.min(zw * 0.13, h * 0.1), x = z.x0 + zw * 0.2, y = h * 0.2;
                disc(d, fade(0xFFF8D2, 0.55), x, y, q * 1.6); disc(d, rgb(0xFFD968), x, y, q);
                double[] knollK = {0, 3, h * 0.13}; int[] knollC = {rgb(0x4FDB8E), rgb(0x168F4D), rgb(0x0D6636)};
                for (int i = 0; i < 3; i++) d.fill(new P().moveTo(z.x0 - 14, h).quadTo(z.x0 + zw * 0.35, h * 0.72 + knollK[i], w, h * 0.76 + knollK[i]).lineTo(w, h).close(), Ink.of(knollC[i]));
                double high = Math.min((zw - 8) / 0.94, h * 0.76);
                tree(d, w - 5 - high * 0.53, h * 0.82, high); birds(d, w - 5 - high * 0.92, h * 0.82 - high * 0.34, 1);
            } else {
                double q = Math.min(8, z.y1 * 0.26); boolean lone = zw < 40;
                if (z.kind == Zone.CORNER) { if (!lone) crown(d, w, 0, Math.min(1, zw / 58.0), new double[][]{{-2, -4, 19}, {-19, 1, 13}, {-4, -20, 12}, {-31, 3, 8}}); }
                else if (!lone) {
                    double x = z.x0 + zw * 0.64, wide = Math.max(zw, 70);
                    d.fill(new P().moveTo(x - wide, h).cubicTo(x - wide * 0.4, h, x - wide * 0.3, z.y1 - 2, x, z.y1 - 2).cubicTo(x + wide * 0.3, z.y1 - 2, x + wide * 0.4, h, x + wide, h).close(), Ink.of(rgb(0x94D2AC)));
                    tree(d, x, z.y1, Math.min((z.y1 - 4) / 1.08, zw * 0.8));
                }
                double x = z.kind == Zone.CORNER ? (lone ? w - 15 : z.x0 + q + 2) : z.x0 + (lone ? zw / 2 : q + 3), y = Math.max(q + 5, z.y1 * 0.42);
                disc(d, fade(0xFFF8D2, 0.6), x, y, q * 1.5); disc(d, rgb(0xFFD968), x, y, q);
            }
            return;
        }
        d.fill(all(w, h), Ink.lin(0, 0, 0, h, rgb(0x06100B), rgb(0x11512F)));
        d.fill(pines(w, h, h * 0.68, c.seed + 3, 20), Ink.of(rgb(0x0F4528)));
        d.fill(pines(w, h * 0.9, h * 0.42, c.seed + 8, 24), Ink.of(rgb(0x082415)));
        d.fill(new P().rect(0, h * 0.84, w, h * 0.16), Ink.of(rgb(0x082415)));
        d.fill(all(w, h), Ink.of(fade(0x07190F, 0.35)));
        if (z == null) return;
        boolean side = z.kind == Zone.SIDE;
        double q = side ? Math.min(zw * 0.22, h * 0.17) : Math.min(11, Math.min(z.y1 * 0.34, zw * 0.32));
        double x = side ? z.x0 + zw * 0.42 : z.kind == Zone.CORNER ? w - Math.max(q + 5, zw < 30 ? 0 : zw * 0.36) : z.x0 + zw * 0.5;
        double y = side ? h * 0.28 : Math.max(q + 5, z.y1 * 0.5);
        disc(d, fade(0x4FDB8E, 0.16), x, y, q * 1.75); disc(d, fade(0x4FDB8E, 0.24), x, y, q * 1.35); disc(d, rgb(0xEDEFE7), x, y, q);
        puffs(d, rgb(0xC3C9C0), new double[][]{{x - q * 0.3, y - q * 0.2, q * 0.2}, {x + q * 0.35, y + q * 0.3, q * 0.26}, {x + q * 0.2, y - q * 0.5, q * 0.12}});
        if (zw > 34) {
            double[][] st = {{0.06, 0.2, 1}, {0.16, 0.62, 0.8}, {0.8, 0.14, 1}, {0.93, 0.6, 0.9}, {0.72, 0.8, 0.7}}; double[][] o = new double[st.length][];
            for (int i = 0; i < st.length; i++) o[i] = new double[]{z.x0 + zw * st[i][0], (side ? h * 0.5 : z.y1) * st[i][1], st[i][2]};
            puffs(d, rgb(0xF6F3DD), o);
        }
        if (!side) return;
        P near = new P(); double[][] ps = {{0.1, 0.26}, {0.26, 0.42}, {0.5, 0.36}, {0.72, 0.56}, {0.95, 0.82}};
        for (double[] v : ps) pine(near, z.x0 + zw * v[0], h, h * v[1], PINE);
        d.fill(near, Ink.of(rgb(0x020604)));
        double[][] flies = {{0.1, 0.62}, {0.36, 0.6}, {0.56, 0.74}, {0.3, 0.84}};
        for (double[] v : flies) { disc(d, fade(0x4FDB8E, 0.3), z.x0 + zw * v[0], h * v[1], 3.6); disc(d, rgb(0xC8FFDF), z.x0 + zw * v[0], h * v[1], 1.3); }
    }

    /** A plate: the city's picture inside rounded corners and a frame of foil. */
    public static void plate(G d, Sun.City c, boolean day, boolean low, float w, float h, Zone z) {
        d.save();
        d.clipRound(0, 0, w, h, 12);
        d.fill(all(w, h), Ink.of(day ? rgb(0xDADDD6) : rgb(0x082415)));
        scene(d, c, day, low, w, h, z);
        d.restore();
        d.stroke(roundRect(0.75, 0.75, w - 1.5, h - 1.5, 11.25), Ink.of(FOIL_FLAT), 1.5f, false, null);
    }

    // ---- the cover
    static void plait(G d, float x0, float x1, float y, Ink brush) {
        int n = 2 * Math.min(14, Math.max(3, Math.round((x1 - x0) / 27f))); float s = (x1 - x0) / n; P over = new P();
        for (int k = 0; k < 2; k++) {
            P p = new P().moveTo(Math.round(x0), y);
            for (int i = 0; i < n; i++) p.quadTo(Math.round(x0 + (i + 0.5f) * s), y + (i % 2 == k ? -7 : 7), Math.round(x0 + (i + 1) * s), y);
            d.stroke(p, brush, 2.2f, false, null);
        }
        for (int i = 1; i < n; i++) { float X = Math.round(x0 + i * s); over.moveTo(X - 2.5, y + (i % 2 == 1 ? -2.5 : 2.5)).lineTo(X + 2.5, y + (i % 2 == 1 ? 2.5 : -2.5)); }
        d.stroke(over, Ink.of(COVER), 5f, false, null);
        d.stroke(over, brush, 2.2f, true, null);
    }

    /** The black cover with its foil: a plait along the head and the foot, lines down the sides, a lozenge between plates. seams: {x, y, q}. */
    public static void cover(G d, float W, float H, float[][] seams) {
        d.fill(all(W, H), Ink.of(COVER));
        float a = 8.5f, r = 24; Ink brush = Ink.lin(0, 0, W, H, FOIL);
        for (int side = 0; side < 2; side++) {
            float s = side == 0 ? 1 : -1, o = side == 0 ? 0 : W;
            d.stroke(new P().moveTo(o + s * r, a).quadTo(o + s * a, a, o + s * a, r).lineTo(o + s * a, H - r).quadTo(o + s * a, H - a, o + s * r, H - a), brush, 2.2f, false, null);
        }
        plait(d, r, W - r, a, brush); plait(d, r, W - r, H - a, brush);
        P lz = new P();
        for (float[] m : seams) lz.moveTo(m[0], m[1] - m[2]).lineTo(m[0] + m[2] * 1.5, m[1]).lineTo(m[0], m[1] + m[2]).lineTo(m[0] - m[2] * 1.5, m[1]).close();
        d.fill(lz, Ink.of(FOIL_FLAT));
    }

    /** A slim snake in emerald and black lying round a time of size sp in a box w x h, from xl to xr: its head and tail meet under the time. */
    public static void serpent(G d, float w, float h, float xl, float xr, float size) {
        double b = 1.2 + size * 0.062, m = b * 0.8 + 1.2, yt = m, yb = h - m, r = Math.min((yb - yt) / 2, 13), k = r * 1.33, hx = xr - r, L = b * 3;
        double tip = hx - L - b * 2.2 - 5, x0 = xl + r, join = Math.max(tip - 14, x0 + 1);
        P body = new P().moveTo(join, yb);
        wave(body, join, x0, yb);
        body.cubicTo(x0 - k, yb, x0 - k, yt, x0, yt);
        wave(body, x0, hx, yt);
        body.cubicTo(hx + k, yt, hx + k, yb, hx, yb);
        Ink brush = Ink.lin(0, 0, w, h, SNAKE); int black = rgb(0x020604); double half = (join + tip) / 2;
        P tail = new P().moveTo(join, yb - b / 2).quadTo(half, yb - b * 0.5, tip, yb + b * 0.25).quadTo(half, yb + b * 0.6, join, yb + b / 2).close();
        d.stroke(tail, Ink.of(black), 1.4f, true, null); d.stroke(body, Ink.of(black), (float) (b + 1.4), true, null);
        d.fill(tail, brush); d.stroke(body, brush, (float) b, true, null);
        // Black scales along the back: round dots.
        d.stroke(body, Ink.of(rgb(0x04130B)), (float) (b * 0.52), true, new float[]{0.1f, (float) (b * 1.25)});
        // The head, L long and pointing back along the body, with its tongue and eye.
        d.stroke(new P().moveTo(hx - L, yb).lineTo(hx - 1.32 * L, yb).lineTo(hx - 1.46 * L, yb - 0.18 * b).moveTo(hx - 1.32 * L, yb).lineTo(hx - 1.46 * L, yb + 0.18 * b), Ink.of(rgb(0x8FE8B8)), 0.5f, true, null);
        P head = new P().moveTo(hx + 0.15 * L, yb - 0.5 * b).cubicTo(hx - 0.2 * L, yb - 0.95 * b, hx - 0.62 * L, yb - b, hx - 0.96 * L, yb - 0.42 * b)
            .quadTo(hx - 1.08 * L, yb, hx - 0.96 * L, yb + 0.42 * b).cubicTo(hx - 0.62 * L, yb + b, hx - 0.2 * L, yb + 0.95 * b, hx + 0.15 * L, yb + 0.5 * b).close();
        d.stroke(head, Ink.of(black), 1.4f, true, null); d.fill(head, Ink.of(rgb(0x1FBF68)));
        disc(d, black, hx - L * 0.6, yb - b * 0.32, Math.max(0.6, b * 0.2));
    }
    static void wave(P p, double a, double z, double y) {
        int n = (int) Math.max(1, Math.round(Math.abs(z - a) / 17));
        for (int i = 0; i < n; i++) p.quadTo(a + (z - a) * (i + 0.5) / n, y + (i % 2 == 1 ? -1.6 : 1.6), a + (z - a) * (i + 1) / n, y);
    }

    /** The city's day from midnight to midnight as a bar 12 high and a mark at now: daylight is the lighter run. */
    public static void strip(G d, float w, float[][] runs, float now, boolean day) {
        d.fill(roundRect(0, 3, w, 6, 3), Ink.of(day ? rgb(0x123D25) : fade(0xF1F3EC, 0.26)));
        for (float[] run : runs) { float a = run[0] * w, len = Math.max(6, (run[1] - run[0]) * w); d.fill(roundRect(a, 3, len, 6, 3), Ink.of(day ? rgb(0x3DDB8A) : rgb(0x2FCB78))); }
        float x = Math.min(Math.max(now * w, 6), w - 6);
        disc(d, day ? rgb(0xD3DDD5) : rgb(0x0A2818), x, 6, 6); disc(d, day ? DAY_INK : NIGHT_INK, x, 6, 4);
    }
}
