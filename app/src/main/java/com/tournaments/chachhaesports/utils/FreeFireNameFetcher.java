package com.tournaments.chachhaesports.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FreeFireNameFetcher {

    private static final String TAG = "FreeFireNameFetcher";
    private static final ExecutorService executor = Executors.newFixedThreadPool(4);
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final ConcurrentHashMap<String, Boolean> activeRequests = new ConcurrentHashMap<>();

    // Dynamic API Key Pool loaded from Firebase `AppDetails/apiKeys`
    private static final List<String> apiKeysList = new ArrayList<>();
    private static int currentKeyIndex = 0;
    private static long lastKeysFetchTime = 0;
    private static final long KEYS_CACHE_TTL = 10 * 60 * 1000; // 10 minutes cache

    public interface FetchCallback {
        void onSuccess(String uid, String inGameName);
        void onError(String errorMsg);
    }

    public static void fetchInGameName(Context context, String uid, boolean bypassCache, FetchCallback callback) {
        if (uid == null || uid.trim().isEmpty() || !TextUtils.isDigitsOnly(uid)) {
            if (callback != null) callback.onError("Invalid UID");
            return;
        }

        String cleanUid = uid.trim();

        // 1. Check Local Cache first if not bypassing
        if (!bypassCache) {
            IgnCacheManager.CachedIgn cached = IgnCacheManager.getInstance(context).get(cleanUid);
            if (cached != null && !TextUtils.isEmpty(cached.ign)) {
                Log.d(TAG, "Local Cache HIT for UID " + cleanUid + ": " + cached.ign);
                if (callback != null) callback.onSuccess(cleanUid, cached.ign);
                return;
            }
        }

        // Prevent duplicate simultaneous requests for the same UID
        if (activeRequests.containsKey(cleanUid)) {
            executor.execute(() -> {
                try { Thread.sleep(300); } catch (Exception ignored) {}
                IgnCacheManager.CachedIgn cached = IgnCacheManager.getInstance(context).get(cleanUid);
                if (cached != null && !TextUtils.isEmpty(cached.ign)) {
                    mainHandler.post(() -> {
                        if (callback != null) callback.onSuccess(cleanUid, cached.ign);
                    });
                } else {
                    checkFirebaseRoute(context, cleanUid, callback);
                }
            });
            return;
        }

        checkFirebaseRoute(context, cleanUid, callback);
    }

    private static void checkFirebaseRoute(Context context, String cleanUid, FetchCallback callback) {
        activeRequests.put(cleanUid, true);

        // 2. Check Firebase route `playerUid/{uid}`
        DatabaseReference playerUidRef = FirebaseDatabase.getInstance().getReference("playerUid").child(cleanUid);
        playerUidRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.getValue(String.class) != null) {
                    String rawVal = snapshot.getValue(String.class);
                    String firebaseIgn = rawVal != null ? rawVal.trim() : "";
                    if (!firebaseIgn.isEmpty()) {
                        Log.d(TAG, "Firebase playerUid HIT for UID " + cleanUid + ": " + firebaseIgn);
                        activeRequests.remove(cleanUid);
                        IgnCacheManager.getInstance(context).put(cleanUid, firebaseIgn);
                        if (callback != null) callback.onSuccess(cleanUid, firebaseIgn);
                        return;
                    }
                }

                // 3. If not in Firebase, fetch API keys and call Gameskinbo API
                loadApiKeysAndFetch(context, cleanUid, callback);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                loadApiKeysAndFetch(context, cleanUid, callback);
            }
        });
    }

    private static synchronized void loadApiKeysAndFetch(Context context, String cleanUid, FetchCallback callback) {
        long currentTime = System.currentTimeMillis();
        if (!apiKeysList.isEmpty() && (currentTime - lastKeysFetchTime < KEYS_CACHE_TTL)) {
            doApiFetchWithRoundRobin(context, cleanUid, callback);
            return;
        }

        // Fetch API keys from Firebase `AppDetails/apiKeys`
        DatabaseReference keysRef = FirebaseDatabase.getInstance().getReference("AppDetails").child("apiKeys");
        keysRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                apiKeysList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        String key = child.getKey(); // Format: AppDetails/apiKeys/{key}: true
                        if (!TextUtils.isEmpty(key)) {
                            apiKeysList.add(key.trim());
                        }
                    }
                }
                lastKeysFetchTime = System.currentTimeMillis();

                // Fallback default key if Firebase list is empty
                if (apiKeysList.isEmpty()) {
                    apiKeysList.add("2AYTG5FE7Q-1RG08XQ39t9VCCIXVXHCxE_ou2LVzUp8");
                }

                doApiFetchWithRoundRobin(context, cleanUid, callback);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (apiKeysList.isEmpty()) {
                    apiKeysList.add("2AYTG5FE7Q-1RG08XQ39t9VCCIXVXHCxE_ou2LVzUp8");
                }
                doApiFetchWithRoundRobin(context, cleanUid, callback);
            }
        });
    }

    private static synchronized String getNextApiKey() {
        if (apiKeysList.isEmpty()) {
            return "2AYTG5FE7Q-1RG08XQ39t9VCCIXVXHCxE_ou2LVzUp8";
        }
        String key = apiKeysList.get(currentKeyIndex % apiKeysList.size());
        currentKeyIndex++;
        return key;
    }

    private static void doApiFetchWithRoundRobin(Context context, String cleanUid, FetchCallback callback) {
        executor.execute(() -> {
            String ign = null;
            int maxAttempts = Math.max(1, apiKeysList.size());
            int attempt = 0;

            while (attempt < maxAttempts) {
                String apiKey = getNextApiKey();
                attempt++;
                try {
                    String endpoint = "https://api.gameskinbo.com/ff-info/get?uid=" + cleanUid + "&region=IND";
                    URL url = new URL(endpoint);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("x-api-key", apiKey);
                    conn.setRequestProperty("Accept", "application/json");
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);

                    int responseCode = conn.getResponseCode();
                    if (responseCode == 200) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sb.append(line);
                        }
                        reader.close();

                        JSONObject jsonResponse = new JSONObject(sb.toString());

                        if (jsonResponse.has("AccountInfo")) {
                            JSONObject accountInfo = jsonResponse.getJSONObject("AccountInfo");
                            if (accountInfo.has("AccountName")) {
                                ign = accountInfo.getString("AccountName");
                        }
                        }
                        if (TextUtils.isEmpty(ign) && jsonResponse.has("nickname")) {
                            ign = jsonResponse.getString("nickname");
                        }
                        if (TextUtils.isEmpty(ign) && jsonResponse.has("name")) {
                            ign = jsonResponse.getString("name");
                        }

                        if (!TextUtils.isEmpty(ign)) {
                            break; // Success! Exit loop
                        }
                    } else {
                        Log.e(TAG, "API Error Response Code: " + responseCode);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "API Fetch failed: " + e.getMessage());
                }
            }

            activeRequests.remove(cleanUid);

            if (ign != null && !ign.trim().isEmpty()) {
                String finalIgn = ign.trim();
                IgnCacheManager.getInstance(context).put(cleanUid, finalIgn);
                FirebaseDatabase.getInstance().getReference("playerUid").child(cleanUid).setValue(finalIgn);

                mainHandler.post(() -> {
                    if (callback != null) callback.onSuccess(cleanUid, finalIgn);
                });
            } else {
                mainHandler.post(() -> {
                    if (callback != null) callback.onError("Player not found for UID: " + cleanUid);
                });
            }
        });
    }
}
