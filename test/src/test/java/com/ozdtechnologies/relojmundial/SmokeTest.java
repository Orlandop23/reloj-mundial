package com.ozdtechnologies.relojmundial;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RemoteViews;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.FileOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Inflates and draws the widget in several sizes and with other cities, and opens the city list. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "es-rCO-w392dp-h850dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SmokeTest {
    static void save(Bitmap b, String name) throws Exception { try (FileOutputStream f = new FileOutputStream("../build/robo_" + name + ".png")) { b.compress(Bitmap.CompressFormat.PNG, 100, f); } }

    static View render(Context ctx, int id, int w, int h) throws Exception {
        float d = ctx.getResources().getDisplayMetrics().density;
        Bundle o = new Bundle(); o.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, w); o.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, h);
        RemoteViews rv = WorldClockWidget.build(ctx, id, o);
        View v = rv.apply(ctx, new FrameLayout(ctx));
        int pw = Math.round(w * d), ph = Math.round(h * d);
        v.measure(View.MeasureSpec.makeMeasureSpec(pw, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(ph, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, pw, ph);
        Bitmap b = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888); v.draw(new Canvas(b));
        save(b, id + "_" + w + "x" + h);
        return v;
    }

    @Test public void widget() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        assertEquals(49, Cities.ALL.length);
        assertEquals("Anchorage", Cities.ALL[0].name); assertEquals("Yakarta", Cities.ALL[48].name);
        assertEquals("Bogotá", Cities.search("bogota").get(0).name);
        int[][] sizes = {{340, 330}, {340, 180}, {340, 110}, {170, 170}, {400, 400}};
        for (int[] s : sizes) { render(ctx, 1, s[0], s[1]); System.out.println("OK 1 " + s[0] + "x" + s[1]); }
        // Other cities in widget 2: a half-hour zone and long names.
        WorldClockWidget.prefs(ctx).edit().putString(WorldClockWidget.key(2, 0), "CPT").putString(WorldClockWidget.key(2, 1), "THR").putString(WorldClockWidget.key(2, 2), "MEX").commit();
        for (int[] s : sizes) {
            View v = render(ctx, 2, s[0], s[1]);
            TextView name = (TextView) v.findViewById(R.id.name1), utc = (TextView) v.findViewById(R.id.utc1);
            System.out.println("OK 2 " + s[0] + "x" + s[1] + " name1=" + name.getText() + " utc1=" + utc.getText() + " vis=" + utc.getVisibility());
        }
        WorldClockWidget.schedule(ctx);
    }

    @Test public void picker() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        Intent i = new Intent(ctx, PickerActivity.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 7).putExtra(PickerActivity.SLOT, 1);
        Activity a = Robolectric.buildActivity(PickerActivity.class, i).setup().get();
        View root = a.getWindow().getDecorView();
        int w = 392 * 2, h = 850 * 2;
        root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)); root.layout(0, 0, w, h);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b); c.drawColor(0xFF6F8F7A); root.draw(c);
        save(b, "picker");
        assertTrue(a.findViewById(android.R.id.content) != null);
        // Choosing a city stores it for that plate.
        WorldClockWidget.choose(ctx, 7, 1, "TYO");
        assertEquals("TYO", WorldClockWidget.cities(ctx, 7)[1].code);
        System.out.println("picker OK");
    }
}
