package com.ozdtechnologies.relojmundial;

import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

/** Replays the shared drawings on an Android canvas. */
final class AndroidG implements Gfx.G {
    private final Canvas c;
    AndroidG(Canvas c) { this.c = c; }

    static Path path(Gfx.P p) {
        Path s = new Path();
        for (float[] o : p.ops) switch ((int) o[0]) {
            case Gfx.P.MOVE: s.moveTo(o[1], o[2]); break;
            case Gfx.P.LINE: s.lineTo(o[1], o[2]); break;
            case Gfx.P.QUAD: s.quadTo(o[1], o[2], o[3], o[4]); break;
            case Gfx.P.CUBIC: s.cubicTo(o[1], o[2], o[3], o[4], o[5], o[6]); break;
            case Gfx.P.CLOSE: s.close(); break;
            case Gfx.P.OVAL: s.addOval(new RectF(o[1], o[2], o[3], o[4]), Path.Direction.CW); break;
        }
        return s;
    }

    static Paint paint(Gfx.Ink i) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (i.colors == null) p.setColor(i.color);
        else if (i.x0 == i.x1 && i.y0 == i.y1) p.setColor(i.colors[0]);
        else p.setShader(new LinearGradient(i.x0, i.y0, i.x1, i.y1, i.colors, null, Shader.TileMode.CLAMP));
        return p;
    }

    public void fill(Gfx.P p, Gfx.Ink ink) { Paint q = paint(ink); q.setStyle(Paint.Style.FILL); c.drawPath(path(p), q); }

    public void stroke(Gfx.P p, Gfx.Ink ink, float width, boolean round, float[] dash) {
        Paint q = paint(ink); q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(width);
        q.setStrokeCap(round ? Paint.Cap.ROUND : Paint.Cap.BUTT); q.setStrokeJoin(Paint.Join.ROUND);
        if (dash != null) q.setPathEffect(new DashPathEffect(dash, 0));
        c.drawPath(path(p), q);
    }

    public void save() { c.save(); }
    public void clipRound(float x, float y, float w, float h, float r) { Path p = new Path(); p.addRoundRect(new RectF(x, y, x + w, y + h), r, r, Path.Direction.CW); c.clipPath(p); }
    public void restore() { c.restore(); }
}
