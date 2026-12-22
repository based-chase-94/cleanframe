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
 * API (no key), for {@link FootballCorner}: the record, and the next game (its billing,
 * opponent and kickoff), the score while a game is on, or next season's opener in the
 * offseason. Kickoff is kept as a time and shown in the TV's own time zone.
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

    /** What the corner shows; see {@link #fetch}. */
    static final class Info {
        /** NEXT (a game coming up), LIVE (on now), OPENER (season over, next season's first game known) or OVER. */
        static final String NEXT = "next", LIVE = "live", OPENER = "opener", OVER = "over";
        String kind = OVER;
        /** "8–4", or null before the first game. */
        String record;
        /** The game's billing ("TaxSlayer Gator Bowl"), or null. */
        String event;
        /** "vs Louisville" / "at Alabama". */
        String opponent;
        /** "AUB 21 – 14 LOU" while live. */
        String score;
        long kickoff;
        boolean timeValid;

        JSONObject toJson() throws org.json.JSONException {
            return new JSONObject().put("kind", kind).put("record", record).put("event", event)
                    .put("opponent", opponent).put("score", score).put("kickoff", kickoff).put("timeValid", timeValid);
        }

        static Info fromJson(String json) {
            try {
                JSONObject o = new JSONObject(json);
                Info i = new Info();
                i.kind = o.optString("kind", OVER);
                i.record = o.isNull("record") ? null : o.optString("record", null);
                i.event = o.isNull("event") ? null : o.optString("event", null);
                i.opponent = o.isNull("opponent") ? null : o.optString("opponent", null);
                i.score = o.isNull("score") ? null : o.optString("score", null);
                i.kickoff = o.optLong("kickoff", 0);
                i.timeValid = o.optBoolean("timeValid", true);
                return i;
            } catch (Exception e) {
                return null;
            }
        }
    }

    /** The latest reading, or null if there's no recent one. */
    static Info current(Context c) {
        long at = Prefs.footballAt(c);
        if (!enabled() || at == 0 || System.currentTimeMillis() - at > STALE_MS) return null;
        return Info.fromJson(Prefs.footballJson(c));
    }

    /** Whole calendar days from today to {@code time}, in the TV's time zone; 0 on the day itself. */
    static int daysUntil(long time) {
        Calendar now = Calendar.getInstance();
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(time);
        long diff = startOfDay(then) - startOfDay(now);
        return (int) Math.max(0, Math.round(diff / (24 * 3_600_000.0)));
    }

    private static long startOfDay(Calendar c) {
        Calendar d = (Calendar) c.clone();
        d.set(Calendar.HOUR_OF_DAY, 0);
        d.set(Calendar.MINUTE, 0);
        d.set(Calendar.SECOND, 0);
        d.set(Calendar.MILLISECOND, 0);
        return d.getTimeInMillis();
    }

    /**
     * The Saturday before Labor Day (the first Monday of September), when most seasons open,
     * this year or, once that has passed, next year. Only a placeholder until ESPN lists the
     * real opener.
     */
    static long usualOpener() {
        Calendar now = Calendar.getInstance();
        for (int year = now.get(Calendar.YEAR); ; year++) {
            Calendar d = Calendar.getInstance();
            d.clear();
            d.set(year, Calendar.SEPTEMBER, 1, 12, 0);
            while (d.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) d.add(Calendar.DAY_OF_MONTH, 1);
            d.add(Calendar.DAY_OF_MONTH, -2);
            if (d.getTimeInMillis() > now.getTimeInMillis()) return d.getTimeInMillis();
        }
    }

    /** "Wed, Dec 30 · 11:30 AM", or "Wed, Dec 30 · Time TBA". */
    static String when(Info i) {
        Date d = new Date(i.kickoff);
        return new SimpleDateFormat("EEE, MMM d", Locale.US).format(d) + "  \u00b7  "
                + (i.timeValid ? new SimpleDateFormat("h:mm a", Locale.US).format(d) : "Time TBA");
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
            Info info = new Info();
            info.record = record(team);

            // The next game ESPN lists: upcoming, or on now.
            JSONObject next = null;
            JSONArray events = team.optJSONArray("nextEvent");
            if (events != null && events.length() > 0) next = events.getJSONObject(0);
            String state = next == null ? "post" : state(next);

            JSONObject game = null;
            if ("in".equals(state)) {
                info.kind = Info.LIVE;
                info.score = score(next, id);
                game = next;
            } else if ("pre".equals(state) && time(next) > System.currentTimeMillis() - GAME_MS) {
                info.kind = Info.NEXT;
                game = next;
            } else {
                // The season is over: look for the first game on a schedule, this year's or next.
                int year = Calendar.getInstance().get(Calendar.YEAR);
                for (int season = year; game == null && season <= year + 1; season++) game = firstUpcoming(id, season);
                info.kind = game == null ? Info.OVER : Info.OPENER;
                // With no opener listed yet, count down to the usual first Saturday of the season.
                if (game == null) info.kickoff = usualOpener();
            }
            if (game != null) {
                info.event = headline(game);
                info.opponent = opponent(game, id);
                info.kickoff = time(game);
                info.timeValid = timeValid(game);
            }
            Prefs.setFootball(c, info.toJson().toString(), info.kickoff);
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

    /** "vs Louisville", or "at Alabama" for a road game. */
    private static String opponent(JSONObject event, String id) {
        JSONObject us = competitor(event, id, true);
        JSONObject them = competitor(event, id, false);
        JSONObject comp = competition(event);
        boolean neutral = comp != null && comp.optBoolean("neutralSite", false);
        boolean away = us != null && "away".equals(us.optString("homeAway")) && !neutral;
        return (away ? "at " : "vs ") + teamName(them);
    }

    /** "AUB 21 – 14 LOU" (our score first). */
    private static String score(JSONObject event, String id) {
        JSONObject us = competitor(event, id, true);
        JSONObject them = competitor(event, id, false);
        return abbreviation(us) + " " + points(us) + " \u2013 " + points(them) + " " + abbreviation(them);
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

    /** A side's points, which ESPN gives either as text or as {"value", "displayValue"}. */
    private static String points(JSONObject competitor) {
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
