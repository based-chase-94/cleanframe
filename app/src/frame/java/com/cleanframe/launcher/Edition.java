package com.cleanframe.launcher;

/**
 * What differs between builds of CleanFrame. This is Chase's own TV: museum art, For You,
 * an editable Home, and weather located by the TV's internet address.
 */
final class Edition {
    /** A bundled photo shown behind Home and in art mode instead of museum art, or 0 for museum art. */
    static final int FIXED_BACKGROUND = 0;
    /** True to offer For You (the bookmark icon, and Right from the app list). */
    static final boolean FOR_YOU = true;

    /**
     * Default Home, in this order. Each entry is a label prefix, then package names to try if
     * the label does not match (Fire OS builds name some of these differently).
     */
    static final String[][] DEFAULT_HOME = {
            {"youtube", "com.amazon.firetv.youtube", "com.google.android.youtube.tv"},
            {"prime video", "com.amazon.avod", "com.amazon.amazonvideo.livingroom", "com.amazon.avod.thirdpartyclient"},
            {"wow", "com.wowpresentsplus.firetv", "com.wowpresentsplus.androidtv"},
            {"hulu", "com.hulu.livingroomplus", "com.hulu.plus"},
            {"paramount", "com.cbs.ott", "com.cbs.app"},
            {"netflix", "com.netflix.ninja", "com.netflix.mediaclient"},
            {"tubi", "com.tubitv.ott", "com.tubitv"},
            {"crunchyroll", "com.crunchyroll.crunchyroid"},
            // Chase's own sideloaded app, always the bottom row.
            {AppCatalog.FAMILY_VIDEOS, AppCatalog.FAMILY_VIDEOS_PKG},
    };
    /** Defaults that Home already had before Tubi and Crunchyroll joined, see {@link AppCatalog#addNewDefaults}. */
    static final String[] FIRST_DEFAULTS = {"youtube", "prime video", "hulu", "paramount"};
    /**
     * Names for the Home rows when Home is fixed to {@link #DEFAULT_HOME}, or null to let
     * Home be edited. A fixed Home keeps a row for each app even before it is installed.
     */
    static final String[] FIXED_HOME_NAMES = null;

    /** Weather places as {name, latitude, longitude}, or null to locate the TV by its internet address. */
    static final String[][] WEATHER_PLACES = null;

    /** ESPN college football team id for the record and next game, or null for none. */
    static final String FOOTBALL_TEAM = null;
    /** A team picture shown beside the record in place of the team name, or 0 for the name. */
    static final int FOOTBALL_ICON = 0;
    /** "Days until ___" in the offseason countdown. */
    static final String FOOTBALL_SEASON_NAME = null;
    static final String FOOTBALL_NAME = null;

    /** App names and titles. */
    static final String NAME_FONT = "fonts/InstrumentSerif-Regular.ttf";
    /** App names are set at this share of the largest size that fits a row. */
    static final float NAME_SCALE = 1f;
    /** Clock, temperatures and small labels. */
    static final String LIGHT_FONT = "fonts/WorkSans-Light.ttf";

    /** The football corner's faces and colours (unused without {@link #FOOTBALL_TEAM}). */
    static final String SCORE_FONT = null;
    static final String LABEL_FONT = null;
    static final String DETAIL_FONT = null;
    static final int ACCENT = 0xFFFFFFFF;
    static final int ACCENT_TEXT = 0xFFFFFFFF;

    /**
     * True for the broadcast "lower third" look: time and weather top left, and the football
     * corner bottom right, each with an accent bar and big condensed numbers; the app list sits
     * in the bottom-left corner instead of the middle.
     */
    static final boolean SPORTS_LOOK = false;

    private Edition() {}
}
