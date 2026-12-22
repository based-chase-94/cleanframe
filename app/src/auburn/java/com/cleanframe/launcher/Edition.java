package com.cleanframe.launcher;

/**
 * What differs between builds of CleanFrame. This is the Auburn edition for Chase's parents:
 * one stadium photo instead of museum art, a fixed list of six apps, the weather at home,
 * and the Auburn Tigers' record and next game.
 */
final class Edition {
    /** A bundled photo shown behind Home and in art mode instead of museum art, or 0 for museum art. */
    static final int FIXED_BACKGROUND = R.drawable.auburn_stadium;
    /** True to offer For You (the bookmark icon, and Right from the app list). */
    static final boolean FOR_YOU = false;

    /**
     * Home, in this order. Each entry is a label prefix, then package names to try if the
     * label does not match. YouTube TV comes before YouTube so "youtube" doesn't take it.
     */
    static final String[][] DEFAULT_HOME = {
            {"youtube tv", "com.amazon.firetv.youtube.tv", "com.google.android.youtube.tvunplugged"},
            {"netflix", "com.netflix.ninja", "com.netflix.mediaclient"},
            {"youtube", "com.amazon.firetv.youtube", "com.google.android.youtube.tv"},
            {"hulu", "com.hulu.livingroomplus", "com.hulu.plus"},
            {"paramount", "com.cbs.ott", "com.cbs.app"},
            {AppCatalog.FAMILY_VIDEOS, AppCatalog.FAMILY_VIDEOS_PKG},
            {"dvd", TvInputs.PREFIX + "1"},  // The DVD/VHS player on HDMI 1.
    };
    static final String[] FIRST_DEFAULTS = {};
    /**
     * Names for the Home rows when Home is fixed to {@link #DEFAULT_HOME}, or null to let
     * Home be edited. A fixed Home keeps a row for each app even before it is installed;
     * choosing a missing one opens its page in the Appstore.
     */
    static final String[] FIXED_HOME_NAMES = {"YouTube TV", "Netflix", "YouTube", "Hulu", "Paramount+", "Family Videos", "DVD/VHS Player"};

    /** Weather places as {name, latitude, longitude} (an empty name shows no label), or null to locate the TV by its internet address. */
    static final String[][] WEATHER_PLACES = {
            {"", "33.325", "-81.790"},   // ZIP 29831, Jackson SC (home); shown without a name
    };

    /** ESPN college football team id for the record and next game, or null for none. */
    static final String FOOTBALL_TEAM = "2";
    /** A team picture shown beside the record in place of the team name, or 0 for the name. */
    static final int FOOTBALL_ICON = R.drawable.auburn_helmet;
    /** "Days until ___" in the offseason countdown. */
    static final String FOOTBALL_SEASON_NAME = "Auburn Football";
    static final String FOOTBALL_NAME = "Auburn Tigers";

    /** App names and titles: Graduate, a varsity slab. */
    static final String NAME_FONT = "fonts/Graduate-Regular.ttf";
    /** App names are set at this share of the largest size that fits a row (Graduate is wide). */
    static final float NAME_SCALE = 0.78f;
    /** Clock, temperatures and small labels. */
    static final String LIGHT_FONT = "fonts/BarlowCondensed-Light.ttf";
    /** The football corner's faces: big numbers, labels, and the date line. */
    static final String SCORE_FONT = "fonts/BebasNeue-Regular.ttf";
    static final String LABEL_FONT = "fonts/BarlowCondensed-SemiBold.ttf";
    static final String DETAIL_FONT = "fonts/BarlowCondensed-Medium.ttf";
    /** Auburn orange, and a lighter tint of it for small type over the photo. */
    static final int ACCENT = 0xFFE87722;
    static final int ACCENT_TEXT = 0xFFFF9A4A;

    /**
     * True for the broadcast "lower third" look: time and weather top left, and the football
     * corner bottom right, each with an accent bar and big condensed numbers; the app list sits
     * in the bottom-left corner instead of the middle.
     */
    static final boolean SPORTS_LOOK = true;

    private Edition() {}
}
