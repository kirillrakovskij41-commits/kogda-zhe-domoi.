package com.kogdazhedomoi;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;

public final class ScheduleStore {
    private static final String PREFS = "schedule_data";
    private static final String KEY = "lessons_json";
    private ScheduleStore() {}

    public static String[][] load(Context context, String[][] fallback) {
        String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null);
        if (raw == null) return copy(fallback);
        try {
            JSONArray days = new JSONArray(raw);
            if (days.length() != 5) return copy(fallback);
            String[][] result = new String[5][];
            for (int d = 0; d < 5; d++) {
                JSONArray entries = days.getJSONArray(d);
                result[d] = new String[entries.length()];
                for (int i = 0; i < entries.length(); i++) result[d][i] = entries.getString(i);
            }
            return result;
        } catch (JSONException e) {
            return copy(fallback);
        }
    }

    public static void save(Context context, String[][] lessons) {
        JSONArray days = new JSONArray();
        for (String[] day : lessons) {
            JSONArray entries = new JSONArray();
            for (String lesson : day) entries.put(lesson);
            days.put(entries);
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY, days.toString()).apply();
    }

    private static String[][] copy(String[][] source) {
        String[][] result = new String[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }
}
