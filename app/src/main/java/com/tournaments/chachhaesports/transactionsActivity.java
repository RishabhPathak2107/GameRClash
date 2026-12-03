package com.tournaments.chachhaesports;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.tournaments.chachhaesports.Adapters.txnAdapter;
import com.tournaments.chachhaesports.Models.txnModel;

import java.util.ArrayList;

public class transactionsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ArrayList<txnModel> txnList;
    private txnAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private TextView emptyView;
    Toolbar toolbar;
    ImageView back_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);
        back_btn = findViewById(R.id.back_button);
        back_btn.setOnClickListener(v -> finish());
        getSupportActionBar().hide();
        toolbar = findViewById(R.id.toolbar);

        int statusBarHeight = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            statusBarHeight = getResources().getDimensionPixelSize(resourceId);
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });
        toolbar.setPadding(0, statusBarHeight, 0, 0);
        toolbar.setClipToPadding(false);

        recyclerView = findViewById(R.id.transactionRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        swipeRefresh = findViewById(R.id.swipeRefresh);
        emptyView = findViewById(R.id.emptyView);

        txnList = new ArrayList<>();
        adapter = new txnAdapter(this, txnList);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(() -> {
            loadTransactions();
            swipeRefresh.setRefreshing(false);
        });

        loadTransactions();
    }

    private void loadTransactions() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        DatabaseReference txnRef = FirebaseDatabase.getInstance()
                .getReference("transactions")
                .child(userId);

        txnRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                txnList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    txnModel txn = ds.getValue(txnModel.class);
                    if (txn != null) {
                        if (txn.getReason() == null || txn.getReason().trim().isEmpty() || txn.getReason().equals("Transaction")) {
                            if (ds.child("title").exists()) {
                                txn.setReason(ds.child("title").getValue(String.class));
                            } else if (ds.child("reason").exists()) {
                                txn.setReason(ds.child("reason").getValue(String.class));
                            }
                        }
                        if (txn.getId() == null || txn.getId().trim().isEmpty() || txn.getId().equals("N/A")) {
                            if (ds.child("txnId").exists()) {
                                txn.setId(ds.child("txnId").getValue(String.class));
                            } else {
                                txn.setId(ds.getKey());
                            }
                        }
                        if (txn.getTimestamp() <= 0) {
                            if (ds.child("timestamp").exists()) {
                                try {
                                    Long ts = ds.child("timestamp").getValue(Long.class);
                                    if (ts != null) txn.setTimestamp(ts);
                                } catch (Exception ignored) {}
                            } else {
                                try {
                                    long keyLong = Long.parseLong(ds.getKey());
                                    if (keyLong > 1000000000L) {
                                        txn.setTimestamp(keyLong);
                                    }
                                } catch (Exception ignored) {}
                            }
                        }
                        txnList.add(0, txn); // Show newest transaction at the top
                    }
                }
                adapter.notifyDataSetChanged();

                if (txnList.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                } else {
                    emptyView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(transactionsActivity.this, "Failed to load transactions", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
