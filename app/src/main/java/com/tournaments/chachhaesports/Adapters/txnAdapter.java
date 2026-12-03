package com.tournaments.chachhaesports.Adapters;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.tournaments.chachhaesports.Models.txnModel;
import com.tournaments.chachhaesports.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class txnAdapter extends RecyclerView.Adapter<txnAdapter.holder> {

    private static final String GREEN = "#10B981";
    private static final String GREEN_BG = "#2610B981";
    private static final String RED = "#EF4444";
    private static final String RED_BG = "#26EF4444";
    private static final String AMBER = "#F59E0B";
    private static final String AMBER_BG = "#26F59E0B";
    private static final String BLUE = "#38BDF8";

    private final ArrayList<txnModel> mlist;
    private final Context mContext;

    public txnAdapter(Context context, ArrayList<txnModel> list) {
        this.mContext = context;
        this.mlist = list;
    }

    @NonNull
    @Override
    public holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.transaction_item, parent, false);
        return new holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull holder holder, int position) {
        txnModel model = mlist.get(position);

        holder.date.setText(model.getDate());
        holder.reason.setText(model.getReason() != null ? model.getReason() : "Transaction");
        holder.txnId.setText("#id: " + (model.getId() != null ? model.getId() : "N/A"));

        // Rupee drawable (XML me bhi hai, safe side ke liye)
        holder.amount.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.rupee16, 0);
        holder.amount.setCompoundDrawablePadding(4);

        boolean isSub = isSubtractTransaction(model);
        String cleanAmountStr = cleanAmountText(model.getAmount());

        // Amount + icon (credit / debit)
        holder.amount.setText((isSub ? "- " : "+ ") + cleanAmountStr);
        applyDirectionStyle(holder.iconCard, holder.icon, holder.amount, isSub);

        // Status chip
        String statusStr = model.getStatus() != null ? model.getStatus() : "Success";
        applyStatusStyle(holder.statusCard, holder.status, statusStr);

        // Click -> details dialog
        holder.itemView.setOnClickListener(v -> showTransactionDetailsDialog(model, isSub, cleanAmountStr));
    }

    // ---------- Styling helpers ----------

    private void applyStatusStyle(MaterialCardView card, TextView tv, String status) {
        String textColor;
        String bgColor;
        switch (status.toLowerCase()) {
            case "pending":
                textColor = AMBER;
                bgColor = AMBER_BG;
                break;
            case "failed":
                textColor = RED;
                bgColor = RED_BG;
                break;
            default: // success
                textColor = GREEN;
                bgColor = GREEN_BG;
                break;
        }
        card.setCardBackgroundColor(Color.parseColor(bgColor));
        tv.setTextColor(Color.parseColor(textColor));
        tv.setText("● " + status);
    }

    private void applyDirectionStyle(MaterialCardView iconCard, TextView icon, TextView amount, boolean isSub) {
        if (isSub) {
            icon.setText("↑");
            icon.setTextColor(Color.parseColor(RED));
            iconCard.setCardBackgroundColor(Color.parseColor(RED_BG));
            if (amount != null) amount.setTextColor(Color.parseColor(RED));
        } else {
            icon.setText("↓");
            icon.setTextColor(Color.parseColor(GREEN));
            iconCard.setCardBackgroundColor(Color.parseColor(GREEN_BG));
            if (amount != null) amount.setTextColor(Color.parseColor(GREEN));
        }
    }

    // ---------- Logic ----------

    private boolean isSubtractTransaction(txnModel model) {
        if (model.getAmount() != null) {
            String amt = model.getAmount().trim();
            if (amt.startsWith("-")) return true;
            if (amt.startsWith("+")) return false;
        }
        String reasonLower = model.getReason() != null ? model.getReason().toLowerCase() : "";
        return reasonLower.contains("withdraw") ||
                reasonLower.contains("join") ||
                reasonLower.contains("entry") ||
                reasonLower.contains("deduct") ||
                reasonLower.contains("fee") ||
                reasonLower.contains("paid");
    }

    private String cleanAmountText(String amount) {
        if (amount == null) return "0";
        return amount.replace("+", "").replace("-", "").trim();
    }

    // ---------- Dialog ----------

    private void showTransactionDetailsDialog(txnModel model, boolean isSub, String cleanAmount) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        View dialogView = LayoutInflater.from(mContext).inflate(R.layout.dialog_transaction_details, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            // Rounded card ke peeche default background na dikhe
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvDialogAmount = dialogView.findViewById(R.id.dialogAmount);
        TextView tvDialogReason = dialogView.findViewById(R.id.dialogReason);
        TextView tvDialogDeposit = dialogView.findViewById(R.id.dialogDeposit);
        TextView tvDialogWinning = dialogView.findViewById(R.id.dialogWinning);
        TextView tvDialogBonus = dialogView.findViewById(R.id.dialogBonus);
        TextView tvDialogTime = dialogView.findViewById(R.id.dialogTime);
        TextView tvDialogTxnId = dialogView.findViewById(R.id.dialogTxnId);
        TextView tvDialogStatus = dialogView.findViewById(R.id.dialogStatus);
        TextView tvDialogIcon = dialogView.findViewById(R.id.dialogIcon);
        MaterialCardView cardDialogIcon = dialogView.findViewById(R.id.dialogIconCard);
        MaterialCardView cardDialogStatus = dialogView.findViewById(R.id.dialogStatusCard);
        Button btnClose = dialogView.findViewById(R.id.btnCloseDialog);

        // Amount + hero icon
        tvDialogAmount.setText((isSub ? "- " : "+ ") + cleanAmount);
        applyDirectionStyle(cardDialogIcon, tvDialogIcon, tvDialogAmount, isSub);

        tvDialogReason.setText(model.getReason() != null ? model.getReason() : "Transaction");

        // Wallet breakdown
        double depVal = parseSafe(model.getDepositUsed());
        double winVal = parseSafe(model.getWinningUsed());
        double bonVal = parseSafe(model.getBonusUsed());

        if (isSub) {
            tvDialogDeposit.setText(depVal > 0 ? "- " + model.getDepositUsed() : "0.0");
            tvDialogDeposit.setTextColor(Color.parseColor(depVal > 0 ? RED : BLUE));

            tvDialogWinning.setText(winVal > 0 ? "- " + model.getWinningUsed() : "0.0");
            tvDialogWinning.setTextColor(Color.parseColor(winVal > 0 ? RED : GREEN));

            tvDialogBonus.setText(bonVal > 0 ? "- " + model.getBonusUsed() : "0.0");
            tvDialogBonus.setTextColor(Color.parseColor(bonVal > 0 ? RED : AMBER));
        } else {
            tvDialogDeposit.setText(depVal > 0 ? "+ " + model.getDepositUsed() : "0.0");
            tvDialogDeposit.setTextColor(Color.parseColor(depVal > 0 ? GREEN : BLUE));

            tvDialogWinning.setText(winVal > 0 ? "+ " + model.getWinningUsed() : "0.0");
            tvDialogWinning.setTextColor(Color.parseColor(GREEN));

            tvDialogBonus.setText(bonVal > 0 ? "+ " + model.getBonusUsed() : "0.0");
            tvDialogBonus.setTextColor(Color.parseColor(AMBER));
        }

        // Exact date & time
        if (model.getTimestamp() > 0) {
            String exactTime = new SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault())
                    .format(new Date(model.getTimestamp()));
            tvDialogTime.setText(exactTime);
        } else {
            tvDialogTime.setText(model.getDate() != null ? model.getDate() : "N/A");
        }

        // Txn id + copy
        final String txnIdText = model.getId() != null ? model.getId() : "N/A";
        tvDialogTxnId.setText("#" + txnIdText);

        // Status chip
        String statusStr = model.getStatus() != null ? model.getStatus() : "Success";
        applyStatusStyle(cardDialogStatus, tvDialogStatus, statusStr);

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private double parseSafe(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public int getItemCount() {
        return mlist.size();
    }

    class holder extends RecyclerView.ViewHolder {
        TextView date, reason, amount, status, txnId, icon;
        MaterialCardView statusCard, iconCard;

        public holder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.date);
            reason = itemView.findViewById(R.id.reason);
            amount = itemView.findViewById(R.id.amount);
            status = itemView.findViewById(R.id.status);
            txnId = itemView.findViewById(R.id.id);
            icon = itemView.findViewById(R.id.icon);
            statusCard = itemView.findViewById(R.id.statusCard);
            iconCard = itemView.findViewById(R.id.iconCard);
        }
    }
}