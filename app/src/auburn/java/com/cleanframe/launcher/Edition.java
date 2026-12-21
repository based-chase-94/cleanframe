package com.cleanframe.launcher;

/**
 * What differs between builds of CleanFrame. This is the Auburn edition for Chase's parents:
 * one stadium photo instead of museum art, a fixed list of six apps, weather for home and
 * Denver, and the Auburn Tigers' record and next game.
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
    };
    static final String[] FIRST_DEFAULTS = {};
    /**
     * Names for the Home rows when Home is fixed to {@link #DEFAULT_HOME}, or null to let
     * Home be edited. A fixed Home keeps a row for each app even before it is installed;
     * choosing a missing one opens its page in the Appstore.
     */
    static final String[] FIXED_HOME_NAMES = {"YouTube TV", "Netflix", "YouTube", "Hulu", "Paramount+", "Family Videos"};

    /** Weather places as {name, latitude, longitude}, or null to locate the TV by its internet address. */
    static final String[][] WEATHER_PLACES = {
            {"Jackson", "33.325", "-81.790"},   // ZIP 29831, Jackson SC (home)
            {"Denver", "39.731", "-104.952"},   // ZIP 80206, Cherry Creek, Denver
    };

    /** ESPN college football team id for the record and next game, or null for none. */
    static final String FOOTBALL_TEAM = "2";
    static final String FOOTBALL_NAME = "Auburn Tigers";

    private Edition() {}
}
