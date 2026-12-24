package com.ozdtechnologies.relojmundial;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * The list of cities for one plate, over the home screen: the widget's black cover with its emerald foil,
 * a search box that ignores accents, and the cities in alphabetical order with their country and UTC.
 */
public class PickerActivity extends Activity {
    static final String SLOT = "slot";
    int id, slot; String current; final List<Sun.City> shown = new ArrayList<>(); BaseAdapter adapter; TextView empty;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        slot = Math.max(0, Math.min(2, getIntent().getIntExtra(SLOT, 0)));
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return; }
        current = WorldClockWidget.cities(this, id)[slot].code;
        getWindow().setBackgroundDrawable(new ColorDrawable(0x99000000));

        FrameLayout root = new FrameLayout(this);
        root.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { finish(); } });
        Panel panel = new Panel(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setClickable(true);
        int pad = dp(26); panel.setPadding(dp(22), pad, dp(22), pad);
        int w = Math.min(getResources().getDisplayMetrics().widthPixels - dp(32), dp(440)), h = (int) (getResources().getDisplayMetrics().heightPixels * 0.78f);
        root.addView(panel, new FrameLayout.LayoutParams(w, h, Gravity.CENTER));

        String[] place = {"primera", "segunda", "tercera"};
        panel.addView(text("Elige la ciudad", 21, true, Art.NIGHT_INK));
        panel.addView(text("Para la " + place[slot] + " lámina", 13, false, Art.NIGHT_SOFT));

        EditText search = new EditText(this);
        search.setHint("Buscar ciudad o país"); search.setHintTextColor((Art.NIGHT_SOFT & 0xFFFFFF) | 0x99000000);
        search.setTextColor(Art.NIGHT_INK); search.setTextSize(16); search.setTypeface(Typeface.SERIF); search.setSingleLine(true);
        GradientDrawable box = new GradientDrawable(); box.setColor(0xFF0F1A14); box.setCornerRadius(dp(10)); box.setStroke(dp(1.5f), Art.FOIL_FLAT);
        search.setBackground(box); search.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.topMargin = dp(14); sp.bottomMargin = dp(8);
        panel.addView(search, sp);

        ListView list = new ListView(this);
        list.setDivider(new ColorDrawable((Art.FOIL_FLAT & 0xFFFFFF) | 0x40000000)); list.setDividerHeight(Math.max(1, dp(0.8f)));
        list.setSelector(new ColorDrawable(0x3322B863)); list.setCacheColorHint(0); list.setVerticalScrollBarEnabled(false);
        empty = text("No encontré esa ciudad.", 15, false, Art.NIGHT_SOFT); empty.setVisibility(View.GONE);
        panel.addView(empty);
        panel.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));

        adapter = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int i) { return shown.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View old, ViewGroup parent) { return row(shown.get(i)); }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() { public void onItemClick(AdapterView<?> a, View v, int i, long l) {
            WorldClockWidget.choose(PickerActivity.this, id, slot, shown.get(i).code); finish();
        } });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) { fill(s.toString()); }
        });
        fill("");
        for (int i = 0; i < shown.size(); i++) if (shown.get(i).code.equals(current)) { list.setSelection(Math.max(0, i - 2)); break; }
        setContentView(root);
    }

    void fill(String q) {
        shown.clear(); shown.addAll(Cities.search(q)); adapter.notifyDataSetChanged();
        empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    View row(Sun.City c) {
        boolean on = c.code.equals(current); long now = System.currentTimeMillis();
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER_VERTICAL); r.setPadding(dp(4), dp(10), dp(4), dp(10));
        View dot = new View(this); GradientDrawable g = new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(on ? 0xFF2FE085 : 0); dot.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(8), dp(8)); lp.rightMargin = dp(10); r.addView(dot, lp);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        TextView name = text(c.name, 17, on, on ? 0xFF2FE085 : Art.NIGHT_INK); name.setGravity(Gravity.START); name.setPadding(0, 0, 0, 0);
        TextView country = text(c.country, 13, false, Art.NIGHT_SOFT); country.setGravity(Gravity.START); country.setPadding(0, 0, 0, 0);
        col.addView(name); col.addView(country);
        r.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
        TextView utc = text(Cities.utc(c, now), 13, false, Art.NIGHT_SOFT); utc.setPadding(dp(8), 0, 0, 0);
        r.addView(utc);
        r.setContentDescription(c.name + ", " + c.country + ", " + Cities.utc(c, now) + (on ? ", elegida" : ""));
        return r;
    }

    TextView text(String s, float sp, boolean bold, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); t.setTextColor(color); t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setTypeface(Typeface.create(Typeface.SERIF, bold ? Typeface.BOLD : Typeface.NORMAL)); t.setPadding(0, dp(2), 0, dp(2));
        return t;
    }

    int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    /** The panel draws the widget's cover behind its content. */
    static final class Panel extends LinearLayout {
        Panel(Context c) { super(c); setWillNotDraw(false); }
        @Override protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density, w = getWidth() / d, h = getHeight() / d;
            c.save(); c.scale(d, d); AndroidG g = new AndroidG(c);
            g.save(); g.clipRound(0, 0, w, h, 18); Art.cover(g, w, h, new float[0][]); g.restore();
            c.restore();
        }
    }
}
