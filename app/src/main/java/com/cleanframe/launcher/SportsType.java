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

    /**
     * Space the font keeps below the baseline, in px. Giving a view this much negative bottom
     * margin makes its bottom edge the baseline, so lines in different faces and sizes can be
     * lined up by their bottoms.
     */
    static int descent(TextView t) {
        return Math.round(t.getPaint().getFontMetrics().descent);
    }

    /** Space between the top of the line box and the top of capital letters, in px. */
    static int aboveCaps(TextView t) {
        android.graphics.Rect r = new android.graphics.Rect();
        t.getPaint().getTextBounds("H", 0, 1, r);
        return Math.round(-t.getPaint().getFontMetrics().ascent + r.top);
    }

    /** Height of capitals (and lining digits), in px. */
    static int capHeight(TextView t) {
        android.graphics.Rect r = new android.graphics.Rect();
        t.getPaint().getTextBounds("8", 0, 1, r);
        return -r.top;
    }

    /** Height of the line box without font padding, in px. */
    static int lineHeight(TextView t) {
        android.graphics.Paint.FontMetrics fm = t.getPaint().getFontMetrics();
        return Math.round(fm.descent - fm.ascent);
    }

    /**
     * Layout params that put a view's baseline on the bottom of its slot. The parent must have
     * baseline alignment off, or LinearLayout moves the view down by its descent again.
     */
    static LinearLayout.LayoutParams onBaseline(TextView t) {
        LinearLayout.LayoutParams lp = wrap();
        lp.bottomMargin = -descent(t);
        return lp;
    }

    /** Space between columns, in dp; there are no rules or bars, only this gap. */
    static final float GAP = 52;

    /** A column whose lines sit on its bottom edge, so neighbouring columns share a baseline. */
    static LinearLayout column(Context c) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(android.view.Gravity.BOTTOM | android.view.Gravity.START);
        col.setClipChildren(false);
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
