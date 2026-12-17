package com.tournaments.chachhaesports.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.tournaments.chachhaesports.MissionsActivity;
import com.tournaments.chachhaesports.R;
import com.tournaments.chachhaesports.databinding.FragmentHomeBinding;
import com.tournaments.chachhaesports.refer_earn;

public class HomeFragment extends Fragment {

        private FragmentHomeBinding binding;
        LinearLayout refer_earn, cardMissions;

        public View onCreateView(@NonNull LayoutInflater inflater,
                                 ViewGroup container, Bundle savedInstanceState) {
            HomeViewModel homeViewModel =
                    new ViewModelProvider(this).get(HomeViewModel.class);

            binding = FragmentHomeBinding.inflate(inflater, container, false);
            View root = binding.getRoot();

            refer_earn = root.findViewById(R.id.refer_earn);
            cardMissions = root.findViewById(R.id.cardMissions);

            refer_earn.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), refer_earn.class);
                startActivity(intent);
            });

            cardMissions.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), MissionsActivity.class);
                startActivity(intent);
            });

            return root;
        }

        @Override
        public void onDestroyView() {
            super.onDestroyView();
            binding = null;
        }
}
