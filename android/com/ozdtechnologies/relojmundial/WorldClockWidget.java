package com.ozdtechnologies.relojmundial;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Locale;

/**
 * Reloj Mundial: Bogotá, Madrid y Melbourne. The times tick on their own (TextClock in each city's zone);
 * the pictures, the next sunrise or sunset and the daylight bar are redrawn every hour and at each sunrise and sunset.
 */
public class WorldClockWidget extends AppWidgetProvider {
    static final String TICK = "com.ozdtechnologies.relojmundial.TICK";
    static final long HOUR = 3600000L;

    @Override public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) { for (int id : ids) draw(ctx, mgr, id); schedule(ctx); }

    @Override public void onDeleted(Context ctx, int[] ids) {
        SharedPreferences.Editor e = prefs(ctx).edit();
        for (int id : ids) for (int s = 0; s < 3; s++) e.remove(key(id, s));
        e.apply();
    }

    // ---- the cities each widget shows, chosen by tapping a plate
    static SharedPreferences prefs(Context ctx) { return ctx.getSharedPreferences("ciudades", Context.MODE_PRIVATE); }
    static String key(int id, int slot) { return "w" + id + "_" + slot; }
    static Sun.City[] cities(Context ctx, int id) {
        SharedPreferences p = prefs(ctx); Sun.City[] out = new Sun.City[3];
        for (int s = 0; s < 3; s++) { Sun.City c = Cities.byCode(p.getString(key(id, s), Cities.DEFAULT[s])); out[s] = c != null ? c : Cities.byCode(Cities.DEFAULT[s]); }
        return out;
    }
    static void choose(Context ctx, int id, int slot, String code) {
        prefs(ctx).edit().putString(key(id, slot), code).apply();
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx); draw(ctx, mgr, id); schedule(ctx);
    }

    @Override public void onAppWidgetOptionsChanged(Context ctx, AppWidgetManager mgr, int id, Bundle o) { draw(ctx, mgr, id); }

    @Override public void onDisabled(Context ctx) { ((AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE)).cancel(tick(ctx)); }

    @Override public void onReceive(Context ctx, Intent intent) {
        String a = intent.getAction();
        if (TICK.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a) || Intent.ACTION_LOCALE_CHANGED.equals(a)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            onUpdate(ctx, mgr, mgr.getAppWidgetIds(new ComponentName(ctx, WorldClockWidget.class)));
            return;
        }
        super.onReceive(ctx, intent);
    }

    static PendingIntent tick(Context ctx) {
        Intent i = new Intent(ctx, WorldClockWidget.class).setAction(TICK);
        return PendingIntent.getBroadcast(ctx, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** The next redraw: the next hour, or a sunrise or sunset if one comes first. Inexact, which is enough for pictures. */
    static void schedule(Context ctx) {
        long now = System.currentTimeMillis(), next = (now / HOUR + 1) * HOUR + 2000;
        for (int id : AppWidgetManager.getInstance(ctx).getAppWidgetIds(new ComponentName(ctx, WorldClockWidget.class)))
            for (Sun.City c : cities(ctx, id)) { long f = Sun.nextFlip(now, c); if (f > 0 && f + 1000 < next) next = f + 1000; }
        ((AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE)).set(AlarmManager.RTC, next, tick(ctx));
    }

    static final int[] CELL = {R.id.cell0, R.id.cell1, R.id.cell2}, SCENE = {R.id.scene0, R.id.scene1, R.id.scene2}, CONTENT = {R.id.content0, R.id.content1, R.id.content2},
        NAME = {R.id.name0, R.id.name1, R.id.name2}, DATE_R = {R.id.dateR0, R.id.dateR1, R.id.dateR2}, DATE_B = {R.id.dateB0, R.id.dateB1, R.id.dateB2},
        SNAKE = {R.id.snake0, R.id.snake1, R.id.snake2}, WIDE = {R.id.wide0, R.id.wide1, R.id.wide2}, TIME = {R.id.time0, R.id.time1, R.id.time2},
        NOTE = {R.id.note0, R.id.note1, R.id.note2}, BAR = {R.id.bar0, R.id.bar1, R.id.bar2}, SIDE60 = {R.id.side60_0, R.id.side60_1, R.id.side60_2},
        SIDE88 = {R.id.side88_0, R.id.side88_1, R.id.side88_2}, UTC = {R.id.utc0, R.id.utc1, R.id.utc2}, UTC_B = {R.id.utcB0, R.id.utcB1, R.id.utcB2};

    static Plan.Measure measure() {
        final Paint plain = new Paint(Paint.ANTI_ALIAS_FLAG), bold = new Paint(Paint.ANTI_ALIAS_FLAG);
        plain.setTypeface(Typeface.create(Typeface.SERIF, Typeface.NORMAL)); bold.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        plain.setFontFeatureSettings("tnum"); bold.setFontFeatureSettings("tnum");
        return new Plan.Measure() {
            public float width(String s, float size, boolean b) { Paint p = b ? bold : plain; p.setTextSize(size); return p.measureText(s); }
        };
    }

    static void draw(Context ctx, AppWidgetManager mgr, int id) {
        try { mgr.updateAppWidget(id, build(ctx, id, mgr.getAppWidgetOptions(id))); }
        catch (RuntimeException e) { /* a launcher that refuses a picture keeps the last one */ }
    }

    static RemoteViews build(Context ctx, int id, Bundle o) {
        float W = o == null ? 0 : o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH), H = o == null ? 0 : o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        if (W <= 0 || H <= 0) { W = 320; H = 300; }
        float fs = ctx.getResources().getConfiguration().fontScale, density = ctx.getResources().getDisplayMetrics().density, s = Math.min(density, 2f);
        Locale locale = ctx.getResources().getConfiguration().locale;
        long now = System.currentTimeMillis(); Sun.City[] cs = cities(ctx, id);
        Plan p = Plan.make(W, H, fs, measure(), !DateFormat.is24HourFormat(ctx), locale, cs, now);
        int layout = p.kind == Plan.STACK ? R.layout.w_stack : p.kind == Plan.ROWS ? R.layout.w_rows : R.layout.w_flat;
        RemoteViews v = new RemoteViews(ctx.getPackageName(), layout);

        v.setImageViewBitmap(R.id.cover, picture(W, H, 1.5f, new Painter() { public void paint(Gfx.G d) {
            d.save(); d.clipRound(0, 0, p.W, p.H, 16); Art.cover(d, p.W, p.H, p.seams()); d.restore(); } }));

        for (int i = 0; i < 3; i++) {
            final Sun.City c = cs[i]; double alt = Sun.alt(now, c.lat, c.lon); final boolean day = alt > -0.833, low = alt < 9; final Art.Zone z = p.zone(i);
            int ink = day ? Art.DAY_INK : Art.NIGHT_INK, soft = day ? Art.DAY_SOFT : Art.NIGHT_SOFT;
            v.setImageViewBitmap(SCENE[i], picture(p.cellW, p.cellH, s, new Painter() { public void paint(Gfx.G d) { Art.plate(d, c, day, low, p.cellW, p.cellH, z); } }));
            v.setContentDescription(CELL[i], (day ? "Día en " : "Noche en ") + c.name);
            v.setViewPadding(CONTENT[i], px(ctx, p.padH), px(ctx, p.padV), px(ctx, p.padH), px(ctx, p.padV));
            v.setTextViewText(NAME[i], p.labels[i]); v.setTextColor(NAME[i], soft);
            for (int tv : new int[]{TIME[i], DATE_R[i], DATE_B[i]}) v.setString(tv, "setTimeZone", c.zone);
            for (int uv : new int[]{UTC[i], UTC_B[i]}) { v.setTextViewText(uv, p.utc[i]); v.setTextColor(uv, (soft & 0xFFFFFF) | 0xC0000000); }
            v.setViewVisibility(UTC[i], p.utcShown && !p.utcBelow ? View.VISIBLE : View.GONE);
            v.setViewVisibility(UTC_B[i], p.utcShown && p.utcBelow ? View.VISIBLE : View.GONE);
            v.setOnClickPendingIntent(CELL[i], pick(ctx, id, i));
            for (int dv : new int[]{DATE_R[i], DATE_B[i]}) { v.setTextColor(dv, soft); v.setCharSequence(dv, "setFormat12Hour", "EEE d"); v.setCharSequence(dv, "setFormat24Hour", "EEE d"); }
            v.setViewVisibility(DATE_R[i], p.dateShown && p.dateBeside ? View.VISIBLE : View.GONE);
            v.setViewVisibility(DATE_B[i], p.dateShown && !p.dateBeside ? View.VISIBLE : View.GONE);
            v.setTextViewTextSize(TIME[i], TypedValue.COMPLEX_UNIT_SP, p.T); v.setTextViewTextSize(WIDE[i], TypedValue.COMPLEX_UNIT_SP, p.T);
            v.setTextViewText(WIDE[i], p.widest); v.setTextColor(TIME[i], ink);
            v.setCharSequence(TIME[i], "setFormat12Hour", p.is12 ? "h:mm a" : "HH:mm");
            if (i == 1) {
                v.setImageViewBitmap(SNAKE[i], picture(p.boxW, p.boxH, s, new Painter() { public void paint(Gfx.G d) { Art.serpent(d, p.boxW, p.boxH, 2, p.boxW - 1, p.T); } }));
                v.setViewVisibility(SNAKE[i], View.VISIBLE);
            } else v.setViewVisibility(SNAKE[i], View.GONE);
            if (p.kind == Plan.STACK) {
                v.setViewVisibility(SIDE60[i], p.side == 60 ? View.VISIBLE : View.GONE);
                v.setViewVisibility(SIDE88[i], p.side == 88 ? View.VISIBLE : View.GONE);
                v.setViewVisibility(NOTE[i], p.note ? View.VISIBLE : View.GONE);
                if (p.note) { v.setTextViewText(NOTE[i], Plan.sunNote(now, c, p.notes, p.is12, locale)); v.setTextColor(NOTE[i], soft); }
                v.setViewVisibility(BAR[i], p.bar ? View.VISIBLE : View.GONE);
                if (p.bar) {
                    final float cw = p.textCol(); final float[][] runs = Sun.dayRuns(now, c); final float at = Sun.nowFraction(now, c);
                    v.setImageViewBitmap(BAR[i], picture(cw, 12, s, new Painter() { public void paint(Gfx.G d) { Art.strip(d, cw, runs, at, day); } }));
                    v.setContentDescription(BAR[i], "Horas de luz en " + c.name);
                }
            }
        }
        return v;
    }

    /** Tapping a plate opens the list of cities for that place. */
    static PendingIntent pick(Context ctx, int id, int slot) {
        Intent i = new Intent(ctx, PickerActivity.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id).putExtra(PickerActivity.SLOT, slot)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        i.setData(android.net.Uri.parse("relojmundial://ciudad/" + id + "/" + slot));
        return PendingIntent.getActivity(ctx, id * 4 + slot, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    interface Painter { void paint(Gfx.G d); }

    static Bitmap picture(float w, float h, float s, Painter painter) {
        Bitmap b = Bitmap.createBitmap(Math.max(1, Math.round(w * s)), Math.max(1, Math.round(h * s)), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b); c.scale(s, s); painter.paint(new AndroidG(c));
        return b;
    }

    static int px(Context ctx, float dp) { return Math.round(dp * ctx.getResources().getDisplayMetrics().density); }
}
