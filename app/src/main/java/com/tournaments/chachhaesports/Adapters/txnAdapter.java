package com.tournaments.chachhaesports.Adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.tournaments.chachhaesports.Models.txnModel;
import com.tournaments.chachhaesports.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class txnAdapter extends RecyclerView.Adapter<txnAdapter.holder> {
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
        holder.status.setText(model.getStatus() != null ? model.getStatus() : "Success");
        holder.txnId.setText("#id: " + (model.getId() != null ? model.getId() : "N/A"));

        // Clean compound drawables from amount view so formatted "+ ₹10" text looks clean
        holder.amount.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);

        boolean isSub = isSubtractTransaction(model);
        String cleanAmountStr = cleanAmountText(model.getAmount());

        if (isSub) {
            holder.amount.setText("- ₹" + cleanAmountStr);
            holder.amount.setTextColor(Color.parseColor("#EF4444")); // Red
        } else {
            holder.amount.setText("+ ₹" + cleanAmountStr);
            holder.amount.setTextColor(Color.parseColor("#10B981")); // Green
        }

        // Status badge color
        if (model.getStatus() != null) {
            switch (model.getStatus().toLowerCase()) {
                case "success":
                    holder.status.setBackground(ContextCompat.getDrawable(mContext, R.drawable.status_success_bg));
                    break;
                case "pending":
                    holder.status.setBackground(ContextCompat.getDrawable(mContext, R.drawable.status_pending_bg));
                    break;
                case "failed":
                    holder.status.setBackground(ContextCompat.getDrawable(mContext, R.drawable.status_failed_bg));
                    break;
            }
        }

        // Click Popup Dialog
        holder.itemView.setOnClickListener(v -> showTransactionDetailsDialog(model, isSub, cleanAmountStr));
    }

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
        return amount.replace("+", "").replace("-", "").replace("₹", "").trim();
    }

    private String inferWalletType(txnModel model) {
        if (model.getWalletType() != null && !model.getWalletType().trim().isEmpty()) {
            return model.getWalletType();
        }
        String reasonLower = model.getReason() != null ? model.getReason().toLowerCase() : "";
        if (reasonLower.contains("join") || reasonLower.contains("entry")) {
            return "Deposit / Winning Wallet";
        } else if (reasonLower.contains("withdraw")) {
            return "Winning Wallet";
        } else if (reasonLower.contains("won") || reasonLower.contains("winning")) {
            return "Winning Wallet";
        } else if (reasonLower.contains("refer") || reasonLower.contains("bonus")) {
            return "Bonus Wallet";
        } else {
            return "Deposit Wallet";
        }
    }

    private void showTransactionDetailsDialog(txnModel model, boolean isSub, String cleanAmount) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        View dialogView = LayoutInflater.from(mContext).inflate(R.layout.dialog_transaction_details, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvDialogAmount = dialogView.findViewById(R.id.dialogAmount);
        TextView tvDialogReason = dialogView.findViewById(R.id.dialogReason);
        TextView tvDialogWalletType = dialogView.findViewById(R.id.dialogWalletType);
        TextView tvDialogTime = dialogView.findViewById(R.id.dialogTime);
        TextView tvDialogTxnId = dialogView.findViewById(R.id.dialogTxnId);
        TextView tvDialogStatus = dialogView.findViewById(R.id.dialogStatus);
        Button btnClose = dialogView.findViewById(R.id.btnCloseDialog);

        // Amount & Color
        if (isSub) {
            tvDialogAmount.setText("- ₹" + cleanAmount);
            tvDialogAmount.setTextColor(Color.parseColor("#EF4444"));
        } else {
            tvDialogAmount.setText("+ ₹" + cleanAmount);
            tvDialogAmount.setTextColor(Color.parseColor("#10B981"));
        }

        tvDialogReason.setText(model.getReason() != null ? model.getReason() : "Transaction");
        tvDialogWalletType.setText(inferWalletType(model));

        // Exact Date & Time
        if (model.getTimestamp() > 0) {
            String exactTime = new SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault()).format(new Date(model.getTimestamp()));
            tvDialogTime.setText(exactTime);
        } else {
            tvDialogTime.setText(model.getDate() != null ? model.getDate() : "N/A");
        }

        tvDialogTxnId.setText("#" + (model.getId() != null ? model.getId() : "N/A"));

        String statusStr = model.getStatus() != null ? model.getStatus() : "Success";
        tvDialogStatus.setText(statusStr);

        if (statusStr.equalsIgnoreCase("Pending")) {
            tvDialogStatus.setBackground(ContextCompat.getDrawable(mContext, R.drawable.status_pending_bg));
        } else if (statusStr.equalsIgnoreCase("Failed")) {
            tvDialogStatus.setBackground(ContextCompat.getDrawable(mContext, R.drawable.status_failed_bg));
        } else {
            tvDialogStatus.setBackground(ContextCompat.getDrawable(mContext, R.drawable.status_success_bg));
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public int getItemCount() {
        return mlist.size();
    }

    class holder extends RecyclerView.ViewHolder {
        TextView date, reason, amount, status, txnId;

        public holder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.date);
            reason = itemView.findViewById(R.id.reason);
            amount = itemView.findViewById(R.id.amount);
            status = itemView.findViewById(R.id.status);
            txnId = itemView.findViewById(R.id.id);
        }
    }
}
