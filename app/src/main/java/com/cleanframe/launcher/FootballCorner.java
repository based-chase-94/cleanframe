package com.cleanframe.launcher;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Bottom right of Home: the football lower third. In season, the team's helmet (or name) and
 * a big record, then the next game: its billing, the opponent or live score in big type, and
 * the kickoff. In the offseason, a big count of days until the opener instead. Everything is
 * drawn at {@link #SCALE} of its design size.
 */
final class FootballCorner extends LinearLayout {
    /** The whole corner is set at this share of its design size. */
    private static final float SCALE = 0.8f;

    private final LinearLayout recordCol;
    private final TextView record;
    private final TextView days;
    private final TextView label;
    private final TextView headline;
    private final TextView detail;

    FootballCorner(Context c) {
        super(c);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.BOTTOM);
        setClipChildren(false);
        setBaselineAligned(false);  // Lines are placed on their baselines by margins instead.

        // The next game: billing, opponent, kickoff. Its bottom is the kickoff line's baseline.
        LinearLayout next = SportsType.column(c);
        label = SportsType.label(c, 14 * SCALE, true);
        next.addView(label, SportsType.wrap());
        headline = SportsType.big(c, 44 * SCALE);
        headline.setLetterSpacing(0.02f);
        next.addView(headline, SportsType.wrapTop(c, 6 * SCALE));
        detail = Ui.text(c, "", 18 * SCALE, SportsType.detail(c), Color.argb(230, 255, 255, 255));
        detail.setAllCaps(true);
        detail.setLetterSpacing(0.08f);
        detail.setIncludeFontPadding(false);
        Ui.shadow(detail);
        LayoutParams detailLp = SportsType.onBaseline(detail);
        detailLp.topMargin = Ui.dp(c, 4 * SCALE);
        next.addView(detail, detailLp);

        // How tall that block looks: from the top of the billing's capitals to the kickoff baseline.
        int block = SportsType.lineHeight(label) - SportsType.aboveCaps(label)
                + Ui.dp(c, 6 * SCALE) + SportsType.lineHeight(headline)
                + Ui.dp(c, 4 * SCALE) + SportsType.lineHeight(detail) - SportsType.descent(detail);

        // The record: the team's picture overlapping its left edge, or the team name above it.
        // Its digits stand exactly as tall as the block beside them, on the same baseline.
        recordCol = new LinearLayout(c);
        recordCol.setClipChildren(false);
        recordCol.setBaselineAligned(false);
        if (Edition.FOOTBALL_ICON != 0) {
            recordCol.setOrientation(HORIZONTAL);
            recordCol.setGravity(Gravity.BOTTOM);
            ImageView helmet = new ImageView(c);
            helmet.setImageResource(Edition.FOOTBALL_ICON);
            helmet.setScaleType(ImageView.ScaleType.FIT_CENTER);
            helmet.setAdjustViewBounds(true);
            helmet.setTranslationZ(1f);  // Drawn over the number it overlaps.
            int helmetH = Math.round(block * 0.92f);
            recordCol.addView(helmet, new LayoutParams(Math.round(helmetH * 400f / 353f), helmetH));
            record = bigAsTall(c, block);
            LayoutParams recordLp = SportsType.onBaseline(record);
            recordLp.leftMargin = -dp(c, 6);
            recordCol.addView(record, recordLp);
        } else {
            recordCol.setOrientation(VERTICAL);
            TextView team = SportsType.label(c, 14 * SCALE, false);
            team.setText(Edition.FOOTBALL_NAME);
            recordCol.addView(team, SportsType.wrap());
            record = SportsType.big(c, 80 * SCALE);
            LayoutParams recordLp = SportsType.onBaseline(record);
            recordLp.topMargin = Ui.dp(c, 6 * SCALE);
            recordCol.addView(record, recordLp);
        }
        LayoutParams recordColLp = SportsType.wrap();
        recordColLp.rightMargin = dp(c, SportsType.GAP);
        addView(recordCol, recordColLp);

        // The offseason count, the same height as the record.
        days = bigAsTall(c, block);
        LayoutParams daysLp = SportsType.onBaseline(days);
        daysLp.rightMargin = dp(c, 28);
        addView(days, daysLp);

        addView(next, SportsType.wrap());
        setVisibility(GONE);
    }

    /** A big number whose digits are {@code px} tall. */
    private static TextView bigAsTall(Context c, int px) {
        TextView t = SportsType.big(c, 100);
        float scale = px / (float) Math.max(1, SportsType.capHeight(t));
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, t.getTextSize() * scale);
        return t;
    }

    private static int dp(Context c, float designDp) {
        return Ui.dp(c, designDp * SCALE);
    }

    /** Shows the latest reading, or hides the corner if there's none. */
    void show(Football.Info i) {
        if (i == null) {
            setVisibility(GONE);
            return;
        }
        setVisibility(VISIBLE);
        boolean offseason = Football.Info.OPENER.equals(i.kind) || Football.Info.OVER.equals(i.kind);
        boolean hasRecord = i.record != null && !offseason;
        recordCol.setVisibility(hasRecord ? VISIBLE : GONE);
        record.setText(hasRecord ? i.record : "");
        days.setVisibility(offseason && i.kickoff > 0 ? VISIBLE : GONE);

        String event = i.event == null ? "" : "  \u00b7  " + i.event;
        if (Football.Info.LIVE.equals(i.kind)) {
            label.setText("Live" + event);
            headline.setText(i.score);
            detail.setText(i.opponent);
        } else if (Football.Info.NEXT.equals(i.kind)) {
            label.setText("Next" + event);
            headline.setText(i.opponent);
            detail.setText(Football.when(i));
        } else if (i.kickoff > 0) {
            // Offseason: "257 · Days until / Auburn Football / Opener Sat, Sep 4 · vs Baylor".
            days.setText(String.valueOf(Football.daysUntil(i.kickoff)));
            label.setText("Days until");
            headline.setText(Edition.FOOTBALL_SEASON_NAME != null ? Edition.FOOTBALL_SEASON_NAME : Edition.FOOTBALL_NAME);
            String date = new SimpleDateFormat("EEE, MMM d", Locale.US).format(new Date(i.kickoff));
            detail.setText(i.opponent != null ? "Opener " + date + "  \u00b7  " + i.opponent
                    : "Opener date to be announced");
        } else {
            label.setText("Season over");
            headline.setText("Schedule TBA");
            detail.setText("");
        }
        detail.setVisibility(detail.getText().length() == 0 ? GONE : VISIBLE);
    }
}
