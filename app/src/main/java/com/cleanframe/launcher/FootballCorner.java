package com.cleanframe.launcher;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Bottom right of Home: the team's record and next game as a broadcast-style lower third.
 * The team name over a big record, then, after a gap, a label line (next game
 * and its billing), the opponent or live score in big type, and the kickoff.
 */
final class FootballCorner extends LinearLayout {
    private final LinearLayout recordCol;
    private final TextView record;
    private final TextView label;
    private final TextView headline;
    private final TextView detail;

    FootballCorner(Context c) {
        super(c);
        setOrientation(HORIZONTAL);
        recordCol = SportsType.column(c);
        TextView team = SportsType.label(c, 14, false);
        team.setText(Edition.FOOTBALL_NAME);
        recordCol.addView(team, SportsType.wrap());
        // Sized so its column is as tall as the next-game column and the labels line up.
        record = SportsType.big(c, 80);
        recordCol.addView(record, SportsType.wrapTop(c, 6));
        LayoutParams recordLp = SportsType.wrap();
        recordLp.rightMargin = Ui.dp(c, SportsType.GAP);
        addView(recordCol, recordLp);

        LinearLayout next = SportsType.column(c);
        label = SportsType.label(c, 14, true);
        next.addView(label, SportsType.wrap());
        headline = SportsType.big(c, 44);
        headline.setLetterSpacing(0.02f);
        next.addView(headline, SportsType.wrapTop(c, 6));
        detail = Ui.text(c, "", 18, SportsType.detail(c), android.graphics.Color.argb(230, 255, 255, 255));
        detail.setAllCaps(true);
        detail.setLetterSpacing(0.08f);
        detail.setIncludeFontPadding(false);
        Ui.shadow(detail);
        next.addView(detail, SportsType.wrapTop(c, 4));
        addView(next, SportsType.wrap());
        setVisibility(GONE);
    }

    /** Shows the latest reading, or hides the corner if there's none. */
    void show(Football.Info i) {
        if (i == null) {
            setVisibility(GONE);
            return;
        }
        setVisibility(VISIBLE);
        boolean hasRecord = i.record != null;
        recordCol.setVisibility(hasRecord ? VISIBLE : GONE);
        record.setText(hasRecord ? i.record : "");

        String event = i.event == null ? "" : "  \u00b7  " + i.event;
        if (Football.Info.LIVE.equals(i.kind)) {
            label.setText("Live" + event);
            headline.setText(i.score);
            detail.setText(i.opponent);
        } else if (Football.Info.NEXT.equals(i.kind)) {
            label.setText("Next" + event);
            headline.setText(i.opponent);
            detail.setText(Football.when(i));
        } else if (Football.Info.OPENER.equals(i.kind)) {
            label.setText("Season over  \u00b7  opener");
            headline.setText(i.opponent);
            detail.setText(Football.when(i));
        } else {
            label.setText("Season over");
            headline.setText("Schedule TBA");
            detail.setText("");
        }
        detail.setVisibility(detail.getText().length() == 0 ? GONE : VISIBLE);
    }
}
