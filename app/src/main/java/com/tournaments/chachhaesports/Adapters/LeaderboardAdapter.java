package com.tournaments.chachhaesports.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.tournaments.chachhaesports.Models.LeaderboardModel;
import com.tournaments.chachhaesports.R;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    Context context;
    ArrayList<LeaderboardModel> list;
    private String currentUsername = "";
    private String filterMode = "lifetime";

    public LeaderboardAdapter(Context context, ArrayList<LeaderboardModel> list) {
        this.context = context;
        this.list = list;
    }

    public void setFilterMode(String filterMode) {
        this.filterMode = filterMode != null ? filterMode : "lifetime";
        notifyDataSetChanged();
    }

    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername != null ? currentUsername : "";
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView rank, name, totalCoins;
        CircleImageView profileImg;
        LinearLayout itemContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            rank = itemView.findViewById(R.id.rank);
            name = itemView.findViewById(R.id.name);
            totalCoins = itemView.findViewById(R.id.total_coins);
            profileImg = itemView.findViewById(R.id.user_img);
            itemContainer = (LinearLayout) itemView;
        }
    }

    @NonNull
    @Override
    public LeaderboardAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.leaderboard_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderboardAdapter.ViewHolder holder, int position) {
        LeaderboardModel model = list.get(position);

        int rankNumber = position + 4;
        holder.rank.setText(String.valueOf(rankNumber));

        // Check if this item is the current logged-in user
        boolean isCurrentUser = !currentUsername.isEmpty() && currentUsername.equals(model.getUsername());

        if (isCurrentUser) {
            holder.name.setText("You");
            holder.itemContainer.setBackgroundResource(R.drawable.bg_leaderboard_highlight);
        } else {
            holder.name.setText(model.getFname() + " " + model.getLname());
            holder.itemContainer.setBackgroundResource(R.drawable.leaderboard_item_bg);
        }

        int score = model.getTotal_coins();
        if ("daily".equalsIgnoreCase(filterMode)) {
            score = model.getDaily_coins();
        } else if ("weekly".equalsIgnoreCase(filterMode)) {
            score = model.getWeekly_coins();
        }

        holder.totalCoins.setText(score + " pts");

        String profileUrl = model.getProfileImg();
        if (profileUrl != null && !profileUrl.isEmpty()) {
            if (context instanceof android.app.Activity) {
                android.app.Activity act = (android.app.Activity) context;
                if (act.isFinishing() || act.isDestroyed()) {
                    return;
                }
            }
            Glide.with(context)
                    .load(profileUrl)
                    .placeholder(R.drawable.sample_avatar)
                    .error(R.drawable.sample_avatar)
                    .into(holder.profileImg);
        } else {
            holder.profileImg.setImageResource(R.drawable.sample_avatar);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
