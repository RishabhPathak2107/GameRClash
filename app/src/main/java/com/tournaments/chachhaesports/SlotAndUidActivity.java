package com.tournaments.chachhaesports;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.tournaments.chachhaesports.Adapters.SlotAdapter;
import com.tournaments.chachhaesports.Models.txnModel;
import com.tournaments.chachhaesports.utils.FreeFireNameFetcher;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SlotAndUidActivity extends AppCompatActivity {

    private EditText etUid1, etUid2, etUid3, etUid4;
    private RecyclerView rvSlots;
    private Button btnCancel, btnDone;
    private ImageView backBtn;

    private String matchId, matchTitle, matchCategory, matchType;
    private double newDeposit, newWinnings, newBonus;
    private double usedDeposit, usedWinnings, usedBonus;

    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_slot_and_uid);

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

        mAuth = FirebaseAuth.getInstance();
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Booking slot & joining match...");
        progressDialog.setCancelable(false);

        // Get Intent Extras
        matchId = getIntent().getStringExtra("matchId");
        matchTitle = getIntent().getStringExtra("matchTitle");
        matchCategory = getIntent().getStringExtra("matchCategory");
        matchType = getIntent().getStringExtra("matchType");

        newDeposit = getIntent().getDoubleExtra("newDeposit", 0.0);
        newWinnings = getIntent().getDoubleExtra("newWinnings", 0.0);
        newBonus = getIntent().getDoubleExtra("newBonus", 0.0);
        usedDeposit = getIntent().getDoubleExtra("usedDeposit", 0.0);
        usedWinnings = getIntent().getDoubleExtra("usedWinnings", 0.0);
        usedBonus = getIntent().getDoubleExtra("usedBonus", 0.0);

        etUid1 = findViewById(R.id.etUid1);
        etUid2 = findViewById(R.id.etUid2);
        etUid3 = findViewById(R.id.etUid3);
        etUid4 = findViewById(R.id.etUid4);
        rvSlots = findViewById(R.id.rvSlots);
        btnCancel = findViewById(R.id.btnCancel);
        btnDone = findViewById(R.id.btnDone);

        // 🔢 Force 0-9 Numeric Keypad (Dialpad) & max length 15
        android.text.method.DigitsKeyListener keyListener = android.text.method.DigitsKeyListener.getInstance("0123456789");
        android.text.InputFilter lengthFilter = new android.text.InputFilter.LengthFilter(15);

        etUid1.setKeyListener(keyListener);
        etUid2.setKeyListener(keyListener);
        etUid3.setKeyListener(keyListener);
        etUid4.setKeyListener(keyListener);

        etUid1.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etUid2.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etUid3.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etUid4.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        etUid1.setFilters(new android.text.InputFilter[]{lengthFilter});
        etUid2.setFilters(new android.text.InputFilter[]{lengthFilter});
        etUid3.setFilters(new android.text.InputFilter[]{lengthFilter});
        etUid4.setFilters(new android.text.InputFilter[]{lengthFilter});

        btnCancel.setOnClickListener(v -> finish());

        String matchTypeStr = matchType != null ? matchType.toLowerCase() : "";
        int requiredUids = 1;
        if (matchTypeStr.contains("duo")) {
            requiredUids = 2;
            etUid2.setVisibility(View.VISIBLE);
        } else if (matchTypeStr.contains("squad")) {
            requiredUids = 4;
            etUid2.setVisibility(View.VISIBLE);
            etUid3.setVisibility(View.VISIBLE);
            etUid4.setVisibility(View.VISIBLE);
        }
        final int finalRequiredUids = requiredUids;

        rvSlots.setLayoutManager(new GridLayoutManager(this, 4));

        DatabaseReference matchRef = FirebaseDatabase.getInstance()
                .getReference("All_Matches")
                .child(matchId);

        DatabaseReference joiningsRef = FirebaseDatabase.getInstance()
                .getReference("joinings")
                .child(matchId);

        matchRef.child("tUser").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String tUserStr = snapshot.getValue(String.class);
                int tUser = 48;
                try {
                    if (tUserStr != null) tUser = Integer.parseInt(tUserStr);
                } catch (Exception ignored) {}
                final int finalTUser = tUser;

                joiningsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot joinSnapshot) {
                        Set<Integer> takenSlots = new HashSet<>();
                        for (DataSnapshot child : joinSnapshot.getChildren()) {
                            try {
                                if (child.getKey() != null) {
                                    takenSlots.add(Integer.parseInt(child.getKey()));
                                }
                            } catch (Exception ignored) {
                                Object slotObj = child.child("slotNo").getValue();
                                if (slotObj != null) {
                                    try {
                                        takenSlots.add(Integer.parseInt(String.valueOf(slotObj)));
                                    } catch (Exception ignored2) {}
                                }
                            }
                        }

                        SlotAdapter slotAdapter = new SlotAdapter(SlotAndUidActivity.this, finalTUser, takenSlots, slot -> {});
                        rvSlots.setAdapter(slotAdapter);

                        btnDone.setOnClickListener(v -> {
                            int selectedSlot = slotAdapter.getSelectedSlot();
                            if (selectedSlot <= 0) {
                                Toast.makeText(SlotAndUidActivity.this, "Please select an available slot number!", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            String u1 = etUid1.getText().toString().trim();
                            String u2 = etUid2.getText().toString().trim();
                            String u3 = etUid3.getText().toString().trim();
                            String u4 = etUid4.getText().toString().trim();

                            if (u1.isEmpty()) {
                                etUid1.setError("Required");
                                return;
                            }
                            if (!TextUtils.isDigitsOnly(u1) || u1.length() < 5) {
                                etUid1.setError("Enter valid UID (min 5 digits)");
                                return;
                            }

                            if (finalRequiredUids >= 2) {
                                if (u2.isEmpty()) {
                                    etUid2.setError("Required");
                                    return;
                                }
                                if (!TextUtils.isDigitsOnly(u2) || u2.length() < 5) {
                                    etUid2.setError("Enter valid UID (min 5 digits)");
                                    return;
                                }
                            }

                            if (finalRequiredUids >= 4) {
                                if (u3.isEmpty() || u4.isEmpty()) {
                                    if (u3.isEmpty()) etUid3.setError("Required");
                                    if (u4.isEmpty()) etUid4.setError("Required");
                                    return;
                                }
                                if (!TextUtils.isDigitsOnly(u3) || u3.length() < 5) {
                                    etUid3.setError("Enter valid UID (min 5 digits)");
                                    return;
                                }
                                if (!TextUtils.isDigitsOnly(u4) || u4.length() < 5) {
                                    etUid4.setError("Enter valid UID (min 5 digits)");
                                    return;
                                }
                            }

                            List<String> uidsList = new ArrayList<>();
                            uidsList.add(u1);
                            if (finalRequiredUids >= 2) uidsList.add(u2);
                            if (finalRequiredUids >= 4) {
                                uidsList.add(u3);
                                uidsList.add(u4);
                            }

                            progressDialog.setMessage("Verifying Player Nicknames...");
                            progressDialog.show();

                            verifyPlayer(uidsList, 0, new HashMap<>(), selectedSlot);
                        });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void verifyPlayer(List<String> uids, int index, Map<String, String> confirmedPlayers, int selectedSlot) {
        if (index >= uids.size()) {
            progressDialog.dismiss();
            performJoinLogic(confirmedPlayers, selectedSlot);
            return;
        }

        String uid = uids.get(index);

        showVerificationDialog(uid, index + 1, null, new VerificationCallback() {
            @Override
            public void onConfirmed(String confirmedIgn) {
                confirmedPlayers.put(String.valueOf(index + 1), confirmedIgn);
                verifyPlayer(uids, index + 1, confirmedPlayers, selectedSlot);
            }

            @Override
            public void onCancelled() {
                progressDialog.dismiss();
            }
        });
    }

    private interface VerificationCallback {
        void onConfirmed(String confirmedIgn);
        void onCancelled();
    }

    private void showVerificationDialog(String uid, int playerNum, String initialIgn, VerificationCallback callback) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_ign_verification);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvUid = dialog.findViewById(R.id.tvVerifyUid);
        TextView tvIgn = dialog.findViewById(R.id.tvVerifyIgn);
        TextView tvPrompt = dialog.findViewById(R.id.tvVerifyPrompt);
        ProgressBar progressBar = dialog.findViewById(R.id.progressBarVerify);
        TextView tvError = dialog.findViewById(R.id.tvVerifyError);
        Button btnRefresh = dialog.findViewById(R.id.btnRefreshIgn);
        Button btnConfirm = dialog.findViewById(R.id.btnConfirmIgn);

        tvUid.setText("Player " + playerNum + " UID: " + uid);

        final String[] currentIgn = {initialIgn};
        final Runnable[] fetchActionHolder = new Runnable[1];

        fetchActionHolder[0] = () -> {
            progressBar.setVisibility(View.VISIBLE);
            tvError.setVisibility(View.GONE);
            tvIgn.setText("Detected IGN: Fetching...");
            btnConfirm.setVisibility(View.GONE);
            btnRefresh.setVisibility(View.GONE);

            // Pass bypassCache = true when refreshing (bypasses local cache AND triggers fresh API fetch which updates Firebase playerUid)
            boolean bypass = (currentIgn[0] == null);

            FreeFireNameFetcher.fetchInGameName(this, uid, bypass, new FreeFireNameFetcher.FetchCallback() {
                @Override
                public void onSuccess(String fetchedUid, String inGameName) {
                    if (isFinishing()) return;
                    progressBar.setVisibility(View.GONE);
                    currentIgn[0] = inGameName;
                    tvIgn.setText("Detected IGN: " + inGameName);
                    if (tvPrompt != null) tvPrompt.setText("Is this your correct Free Fire name?");

                    btnRefresh.setText("Wrong Name? Refresh");
                    btnConfirm.setText("Yes, Continue");
                    btnConfirm.setVisibility(View.VISIBLE);
                    btnRefresh.setVisibility(View.VISIBLE);
                    btnConfirm.setEnabled(true);
                    btnRefresh.setEnabled(true);

                    btnRefresh.setOnClickListener(v -> {
                        // When user clicks Refresh, bypass cache to fetch fresh from API and update Firebase playerUid
                        fetchActionHolder[0] = () -> {
                            progressBar.setVisibility(View.VISIBLE);
                            tvError.setVisibility(View.GONE);
                            tvIgn.setText("Detected IGN: Fetching Fresh...");
                            btnConfirm.setVisibility(View.GONE);
                            btnRefresh.setVisibility(View.GONE);

                            FreeFireNameFetcher.fetchInGameName(SlotAndUidActivity.this, uid, true, new FreeFireNameFetcher.FetchCallback() {
                                @Override
                                public void onSuccess(String fUid, String fName) {
                                    if (isFinishing()) return;
                                    progressBar.setVisibility(View.GONE);
                                    currentIgn[0] = fName;
                                    tvIgn.setText("Detected IGN: " + fName);
                                    btnConfirm.setVisibility(View.VISIBLE);
                                    btnRefresh.setVisibility(View.VISIBLE);
                                    btnConfirm.setEnabled(true);
                                    btnRefresh.setEnabled(true);
                                }
                                @Override
                                public void onError(String err) {
                                    if (isFinishing()) return;
                                    progressBar.setVisibility(View.GONE);
                                    tvError.setText("Refresh failed: " + err);
                                    tvError.setVisibility(View.VISIBLE);
                                    btnConfirm.setVisibility(View.VISIBLE);
                                    btnRefresh.setVisibility(View.VISIBLE);
                                    btnConfirm.setEnabled(true);
                                    btnRefresh.setEnabled(true);
                                }
                            });
                        };
                        fetchActionHolder[0].run();
                    });

                    btnConfirm.setOnClickListener(v -> {
                        dialog.dismiss();
                        callback.onConfirmed(inGameName);
                    });
                }

                @Override
                public void onError(String errorMsg) {
                    if (isFinishing()) return;
                    progressBar.setVisibility(View.GONE);
                    tvError.setText("Player not found for UID: " + uid + ". Please check UID.");
                    tvError.setVisibility(View.VISIBLE);
                    if (tvPrompt != null) tvPrompt.setText("Verification Failed");

                    btnRefresh.setText("Retry");
                    btnConfirm.setText("Edit UID");
                    btnConfirm.setVisibility(View.VISIBLE);
                    btnRefresh.setVisibility(View.VISIBLE);
                    btnConfirm.setEnabled(true);
                    btnRefresh.setEnabled(true);

                    btnRefresh.setOnClickListener(v -> fetchActionHolder[0].run());
                    btnConfirm.setOnClickListener(v -> {
                        dialog.dismiss();
                        callback.onCancelled();
                    });
                }
            });
        };

        if (initialIgn != null && !initialIgn.isEmpty()) {
            progressBar.setVisibility(View.GONE);
            tvIgn.setText("Detected IGN: " + initialIgn);
            if (tvPrompt != null) tvPrompt.setText("Is this your correct Free Fire name?");
            btnRefresh.setText("Wrong Name? Refresh");
            btnConfirm.setText("Yes, Continue");
            btnConfirm.setVisibility(View.VISIBLE);
            btnRefresh.setVisibility(View.VISIBLE);
            btnConfirm.setEnabled(true);
            btnRefresh.setEnabled(true);

            btnRefresh.setOnClickListener(v -> {
                fetchActionHolder[0] = () -> {
                    progressBar.setVisibility(View.VISIBLE);
                    tvError.setVisibility(View.GONE);
                    tvIgn.setText("Detected IGN: Fetching Fresh...");
                    btnConfirm.setVisibility(View.GONE);
                    btnRefresh.setVisibility(View.GONE);

                    FreeFireNameFetcher.fetchInGameName(SlotAndUidActivity.this, uid, true, new FreeFireNameFetcher.FetchCallback() {
                        @Override
                        public void onSuccess(String fUid, String fName) {
                            if (isFinishing()) return;
                            progressBar.setVisibility(View.GONE);
                            currentIgn[0] = fName;
                            tvIgn.setText("Detected IGN: " + fName);
                            btnConfirm.setVisibility(View.VISIBLE);
                            btnRefresh.setVisibility(View.VISIBLE);
                            btnConfirm.setEnabled(true);
                            btnRefresh.setEnabled(true);
                        }
                        @Override
                        public void onError(String err) {
                            if (isFinishing()) return;
                            progressBar.setVisibility(View.GONE);
                            tvError.setText("Refresh failed: " + err);
                            tvError.setVisibility(View.VISIBLE);
                            btnConfirm.setVisibility(View.VISIBLE);
                            btnRefresh.setVisibility(View.VISIBLE);
                            btnConfirm.setEnabled(true);
                            btnRefresh.setEnabled(true);
                        }
                    });
                };
                fetchActionHolder[0].run();
            });

            btnConfirm.setOnClickListener(v -> {
                dialog.dismiss();
                callback.onConfirmed(initialIgn);
            });
        } else {
            fetchActionHolder[0].run();
        }

        dialog.show();
    }

    private void performJoinLogic(Map<String, String> playersMap, int selectedSlot) {
        String userId = mAuth.getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        userRef.child("username").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String username = snapshot.exists() && snapshot.getValue(String.class) != null ? snapshot.getValue(String.class) : "Player";
                executeJoinDatabaseUpdates(userId, username, playersMap, selectedSlot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Toast.makeText(SlotAndUidActivity.this, "Error loading username", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void executeJoinDatabaseUpdates(String userId, String username, Map<String, String> playersMap, int selectedSlot) {
        DatabaseReference slotRef = FirebaseDatabase.getInstance()
                .getReference("joinings")
                .child(matchId)
                .child(String.valueOf(selectedSlot));

        slotRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                if (currentData.getValue() != null) {
                    return Transaction.abort();
                } else {
                    Map<String, Object> joinDetails = new HashMap<>();
                    joinDetails.put("userId", userId);
                    joinDetails.put("username", username);
                    joinDetails.put("players", playersMap); // ✅ Confirmed IGNs only
                    joinDetails.put("slotNo", selectedSlot);
                    joinDetails.put("nameChanged", false);
                    joinDetails.put("deposit", roundToTwoDecimals(usedDeposit));
                    joinDetails.put("winnings", roundToTwoDecimals(usedWinnings));
                    joinDetails.put("bonus", roundToTwoDecimals(usedBonus));
                    currentData.setValue(joinDetails);
                    return Transaction.success(currentData);
                }
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                if (committed) {
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("/users/" + userId + "/deposit", roundToTwoDecimals(usedDeposit));
                    updates.put("/users/" + userId + "/winnings", roundToTwoDecimals(usedWinnings));
                    updates.put("/users/" + userId + "/bonus", roundToTwoDecimals(usedBonus));
                    updates.put("/users/" + userId + "/joinedMatchIds/" + matchId, true);

                    FirebaseDatabase.getInstance().getReference().updateChildren(updates)
                            .addOnCompleteListener(task -> {
                                progressDialog.dismiss();

                                if (task.isSuccessful()) {
                                    Toast.makeText(SlotAndUidActivity.this, "Joined match successfully!", Toast.LENGTH_SHORT).show();

                                    // Add Transaction
                                    String amount = getIntent().getStringExtra("entryFee");
                                    if (amount == null || amount.equalsIgnoreCase("Free") || amount.isEmpty()) amount = "0";
                                    String isBonus = (matchCategory != null && matchCategory.equalsIgnoreCase("Bonus Match")) ? "Bonus " : "";
                                    String mTitle = matchTitle != null ? matchTitle : "Tournament Match";
                                    String reason = "Joined " + isBonus + "Match: " + mTitle;

                                    DatabaseReference txnRef = FirebaseDatabase.getInstance().getReference("transactions").child(userId);
                                    String timestampKey = String.valueOf(System.currentTimeMillis());
                                    String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
                                    String txnId = generateRandomTxnId(6);

                                    txnModel model = new txnModel(date, reason, amount, txnId, "success");
                                    model.setDepositUsed(String.valueOf(usedDeposit));
                                    model.setWinningUsed(String.valueOf(usedWinnings));
                                    model.setBonusUsed(String.valueOf(usedBonus));
                                    model.setWalletType(String.format(Locale.getDefault(), "Deposit: %.1f | Winning: %.1f | Bonus: %.1f", usedDeposit, usedWinnings, usedBonus));
                                    model.setTimestamp(System.currentTimeMillis());
                                    txnRef.child(timestampKey).setValue(model);

                                    finish();
                                } else {
                                    Toast.makeText(SlotAndUidActivity.this, "Failed to update user profile", Toast.LENGTH_SHORT).show();
                                }
                            });
                } else {
                    progressDialog.dismiss();
                    Toast.makeText(SlotAndUidActivity.this, "Yeh slot abhi-abhi kisi aur ne book kar liya hai! Kripya doosra slot chunein.", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private String generateRandomTxnId(int length) {
        String chars = "0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
