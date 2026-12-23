package com.ozdtechnologies.relojmundial;

import java.util.ArrayList;
import java.util.List;

/** Drawing primitives shared by the Android widget and the desktop preview. Units are dp. */
public final class Gfx {
    private Gfx() {}

    /** A path recorded as operations, replayed by each platform. */
    public static final class P {
        public static final int MOVE = 0, LINE = 1, QUAD = 2, CUBIC = 3, CLOSE = 4, OVAL = 5;
        public final List<float[]> ops = new ArrayList<>();
        public P moveTo(double x, double y) { ops.add(new float[]{MOVE, (float) x, (float) y}); return this; }
        public P lineTo(double x, double y) { ops.add(new float[]{LINE, (float) x, (float) y}); return this; }
        public P quadTo(double x1, double y1, double x, double y) { ops.add(new float[]{QUAD, (float) x1, (float) y1, (float) x, (float) y}); return this; }
        public P cubicTo(double x1, double y1, double x2, double y2, double x, double y) { ops.add(new float[]{CUBIC, (float) x1, (float) y1, (float) x2, (float) y2, (float) x, (float) y}); return this; }
        public P close() { ops.add(new float[]{CLOSE}); return this; }
        public P oval(double l, double t, double r, double b) { ops.add(new float[]{OVAL, (float) l, (float) t, (float) r, (float) b}); return this; }
        public P rect(double x, double y, double w, double h) { return moveTo(x, y).lineTo(x + w, y).lineTo(x + w, y + h).lineTo(x, y + h).close(); }
    }

    /** A flat color or a linear gradient with evenly spaced stops. */
    public static final class Ink {
        public final int color; public final int[] colors; public final float x0, y0, x1, y1;
        private Ink(int color, int[] colors, float x0, float y0, float x1, float y1) { this.color = color; this.colors = colors; this.x0 = x0; this.y0 = y0; this.x1 = x1; this.y1 = y1; }
        public static Ink of(int argb) { return new Ink(argb, null, 0, 0, 0, 0); }
        public static Ink lin(double x0, double y0, double x1, double y1, int... colors) { return new Ink(0, colors, (float) x0, (float) y0, (float) x1, (float) y1); }
    }

    public interface G {
        void fill(P p, Ink ink);
        /** cap: true for round. dash: on/off lengths or null. */
        void stroke(P p, Ink ink, float width, boolean round, float[] dash);
        void save();
        void clipRound(float x, float y, float w, float h, float r);
        void restore();
    }

    public static int rgb(int hex) { return 0xFF000000 | hex; }
    public static int fade(int hex, double a) { return ((int) Math.round(a * 255) << 24) | (hex & 0xFFFFFF); }
}
