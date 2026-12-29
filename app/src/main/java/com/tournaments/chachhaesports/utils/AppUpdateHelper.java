package com.tournaments.chachhaesports.utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.tournaments.chachhaesports.R;

public class AppUpdateHelper {

    private static final String TAG = "AppUpdateHelper";
    private static Dialog updateDialog = null;

    public static void checkAppUpdate(Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        DatabaseReference appDetailsRef = FirebaseDatabase.getInstance().getReference("AppDetails");
        appDetailsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (activity.isFinishing()) return;
                if (!snapshot.exists()) return;

                String currentVersion = getCurrentVersionName(activity);
                String latestVersion = "";

                if (snapshot.child("latestVersion").exists() && snapshot.child("latestVersion").getValue() != null) {
                    latestVersion = String.valueOf(snapshot.child("latestVersion").getValue()).trim();
                }

                // Fetch AppLink from AppDetails/AllLinks/AppLink
                String appLink = "";
                if (snapshot.child("AllLinks").child("AppLink").exists() && snapshot.child("AllLinks").child("AppLink").getValue() != null) {
                    appLink = String.valueOf(snapshot.child("AllLinks").child("AppLink").getValue());
                }

                boolean isUpdateRequired = false;

                // Match currentVersion with latestVersion
                if (!TextUtils.isEmpty(latestVersion)) {
                    if (!currentVersion.trim().equalsIgnoreCase(latestVersion)) {
                        isUpdateRequired = true;
                    }
                }

                if (isUpdateRequired) {
                    showForceUpdateDialog(
                            activity,
                            "App Update Required",
                            "Your app is not on the latest version. Please update to the latest version to continue using the app.",
                            appLink,
                            currentVersion,
                            latestVersion
                    );
                } else {
                    if (updateDialog != null && updateDialog.isShowing()) {
                        try {
                            updateDialog.dismiss();
                        } catch (Exception ignored) {}
                        updateDialog = null;
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Database read cancelled: " + error.getMessage());
            }
        });
    }

    private static void showForceUpdateDialog(Activity activity, String title, String message, String appLink, String currentVer, String latestVer) {
        if (activity == null || activity.isFinishing()) return;

        if (updateDialog != null && updateDialog.isShowing()) {
            return;
        }

        updateDialog = new Dialog(activity);
        updateDialog.setContentView(R.layout.dialog_app_update);
        updateDialog.setCancelable(false);
        updateDialog.setCanceledOnTouchOutside(false);

        if (updateDialog.getWindow() != null) {
            updateDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvTitle = updateDialog.findViewById(R.id.tvUpdateTitle);
        TextView tvMsg = updateDialog.findViewById(R.id.tvUpdateMessage);
        TextView tvVerDetails = updateDialog.findViewById(R.id.tvVersionDetails);
        View btnUpdate = updateDialog.findViewById(R.id.btnUpdateNow);

        if (tvTitle != null && !TextUtils.isEmpty(title)) {
            tvTitle.setText(title);
        }
        if (tvMsg != null && !TextUtils.isEmpty(message)) {
            tvMsg.setText(message);
        }
        if (tvVerDetails != null) {
            if (!TextUtils.isEmpty(latestVer)) {
                tvVerDetails.setText("Current: v" + currentVer + " | Latest: v" + latestVer);
                tvVerDetails.setVisibility(View.VISIBLE);
            } else {
                tvVerDetails.setVisibility(View.GONE);
            }
        }

        if (btnUpdate != null) {
            btnUpdate.setOnClickListener(v -> {
                String targetUrl = appLink;
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(activity, "Could not open update link.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Intercept back button to exit app when update dialog is showing
        updateDialog.setOnKeyListener((dialogInterface, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                activity.finishAffinity();
                return true;
            }
            return false;
        });

        try {
            updateDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing update dialog: " + e.getMessage());
        }
    }

    public static String getCurrentVersionName(Context context) {
        try {
            PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "1.0";
        }
    }
}
