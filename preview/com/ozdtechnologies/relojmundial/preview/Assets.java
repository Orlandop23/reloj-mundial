package com.ozdtechnologies.relojmundial.preview;

import com.ozdtechnologies.relojmundial.Art;
import com.ozdtechnologies.relojmundial.Gfx;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

/** The launcher icon and the picker preview. */
public final class Assets {
    public static void main(String[] a) throws Exception {
        long now = Long.parseLong(a[2]);
        ImageIO.write(Preview.render(340, 330, now, true, 1.5f), "png", new File(a[0]));
        int S = 192; BufferedImage img = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB); Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.scale(S / 48.0, S / 48.0);
        Preview.AwtG d = new Preview.AwtG(g);
        g.setClip(new RoundRectangle2D.Float(0, 0, 48, 48, 22, 22));
        d.fill(new Gfx.P().rect(0, 0, 48, 48), Gfx.Ink.of(Art.COVER));
        Gfx.Ink foil = Gfx.Ink.lin(0, 0, 48, 48, 0xFF0F7A41, 0xFF2FE085, 0xFF0E6A39, 0xFF1DB863, 0xFF2FE085);
        d.stroke(new Gfx.P().oval(7, 7, 41, 41), foil, 2.4f, false, null);
        for (int i = 0; i < 12; i++) { double t = i * Math.PI / 6, r1 = 14.2, r2 = i % 3 == 0 ? 11.4 : 12.6;
            d.stroke(new Gfx.P().moveTo(24 + r1 * Math.sin(t), 24 - r1 * Math.cos(t)).lineTo(24 + r2 * Math.sin(t), 24 - r2 * Math.cos(t)), Gfx.Ink.of(0xFF22B863), 1.2f, true, null); }
        d.fill(new Gfx.P().oval(28, 13, 36, 21), Gfx.Ink.of(0xFFEDEFE7));
        d.fill(new Gfx.P().oval(30.5, 12, 38.5, 20), Gfx.Ink.of(Art.COVER));
        d.stroke(new Gfx.P().moveTo(24, 24).lineTo(24, 14.5), Gfx.Ink.of(0xFFF1F3EC), 2.2f, true, null);
        d.stroke(new Gfx.P().moveTo(24, 24).lineTo(31, 28), Gfx.Ink.of(0xFFF1F3EC), 2.2f, true, null);
        d.fill(new Gfx.P().oval(22, 22, 26, 26), Gfx.Ink.of(0xFF2FE085));
        g.dispose(); ImageIO.write(img, "png", new File(a[1]));
    }
}
