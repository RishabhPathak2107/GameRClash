package com.tournaments.chachhaesports;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.tournaments.chachhaesports.Adapters.ChatAdapter;
import com.tournaments.chachhaesports.Models.chatModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class chatMessage extends AppCompatActivity {

    RecyclerView recyclerView;
    EditText messageInput;
    ImageButton sendButton;
    Toolbar toolbar;
    ChatAdapter adapter;
    List<chatModel> messageList;
    DatabaseReference chatRef;
    LinearLayout bottomBar;
    ImageView back_btn;
    FirebaseAuth mAuth;
    String currentUserId, currentUserName = "Anonymous";

    List<String> bannedWords = Arrays.asList(
            "mc", "bc", "bkl", "chutiya", "saala", "gaand", "madarchod", "behenchod"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_message);
        back_btn = findViewById(R.id.back_button);
        back_btn.setOnClickListener(v -> finish());

        toolbar = findViewById(R.id.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        int statusBarHeight = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (statusBarHeight > 0) {
            toolbar.setPadding(0, getResources().getDimensionPixelSize(statusBarHeight), 0, 0);
            toolbar.setClipToPadding(false);
        }

        recyclerView = findViewById(R.id.recyclerViewMessages);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        bottomBar = findViewById(R.id.bottomBar);

        ViewCompat.setOnApplyWindowInsetsListener(bottomBar, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), systemBars.bottom);
            return insets;
        });

        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        currentUserId = mAuth.getCurrentUser().getUid();

        String receiverUserId = getIntent().getStringExtra("receiverUserId");
        boolean isPrivateChat = (receiverUserId != null && !receiverUserId.isEmpty());

        if (isPrivateChat) {
            FirebaseDatabase.getInstance().getReference("users").child(currentUserId)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            Boolean isListed = snapshot.child("isListed").getValue(Boolean.class);
                            if (isListed == null || !isListed) {
                                android.app.Dialog dialog = new android.app.Dialog(chatMessage.this);
                                dialog.setContentView(R.layout.dialog_locked_feature);
                                dialog.setCancelable(false);
                                if (dialog.getWindow() != null) {
                                    dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                                }

                                TextView title = dialog.findViewById(R.id.dialogTitle);
                                TextView message = dialog.findViewById(R.id.dialogMessage);
                                android.widget.Button btnCancel = dialog.findViewById(R.id.btnDialogCancel);
                                android.widget.Button btnAction = dialog.findViewById(R.id.btnDialogAction);

                                title.setText("🔒 Private Chat Locked");
                                message.setText("To chat with other gamers and unlock private messaging, you need to list your profile in Find Your Mates for just ₹10.");
                                btnAction.setText("List Profile (₹10)");

                                btnCancel.setOnClickListener(v -> {
                                    dialog.dismiss();
                                    finish();
                                });

                                btnAction.setOnClickListener(v -> {
                                    dialog.dismiss();
                                    startActivity(new Intent(chatMessage.this, UserSearchActivity.class));
                                    finish();
                                });

                                dialog.show();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });

            String chatId;
            if (currentUserId.compareTo(receiverUserId) < 0) {
                chatId = currentUserId + "_" + receiverUserId;
            } else {
                chatId = receiverUserId + "_" + currentUserId;
            }
            chatRef = FirebaseDatabase.getInstance().getReference("PrivateChats").child(chatId).child("messages");

            // Mark as seen if receiver opens it
            if (chatRef.getParent() != null) {
                chatRef.getParent().addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String lastSender = snapshot.child("lastSenderUid").getValue(String.class);
                        if (lastSender != null && !lastSender.equals(currentUserId)) {
                            chatRef.getParent().child("isSeen").setValue(true);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }

            FirebaseDatabase.getInstance().getReference("users").child(receiverUserId).child("username")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                String rName = snapshot.getValue(String.class);
                                TextView titleView = findViewById(R.id.toolbar_title);
                                if (titleView != null && rName != null) {
                                    titleView.setText("Chat: @" + rName);
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
        } else {
            chatRef = FirebaseDatabase.getInstance().getReference("ChatMessages");
        }

        FirebaseDatabase.getInstance().getReference("users").child(currentUserId).child("username")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            currentUserName = snapshot.getValue(String.class);
                            adapter.setCurrentUserName(currentUserName); // Set username in adapter
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        sendButton.setOnClickListener(v -> {
            String text = messageInput.getText().toString().trim();

            if (TextUtils.isEmpty(text)) {
                Toast.makeText(this, "Please type a message", Toast.LENGTH_SHORT).show();
                return;
            }

            String filteredText = sanitizeText(text);

            String messageId = chatRef.push().getKey();
            chatModel message = new chatModel(currentUserName, filteredText);
            chatRef.child(messageId).setValue(message);

            if (isPrivateChat && chatRef.getParent() != null) {
                chatRef.getParent().child("lastTimestamp").setValue(System.currentTimeMillis());
                chatRef.getParent().child("lastSenderUid").setValue(currentUserId);
                chatRef.getParent().child("lastMessage").setValue(filteredText);
                chatRef.getParent().child("isSeen").setValue(false);
            }

            messageInput.setText("");
        });

        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    chatModel msg = data.getValue(chatModel.class);
                    messageList.add(msg);
                }
                adapter.notifyDataSetChanged();
                recyclerView.scrollToPosition(messageList.size() - 1);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private String sanitizeText(String message) {
        String[] words = message.split("\\s+");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            boolean replaced = false;
            for (String bad : bannedWords) {
                if (word.equalsIgnoreCase(bad)) {
                    result.append("*".repeat(bad.length())).append(" ");
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                result.append(word).append(" ");
            }
        }

        return result.toString().trim();
    }
}
