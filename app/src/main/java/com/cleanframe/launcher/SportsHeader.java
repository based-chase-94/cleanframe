package com.cleanframe.launcher;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

/**
 * Top left of Home in the sports look: the day and date over a big clock, and beside it one
 * row per weather place: icon, temperature, the place's name (if it has one), and today's
 * high and low.
 */
final class SportsHeader extends LinearLayout {
    private final LinearLayout[] row;
    private final ImageView[] icon;
    private final TextView[] temp;
    private final TextView[] range;

    SportsHeader(Context c) {
        super(c);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.BOTTOM);
        setClipChildren(false);
        setBaselineAligned(false);  // Lines are placed on their baselines by margins instead.

        LinearLayout timeCol = SportsType.column(c);
        TextClock date = new TextClock(c);
        date.setFormat12Hour("EEEE \u00b7 MMM d");
        date.setFormat24Hour("EEEE \u00b7 MMM d");
        style(date, SportsType.label(c, 14, false));
        timeCol.addView(date, SportsType.wrap());
        LinearLayout clockLine = new LinearLayout(c);
        clockLine.setOrientation(HORIZONTAL);
        clockLine.setGravity(Gravity.BOTTOM);
        clockLine.setClipChildren(false);
        clockLine.setBaselineAligned(false);
        TextClock clock = new TextClock(c);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("H:mm");
        style(clock, SportsType.big(c, 96));
        clockLine.addView(clock, SportsType.onBaseline(clock));
        TextClock ampm = new TextClock(c);
        ampm.setFormat12Hour("a");
        ampm.setFormat24Hour("");
        style(ampm, SportsType.big(c, 32));
        LayoutParams ampmLp = SportsType.onBaseline(ampm);
        ampmLp.leftMargin = Ui.dp(c, 6);
        clockLine.addView(ampm, ampmLp);
        timeCol.addView(clockLine, SportsType.wrapTop(c, 8));
        addView(timeCol, SportsType.wrap());

        // The weather rows, stacked, the last one on the clock's baseline.
        LinearLayout places = SportsType.column(c);
        int n = Weather.places();
        row = new LinearLayout[n];
        icon = new ImageView[n];
        temp = new TextView[n];
        range = new TextView[n];
        for (int i = 0; i < n; i++) {
            row[i] = new LinearLayout(c);
            row[i].setOrientation(HORIZONTAL);
            row[i].setGravity(Gravity.BOTTOM);
            row[i].setClipChildren(false);
            row[i].setBaselineAligned(false);
            icon[i] = new ImageView(c);
            icon[i].setScaleType(ImageView.ScaleType.FIT_CENTER);
            temp[i] = SportsType.big(c, 40);
            temp[i].setMinWidth(Ui.dp(c, 52));
            // The icon is centred on the temperature's capitals.
            int iconSize = Ui.dp(c, 22);
            LayoutParams iconLp = new LayoutParams(iconSize, iconSize);
            iconLp.rightMargin = Ui.dp(c, 8);
            iconLp.bottomMargin = (SportsType.capHeight(temp[i]) - iconSize) / 2;
            row[i].addView(icon[i], iconLp);
            row[i].addView(temp[i], SportsType.onBaseline(temp[i]));
            String name = Weather.placeName(i);
            if (name != null && !name.isEmpty()) {
                TextView label = SportsType.label(c, 12, true);
                label.setText(name);
                label.setMinWidth(Ui.dp(c, 84));
                LayoutParams labelLp = SportsType.onBaseline(label);
                labelLp.leftMargin = Ui.dp(c, 8);
                row[i].addView(label, labelLp);
            }
            range[i] = Ui.text(c, "", 16, SportsType.detail(c), Color.argb(190, 255, 255, 255));
            range[i].setLetterSpacing(0.06f);
            range[i].setIncludeFontPadding(false);
            Ui.shadow(range[i]);
            LayoutParams rangeLp = SportsType.onBaseline(range[i]);
            rangeLp.leftMargin = Ui.dp(c, 10);
            row[i].addView(range[i], rangeLp);
            places.addView(row[i], SportsType.wrapTop(c, i == 0 ? 0 : 2));
        }
        LayoutParams placesLp = SportsType.wrap();
        placesLp.leftMargin = Ui.dp(c, SportsType.GAP);
        addView(places, placesLp);
        showWeather();
    }

    /** Copies the look of {@code from} onto a TextClock (TextClock can't be made by the helpers). */
    private static void style(TextView to, TextView from) {
        to.setTypeface(from.getTypeface());
        to.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, from.getTextSize());
        to.setTextColor(from.getCurrentTextColor());
        to.setAllCaps(true);
        to.setLetterSpacing(from.getLetterSpacing());
        to.setIncludeFontPadding(false);
        to.setShadowLayer(from.getShadowRadius(), from.getShadowDx(), from.getShadowDy(), from.getShadowColor());
    }

    /** Shows each place with a recent reading and hides the rest. */
    void showWeather() {
        for (int i = 0; i < temp.length; i++) {
            Weather.Now w = Weather.current(getContext(), i);
            row[i].setVisibility(w == null ? GONE : VISIBLE);
            if (w == null) continue;
            icon[i].setImageResource(w.icon);
            temp[i].setText(w.fahrenheit + "\u00b0");
            range[i].setText(w.high == null ? "" : "H " + w.high + "\u00b0  \u00b7  L " + w.low + "\u00b0");
        }
    }
}
