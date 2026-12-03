package com.tournaments.chachhaesports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.tournaments.chachhaesports.Adapters.ResultAdapter;
import com.tournaments.chachhaesports.Models.Result_model;

import java.util.ArrayList;

public class UnifiedResultFragment extends Fragment {

    RecyclerView recyclerView;
    ResultAdapter resultAdapter;
    ArrayList<Result_model> list;
    ArrayList<Result_model> fullList;
    String category = "Battle Royale";

    public UnifiedResultFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_br_result, container, false);

        if (getArguments() != null) {
            category = getArguments().getString("category", "Battle Royale");
        }

        recyclerView = view.findViewById(R.id.recycleView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        list = new ArrayList<>();
        fullList = new ArrayList<>();
        resultAdapter = new ResultAdapter(list, getContext(), category);
        recyclerView.setAdapter(resultAdapter);

        // Get all match IDs from Results/{category}
        FirebaseDatabase.getInstance().getReference()
                .child("Results").child(category)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        fullList.clear();

                        for (DataSnapshot matchSnapshot : snapshot.getChildren()) {
                            String matchId = matchSnapshot.getKey();
                            Boolean isVisible = matchSnapshot.getValue(Boolean.class);

                            if (isVisible != null && isVisible) {
                                fetchMatchData(matchId);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        return view;
    }

    private void fetchMatchData(String matchId) {
        if (matchId == null) return;
        FirebaseDatabase.getInstance().getReference()
                .child("All_Matches").child(matchId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Result_model model = snapshot.getValue(Result_model.class);
                        if (model != null) {
                            if (model.getMatchId() == null || model.getMatchId().isEmpty()) {
                                model.setMatchId(matchId);
                            }
                            fullList.add(model);

                            // Sort descending by matchId (Firebase push keys are time-ordered: newest first)
                            fullList.sort((m1, m2) -> m2.getMatchId().compareTo(m1.getMatchId()));

                            // Take max to max recent 10 matches
                            list.clear();
                            int limit = Math.min(fullList.size(), 10);
                            list.addAll(fullList.subList(0, limit));
                            resultAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}
