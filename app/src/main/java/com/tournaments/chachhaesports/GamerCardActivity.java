package com.tournaments.chachhaesports;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.tournaments.chachhaesports.Models.txnModel;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class GamerCardActivity extends AppCompatActivity {

    private ImageView backBtn, ivChatUser;
    private CircleImageView cardProfileImg;
    private TextView tvPlayerTag, cardName, cardUsername, tvMemberSince, cardBio, tvPrimaryRole, tvInGameId;
    private TextView cardMatchesPlayed, cardMatchesWon, cardTop3, cardMvp;
    private TextView cardTotalKills, cardAvgKills, cardWinRate, cardPrizeEarned;
    private TextView tabBr, tabCs, tabLw;
    private Button btnShareCard, btnChatCard;

    private DatabaseReference userRef;
    private String targetUserId = "";
    private String currentMode = "br"; // "br", "cs", "lw"
    private String shareTextSummary = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gamer_card);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        int statusBarHeight = (resourceId > 0) ? getResources().getDimensionPixelSize(resourceId) : 0;
        toolbar.setPadding(0, statusBarHeight, 0, 0);
        toolbar.setClipToPadding(false);

        backBtn = findViewById(R.id.back_button);
        backBtn.setOnClickListener(v -> finish());

        ivChatUser = findViewById(R.id.ivChatUser);
        cardProfileImg = findViewById(R.id.cardProfileImg);
        tvPlayerTag = findViewById(R.id.tvPlayerTag);
        cardName = findViewById(R.id.cardName);
        cardUsername = findViewById(R.id.cardUsername);
        tvMemberSince = findViewById(R.id.tvMemberSince);
        cardBio = findViewById(R.id.cardBio);
        tvPrimaryRole = findViewById(R.id.tvPrimaryRole);
        tvInGameId = findViewById(R.id.tvInGameId);

        // Stats Views
        cardMatchesPlayed = findViewById(R.id.cardMatchesPlayed);
        cardMatchesWon = findViewById(R.id.cardMatchesWon);
        cardTop3 = findViewById(R.id.cardTop3);
        cardMvp = findViewById(R.id.cardMvp);
        cardTotalKills = findViewById(R.id.cardTotalKills);
        cardAvgKills = findViewById(R.id.cardAvgKills);
        cardWinRate = findViewById(R.id.cardWinRate);
        cardPrizeEarned = findViewById(R.id.cardPrizeEarned);

        // Game Mode Tabs
        tabBr = findViewById(R.id.tabBr);
        tabCs = findViewById(R.id.tabCs);
        tabLw = findViewById(R.id.tabLw);

        tabBr.setOnClickListener(v -> switchGameMode("br"));
        tabCs.setOnClickListener(v -> switchGameMode("cs"));
        tabLw.setOnClickListener(v -> switchGameMode("lw"));

        btnShareCard = findViewById(R.id.btnShareCard);
        btnChatCard = findViewById(R.id.btnChatCard);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String currentAuthUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Check if current user is listed before allowing profile inspection
        FirebaseDatabase.getInstance().getReference("users").child(currentAuthUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Boolean isListed = snapshot.child("isListed").getValue(Boolean.class);
                        if (isListed == null || !isListed) {
                            showProAccessLockedDialog(currentAuthUid);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        targetUserId = getIntent().getStringExtra("userId");
        if (targetUserId == null || targetUserId.isEmpty()) {
            targetUserId = currentAuthUid;
        }

        // If viewing another user, show chat icon and chat button
        if (!targetUserId.equals(currentAuthUid)) {
            ivChatUser.setVisibility(View.VISIBLE);
            btnChatCard.setVisibility(View.VISIBLE);

            View.OnClickListener chatClickListener = v -> {
                Intent intent = new Intent(GamerCardActivity.this, chatMessage.class);
                intent.putExtra("receiverUserId", targetUserId);
                startActivity(intent);
            };

            ivChatUser.setOnClickListener(chatClickListener);
            btnChatCard.setOnClickListener(chatClickListener);
        }

        userRef = FirebaseDatabase.getInstance().getReference("users").child(targetUserId);

        loadUserDataFromFirebase();

        btnShareCard.setOnClickListener(v -> shareGamerCardImage());
    }

    private void switchGameMode(String mode) {
        if (currentMode.equalsIgnoreCase(mode)) return;
        currentMode = mode;

        tabBr.setBackground(null);
        tabBr.setTextColor(Color.parseColor("#A0AEC0"));

        tabCs.setBackground(null);
        tabCs.setTextColor(Color.parseColor("#A0AEC0"));

        tabLw.setBackground(null);
        tabLw.setTextColor(Color.parseColor("#A0AEC0"));

        if ("br".equalsIgnoreCase(mode)) {
            tabBr.setBackgroundResource(R.drawable.bg_tab_selected);
            tabBr.setTextColor(Color.WHITE);
        } else if ("cs".equalsIgnoreCase(mode)) {
            tabCs.setBackgroundResource(R.drawable.bg_tab_selected);
            tabCs.setTextColor(Color.WHITE);
        } else {
            tabLw.setBackgroundResource(R.drawable.bg_tab_selected);
            tabLw.setTextColor(Color.WHITE);
        }

        loadUserDataFromFirebase();
    }

    private void shareGamerCardImage() {
        View cardView = findViewById(R.id.cardContainerLayout);
        if (cardView == null) {
            Toast.makeText(this, "Card view not found", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Generating Gamer Card image...", Toast.LENGTH_SHORT).show();

        cardView.post(() -> {
            try {
                Bitmap bitmap = Bitmap.createBitmap(cardView.getWidth(), cardView.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                Drawable bg = cardView.getBackground();
                if (bg != null) {
                    bg.draw(canvas);
                } else {
                    canvas.drawColor(Color.parseColor("#0F172A"));
                }
                cardView.draw(canvas);

                new Thread(() -> {
                    try {
                        File cachePath = new File(getCacheDir(), "images");
                        boolean ignored = cachePath.mkdirs();
                        File file = new File(cachePath, "gamer_identity_card.png");
                        FileOutputStream stream = new FileOutputStream(file);
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                        stream.close();

                        Uri imageUri = FileProvider.getUriForFile(GamerCardActivity.this, getPackageName() + ".fileprovider", file);

                        runOnUiThread(() -> {
                            Intent shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("image/png");
                            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
                            shareIntent.putExtra(Intent.EXTRA_TEXT, "🎮 My Esports Gamer Identity Card - Chachha Esports 🏆\nJoin & Compete Now!");
                            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            startActivity(Intent.createChooser(shareIntent, "Share Gamer ID Card Image"));
                        });
                    } catch (Exception ex) {
                        runOnUiThread(() -> Toast.makeText(GamerCardActivity.this, "Error saving image: " + ex.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                }).start();

            } catch (Exception e) {
                Toast.makeText(GamerCardActivity.this, "Error rendering card: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUserDataFromFirebase() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                // 1. Ensure missing Phase 1 fields are safely populated if absent
                String playerTag = snapshot.child("playerTag").getValue(String.class);
                if (playerTag == null || playerTag.isEmpty()) {
                    playerTag = "GC-" + (10000 + new java.util.Random().nextInt(90000));
                    userRef.child("playerTag").setValue(playerTag);
                }

                Long registeredAt = snapshot.child("registeredAt").getValue(Long.class);
                if (registeredAt == null || registeredAt == 0) {
                    registeredAt = System.currentTimeMillis();
                    userRef.child("registeredAt").setValue(registeredAt);
                }

                String bio = snapshot.child("bio").getValue(String.class);
                if (bio == null) bio = "Esports Tournament Player";

                String primaryRole = snapshot.child("primaryRole").getValue(String.class);
                if (primaryRole == null) {
                    primaryRole = snapshot.child("primaryGame").getValue(String.class);
                }
                if (primaryRole == null) primaryRole = "Rusher";

                String inGameId = snapshot.child("inGameId").getValue(String.class);
                if (inGameId == null) inGameId = "Not Set";

                String fname = snapshot.child("fname").getValue(String.class);
                String lname = snapshot.child("lname").getValue(String.class);
                String name = ((fname != null ? fname : "") + " " + (lname != null ? lname : "")).trim();
                if (name.isEmpty()) name = "Esports Player";

                String username = snapshot.child("username").getValue(String.class);
                if (username == null) username = "player";

                // Bind Profile Info to UI
                tvPlayerTag.setText(playerTag);
                cardName.setText(name);
                cardUsername.setText("@" + username);

                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                tvMemberSince.setText("Member Since: " + sdf.format(new Date(registeredAt)));

                cardBio.setText(bio);
                tvPrimaryRole.setText(primaryRole);
                tvInGameId.setText(inGameId);

                // Profile Image
                String profileUrl = snapshot.child("profileImg").getValue(String.class);
                if (profileUrl == null || profileUrl.isEmpty()) {
                    profileUrl = snapshot.child("profile").getValue(String.class);
                }
                if (profileUrl != null && !profileUrl.isEmpty() && !isFinishing() && !isDestroyed()) {
                    Glide.with(GamerCardActivity.this)
                            .load(profileUrl)
                            .placeholder(R.drawable.user)
                            .error(R.drawable.user)
                            .into(cardProfileImg);
                }

                // 2. Read Statistics for Selected Game Mode (Strictly `game_stats/{currentMode}`, no root fallback)
                DataSnapshot statsSnap = snapshot.child("game_stats").child(currentMode);

                Long matches = statsSnap.child("matches_played").getValue(Long.class);
                long matchesPlayed = matches != null ? matches : 0;

                Long won = statsSnap.child("matches_won").getValue(Long.class);
                long matchesWon = won != null ? won : 0;

                Long top3 = statsSnap.child("top3_finishes").getValue(Long.class);
                long top3Finishes = top3 != null ? top3 : 0;

                Long mvp = statsSnap.child("mvp_count").getValue(Long.class);
                long mvpCount = mvp != null ? mvp : 0;

                Long kills = statsSnap.child("kills").getValue(Long.class);
                long totalKills = kills != null ? kills : 0;

                Object prizeObj = statsSnap.child("total_prize_earned").getValue();
                double totalEarnings = 0;
                if (prizeObj != null) {
                    try {
                        totalEarnings = Double.parseDouble(String.valueOf(prizeObj));
                    } catch (Exception ignored) {}
                }

                bindStatisticsToUI(matchesPlayed, matchesWon, top3Finishes, mvpCount, totalKills, (long) totalEarnings);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(GamerCardActivity.this, "Failed to load Gamer Card", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindStatisticsToUI(long matchesPlayed, long matchesWon, long top3Finishes, long mvpCount, long totalKills, long totalEarnings) {
        cardMatchesPlayed.setText(String.valueOf(matchesPlayed));
        cardMatchesWon.setText(String.valueOf(matchesWon));
        cardTop3.setText(String.valueOf(top3Finishes));
        cardMvp.setText(String.valueOf(mvpCount));

        View layoutTop3Container = findViewById(R.id.layoutTop3Container);
        if (layoutTop3Container != null) {
            if ("br".equalsIgnoreCase(currentMode)) {
                layoutTop3Container.setVisibility(View.VISIBLE);
            } else {
                layoutTop3Container.setVisibility(View.GONE);
            }
        }

        cardTotalKills.setText(String.valueOf(totalKills));

        // Avg Kills
        float avgKills = matchesPlayed > 0 ? (float) totalKills / matchesPlayed : 0f;
        cardAvgKills.setText(String.format(Locale.getDefault(), "%.2f", avgKills));

        // Win Rate
        float winRate = matchesPlayed > 0 ? ((float) matchesWon / matchesPlayed) * 100f : 0f;
        cardWinRate.setText(String.format(Locale.getDefault(), "%.1f%%", winRate));

        // Total Prize Earned
        cardPrizeEarned.setText(String.valueOf(totalEarnings));

        // Prepare Share Summary
        String playerTag = tvPlayerTag.getText().toString();
        String primaryRole = tvPrimaryRole.getText().toString();
        String inGameId = tvInGameId.getText().toString();
        String name = cardName.getText().toString();

        shareTextSummary = "🎮 *MY GAMER IDENTITY CARD* (" + currentMode.toUpperCase() + ") 🎮\n\n" +
                "👤 Player: " + name + " (" + playerTag + ")\n" +
                "🕹️ Primary Role: " + primaryRole + " (UID: " + inGameId + ")\n" +
                "⚔️ Matches Played: " + matchesPlayed + " | Won: " + matchesWon + " | Top 3: " + top3Finishes + "\n" +
                "🎯 Total Kills: " + totalKills + " (Avg: " + String.format(Locale.getDefault(), "%.2f", avgKills) + ")\n" +
                "🏆 Win Rate: " + String.format(Locale.getDefault(), "%.1f%%", winRate) + "\n" +
                "💰 Total Earnings: " + totalEarnings + "\n\n" +
                "Join Chachha Esports & Compete Now!";
    }

    private void showProAccessLockedDialog(String currentAuthUid) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_locked_feature);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView title = dialog.findViewById(R.id.dialogTitle);
        TextView message = dialog.findViewById(R.id.dialogMessage);
        Button btnCancel = dialog.findViewById(R.id.btnDialogCancel);
        Button btnAction = dialog.findViewById(R.id.btnDialogAction);

        title.setText("🔒 Pro Access Required");
        message.setText("To inspect player profiles, view advanced battle stats, and connect with elite gamers, you need to list your profile in Find Your Mates for just ₹10.");
        btnAction.setText("List Profile (₹10)");

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        btnAction.setOnClickListener(v -> {
            dialog.dismiss();
            showPurchaseConfirmationDialog(currentAuthUid);
        });

        dialog.show();
    }

    private void showPurchaseConfirmationDialog(String currentAuthUid) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_locked_feature);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView title = dialog.findViewById(R.id.dialogTitle);
        TextView message = dialog.findViewById(R.id.dialogMessage);
        Button btnCancel = dialog.findViewById(R.id.btnDialogCancel);
        Button btnAction = dialog.findViewById(R.id.btnDialogAction);

        title.setText("⚡ Confirm Purchase");
        message.setText("Are you sure you want to spend ₹10 from your wallet to list your profile and unlock full pro access & private chat?");
        btnAction.setText("Confirm & Pay (₹10)");

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        btnAction.setOnClickListener(v -> {
            dialog.dismiss();
            processListingPayment(currentAuthUid);
        });

        dialog.show();
    }

    private void processListingPayment(String currentAuthUid) {
        FirebaseDatabase.getInstance().getReference("users").child(currentAuthUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        double deposit = parseBalance(snapshot, "deposit");
                        double winnings = parseBalance(snapshot, "winnings");
                        double bonus = parseBalance(snapshot, "bonus");
                        double totalBalance = deposit + winnings + bonus;

                        if (totalBalance >= 10.0) {
                            double fee = 10.0;
                            double usedDepositForTxn = Math.min(deposit, fee);
                            double remainingAfterDeposit = fee - usedDepositForTxn;

                            double usedWinningForTxn = Math.min(winnings, remainingAfterDeposit);
                            double remainingAfterWinning = remainingAfterDeposit - usedWinningForTxn;

                            double usedBonusForTxn = Math.min(bonus, remainingAfterWinning);

                            double newDeposit = deposit - usedDepositForTxn;
                            double newWinnings = winnings - usedWinningForTxn;
                            double newBonus = bonus - usedBonusForTxn;

                            Map<String, Object> updates = new HashMap<>();
                            updates.put("deposit", Math.max(0, newDeposit));
                            updates.put("winnings", Math.max(0, newWinnings));
                            updates.put("bonus", Math.max(0, newBonus));
                            updates.put("isListed", true);

                            FirebaseDatabase.getInstance().getReference("users").child(currentAuthUid)
                                    .updateChildren(updates)
                                    .addOnSuccessListener(unused -> {
                                        DatabaseReference txnRef = FirebaseDatabase.getInstance().getReference("transactions").child(currentAuthUid);
                                        String timestampKey = String.valueOf(System.currentTimeMillis());
                                        String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
                                        String txnId = "FL-" + (100000 + new java.util.Random().nextInt(900000));
                                        
                                        txnModel txn = new txnModel(date, "Find Your Mates Profile Listing (Fee)", "10", txnId, "success");
                                        txn.setDepositUsed(String.valueOf(usedDepositForTxn));
                                        txn.setWinningUsed(String.valueOf(usedWinningForTxn));
                                        txn.setBonusUsed(String.valueOf(usedBonusForTxn));
                                        txn.setWalletType(String.format(Locale.getDefault(), "Deposit: %.1f | Winning: %.1f | Bonus: %.1f", usedDepositForTxn, usedWinningForTxn, usedBonusForTxn));
                                        txn.setTimestamp(System.currentTimeMillis());
                                        txnRef.child(timestampKey).setValue(txn);

                                        triggerVibrationAndCongrats();
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(GamerCardActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        } else {
                            Dialog dialog = new Dialog(GamerCardActivity.this);
                            dialog.setContentView(R.layout.dialog_locked_feature);
                            dialog.setCancelable(false);
                            if (dialog.getWindow() != null) {
                                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                            }

                            TextView title = dialog.findViewById(R.id.dialogTitle);
                            TextView message = dialog.findViewById(R.id.dialogMessage);
                            Button btnCancel = dialog.findViewById(R.id.btnDialogCancel);
                            Button btnAction = dialog.findViewById(R.id.btnDialogAction);

                            title.setText("💳 Insufficient Balance");
                            message.setText("You need at least ₹10 in your wallet to list your profile and unlock pro access. Would you like to add money now?");
                            btnAction.setText("Add Money");

                            btnCancel.setOnClickListener(v -> {
                                dialog.dismiss();
                                finish();
                            });
                            btnAction.setOnClickListener(v -> {
                                dialog.dismiss();
                                startActivity(new Intent(GamerCardActivity.this, AddMoney.class));
                                finish();
                            });
                            dialog.show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void triggerVibrationAndCongrats() {
        android.os.Vibrator v = (android.os.Vibrator) getSystemService(android.content.Context.VIBRATOR_SERVICE);
        if (v != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                v.vibrate(android.os.VibrationEffect.createOneShot(350, android.os.VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                v.vibrate(350);
            }
        }

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_congratulations);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        Button btnOk = dialog.findViewById(R.id.btnCongratsOk);
        btnOk.setOnClickListener(v2 -> {
            dialog.dismiss();
            recreate();
        });
        dialog.show();
    }

    private double parseBalance(DataSnapshot snap, String key) {
        DataSnapshot child = snap.child(key);
        if (child.exists() && child.getValue() != null) {
            try {
                if (child.getValue(Double.class) != null) {
                    return child.getValue(Double.class);
                } else if (child.getValue(Long.class) != null) {
                    return child.getValue(Long.class).doubleValue();
                } else if (child.getValue(Integer.class) != null) {
                    return child.getValue(Integer.class).doubleValue();
                }
            } catch (Exception ignored) {
                try {
                    return Double.parseDouble(String.valueOf(child.getValue()));
                } catch (Exception ignored2) {}
            }
        }
        return 0.0;
    }
}
