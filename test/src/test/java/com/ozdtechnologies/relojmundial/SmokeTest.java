package com.ozdtechnologies.relojmundial;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RemoteViews;
import org.robolectric.RuntimeEnvironment;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.FileOutputStream;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "es-rCO-w392dp-h850dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SmokeTest {
    @Test public void renders() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        float d = ctx.getResources().getDisplayMetrics().density;
        int[][] sizes = {{340, 330}, {340, 180}, {340, 110}, {170, 170}, {400, 400}};
        for (int[] s : sizes) {
            Bundle o = new Bundle(); o.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, s[0]); o.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, s[1]);
            RemoteViews rv = WorldClockWidget.build(ctx, o);
            FrameLayout host = new FrameLayout(ctx);
            View v = rv.apply(ctx, host);
            int w = Math.round(s[0] * d), h = Math.round(s[1] * d);
            v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
            v.layout(0, 0, w, h);
            Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); v.draw(new Canvas(b));
            try (FileOutputStream f = new FileOutputStream("../build/robo_" + s[0] + "x" + s[1] + ".png")) { b.compress(Bitmap.CompressFormat.PNG, 100, f); }
            System.out.println("OK " + s[0] + "x" + s[1]);
            android.widget.TextView dr = (android.widget.TextView) v.findViewById(R.id.dateR0), db = (android.widget.TextView) v.findViewById(R.id.dateB0);
            System.out.println("  dateR vis=" + dr.getVisibility() + " w=" + dr.getWidth() + " text=[" + dr.getText() + "]  dateB vis=" + db.getVisibility() + " text=[" + db.getText() + "]");
        }
        WorldClockWidget.schedule(ctx);
        System.out.println("schedule OK");
    }
}
