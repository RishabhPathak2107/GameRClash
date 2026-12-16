package com.tournaments.chachhaesports;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.tournaments.chachhaesports.Adapters.LeaderboardAdapter;
import com.tournaments.chachhaesports.Models.LeaderboardModel;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Collections;

import de.hdodenhof.circleimageview.CircleImageView;

public class leaderboard extends AppCompatActivity {

    private RecyclerView leaderboardList;
    private ArrayList<LeaderboardModel> leaderboardData = new ArrayList<>();
    private LeaderboardAdapter adapter;
    Toolbar toolbar;
    ImageView back_btn;

    private TextView firstName, secondName, thirdName, firstScore, secondScore, thirdScore;
    private CircleImageView rank1Img, rank2Img, rank3Img;
    private LinearLayout rank2Layout, rank3Layout;
    private String currentUsername = "";

    private TextView tabDaily, tabWeekly, tabLifetime;
    private String currentFilter = "lifetime";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);
        back_btn = findViewById(R.id.back_button);
        back_btn.setOnClickListener(v -> finish());

        toolbar = findViewById(R.id.toolbar);
        int statusBarHeight = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            statusBarHeight = getResources().getDimensionPixelSize(resourceId);
        }
        toolbar.setPadding(0, statusBarHeight, 0, 0);
        toolbar.setClipToPadding(false);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Filter Tabs
        tabDaily = findViewById(R.id.tabDaily);
        tabWeekly = findViewById(R.id.tabWeekly);
        tabLifetime = findViewById(R.id.tabLifetime);

        tabDaily.setOnClickListener(v -> selectFilterTab("daily"));
        tabWeekly.setOnClickListener(v -> selectFilterTab("weekly"));
        tabLifetime.setOnClickListener(v -> selectFilterTab("lifetime"));

        leaderboardList = findViewById(R.id.leaderboard_list);
        leaderboardList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LeaderboardAdapter(this, leaderboardData);
        leaderboardList.setAdapter(adapter);

        // Top 3 views
        firstName = findViewById(R.id.first_name);
        secondName = findViewById(R.id.second_name);
        thirdName = findViewById(R.id.third_name);
        firstScore = findViewById(R.id.first_score);
        secondScore = findViewById(R.id.second_score);
        thirdScore = findViewById(R.id.third_score);

        rank1Img = findViewById(R.id.rank1_img);
        rank2Img = findViewById(R.id.rank2_img);
        rank3Img = findViewById(R.id.rank3_img);

        // Layouts to hide if needed
        rank2Layout = findViewById(R.id.rank2_layout);
        rank3Layout = findViewById(R.id.rank3_layout);

        // Fetch current user username for highlighting "You"
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseDatabase.getInstance().getReference().child("users").child(uid)
                    .child("username").addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                currentUsername = snapshot.getValue(String.class);
                                adapter.setCurrentUsername(currentUsername);
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
        }

        loadLeaderboard();
    }

    private void selectFilterTab(String filter) {
        if (currentFilter.equalsIgnoreCase(filter)) return;
        currentFilter = filter;

        tabDaily.setBackground(null);
        tabDaily.setTextColor(android.graphics.Color.parseColor("#A0AEC0"));

        tabWeekly.setBackground(null);
        tabWeekly.setTextColor(android.graphics.Color.parseColor("#A0AEC0"));

        tabLifetime.setBackground(null);
        tabLifetime.setTextColor(android.graphics.Color.parseColor("#A0AEC0"));

        if ("daily".equalsIgnoreCase(filter)) {
            tabDaily.setBackgroundResource(R.drawable.bg_tab_selected);
            tabDaily.setTextColor(android.graphics.Color.WHITE);
        } else if ("weekly".equalsIgnoreCase(filter)) {
            tabWeekly.setBackgroundResource(R.drawable.bg_tab_selected);
            tabWeekly.setTextColor(android.graphics.Color.WHITE);
        } else {
            tabLifetime.setBackgroundResource(R.drawable.bg_tab_selected);
            tabLifetime.setTextColor(android.graphics.Color.WHITE);
        }

        adapter.setFilterMode(currentFilter);
        loadLeaderboard();
    }

    private int getScoreForFilter(LeaderboardModel model) {
        if ("daily".equalsIgnoreCase(currentFilter)) {
            return model.getDaily_coins();
        } else if ("weekly".equalsIgnoreCase(currentFilter)) {
            return model.getWeekly_coins();
        }
        return model.getTotal_coins();
    }

    private void loadLeaderboard() {
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("users");

        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                leaderboardData.clear();
                ArrayList<LeaderboardModel> tempList = new ArrayList<>();

                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    LeaderboardModel model = userSnap.getValue(LeaderboardModel.class);
                    if (model != null) {
                        tempList.add(model);
                    }
                }

                // Sort descending by score based on current filter in Java (highest points first)
                Collections.sort(tempList, (u1, u2) -> Integer.compare(getScoreForFilter(u2), getScoreForFilter(u1)));

                // Top 1
                if (tempList.size() > 0) {
                    LeaderboardModel first = tempList.get(0);
                    firstName.setText(first.getName());
                    firstScore.setText(getScoreForFilter(first) + " pts");
                    String profileUrl = first.getProfileImg();
                    if (profileUrl != null && !profileUrl.isEmpty() && !isFinishing() && !isDestroyed()) {
                        Glide.with(leaderboard.this).load(profileUrl).placeholder(R.drawable.sample_avatar).error(R.drawable.sample_avatar).into(rank1Img);
                    } else {
                        rank1Img.setImageResource(R.drawable.sample_avatar);
                    }
                } else {
                    firstName.setText("-");
                    firstScore.setText("0 pts");
                    rank1Img.setImageResource(R.drawable.sample_avatar);
                }

                // Top 2
                if (tempList.size() > 1) {
                    LeaderboardModel second = tempList.get(1);
                    secondName.setText(second.getName());
                    secondScore.setText(getScoreForFilter(second) + " pts");
                    String profileUrl = second.getProfileImg();
                    if (profileUrl != null && !profileUrl.isEmpty() && !isFinishing() && !isDestroyed()) {
                        Glide.with(leaderboard.this).load(profileUrl).placeholder(R.drawable.sample_avatar).error(R.drawable.sample_avatar).into(rank2Img);
                    } else {
                        rank2Img.setImageResource(R.drawable.sample_avatar);
                    }
                    rank2Layout.setVisibility(View.VISIBLE);
                } else {
                    rank2Layout.setVisibility(View.GONE);
                }

                // Top 3
                if (tempList.size() > 2) {
                    LeaderboardModel third = tempList.get(2);
                    thirdName.setText(third.getName());
                    thirdScore.setText(getScoreForFilter(third) + " pts");
                    String profileUrl = third.getProfileImg();
                    if (profileUrl != null && !profileUrl.isEmpty() && !isFinishing() && !isDestroyed()) {
                        Glide.with(leaderboard.this).load(profileUrl).placeholder(R.drawable.sample_avatar).error(R.drawable.sample_avatar).into(rank3Img);
                    } else {
                        rank3Img.setImageResource(R.drawable.sample_avatar);
                    }
                    rank3Layout.setVisibility(View.VISIBLE);
                } else {
                    rank3Layout.setVisibility(View.GONE);
                }

                // Add ranks 4 onward (up to top 10)
                if (tempList.size() > 3) {
                    int limit = Math.min(tempList.size(), 10);
                    leaderboardData.addAll(tempList.subList(3, limit));
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle failure
            }
        });
    }
}
