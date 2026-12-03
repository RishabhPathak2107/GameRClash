package com.tournaments.chachhaesports;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.tournaments.chachhaesports.Models.txnModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Payment extends AppCompatActivity {

    private ImageView qrImage, backBtn;
    private TextView amountText;
    private EditText utrInput;
    private Button submitBtn;

    private String amount = "0";
    private String upiId = "", name = "", note = "";

    DatabaseReference dbRef;
    FirebaseAuth auth;
    String uid = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        qrImage = findViewById(R.id.qrImage);
        backBtn = findViewById(R.id.back_button);
        amountText = findViewById(R.id.amountText);
        utrInput = findViewById(R.id.utrInput);
        submitBtn = findViewById(R.id.submitBtn);

        Toolbar toolbar = findViewById(R.id.toolbar);
        int statusBarHeight = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            statusBarHeight = getResources().getDimensionPixelSize(resourceId);
        }
        if (toolbar != null) {
            toolbar.setPadding(0, statusBarHeight, 0, 0);
            toolbar.setClipToPadding(false);
        }

        backBtn.setOnClickListener(v -> finish());
        getSupportActionBar().hide();

        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            uid = auth.getCurrentUser().getUid();
        }

        dbRef = FirebaseDatabase.getInstance().getReference();

        // Get data from intent
        amount = getIntent().getStringExtra("amount");
        if (amount == null) amount = "0";
        amountText.setText("₹ " + amount);

        // Fetch App Details for UPI
        fetchAppDetails();

        submitBtn.setOnClickListener(v -> {
            String utr = utrInput.getText().toString().trim();
            if (utr.isEmpty()) {
                utrInput.setError("Please enter UTR / Transaction ID");
                return;
            }

            if (utr.length() < 12) {
                utrInput.setError("Enter valid 12-digit UTR");
                return;
            }

            verifyAndProcessPayment(utr);
        });
    }

    private void fetchAppDetails() {
        dbRef.child("AppDetails").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    if (snapshot.child("owner").child("upiId").exists()) {
                        upiId = snapshot.child("owner").child("upiId").getValue(String.class);
                    }
                    if (snapshot.child("owner").child("name").exists()) {
                        name = snapshot.child("owner").child("name").getValue(String.class);
                    }
                    if (snapshot.child("AddMoney").child(amount).exists()) {
                        note = "Add Money " + amount;
                    } else {
                        note = "Add Money";
                    }

                    generateQRCode(upiId, name, amount, note);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Payment.this, "Failed to load payment details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateQRCode(String upi, String name, String amt, String note) {
        String upiUri = "upi://pay?pa=" + upi + "&pn=" + UriEncode(name) + "&am=" + amt + "&cu=INR&tn=" + UriEncode(note);

        QRCodeWriter writer = new QRCodeWriter();
        try {
            com.google.zxing.common.BitMatrix bitMatrix = writer.encode(upiUri, BarcodeFormat.QR_CODE, 512, 512);
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.createBitmap(bitMatrix);
            qrImage.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error generating QR Code", Toast.LENGTH_SHORT).show();
        }
    }

    private String UriEncode(String s) {
        if (s == null) return "";
        try {
            return java.net.URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    private void verifyAndProcessPayment(String utr) {
        // 1. Check if UTR already used in All_Utr
        dbRef.child("All_Utr").child(utr).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Toast.makeText(Payment.this, "This UTR has already been used!", Toast.LENGTH_LONG).show();
                } else {
                    // 2. Check if UTR exists in utr_ids (simulated payment gateway approval)
                    dbRef.child("utr_ids").child(utr).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot utrSnapshot) {
                            if (utrSnapshot.exists()) {
                                // UTR exists, fetch amount recorded against it
                                Object amtObj = utrSnapshot.getValue();
                                double validAmount = 0.0;
                                try {
                                    if (amtObj instanceof Long) {
                                        validAmount = ((Long) amtObj).doubleValue();
                                    } else if (amtObj instanceof Double) {
                                        validAmount = (Double) amtObj;
                                    } else if (amtObj instanceof String) {
                                        validAmount = Double.parseDouble((String) amtObj);
                                    }
                                } catch (Exception ignored) {}

                                if (validAmount <= 0) {
                                    Toast.makeText(Payment.this, "Invalid amount recorded for this UTR", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                final double finalAmount = validAmount;

                                // Mark UTR as used in All_Utr
                                dbRef.child("All_Utr").child(utr).setValue(usernameOrId());

                                // Add to user deposit balance instantly using utr_ids value
                                DatabaseReference userRef = dbRef.child("users").child(uid);
                                userRef.child("deposit").addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot depSnap) {
                                        double currentDeposit = 0.0;
                                        if (depSnap.exists() && depSnap.getValue() != null) {
                                            try {
                                                if (depSnap.getValue(Double.class) != null) {
                                                    currentDeposit = depSnap.getValue(Double.class);
                                                } else if (depSnap.getValue(Long.class) != null) {
                                                    currentDeposit = depSnap.getValue(Long.class).doubleValue();
                                                }
                                            } catch (Exception ignored) {}
                                        }

                                        userRef.child("deposit").setValue(currentDeposit + finalAmount);

                                        // Save transaction with status "success"
                                        addTransactionToFirebase(uid, String.valueOf(finalAmount), "Add Money", utr, "success");

                                        // Check and award First Add Money bonus (₹5) + Referrer bonus (₹5) upon first verified add money
                                        checkAndAwardFirstAddMoneyAndReferrer(uid);

                                        // Remove from utr_ids
                                        dbRef.child("utr_ids").child(utr).removeValue();

                                        Toast.makeText(Payment.this, (int)(finalAmount) + " added to wallet.", Toast.LENGTH_LONG).show();
                                        finish();
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {}
                                });

                            } else {
                                // UTR not found in utr_ids yet
                                Toast.makeText(Payment.this,
                                        "UTR not found yet! Please try again in 1-2 minutes or contact support.",
                                        Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Payment.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String usernameOrId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "unknown";
    }

    private void addTransactionToFirebase(String userId, String amount, String reason, String txnId, String status) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("transactions")
                .child(userId);

        String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
        txnModel model = new txnModel(date, reason, amount, txnId, status);
        ref.child(txnId).setValue(model);
    }

    private void checkAndAwardFirstAddMoneyAndReferrer(String userId) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                // Check BOTH new flag and legacy flag to prevent duplicate payouts
                Boolean newFlag = snapshot.child("firstAddMoneyBonusPaid").getValue(Boolean.class);
                Boolean legacyFlag = snapshot.child("firstAddBonusPaid").getValue(Boolean.class);

                boolean alreadyPaidFirstAdd = (newFlag != null && newFlag) || (legacyFlag != null && legacyFlag);

                if (!alreadyPaidFirstAdd) {
                    // Mark BOTH flags immediately to lock out any duplicate payouts or retries
                    userRef.child("firstAddMoneyBonusPaid").setValue(true);
                    userRef.child("firstAddBonusPaid").setValue(true);

                    // 1. Award ₹5 First Add Money Bonus to depositing user
                    userRef.child("bonus").addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot bonusSnap) {
                            double currentBonus = 0.0;
                            if (bonusSnap.exists() && bonusSnap.getValue() != null) {
                                try {
                                    if (bonusSnap.getValue(Double.class) != null) {
                                        currentBonus = bonusSnap.getValue(Double.class);
                                    } else if (bonusSnap.getValue(Long.class) != null) {
                                        currentBonus = bonusSnap.getValue(Long.class).doubleValue();
                                    }
                                } catch (Exception ignored) {}
                            }

                            userRef.child("bonus").setValue(currentBonus + 5.0);

                            DatabaseReference txnRef = FirebaseDatabase.getInstance().getReference("transactions").child(userId);
                            String timestampKey = String.valueOf(System.currentTimeMillis());
                            String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
                            String txnId = generateRandomTxnId(6);

                            txnModel userTxn = new txnModel(date, "First Add Money Bonus", "5", txnId, "success");
                            txnRef.child(timestampKey).setValue(userTxn);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
                }

                // 2. Check and Award Referral Bonus to Referrer if not already paid for this referral
                Boolean refPaid = snapshot.child("referralBonusPaid").getValue(Boolean.class);
                boolean alreadyPaidReferral = (refPaid != null && refPaid);

                String referrerUid = snapshot.child("referrerUid").getValue(String.class);

                if (!alreadyPaidReferral && referrerUid != null && !referrerUid.isEmpty()) {
                    // Mark referral bonus as paid on this user's node
                    userRef.child("referralBonusPaid").setValue(true);

                    DatabaseReference referrerRef = FirebaseDatabase.getInstance().getReference("users").child(referrerUid);
                    referrerRef.child("bonus").addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot refSnap) {
                            double refBonus = 0.0;
                            if (refSnap.exists() && refSnap.getValue() != null) {
                                try {
                                    if (refSnap.getValue(Double.class) != null) {
                                        refBonus = refSnap.getValue(Double.class);
                                    } else if (refSnap.getValue(Long.class) != null) {
                                        refBonus = refSnap.getValue(Long.class).doubleValue();
                                    }
                                } catch (Exception ignored) {}
                            }

                            referrerRef.child("bonus").setValue(refBonus + 5.0);

                            DatabaseReference refTxnRef = FirebaseDatabase.getInstance().getReference("transactions").child(referrerUid);
                            String timestampKey = String.valueOf(System.currentTimeMillis());
                            String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
                            String txnId = generateRandomTxnId(6);

                            txnModel refTxn = new txnModel(date, "Referral Bonus", "5", txnId, "success");
                            refTxnRef.child(timestampKey).setValue(refTxn);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private String generateRandomTxnId(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder txnId = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < length; i++) {
            txnId.append(chars.charAt(random.nextInt(chars.length())));
        }
        return txnId.toString();
    }
}
