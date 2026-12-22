package com.cleanframe.launcher;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shared pieces of the "lower third" look used by {@link SportsHeader} and {@link FootballCorner}:
 * letter-spaced labels over big condensed numbers, in columns separated only by space.
 */
final class SportsType {
    private SportsType() {}

    static Typeface score(Context c) { return Ui.asset(c, Edition.SCORE_FONT, Typeface.DEFAULT_BOLD); }
    static Typeface label(Context c) { return Ui.asset(c, Edition.LABEL_FONT, Ui.DISPLAY); }
    static Typeface detail(Context c) { return Ui.asset(c, Edition.DETAIL_FONT, Ui.REGULAR); }

    /** A small all-caps label; {@code accent} sets it in the team colour. */
    static TextView label(Context c, float sp, boolean accent) {
        TextView t = Ui.text(c, "", sp, label(c), accent ? Edition.ACCENT_TEXT : Color.argb(205, 255, 255, 255));
        t.setAllCaps(true);
        t.setLetterSpacing(0.2f);
        t.setIncludeFontPadding(false);
        if (accent) t.setShadowLayer(Ui.dp(c, 5), 0, Ui.dp(c, 1), Color.argb(230, 0, 0, 0));
        else Ui.shadow(t);
        return t;
    }

    /** A big number or name in the score face. */
    static TextView big(Context c, float sp) {
        TextView t = Ui.text(c, "", sp, score(c), Color.WHITE);
        t.setIncludeFontPadding(false);
        t.setAllCaps(true);
        Ui.shadow(t);
        return t;
    }

    /** Space between columns, in dp; there are no rules or bars, only this gap. */
    static final float GAP = 52;

    /** A column whose lines sit on its bottom edge, so neighbouring columns share a baseline. */
    static LinearLayout column(Context c) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(android.view.Gravity.BOTTOM | android.view.Gravity.START);
        return col;
    }

    static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    static LinearLayout.LayoutParams wrapTop(Context c, float topDp) {
        LinearLayout.LayoutParams lp = wrap();
        lp.topMargin = Ui.dp(c, topDp);
        return lp;
    }
}
