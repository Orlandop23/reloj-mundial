import sys
out = sys.argv[1]
NS = 'xmlns:android="http://schemas.android.com/apk/res/android"'
def box(i):
    # The time in a box whose width is the widest time of the day; the snake picture fills it.
    return f'''
        <FrameLayout android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginStart="-10dp" android:layout_marginLeft="-10dp">
            <ImageView android:id="@+id/snake{i}" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitXY" android:visibility="gone" android:importantForAccessibility="no"/>
            <TextView android:id="@+id/wide{i}" android:layout_width="wrap_content" android:layout_height="wrap_content" android:paddingStart="10dp" android:paddingLeft="10dp" android:paddingEnd="6dp" android:paddingRight="6dp" android:paddingTop="4dp" android:paddingBottom="4dp" android:fontFamily="serif" android:textStyle="bold" android:fontFeatureSettings="tnum" android:textSize="26sp" android:maxLines="1" android:visibility="invisible"/>
            <TextClock android:id="@+id/time{i}" android:layout_width="wrap_content" android:layout_height="wrap_content" android:paddingStart="10dp" android:paddingLeft="10dp" android:paddingEnd="6dp" android:paddingRight="6dp" android:paddingTop="4dp" android:paddingBottom="4dp" android:fontFamily="serif" android:textStyle="bold" android:fontFeatureSettings="tnum" android:textSize="26sp" android:maxLines="1" android:format12Hour="h:mm a" android:format24Hour="HH:mm" android:timeZone="{ZONES[i]}"/>
        </FrameLayout>'''
ZONES = ["America/Bogota", "Europe/Madrid", "Australia/Melbourne"]
def name(i, w="0dp", weight=True):
    wt = ' android:layout_weight="1"' if weight else ''
    return f'<TextView android:id="@+id/name{i}" android:layout_width="{w}"{wt} android:layout_height="wrap_content" android:fontFamily="serif" android:textSize="15sp" android:maxLines="1" android:ellipsize="end"/>'
def date(i, kind):
    vis = "gone"
    return f'<TextClock android:id="@+id/date{kind}{i}" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="serif" android:textSize="13sp" android:maxLines="1" android:format12Hour="EEE d" android:format24Hour="EEE d" android:timeZone="{ZONES[i]}" android:visibility="{vis}"/>'
def hidden(i, what):
    return f'<ImageView android:id="@+id/{what}" android:layout_width="0dp" android:layout_height="0dp" android:visibility="gone"/>'
def note(i):
    return f'<TextView android:id="@+id/note{i}" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="2dp" android:fontFamily="serif" android:fontFeatureSettings="tnum" android:textSize="13sp" android:maxLines="1" android:visibility="gone"/>'
def bar(i):
    return f'<ImageView android:id="@+id/bar{i}" android:layout_width="match_parent" android:layout_height="12dp" android:layout_marginTop="8dp" android:scaleType="fitXY" android:visibility="gone"/>'
def stack(i):
    return f'''<LinearLayout android:id="@+id/content{i}" android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="horizontal" android:gravity="center_vertical">
      <LinearLayout android:layout_width="0dp" android:layout_weight="1" android:layout_height="wrap_content" android:orientation="vertical">
        <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:gravity="center_vertical" android:layout_marginBottom="2dp">
          {name(i)}
          {date(i, "R")}
        </LinearLayout>{box(i)}
        {date(i, "B")}
        {note(i)}
        {bar(i)}
      </LinearLayout>
      <FrameLayout android:id="@+id/side60_{i}" android:layout_width="60dp" android:layout_height="match_parent" android:visibility="gone"/>
      <FrameLayout android:id="@+id/side88_{i}" android:layout_width="88dp" android:layout_height="match_parent" android:visibility="gone"/>
    </LinearLayout>'''
def rows(i):
    return f'''<LinearLayout android:id="@+id/content{i}" android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="horizontal" android:gravity="center_vertical">
      <LinearLayout android:layout_width="0dp" android:layout_weight="1" android:layout_height="wrap_content" android:orientation="vertical">
        {name(i, "match_parent", False)}
        {date(i, "B")}
        {date(i, "R")}
      </LinearLayout>
      <FrameLayout android:layout_width="wrap_content" android:layout_height="wrap_content">{box(i).replace('android:layout_marginStart="-10dp" android:layout_marginLeft="-10dp"', '')}
      </FrameLayout>
      {note(i)}{bar(i)}
      <FrameLayout android:id="@+id/side60_{i}" android:layout_width="0dp" android:layout_height="0dp" android:visibility="gone"/>
      <FrameLayout android:id="@+id/side88_{i}" android:layout_width="0dp" android:layout_height="0dp" android:visibility="gone"/>
    </LinearLayout>'''
def flat(i):
    return f'''<LinearLayout android:id="@+id/content{i}" android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="vertical" android:gravity="center_vertical">
      {name(i, "match_parent", False)}
      <LinearLayout android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="2dp">{box(i)}
      </LinearLayout>
      {date(i, "B")}{date(i, "R")}{note(i)}{bar(i)}
      <FrameLayout android:id="@+id/side60_{i}" android:layout_width="0dp" android:layout_height="0dp" android:visibility="gone"/>
      <FrameLayout android:id="@+id/side88_{i}" android:layout_width="0dp" android:layout_height="0dp" android:visibility="gone"/>
    </LinearLayout>'''
def cell(i, body, across):
    first, last = i == 0, i == 2
    if across:
        m = f'android:layout_width="0dp" android:layout_weight="1" android:layout_height="match_parent" android:layout_marginStart="{0 if first else 4}dp" android:layout_marginLeft="{0 if first else 4}dp" android:layout_marginEnd="{0 if last else 4}dp" android:layout_marginRight="{0 if last else 4}dp"'
    else:
        m = f'android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1" android:layout_marginTop="{0 if first else 4}dp" android:layout_marginBottom="{0 if last else 4}dp"'
    return f'''
  <FrameLayout android:id="@+id/cell{i}" {m}>
    <ImageView android:id="@+id/scene{i}" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitXY" android:importantForAccessibility="no"/>
    {body(i)}
  </FrameLayout>'''
def layout(fname, body, across):
    cells = ''.join(cell(i, body, across) for i in range(3))
    xml = f'''<?xml version="1.0" encoding="utf-8"?>
<FrameLayout {NS} android:id="@+id/root" android:layout_width="match_parent" android:layout_height="match_parent">
  <ImageView android:id="@+id/cover" android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitXY" android:importantForAccessibility="no" android:src="@drawable/cover_dark"/>
  <LinearLayout android:layout_width="match_parent" android:layout_height="match_parent" android:padding="16dp" android:orientation="{'horizontal' if across else 'vertical'}">{cells}
  </LinearLayout>
</FrameLayout>
'''
    open(f'{out}/{fname}', 'w').write(xml)
layout('w_stack.xml', stack, False)
layout('w_rows.xml', rows, False)
layout('w_flat.xml', flat, True)
