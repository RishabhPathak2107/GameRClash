package com.tournaments.chachhaesports.Adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tournaments.chachhaesports.R;

import java.util.Set;

public class SlotAdapter extends RecyclerView.Adapter<SlotAdapter.SlotViewHolder> {

    private final Context context;
    private final int totalSlots;
    private final Set<Integer> takenSlots;
    private int selectedSlot = -1;
    private OnSlotSelectedListener listener;

    public interface OnSlotSelectedListener {
        void onSlotSelected(int slot);
    }

    public SlotAdapter(Context context, int totalSlots, Set<Integer> takenSlots, OnSlotSelectedListener listener) {
        this.context = context;
        this.totalSlots = totalSlots;
        this.takenSlots = takenSlots;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_slot, parent, false);
        return new SlotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlotViewHolder holder, int position) {
        int slotNumber = position + 1;
        holder.tvSlot.setText(String.valueOf(slotNumber));

        boolean isTaken = takenSlots.contains(slotNumber);
        boolean isSelected = (selectedSlot == slotNumber);

        if (holder.radioSlot != null) {
            holder.radioSlot.setChecked(isSelected);
        }

        if (isTaken) {
            holder.itemView.setBackgroundColor(Color.parseColor("#1E293B"));
            holder.tvSlot.setTextColor(Color.parseColor("#64748B"));
            holder.tvSlotStatus.setText("Booked");
            holder.tvSlotStatus.setTextColor(Color.parseColor("#EF4444"));
            holder.itemView.setEnabled(false);
            holder.itemView.setAlpha(0.4f);
        } else if (isSelected) {
            holder.itemView.setBackgroundColor(Color.parseColor("#10B981"));
            holder.tvSlot.setTextColor(Color.WHITE);
            holder.tvSlotStatus.setText("Selected");
            holder.tvSlotStatus.setTextColor(Color.WHITE);
            holder.itemView.setEnabled(true);
            holder.itemView.setAlpha(1.0f);
        } else {
            holder.itemView.setBackgroundColor(Color.parseColor("#111827"));
            holder.tvSlot.setTextColor(Color.parseColor("#FFFFFF"));
            holder.tvSlotStatus.setText("Available");
            holder.tvSlotStatus.setTextColor(Color.parseColor("#00FFFF"));
            holder.itemView.setEnabled(true);
            holder.itemView.setAlpha(1.0f);
        }

        holder.itemView.setOnClickListener(v -> {
            if (!isTaken) {
                int oldSelected = selectedSlot;
                selectedSlot = slotNumber;
                if (oldSelected != -1) notifyItemChanged(oldSelected - 1);
                notifyItemChanged(position);
                if (listener != null) {
                    listener.onSlotSelected(slotNumber);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return totalSlots;
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    public static class SlotViewHolder extends RecyclerView.ViewHolder {
        TextView tvSlot, tvSlotStatus;
        RadioButton radioSlot;

        public SlotViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSlot = itemView.findViewById(R.id.tvSlot);
            tvSlotStatus = itemView.findViewById(R.id.tvSlotStatus);
            radioSlot = itemView.findViewById(R.id.radioSlot);
        }
    }
}
