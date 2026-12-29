package com.tournaments.chachhaesports.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import org.json.JSONObject;

public class IgnCacheManager {
    private static final String PREF_NAME = "IgnCachePrefs";
    private static IgnCacheManager instance;
    private final SharedPreferences prefs;

    private IgnCacheManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized IgnCacheManager getInstance(Context context) {
        if (instance == null) {
            instance = new IgnCacheManager(context);
        }
        return instance;
    }

    public CachedIgn get(String uid) {
        if (TextUtils.isEmpty(uid)) return null;
        String jsonStr = prefs.getString(uid.trim(), null);
        if (jsonStr == null) return null;
        try {
            JSONObject obj = new JSONObject(jsonStr);
            String ign = obj.getString("ign");
            long lastUpdated = obj.getLong("lastUpdated");
            return new CachedIgn(ign, lastUpdated);
        } catch (Exception e) {
            return null;
        }
    }

    public void put(String uid, String ign) {
        if (TextUtils.isEmpty(uid) || TextUtils.isEmpty(ign)) return;
        try {
            JSONObject obj = new JSONObject();
            obj.put("ign", ign.trim());
            obj.put("lastUpdated", System.currentTimeMillis());
            prefs.edit().putString(uid.trim(), obj.toString()).apply();
        } catch (Exception ignored) {}
    }

    public static class CachedIgn {
        public final String ign;
        public final long lastUpdated;

        public CachedIgn(String ign, long lastUpdated) {
            this.ign = ign;
            this.lastUpdated = lastUpdated;
        }
    }
}
