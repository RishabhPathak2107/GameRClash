package com.tournaments.chachhaesports;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.tournaments.chachhaesports.Adapters.MissionAdapter;
import com.tournaments.chachhaesports.Models.MissionModel;
import com.tournaments.chachhaesports.Models.txnModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class MissionsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MissionAdapter adapter;
    private final ArrayList<MissionModel> missionList = new ArrayList<>();
    private DatabaseReference userRef;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_missions);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        int statusBarHeight = (resourceId > 0) ? getResources().getDimensionPixelSize(resourceId) : 0;
        toolbar.setPadding(0, statusBarHeight, 0, 0);
        toolbar.setClipToPadding(false);

        ImageView backBtn = findViewById(R.id.back_button);
        backBtn.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewMissions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MissionAdapter(this, missionList, this::claimMissionReward);
        recyclerView.setAdapter(adapter);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = currentUser.getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        loadMissionsData();
    }

    private void loadMissionsData() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                DataSnapshot missionsSnap = snapshot.child("missions");

                long matchesPlayed = missionsSnap.child("matches_played").getValue(Long.class) != null ? missionsSnap.child("matches_played").getValue(Long.class) : 0;
                long matchesWon = missionsSnap.child("rank1").getValue(Long.class) != null ? missionsSnap.child("rank1").getValue(Long.class) : 0;
                long top3Finishes = missionsSnap.child("rank3").getValue(Long.class) != null ? missionsSnap.child("rank3").getValue(Long.class) : 0;
                long kills = missionsSnap.child("kills").getValue(Long.class) != null ? missionsSnap.child("kills").getValue(Long.class) : 0;
                long dailyCoins = missionsSnap.child("daily_coins").getValue(Long.class) != null ? missionsSnap.child("daily_coins").getValue(Long.class) : 0;

                missionList.clear();

                // Define 10 Missions
                missionList.add(createMission("play_1st_match", "First Blood", "Play your 1st Tournament Match", 1.0, 1, (int) matchesPlayed, missionsSnap));
                missionList.add(createMission("play_10_matches", "Veteran Warrior", "Play 10 Tournament Matches", 5.0, 10, (int) matchesPlayed, missionsSnap));
                missionList.add(createMission("play_50_matches", "Century Grinder", "Play 50 Tournament Matches", 10.0, 50, (int) matchesPlayed, missionsSnap));
                missionList.add(createMission("win_1st_match", "Champion Mindset", "Achieve Rank 1 in any match", 2.0, 1, (int) matchesWon, missionsSnap));
                missionList.add(createMission("top_3_finish", "Podium Finisher", "Achieve Top 3 in 1 match", 1.0, 1, (int) top3Finishes, missionsSnap));
                missionList.add(createMission("top_10_finishes", "Elite Finalist", "Achieve Top 3 in 3 matches", 5.0, 3, (int) top3Finishes, missionsSnap));
                missionList.add(createMission("kills_10", "Assassin", "Score a total of 10 Kills across matches", 2.0, 10, (int) kills, missionsSnap));
                missionList.add(createMission("kills_50", "Killing Machine", "Score a total of 50 Kills across matches", 5.0, 50, (int) kills, missionsSnap));
                missionList.add(createMission("coins_500", "Coin Collector", "Earn 500 daily coins", 25.0, 500, (int) dailyCoins, missionsSnap));
                missionList.add(createMission("coins_2000", "High Roller", "Earn 2,000 daily coins", 100.0, 2000, (int) dailyCoins, missionsSnap));

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MissionsActivity.this, "Failed to load missions", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private MissionModel createMission(String id, String title, String desc, double reward, int target, int currentProgress, DataSnapshot missionsSnap) {
        boolean claimed = false;
        if (missionsSnap.exists() && missionsSnap.child(id).child("claimed").exists()) {
            Boolean c = missionsSnap.child(id).child("claimed").getValue(Boolean.class);
            if (c != null) claimed = c;
        }

        MissionModel model = new MissionModel();
        model.setMissionId(id);
        model.setTitle(title);
        model.setDescription(desc);
        model.setRewardAmount(reward);
        model.setTargetCount(target);
        model.setCurrentProgress(currentProgress);
        model.setClaimed(claimed);
        return model;
    }

    private void claimMissionReward(MissionModel mission) {
        if (mission.isClaimed() || !mission.isCompleted()) return;

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference();

        // 1. Mark mission as claimed in Firebase
        dbRef.child("users").child(userId).child("missions").child(mission.getMissionId()).child("claimed").setValue(true);

        // 2. Add reward to deposit wallet using transaction
        dbRef.child("users").child(userId).child("deposit").runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Double currentDeposit = currentData.getValue(Double.class);
                if (currentDeposit == null) {
                    Long currentLong = currentData.getValue(Long.class);
                    currentDeposit = currentLong != null ? currentLong.doubleValue() : 0.0;
                }
                currentData.setValue(currentDeposit + mission.getRewardAmount());
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                if (committed) {
                    // 3. Add transaction record
                    long timestamp = System.currentTimeMillis();
                    String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date(timestamp));
                    String txnId = "MSN" + (100000 + new Random().nextInt(900000));

                    txnModel txn = new txnModel(date, "Mission Reward: " + mission.getTitle(), String.valueOf(mission.getRewardAmount()), txnId, "success");
                    txn.setDepositUsed("0.0");
                    txn.setWinningUsed("0.0");
                    txn.setBonusUsed("0.0");
                    txn.setWalletType("Deposit Cash");
                    txn.setTimestamp(timestamp);

                    dbRef.child("transactions").child(userId).child(String.valueOf(timestamp)).setValue(txn);

                    Toast.makeText(MissionsActivity.this, "🎉 Reward Claimed! ₹" + (int) mission.getRewardAmount() + " added to Deposit Wallet.", Toast.LENGTH_LONG).show();

                    // Reload data
                    loadMissionsData();
                } else {
                    Toast.makeText(MissionsActivity.this, "Failed to claim reward. Try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
