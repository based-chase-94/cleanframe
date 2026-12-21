package com.cleanframe.launcher;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The season record and next game of {@link Edition#FOOTBALL_TEAM}, from ESPN's public site
 * API (no key). Two lines for the corner of Home: "Auburn Tigers · 8–4" and, below, the next
 * game ("Next · Sat, Nov 28 · 3:30 PM · at Alabama"), the score while a game is on, or the
 * opener of next season in the offseason. Times are in the TV's own time zone.
 */
final class Football {
    private static final String API = "https://site.api.espn.com/apis/site/v2/sports/football/college-football/teams/";
    private static final long REFRESH_MS = 30 * 60_000L;
    /** From shortly before kickoff until the game should be over, refresh this often for the score. */
    private static final long LIVE_REFRESH_MS = 4 * 60_000L;
    private static final long GAME_MS = 4 * 60 * 60_000L;
    /** Older readings are hidden rather than shown as current. */
    private static final long STALE_MS = 2 * 24 * 60 * 60_000L;
    private static final long RETRY_MS = 4 * 60_000L;

    private static final ExecutorService worker = Executors.newSingleThreadExecutor();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static boolean busy;
    private static long lastAttempt;

    private Football() {}

    static boolean enabled() { return Edition.FOOTBALL_TEAM != null; }

    /** The two lines to show, or null if there's no recent reading. */
    static String[] lines(Context c) {
        long at = Prefs.footballAt(c);
        if (!enabled() || at == 0 || System.currentTimeMillis() - at > STALE_MS) return null;
        return new String[]{Prefs.footballLine(c, 0), Prefs.footballLine(c, 1)};
    }

    /** Fetches if due; calls {@code done} on the main thread after a successful fetch. */
    static void refresh(Context context, final Runnable done) {
        if (!enabled()) return;
        final Context c = context.getApplicationContext();
        long now = System.currentTimeMillis();
        long kickoff = Prefs.footballKickoff(c);
        boolean gameTime = kickoff > 0 && now > kickoff - 10 * 60_000L && now < kickoff + GAME_MS;
        if (now - Prefs.footballAt(c) < (gameTime ? LIVE_REFRESH_MS : REFRESH_MS)) return;
        synchronized (Football.class) {
            if (busy || now - lastAttempt < RETRY_MS) return;
            busy = true;
            lastAttempt = now;
        }
        worker.execute(new Runnable() {
            @Override public void run() {
                boolean ok = false;
                try {
                    ok = fetch(c);
                } finally {
                    synchronized (Football.class) { busy = false; }
                }
                if (ok && done != null) main.post(done);
            }
        });
    }

    private static boolean fetch(Context c) {
        try {
            String id = Edition.FOOTBALL_TEAM;
            JSONObject team = new JSONObject(ArtSources.getString(API + id)).getJSONObject("team");
            String record = record(team);
            String first = Edition.FOOTBALL_NAME + (record == null ? "" : "  \u00b7  " + record);

            // The next game ESPN lists: upcoming, or on now.
            JSONObject next = null;
            JSONArray events = team.optJSONArray("nextEvent");
            if (events != null && events.length() > 0) next = events.getJSONObject(0);
            String state = next == null ? "post" : state(next);

            if ("in".equals(state)) {
                Prefs.setFootball(c, first, live(next, id), time(next));
                return true;
            }
            if ("pre".equals(state) && time(next) > System.currentTimeMillis() - GAME_MS) {
                String bowl = headline(next);
                Prefs.setFootball(c, first, "Next  \u00b7  " + (bowl == null ? "" : bowl + "  \u00b7  ")
                        + describe(next, id), time(next));
                return true;
            }

            // The season is over: look for the first game on a schedule, this year's or next.
            int year = Calendar.getInstance().get(Calendar.YEAR);
            JSONObject opener = null;
            for (int season = year; opener == null && season <= year + 1; season++) {
                opener = firstUpcoming(id, season);
            }
            String second = opener != null
                    ? "Season over  \u00b7  opener " + describe(opener, id)
                    : "Season over  \u00b7  next schedule not out yet";
            Prefs.setFootball(c, first, second, opener == null ? 0 : time(opener));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** The overall record as "8–4", or null if there isn't one yet (or it's 0–0). */
    private static String record(JSONObject team) {
        JSONObject rec = team.optJSONObject("record");
        JSONArray items = rec == null ? null : rec.optJSONArray("items");
        if (items == null) return null;
        String summary = null;
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            String type = item.optString("type");
            if (summary == null || "total".equals(type)) summary = item.optString("summary", null);
            if ("total".equals(type)) break;
        }
        if (summary == null || summary.isEmpty() || summary.equals("0-0")) return null;
        return summary.replace('-', '\u2013');
    }

    /** The game's billing, such as "TaxSlayer Gator Bowl", or null for a regular-season game. */
    private static String headline(JSONObject event) {
        JSONObject comp = competition(event);
        JSONArray notes = comp == null ? null : comp.optJSONArray("notes");
        if (notes == null || notes.length() == 0) return null;
        String h = notes.optJSONObject(0) == null ? "" : notes.optJSONObject(0).optString("headline", "");
        return h.isEmpty() ? null : h;
    }

    /** The first game of a season's schedule that hasn't started, or null. */
    private static JSONObject firstUpcoming(String id, int season) {
        try {
            JSONArray events = new JSONObject(ArtSources.getString(API + id + "/schedule?season=" + season))
                    .optJSONArray("events");
            if (events == null) return null;
            long now = System.currentTimeMillis();
            for (int i = 0; i < events.length(); i++) {
                JSONObject e = events.getJSONObject(i);
                if (time(e) > now && !"post".equals(state(e))) return e;
            }
        } catch (Exception ignored) {
            // No schedule for that season yet.
        }
        return null;
    }

    /** "Sat, Nov 28 · 3:30 PM · at Alabama", with "Time TBA" when ESPN has no kickoff time yet. */
    private static String describe(JSONObject event, String id) {
        long t = time(event);
        StringBuilder sb = new StringBuilder();
        if (t > 0) {
            sb.append(new SimpleDateFormat("EEE, MMM d", Locale.US).format(new Date(t)));
            sb.append("  \u00b7  ");
            if (timeValid(event)) {
                sb.append(new SimpleDateFormat("h:mm a", Locale.US).format(new Date(t)));
            } else {
                sb.append("Time TBA");
            }
            sb.append("  \u00b7  ");
        }
        JSONObject us = competitor(event, id, true);
        JSONObject them = competitor(event, id, false);
        JSONObject comp = competition(event);
        boolean neutral = comp != null && comp.optBoolean("neutralSite", false);
        boolean away = us != null && "away".equals(us.optString("homeAway")) && !neutral;
        sb.append(away ? "at " : "vs ").append(teamName(them));
        return sb.toString();
    }

    /** "Live  ·  AUB 21 – 14 ALA" (our score first). */
    private static String live(JSONObject event, String id) {
        JSONObject us = competitor(event, id, true);
        JSONObject them = competitor(event, id, false);
        return "Live  \u00b7  " + abbreviation(us) + " " + score(us) + " \u2013 " + score(them) + " " + abbreviation(them);
    }

    private static JSONObject competition(JSONObject event) {
        JSONArray comps = event.optJSONArray("competitions");
        return comps == null || comps.length() == 0 ? null : comps.optJSONObject(0);
    }

    /** Our side of the game ({@code ours}), or the opponent's. */
    private static JSONObject competitor(JSONObject event, String id, boolean ours) {
        JSONObject comp = competition(event);
        JSONArray list = comp == null ? null : comp.optJSONArray("competitors");
        if (list == null) return null;
        for (int i = 0; i < list.length(); i++) {
            JSONObject o = list.optJSONObject(i);
            if (o == null) continue;
            String teamId = o.optString("id", o.optJSONObject("team") == null ? "" : o.optJSONObject("team").optString("id"));
            if (id.equals(teamId) == ours) return o;
        }
        return null;
    }

    private static String teamName(JSONObject competitor) {
        JSONObject t = competitor == null ? null : competitor.optJSONObject("team");
        if (t == null) return "TBA";
        String name = t.optString("location", "");
        if (name.isEmpty()) name = t.optString("shortDisplayName", "");
        if (name.isEmpty()) name = t.optString("displayName", "TBA");
        return name;
    }

    private static String abbreviation(JSONObject competitor) {
        JSONObject t = competitor == null ? null : competitor.optJSONObject("team");
        return t == null ? "" : t.optString("abbreviation", teamName(competitor));
    }

    /** The score, which ESPN gives either as text or as {"value", "displayValue"}. */
    private static String score(JSONObject competitor) {
        if (competitor == null) return "0";
        JSONObject o = competitor.optJSONObject("score");
        if (o != null) return o.optString("displayValue", "0");
        String s = competitor.optString("score", "0");
        return s.isEmpty() ? "0" : s;
    }

    /** "pre", "in" or "post". */
    private static String state(JSONObject event) {
        JSONObject comp = competition(event);
        JSONObject status = comp == null ? null : comp.optJSONObject("status");
        if (status == null) status = event.optJSONObject("status");
        JSONObject type = status == null ? null : status.optJSONObject("type");
        if (type == null) return time(event) > System.currentTimeMillis() ? "pre" : "post";
        if (type.optBoolean("completed", false)) return "post";
        return type.optString("state", "pre");
    }

    private static boolean timeValid(JSONObject event) {
        JSONObject comp = competition(event);
        if (comp != null && comp.has("timeValid")) return comp.optBoolean("timeValid", true);
        return event.optBoolean("timeValid", true);
    }

    /** Kickoff in milliseconds, or 0 if ESPN's date can't be read. */
    static long time(JSONObject event) {
        String d = event.optString("date", "");
        String[] patterns = {"yyyy-MM-dd'T'HH:mm'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'", "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"};
        for (String p : patterns) {
            SimpleDateFormat f = new SimpleDateFormat(p, Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            f.setLenient(false);
            try {
                return f.parse(d).getTime();
            } catch (ParseException ignored) {
                // Try the next pattern.
            }
        }
        return 0;
    }
}
