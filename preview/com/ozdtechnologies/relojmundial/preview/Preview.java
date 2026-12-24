package com.ozdtechnologies.relojmundial.preview;

import com.ozdtechnologies.relojmundial.Art;
import com.ozdtechnologies.relojmundial.Gfx;
import com.ozdtechnologies.relojmundial.Plan;
import com.ozdtechnologies.relojmundial.Sun;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.Locale;
import java.util.TimeZone;

/** Draws the widget on the desktop as the phone would, to check the design and make the store pictures. */
public final class Preview {
    static final String SERIF = "DejaVu Serif";

    public static final class AwtG implements Gfx.G {
        final Graphics2D g; final Deque<Shape> clips = new ArrayDeque<>();
        public AwtG(Graphics2D g) { this.g = g; }
        static Path2D path(Gfx.P p) {
            Path2D.Float s = new Path2D.Float();
            for (float[] o : p.ops) switch ((int) o[0]) {
                case Gfx.P.MOVE: s.moveTo(o[1], o[2]); break;
                case Gfx.P.LINE: s.lineTo(o[1], o[2]); break;
                case Gfx.P.QUAD: s.quadTo(o[1], o[2], o[3], o[4]); break;
                case Gfx.P.CUBIC: s.curveTo(o[1], o[2], o[3], o[4], o[5], o[6]); break;
                case Gfx.P.CLOSE: s.closePath(); break;
                case Gfx.P.OVAL: s.append(new java.awt.geom.Ellipse2D.Float(o[1], o[2], o[3] - o[1], o[4] - o[2]), false); break;
            }
            return s;
        }
        Paint paint(Gfx.Ink i) {
            if (i.colors == null) return new Color(i.color, true);
            float[] f = new float[i.colors.length]; Color[] c = new Color[i.colors.length];
            for (int k = 0; k < f.length; k++) { f[k] = k / (float) (f.length - 1); c[k] = new Color(i.colors[k], true); }
            if (i.x0 == i.x1 && i.y0 == i.y1) return c[0];
            return new LinearGradientPaint(i.x0, i.y0, i.x1, i.y1, f, c);
        }
        public void fill(Gfx.P p, Gfx.Ink ink) { g.setPaint(paint(ink)); g.fill(path(p)); }
        public void stroke(Gfx.P p, Gfx.Ink ink, float w, boolean round, float[] dash) {
            g.setPaint(paint(ink));
            g.setStroke(new BasicStroke(w, round ? BasicStroke.CAP_ROUND : BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10, dash, 0));
            g.draw(path(p));
        }
        public void save() { clips.push(g.getClip() == null ? new Rectangle(-99999, -99999, 199999, 199999) : g.getClip()); }
        public void clipRound(float x, float y, float w, float h, float r) { g.clip(new RoundRectangle2D.Float(x, y, w, h, 2 * r, 2 * r)); }
        public void restore() { g.setClip(clips.pop()); }
    }

    static Font font(float size, boolean bold) { return new Font(SERIF, bold ? Font.BOLD : Font.PLAIN, 10).deriveFont(size); }

    static final Graphics2D MEASURE = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
    static final Plan.Measure M = (s, size, bold) -> MEASURE.getFontMetrics(font(size, bold)).stringWidth(s) + 0f;

    static void text(Graphics2D g, String s, float x, float top, float size, boolean bold, int color) {
        g.setFont(font(size, bold)); g.setColor(new Color(color, true));
        FontMetrics fm = g.getFontMetrics(); float lh = size * Plan.LINE; g.drawString(s, x, top + (lh - fm.getHeight()) / 2 + fm.getAscent());
    }

    public static BufferedImage render(float W, float H, long now, boolean is12, float scale) { return render(W, H, now, is12, scale, new String[]{"BOG", "MAD", "MEL"}); }
    public static BufferedImage render(float W, float H, long now, boolean is12, float scale, String[] codes) {
        Sun.City[] cs = new Sun.City[3]; for (int i = 0; i < 3; i++) cs[i] = com.ozdtechnologies.relojmundial.Cities.byCode(codes[i]);
        Locale es = new Locale("es", "CO"); Plan p = Plan.make(W, H, 1, M, is12, es, cs, now); is12 = p.is12;
        BufferedImage img = new BufferedImage(Math.round(W * scale), Math.round(H * scale), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(scale, scale);
        AwtG d = new AwtG(g);
        g.setClip(new RoundRectangle2D.Float(0, 0, W, H, 32, 32));
        Art.cover(d, W, H, p.seams());
        for (int i = 0; i < 3; i++) {
            Sun.City c = cs[i]; final int slot = i; double alt = Sun.alt(now, c.lat, c.lon); boolean day = alt > -0.833, low = alt < 9;
            float x = p.kind == Plan.FLAT ? Plan.EDGE + i * (p.cellW + Plan.GAP) : Plan.EDGE, y = p.kind == Plan.FLAT ? Plan.EDGE : Plan.EDGE + i * (p.cellH + Plan.GAP);
            java.awt.geom.AffineTransform t0 = g.getTransform(); Shape c0 = g.getClip();
            g.translate(x, y);
            Art.plate(d, c, day, low, p.cellW, p.cellH, p.zone(i));
            int ink = day ? Art.DAY_INK : Art.NIGHT_INK, soft = day ? Art.DAY_SOFT : Art.NIGHT_SOFT;
            SimpleDateFormat tf = new SimpleDateFormat(Plan.pattern(is12), es), df = new SimpleDateFormat("EEE d", es);
            tf.setTimeZone(TimeZone.getTimeZone(c.zone)); df.setTimeZone(TimeZone.getTimeZone(c.zone));
            String time = tf.format(new Date(now)), date = df.format(new Date(now));
            float lineN = p.line(Plan.NAME), lineM = p.line(Plan.META);
            if (p.kind == Plan.STACK) {
                float h = lineN + 2 + p.boxH + (p.dateShown && !p.dateBeside ? lineM : 0) + (p.note ? lineM + 2 : 0) + (p.bar ? 20 : 0);
                float top = (p.cellH - h) / 2, x0 = p.padH, cw = p.textCol();
                text(g, p.labels[i], x0, top, Plan.NAME, false, soft);
                if (p.dateShown && p.dateBeside) { g.setFont(font(Plan.META, false)); text(g, date, x0 + cw - g.getFontMetrics().stringWidth(date), top + (lineN - lineM) / 2, Plan.META, false, soft); }
                top += lineN + 2;
                box(d, g, slot, p, x0 - Plan.BOX_START, top, time, ink); if (p.utcShown) text(g, p.utc[i], x0 - Plan.BOX_START + p.boxW + Plan.UTC_GAP, top + p.boxH - 9 - Plan.UTC * Plan.LINE, Plan.UTC, false, (soft & 0xFFFFFF) | 0xC0000000);
                top += p.boxH;
                if (p.dateShown && !p.dateBeside) { text(g, date, x0, top, Plan.META, false, soft); top += lineM; }
                if (p.note) { text(g, Plan.sunNote(now, c, p.notes, is12, es), x0, top + 2, Plan.META, false, soft); top += lineM + 2; }
                if (p.bar) { g.translate(x0, top + 8); Art.strip(d, cw, Sun.dayRuns(now, c), Sun.nowFraction(now, c), day); g.translate(-x0, -(top + 8)); }
            } else if (p.kind == Plan.FLAT) {
                float h = lineN + 2 + p.boxH, top = (p.cellH - h) / 2;
                text(g, p.labels[i], p.padH, top, Plan.NAME, false, soft);
                box(d, g, slot, p, p.padH - Plan.BOX_START, top + lineN + 2, time, ink); if (p.utcShown) { g.setFont(font(Plan.UTC, false)); text(g, p.utc[i], p.cellW - p.padH - g.getFontMetrics().stringWidth(p.utc[i]), top + (lineN - Plan.UTC * Plan.LINE) / 2, Plan.UTC, false, (soft & 0xFFFFFF) | 0xC0000000); }
            } else {
                float h = lineN + (p.dateShown ? lineM : 0), top = (p.cellH - h) / 2;
                text(g, p.labels[i], p.padH, top, Plan.NAME, false, soft);
                if (p.dateShown) text(g, date, p.padH, top + lineN, Plan.META, false, soft);
                box(d, g, slot, p, p.cellW - p.padH - p.boxW, (p.cellH - p.boxH) / 2, time, ink); if (p.utcShown) text(g, p.utc[i], p.cellW - p.padH - p.boxW - Plan.UTC_GAP - p.utcW, (p.cellH + p.boxH) / 2 - 9 - Plan.UTC * Plan.LINE, Plan.UTC, false, (soft & 0xFFFFFF) | 0xC0000000);
            }
            g.setTransform(t0); g.setClip(c0);
        }
        g.dispose();
        return img;
    }

    /** The time in its box, and the snake round it for Madrid. */
    static void box(AwtG d, Graphics2D g, int slot, Plan p, float x, float y, String time, int ink) {
        if (slot == 1) { g.translate(x, y); Art.serpent(d, p.boxW, p.boxH, 2, p.boxW - 1, p.T); g.translate(-x, -y); }
        text(g, time, x + Plan.BOX_START, y + Plan.BOX_V, p.T, true, ink);
    }

    public static void main(String[] a) throws Exception {
        File out = new File(a[0]); out.mkdirs();
        long now = a.length > 1 ? Long.parseLong(a[1]) : System.currentTimeMillis();
        float[][] sizes = {{340, 330}, {340, 250}, {340, 180}, {340, 110}, {170, 170}, {250, 250}, {400, 400}};
        for (float[] s : sizes) for (boolean is12 : new boolean[]{true, false}) {
            BufferedImage img = render(s[0], s[1], now, is12, 3);
            ImageIO.write(img, "png", new File(out, String.format("w%.0fx%.0f_%s.png", s[0], s[1], is12 ? "12h" : "24h")));
            Plan p = Plan.make(s[0], s[1], 1, M, is12, new Locale("es", "CO"), new Sun.City[]{com.ozdtechnologies.relojmundial.Cities.byCode("BOG"), com.ozdtechnologies.relojmundial.Cities.byCode("MAD"), com.ozdtechnologies.relojmundial.Cities.byCode("MEL")}, now);
            System.out.printf("%sx%s %s kind=%d T=%.0f side=%.0f note=%b/%d bar=%b date=%b/%b code=%b widest=%s%n", s[0], s[1], is12, p.kind, p.T, p.side, p.note, p.notes, p.bar, p.dateShown, p.dateBeside, p.code, p.widest);
        }
    }
}
