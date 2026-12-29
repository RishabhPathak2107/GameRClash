package com.tournaments.chachhaesports;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.BulletSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.tournaments.chachhaesports.Adapters.SlotAdapter;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.tournaments.chachhaesports.Models.txnModel;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import android.os.Handler;
import android.os.Looper;
import com.tournaments.chachhaesports.utils.TimeUtils;

import java.util.*;

public class details extends AppCompatActivity {

    private TextView title, type, map, entryfee, date, tvRemainingTime, totalReward, perkill, totalPrize, roomTxt,roomId,roomPass;
    private Handler countdownHandler = new Handler(Looper.getMainLooper());
    private Runnable countdownRunnable;
    private Button joinButton, btnChangeName;
    private ImageView matchImage;
    private LinearLayout idlayout, passlayout;
    private double depositedCash = 0.0;
    private double winningsCash = 0.0;
    private double bonusCash = 0.0;
    private String userUsername = null;
    private FirebaseAuth mAuth;
    private DatabaseReference userRef,matchRef;
    private Dialog progressDialog;
    private String matchId, matchCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        title = findViewById(R.id.title);
        type = findViewById(R.id.type);
        map = findViewById(R.id.map);
        entryfee = findViewById(R.id.entryfee);
        date = findViewById(R.id.date);
        tvRemainingTime = findViewById(R.id.tvRemainingTime);
        totalReward = findViewById(R.id.totalReward);
        perkill = findViewById(R.id.perkill);
        totalPrize = findViewById(R.id.totalPrize);
        joinButton = findViewById(R.id.joinButton);
        btnChangeName = findViewById(R.id.btnChangeName);
        idlayout = findViewById(R.id.idlayout);
        passlayout = findViewById(R.id.passlayout);
        roomTxt = findViewById(R.id.roomTxt);
        matchImage = findViewById(R.id.matchImage);
        roomId = findViewById(R.id.roomId);
        roomPass = findViewById(R.id.roomPass);

        joinButton.setEnabled(false);
        roomTxt.setVisibility(GONE);
        idlayout.setVisibility(GONE);
        passlayout.setVisibility(GONE);
        btnChangeName.setVisibility(GONE);
        btnChangeName.setOnClickListener(v -> showJoinedDetailsDialog());

        progressDialog = new Dialog(this);
        progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        progressDialog.setContentView(R.layout.custom_progress_layout);
        progressDialog.setCancelable(false);

        roomId.setOnClickListener(v -> {
            String textToCopy = roomId.getText().toString();

            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Room ID", textToCopy);
            clipboard.setPrimaryClip(clip);

            Toast.makeText(this, "Room ID copied to clipboard", Toast.LENGTH_SHORT).show();
        });



        title.setText(getIntent().getStringExtra("title"));
        type.setText(getIntent().getStringExtra("type"));
        map.setText(getIntent().getStringExtra("map"));
        entryfee.setText(TimeUtils.formatEntryFee(getIntent().getStringExtra("entryfee")));
        String matchDateStr = getIntent().getStringExtra("date");
        date.setText(matchDateStr);
        startCountdown(matchDateStr);
        totalReward.setText(getIntent().getStringExtra("prizepool"));
        perkill.setText(getIntent().getStringExtra("perkill"));
        totalPrize.setText(getIntent().getStringExtra("totalPrize"));

        matchId = getIntent().getStringExtra("matchId");
        matchCategory = getIntent().getStringExtra("matchCategory");

        if (matchId == null || matchId.isEmpty()) {
            Toast.makeText(this, "Match ID missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        matchRef = FirebaseDatabase.getInstance().getReference("All_Matches").child(matchId);
        matchRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    if (snapshot.hasChild("roomId")) {
                        roomId.setText(snapshot.child("roomId").getValue(String.class));
                    }
                    if (snapshot.hasChild("roomPass")) {
                        roomPass.setText(snapshot.child("roomPass").getValue(String.class));
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        // ***** adding rules *****
        TextView account_name = findViewById(R.id.account_name);
        SpannableString bullet1 = new SpannableString("Enter account name: Provide your FF Max account name during registration. It cannot be changed once submitted.");
        bullet1.setSpan(new BulletSpan(30), 0, bullet1.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet1.setSpan(new StyleSpan(Typeface.BOLD), 0, "Enter account name".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        account_name.setText(bullet1);

        TextView single_IGN = findViewById(R.id.single_IGN);
        SpannableString bullet2 = new SpannableString("Use your in-game name: Make sure to enter your in-game name instead of UID.");
        bullet2.setSpan(new BulletSpan(30), 0, bullet2.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet2.setSpan(new StyleSpan(Typeface.BOLD), 0, "Use your in-game name".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        single_IGN.setText(bullet2);

        TextView id_pass = findViewById(R.id.id_pass);
        SpannableString bullet3 = new SpannableString("Match Room ID & Pass: Room details will be shared 5-10 minutes before the scheduled match time.");
        bullet3.setSpan(new BulletSpan(30), 0, bullet3.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet3.setSpan(new StyleSpan(Typeface.BOLD), 0, "Match Room ID & Pass".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        id_pass.setText(bullet3);

        TextView map_requirement = findViewById(R.id.map_requirement);
        SpannableString bullet4 = new SpannableString("Map Requirements: Download all necessary maps before entering the custom rooms.");
        bullet4.setSpan(new BulletSpan(30), 0, bullet4.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet4.setSpan(new StyleSpan(Typeface.BOLD), 0, "Map Requirements".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        map_requirement.setText(bullet4);

        TextView level = findViewById(R.id.level);
        SpannableString bullet5 = new SpannableString("Minimum Rank & Level: Only players with level 40+ and rank Platinum+ are eligible to join.");
        bullet5.setSpan(new BulletSpan(30), 0, bullet5.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet5.setSpan(new StyleSpan(Typeface.BOLD), 0, "Minimum Rank & Level".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        level.setText(bullet5);

        TextView device = findViewById(R.id.device);
        SpannableString bullet6 = new SpannableString("Device Requirement: The game must be played on a mobile or tablet. Emulators are not allowed.");
        bullet6.setSpan(new BulletSpan(30), 0, bullet6.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet6.setSpan(new StyleSpan(Typeface.BOLD), 0, "Device Requirement".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        device.setText(bullet6);

        TextView tools = findViewById(R.id.tools);
        SpannableString bullet7 = new SpannableString("Unauthorized Tools: Use of aimbots, no-recoil apps or any unfair software is strictly prohibited.");
        bullet7.setSpan(new BulletSpan(30), 0, bullet7.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet7.setSpan(new StyleSpan(Typeface.BOLD), 0, "Unauthorized Tools".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tools.setText(bullet7);

        TextView team_up = findViewById(R.id.team_up);
        SpannableString bullet8 = new SpannableString("Teaming Up with Opponents: Collaborating with enemies for unfair advantage is not allowed.");
        bullet8.setSpan(new BulletSpan(30), 0, bullet8.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet8.setSpan(new StyleSpan(Typeface.BOLD), 0, "Teaming Up with Opponents".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        team_up.setText(bullet8);

        TextView guns = findViewById(R.id.guns);
        SpannableString bullet9 = new SpannableString("Prohibited Guns: Double Vector and Sniper guns are not allowed during the match.");
        bullet9.setSpan(new BulletSpan(30), 0, bullet9.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet9.setSpan(new StyleSpan(Typeface.BOLD), 0, "Prohibited Guns".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        guns.setText(bullet9);

        TextView recording = findViewById(R.id.recording);
        SpannableString bullet10 = new SpannableString("Mandatory Gameplay Recording: You must record both the match and your room entry using in-game or screen recorder.");
        bullet10.setSpan(new BulletSpan(30), 0, bullet10.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet10.setSpan(new StyleSpan(Typeface.BOLD), 0, "Mandatory Gameplay Recording".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        recording.setText(bullet10);

        TextView result = findViewById(R.id.result);
        SpannableString bullet11 = new SpannableString("Match Result: Results will be declared within 1-2 hours after match ends.");
        bullet11.setSpan(new BulletSpan(30), 0, bullet11.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet11.setSpan(new StyleSpan(Typeface.BOLD), 0, "Match Result".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        result.setText(bullet11);

        TextView refund = findViewById(R.id.refund);
        SpannableString bullet12 = new SpannableString("Refund Policy: No refund for missed matches. Refund only if room didn't meet minimum player requirement.");
        bullet12.setSpan(new BulletSpan(30), 0, bullet12.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet12.setSpan(new StyleSpan(Typeface.BOLD), 0, "Refund Policy".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        refund.setText(bullet12);

        TextView registration = findViewById(R.id.registration);
        SpannableString bullet13 = new SpannableString("Match Registration Restriction: Once joined, registration cannot be cancelled.");
        bullet13.setSpan(new BulletSpan(30), 0, bullet13.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        bullet13.setSpan(new StyleSpan(Typeface.BOLD), 0, "Match Registration Restriction".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        registration.setText(bullet13);

        // Single read for AppDetails links
        TextView report = findViewById(R.id.report);
        TextView rights = findViewById(R.id.rights);
        String appName = getString(R.string.app_name);

        FirebaseDatabase.getInstance().getReference("AppDetails")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String contact = snapshot.child("Contact").child("insta").getValue(String.class);
                            if (contact != null) {
                                String html = "<b>• Report Issues:</b> Any issues or disputes must be reported to <a href='" + contact + "'>Customer Support</a> within 2 hours of the scheduled match.";
                                report.setText(Html.fromHtml(html));
                                report.setMovementMethod(LinkMovementMethod.getInstance());
                            }

                            String appLink = snapshot.child("AllLinks").child("AppLink").getValue(String.class);
                            if (appLink != null) {
                                String html = "<b>• " + appName + " Rights:</b> <a href='" + appLink + "'>" + appName + "</a> reserves the right to modify match rules, prizes, and policies at its discretion.";
                                rights.setText(Html.fromHtml(html));
                                rights.setMovementMethod(LinkMovementMethod.getInstance());
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });

        String userId = currentUser.getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        userRef.child("joinedMatchIds").child(matchId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            joinButton.setText("Joined");
                            joinButton.setEnabled(false);
                            roomTxt.setVisibility(VISIBLE);
                            idlayout.setVisibility(VISIBLE);
                            passlayout.setVisibility(VISIBLE);
                            btnChangeName.setVisibility(VISIBLE);
                        } else {
                            roomTxt.setVisibility(GONE);
                            idlayout.setVisibility(GONE);
                            passlayout.setVisibility(GONE);
                            btnChangeName.setVisibility(GONE);
                            loadUserBalance();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(details.this, "Failed to check join status", Toast.LENGTH_SHORT).show();
                    }
                });

        joinButton.setOnClickListener(v -> {
            if (joinButton.isEnabled()) {
                joinButton.setEnabled(false);
                joinMatch();
            }
        });

        String imageName = getIntent().getStringExtra("image_name");
        if (imageName != null && !imageName.trim().isEmpty()) {
            try {
                Bitmap bm = getBitmapFromAsset("images/" + imageName.trim());
                if (bm != null) {
                    matchImage.setImageBitmap(bm);
                } else {
                    matchImage.setImageResource(R.drawable.logo);
                }
            } catch (IOException e) {
                e.printStackTrace();
                matchImage.setImageResource(R.drawable.logo);
            }
        } else {
            matchImage.setImageResource(R.drawable.logo);
        }

    }

    private Bitmap getBitmapFromAsset(String filePath) throws IOException {
        AssetManager assetManager = getAssets();
        InputStream istr = assetManager.open(filePath);
        Bitmap bitmap = BitmapFactory.decodeStream(istr);
        istr.close();
        return bitmap;
    }

    private void loadUserBalance() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    depositedCash = snapshot.child("deposit").getValue(Double.class) != null ?
                            snapshot.child("deposit").getValue(Double.class) : 0.0;
                    winningsCash = snapshot.child("winnings").getValue(Double.class) != null ?
                            snapshot.child("winnings").getValue(Double.class) : 0.0;
                    bonusCash = snapshot.child("bonus").getValue(Double.class) != null ?
                            snapshot.child("bonus").getValue(Double.class) : 0.0;
                    userUsername = snapshot.child("username").getValue(String.class);
                } catch (Exception e) {
                    depositedCash = 0.0;
                    winningsCash = 0.0;
                    bonusCash = 0.0;
                }
                joinButton.setEnabled(true);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(details.this, "Failed to load balance", Toast.LENGTH_SHORT).show();
                joinButton.setEnabled(false);
            }
        });
    }

    private void joinMatch() {
        if (matchRef == null) {
            proceedWithJoinMatchLogic();
            return;
        }

        matchRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String matchJoinCode = snapshot.child("joinCode").getValue(String.class);
                String matchCodeLink = snapshot.child("codeLink").getValue(String.class);

                if (matchJoinCode != null && !matchJoinCode.trim().isEmpty()) {
                    showFreeMatchCodeDialog(matchJoinCode.trim(), matchCodeLink, () -> proceedWithJoinMatchLogic());
                } else {
                    proceedWithJoinMatchLogic();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                proceedWithJoinMatchLogic();
            }
        });
    }

    private void showFreeMatchCodeDialog(String validCode, String rawCodeLink, Runnable onVerified) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_free_match_code);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        Button btnGetCodeLink = dialog.findViewById(R.id.btnGetCodeLink);
        EditText etInputJoinCode = dialog.findViewById(R.id.etInputJoinCode);
        Button btnCancel = dialog.findViewById(R.id.btnCancelCodeDialog);
        Button btnVerify = dialog.findViewById(R.id.btnVerifyJoinCode);

        if (rawCodeLink != null && !rawCodeLink.trim().isEmpty()) {
            btnGetCodeLink.setVisibility(VISIBLE);
            btnGetCodeLink.setOnClickListener(v -> {
                String link = rawCodeLink.trim();
                if (!link.startsWith("http://") && !link.startsWith("https://")) {
                    link = "https://" + link;
                }
                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                    startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(details.this, "Cannot open link: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            btnGetCodeLink.setVisibility(GONE);
        }

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            joinButton.setEnabled(true);
        });

        btnVerify.setOnClickListener(v -> {
            String inputCode = etInputJoinCode.getText().toString().trim();
            if (inputCode.equalsIgnoreCase(validCode.trim())) {
                Toast.makeText(details.this, "Join Code Verified! 🎉", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                onVerified.run();
            } else {
                Toast.makeText(details.this, "Invalid Join Code! Please get code from link.", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void proceedWithJoinMatchLogic() {
        String feeStr = entryfee.getText().toString().trim();
        double requiredFee;

        if (feeStr.isEmpty() || feeStr.equalsIgnoreCase("Free") || feeStr.equals("0")) {
            requiredFee = 0.0;
        } else {
            try {
                requiredFee = Double.parseDouble(feeStr);
            } catch (NumberFormatException e) {
                requiredFee = 0.0;
            }
        }

        boolean isBonusMatch = (matchCategory != null && matchCategory.equalsIgnoreCase("Bonus Match"));
        double maxBonusAllowed = isBonusMatch ? (requiredFee * 0.80) : (requiredFee * 0.20);

        if (isBonusMatch && bonusCash < maxBonusAllowed) {
            Toast.makeText(details.this, "Insufficient bonus balance", Toast.LENGTH_SHORT).show();
            joinButton.setEnabled(true);
            return;
        }

        double usedBonus = Math.min(bonusCash, maxBonusAllowed);
        double remainingAfterBonus = requiredFee - usedBonus;

        if ((depositedCash + winningsCash) < remainingAfterBonus) {
            Toast.makeText(details.this, "Insufficient balance", Toast.LENGTH_SHORT).show();
            joinButton.setEnabled(true);
            return;
        }

        double usedDeposit = 0.0;
        double usedWinnings = 0.0;
        double newDeposit = depositedCash;
        double newWinnings = winningsCash;
        double newBonus = bonusCash - usedBonus;

        if (depositedCash >= remainingAfterBonus) {
            usedDeposit = remainingAfterBonus;
            usedWinnings = 0.0;
            newDeposit = depositedCash - remainingAfterBonus;
        } else {
            usedDeposit = depositedCash;
            double remainingNeeded = remainingAfterBonus - depositedCash;
            usedWinnings = remainingNeeded;
            newDeposit = 0.0;
            newWinnings = winningsCash - remainingNeeded;

            if (newWinnings < 0) {
                Toast.makeText(details.this, "Insufficient balance", Toast.LENGTH_SHORT).show();
                joinButton.setEnabled(true);
                return;
            }
        }

        Intent intent = new Intent(details.this, SlotAndUidActivity.class);
        intent.putExtra("matchId", matchId);
        intent.putExtra("matchTitle", title.getText() != null ? title.getText().toString().trim() : "Tournament Match");
        intent.putExtra("matchCategory", matchCategory);
        intent.putExtra("matchType", type.getText() != null ? type.getText().toString().trim() : "Solo");
        intent.putExtra("entryFee", entryfee.getText() != null ? entryfee.getText().toString().trim() : "0");
        intent.putExtra("newDeposit", newDeposit);
        intent.putExtra("newWinnings", newWinnings);
        intent.putExtra("newBonus", newBonus);
        intent.putExtra("usedDeposit", usedDeposit);
        intent.putExtra("usedWinnings", usedWinnings);
        intent.putExtra("usedBonus", usedBonus);
        startActivity(intent);
        joinButton.setEnabled(true);
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void addTransactionToFirebase(String userId, String amount, String reason, double usedDeposit, double usedWinnings, double usedBonus) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("transactions")
                .child(userId);

        String timestampKey = String.valueOf(System.currentTimeMillis());
        String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
        String txnId = generateRandomTxnId(6);

        txnModel model = new txnModel(date, reason, amount, txnId, "success");
        model.setDepositUsed(String.valueOf(usedDeposit));
        model.setWinningUsed(String.valueOf(usedWinnings));
        model.setBonusUsed(String.valueOf(usedBonus));
        model.setWalletType(String.format(Locale.getDefault(), "Deposit: %.1f | Winning: %.1f | Bonus: %.1f", usedDeposit, usedWinnings, usedBonus));
        model.setTimestamp(System.currentTimeMillis());
        ref.child(timestampKey).setValue(model);
    }


    private void startCountdown(String dateStr) {
        if (tvRemainingTime == null || dateStr == null) return;
        long matchTimeMs = TimeUtils.parseMatchTime(dateStr);
        if (matchTimeMs > 0) {
            countdownRunnable = new Runnable() {
                @Override
                public void run() {
                    String remaining = TimeUtils.getRemainingTimeString(matchTimeMs);
                    tvRemainingTime.setText(remaining);
                    if (remaining.startsWith("Starts in:")) {
                        countdownHandler.postDelayed(this, 1000);
                    }
                }
            };
            countdownHandler.post(countdownRunnable);
        } else {
            tvRemainingTime.setText("Time: " + dateStr);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countdownRunnable != null) {
            countdownHandler.removeCallbacks(countdownRunnable);
        }
    }

    private void showJoinedDetailsDialog() {
        String userId = mAuth.getUid();
        if (userId == null) return;

        progressDialog.show();

        DatabaseReference joiningsRef = FirebaseDatabase.getInstance()
                .getReference("joinings")
                .child(matchId);

        joiningsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressDialog.dismiss();
                DataSnapshot userJoiningSnap = null;
                for (DataSnapshot child : snapshot.getChildren()) {
                    String uId = child.child("userKey").getValue(String.class);
                    if (uId == null) uId = child.child("userId").getValue(String.class);
                    if (uId != null && uId.equals(userId)) {
                        userJoiningSnap = child;
                        break;
                    }
                }

                if (userJoiningSnap != null && userJoiningSnap.exists()) {
                    String slotNo = userJoiningSnap.getKey();
                    if (userJoiningSnap.child("slotNo").exists()) {
                        slotNo = String.valueOf(userJoiningSnap.child("slotNo").getValue());
                    }
                    String inGameName = userJoiningSnap.child("uid").getValue(String.class);

                    AlertDialog.Builder builder = new AlertDialog.Builder(details.this);
                    View dialogView = LayoutInflater.from(details.this).inflate(R.layout.dialog_view_joined_details, null);
                    builder.setView(dialogView);

                    TextView tvJoinedSlot = dialogView.findViewById(R.id.tvJoinedSlot);
                    TextView tvJoinedIgn = dialogView.findViewById(R.id.tvJoinedIgn);
                    Button btnJoinedOk = dialogView.findViewById(R.id.btnJoinedOk);

                    if (tvJoinedSlot != null) {
                        tvJoinedSlot.setText("#" + slotNo);
                    }
                    if (tvJoinedIgn != null) {
                        StringBuilder formatted = new StringBuilder();
                        if (userJoiningSnap.child("players").exists()) {
                            DataSnapshot playersSnap = userJoiningSnap.child("players");
                            for (DataSnapshot pSnap : playersSnap.getChildren()) {
                                String key = pSnap.getKey();
                                String playerName = pSnap.getValue(String.class);
                                if (playerName != null) {
                                    if (android.text.TextUtils.isDigitsOnly(playerName)) {
                                        formatted.append(key).append(": ").append(playerName.trim()).append(" (Fetching IGN...)\n");
                                        // 🌐 Background Auto-Resolver for numeric UIDs
                                        com.tournaments.chachhaesports.utils.FreeFireNameFetcher.fetchInGameName(details.this, playerName, false, new com.tournaments.chachhaesports.utils.FreeFireNameFetcher.FetchCallback() {
                                            @Override
                                            public void onSuccess(String uid, String inGameName) {
                                                pSnap.getRef().setValue(inGameName);
                                            }
                                            @Override
                                            public void onError(String errorMsg) {}
                                        });
                                    } else {
                                        formatted.append(key).append(": ").append(playerName.trim()).append("\n");
                                    }
                                }
                            }
                        } else {
                            if (inGameName != null && !inGameName.isEmpty()) {
                                if (android.text.TextUtils.isDigitsOnly(inGameName)) {
                                    formatted.append("• ").append(inGameName.trim()).append(" (Fetching IGN...)");
                                    final DataSnapshot finalUserSnap = userJoiningSnap;
                                    com.tournaments.chachhaesports.utils.FreeFireNameFetcher.fetchInGameName(details.this, inGameName, false, new com.tournaments.chachhaesports.utils.FreeFireNameFetcher.FetchCallback() {
                                        @Override
                                        public void onSuccess(String uid, String inGameNameFetched) {
                                            finalUserSnap.child("uid").getRef().setValue(inGameNameFetched);
                                        }
                                        @Override
                                        public void onError(String errorMsg) {}
                                    });
                                } else {
                                    formatted.append("• ").append(inGameName.trim());
                                }
                            } else {
                                formatted.append("N/A");
                            }
                        }
                        tvJoinedIgn.setText(formatted.toString().trim());
                    }

                    AlertDialog dialog = builder.create();
                    if (dialog.getWindow() != null) {
                        dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                    }

                    if (btnJoinedOk != null) {
                        btnJoinedOk.setOnClickListener(v -> dialog.dismiss());
                    }

                    dialog.show();
                } else {
                    Toast.makeText(details.this, "Joined record not found!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
            }
        });
    }

    private String generateRandomTxnId(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder txnId = new StringBuilder();
        Random rand = new Random();
        for (int i = 0; i < length; i++) {
            txnId.append(chars.charAt(rand.nextInt(chars.length())));
        }
        return txnId.toString();
    }
}
