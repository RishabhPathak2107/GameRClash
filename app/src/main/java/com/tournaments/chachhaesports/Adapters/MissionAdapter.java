package com.tournaments.chachhaesports.Adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tournaments.chachhaesports.Models.MissionModel;
import com.tournaments.chachhaesports.R;

import java.util.ArrayList;
import java.util.Locale;

public class MissionAdapter extends RecyclerView.Adapter<MissionAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<MissionModel> missionList;
    private final OnClaimClickListener listener;

    public interface OnClaimClickListener {
        void onClaimClick(MissionModel mission);
    }

    public MissionAdapter(Context context, ArrayList<MissionModel> missionList, OnClaimClickListener listener) {
        this.context = context;
        this.missionList = missionList;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvReward, tvProgress;
        ProgressBar progressBar;
        Button btnClaim;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvMissionTitle);
            tvDesc = itemView.findViewById(R.id.tvMissionDesc);
            tvReward = itemView.findViewById(R.id.tvMissionReward);
            tvProgress = itemView.findViewById(R.id.tvMissionProgress);
            progressBar = itemView.findViewById(R.id.progressBarMission);
            btnClaim = itemView.findViewById(R.id.btnClaimMission);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_mission, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MissionModel model = missionList.get(position);

        holder.tvTitle.setText(model.getTitle());
        holder.tvDesc.setText(model.getDescription());
        holder.tvReward.setText(String.format(Locale.getDefault(), "%.0f", model.getRewardAmount()));

        // Dynamic price color rule (Green < 10, Yellow <= 50, Red > 50)
        double reward = model.getRewardAmount();
        int tierColor;
        int btnDrawableRes;

        if (reward < 10.0) {
            tierColor = Color.parseColor("#22C55E"); // Green
            btnDrawableRes = R.drawable.btn_angled_green;
        } else if (reward <= 50.0) {
            tierColor = Color.parseColor("#FFC107"); // Yellow / Gold
            btnDrawableRes = R.drawable.btn_angled_gold;
        } else {
            tierColor = Color.parseColor("#EF4444"); // Red
            btnDrawableRes = R.drawable.btn_angled_red;
        }

        holder.tvReward.setTextColor(tierColor);
        holder.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(tierColor));

        holder.tvProgress.setText(String.format(Locale.getDefault(), "%d / %d", model.getCurrentProgress(), model.getTargetCount()));

        int progressPercent = (int) (((float) model.getCurrentProgress() / model.getTargetCount()) * 100);
        holder.progressBar.setProgress(progressPercent);

        if (model.isClaimed()) {
            holder.btnClaim.setText("CLAIMED");
            holder.btnClaim.setBackgroundResource(R.drawable.btn_angled_locked);
            holder.btnClaim.setTextColor(Color.parseColor("#94A3B8"));
            holder.btnClaim.setEnabled(false);
        } else if (model.isCompleted()) {
            holder.btnClaim.setText("CLAIM");
            holder.btnClaim.setBackgroundResource(btnDrawableRes);
            holder.btnClaim.setTextColor(Color.parseColor("#000000"));
            holder.btnClaim.setEnabled(true);
            holder.btnClaim.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onClaimClick(model);
                }
            });
        } else {
            holder.btnClaim.setText("LOCKED");
            holder.btnClaim.setBackgroundResource(R.drawable.btn_angled_locked);
            holder.btnClaim.setTextColor(Color.parseColor("#94A3B8"));
            holder.btnClaim.setEnabled(false);
        }
    }

    @Override
    public int getItemCount() {
        return missionList.size();
    }
}
