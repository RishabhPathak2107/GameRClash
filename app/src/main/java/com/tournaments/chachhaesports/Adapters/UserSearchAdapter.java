package com.tournaments.chachhaesports.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.tournaments.chachhaesports.Models.UserModel;
import com.tournaments.chachhaesports.R;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class UserSearchAdapter extends RecyclerView.Adapter<UserSearchAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<UserModel> userList;
    private final ArrayList<String> uidList;
    private final OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(String uid, UserModel user);
    }

    private ArrayList<String> unreadUidList = new ArrayList<>();
    private java.util.Map<String, String> lastMessageMap = new java.util.HashMap<>();

    public UserSearchAdapter(Context context, ArrayList<UserModel> userList, ArrayList<String> uidList, OnUserClickListener listener) {
        this.context = context;
        this.userList = userList;
        this.uidList = uidList;
        this.listener = listener;
    }

    public void setUnreadUidList(ArrayList<String> unreadUids) {
        this.unreadUidList = unreadUids != null ? unreadUids : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setLastMessageMap(java.util.Map<String, String> lastMsgMap) {
        this.lastMessageMap = lastMsgMap != null ? lastMsgMap : new java.util.HashMap<>();
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CircleImageView userImg;
        TextView tvUsername, tvPlayerTag;
        View vUnreadBadge;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userImg = itemView.findViewById(R.id.searchUserImg);
            tvUsername = itemView.findViewById(R.id.searchUsername);
            tvPlayerTag = itemView.findViewById(R.id.searchPlayerTag);
            vUnreadBadge = itemView.findViewById(R.id.vUnreadBadge);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserModel model = userList.get(position);
        String uid = uidList.get(position);

        holder.tvUsername.setText(model.getUsername() != null ? "@" + model.getUsername() : "Player");

        if (lastMessageMap != null && lastMessageMap.containsKey(uid) && lastMessageMap.get(uid) != null && !lastMessageMap.get(uid).isEmpty()) {
            holder.tvPlayerTag.setText(lastMessageMap.get(uid));
            holder.tvPlayerTag.setTextColor(android.graphics.Color.parseColor("#64748B"));
        } else {
            holder.tvPlayerTag.setText("Send a message to start your journey 🚀");
            holder.tvPlayerTag.setTextColor(android.graphics.Color.parseColor("#3B82F6"));
        }

        if (unreadUidList != null && unreadUidList.contains(uid)) {
            holder.vUnreadBadge.setVisibility(View.VISIBLE);
        } else {
            holder.vUnreadBadge.setVisibility(View.GONE);
        }

        String profileUrl = model.getProfileImg();
        if (profileUrl != null && !profileUrl.isEmpty()) {
            Glide.with(context)
                    .load(profileUrl)
                    .placeholder(R.drawable.user)
                    .error(R.drawable.user)
                    .into(holder.userImg);
        } else {
            holder.userImg.setImageResource(R.drawable.user);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUserClick(uid, model);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }
}
