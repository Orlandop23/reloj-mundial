package com.ozdtechnologies.relojmundial;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** A single page: what the widget is and how to put it on the home screen. */
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        int pad = WorldClockWidget.px(this, 24);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setPadding(pad, pad, pad, pad); col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(text("Reloj Mundial", 28, true, Art.NIGHT_INK));
        col.addView(text("Tres ciudades del mundo en tu pantalla de inicio.", 16, false, Art.NIGHT_SOFT));
        ImageView pic = new ImageView(this); pic.setImageResource(R.drawable.preview); pic.setAdjustViewBounds(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.topMargin = pad; lp.bottomMargin = pad;
        col.addView(pic, lp);
        final AppWidgetManager mgr = AppWidgetManager.getInstance(this);
        final ComponentName me = new ComponentName(this, WorldClockWidget.class);
        boolean canPin = false;
        try { canPin = (Boolean) AppWidgetManager.class.getMethod("isRequestPinAppWidgetSupported").invoke(mgr); } catch (Exception ignored) {}
        if (canPin) {
            Button add = new Button(this); add.setText("Agregar a la pantalla de inicio"); add.setAllCaps(false);
            add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
                try { AppWidgetManager.class.getMethod("requestPinAppWidget", ComponentName.class, Bundle.class, android.app.PendingIntent.class).invoke(mgr, me, null, null); } catch (Exception ignored) {}
            } });
            col.addView(add);
        }
        col.addView(text("También puedes mantener presionado un espacio vacío de la pantalla de inicio, tocar Widgets y buscar Reloj Mundial. "
            + "Toca cualquier lámina del widget para cambiar su ciudad. Las horas avanzan solas; los dibujos de día y de noche se renuevan cada hora y en cada amanecer y ocaso.", 14, false, Art.NIGHT_SOFT));
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(Art.COVER); sv.addView(col);
        setContentView(sv);
        getWindow().setStatusBarColor(Art.COVER); getWindow().setNavigationBarColor(Art.COVER);
    }

    TextView text(String s, float sp, boolean bold, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(color); t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setTypeface(Typeface.create(Typeface.SERIF, bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setPadding(0, WorldClockWidget.px(this, 6), 0, WorldClockWidget.px(this, 6));
        return t;
    }
}
