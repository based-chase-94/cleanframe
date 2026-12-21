package com.cleanframe.launcher;

import android.content.Context;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

/**
 * Top left of Home in the lower-third look: an accent bar, the day and date over a big clock,
 * then each weather place, its name over an icon and the temperature.
 */
final class SportsHeader extends LinearLayout {
    private static final float BIG_SP = 58;

    private final LinearLayout[] placeCol;
    private final ImageView[] icon;
    private final TextView[] temp;
    private final android.view.View[] divider;

    SportsHeader(Context c) {
        super(c);
        setOrientation(HORIZONTAL);
        addView(SportsType.bar(c), SportsType.barParams(c));

        LinearLayout timeCol = SportsType.column(c);
        TextClock date = new TextClock(c);
        date.setFormat12Hour("EEE \u00b7 MMM d");
        date.setFormat24Hour("EEE \u00b7 MMM d");
        style(date, SportsType.label(c, 13, false));
        timeCol.addView(date, SportsType.wrap());
        LinearLayout clockLine = new LinearLayout(c);
        clockLine.setOrientation(HORIZONTAL);
        clockLine.setGravity(Gravity.BOTTOM);
        TextClock clock = new TextClock(c);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("H:mm");
        style(clock, SportsType.big(c, BIG_SP));
        clockLine.addView(clock, SportsType.wrap());
        TextClock ampm = new TextClock(c);
        ampm.setFormat12Hour("a");
        ampm.setFormat24Hour("");
        style(ampm, SportsType.big(c, 26));
        LayoutParams ampmLp = SportsType.wrap();
        ampmLp.leftMargin = Ui.dp(c, 6);
        ampmLp.bottomMargin = Ui.dp(c, 4);
        clockLine.addView(ampm, ampmLp);
        timeCol.addView(clockLine, SportsType.wrapTop(c, 6));
        addView(timeCol, SportsType.wrap());

        int n = Weather.places();
        placeCol = new LinearLayout[n];
        icon = new ImageView[n];
        temp = new TextView[n];
        divider = new android.view.View[n];
        for (int i = 0; i < n; i++) {
            divider[i] = SportsType.divider(c);
            addView(divider[i], SportsType.dividerParams(c, 20));
            placeCol[i] = SportsType.column(c);
            String name = Weather.placeName(i);
            if (name != null) {
                TextView label = SportsType.label(c, 13, true);
                label.setText(name);
                placeCol[i].addView(label, SportsType.wrap());
            }
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.BOTTOM);
            icon[i] = new ImageView(c);
            icon[i].setScaleType(ImageView.ScaleType.FIT_CENTER);
            LayoutParams iconLp = new LayoutParams(Ui.dp(c, 26), Ui.dp(c, 26));
            iconLp.rightMargin = Ui.dp(c, 8);
            iconLp.bottomMargin = Ui.dp(c, 8);
            row.addView(icon[i], iconLp);
            temp[i] = SportsType.big(c, BIG_SP);
            row.addView(temp[i], SportsType.wrap());
            placeCol[i].addView(row, SportsType.wrapTop(c, 6));
            addView(placeCol[i], SportsType.wrap());
        }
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
            int v = w == null ? GONE : VISIBLE;
            placeCol[i].setVisibility(v);
            divider[i].setVisibility(v);
            if (w == null) continue;
            icon[i].setImageResource(w.icon);
            temp[i].setText(w.fahrenheit + "\u00b0");
        }
    }
}
