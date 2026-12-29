package com.tournaments.chachhaesports;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.tournaments.chachhaesports.Adapters.ChatAdapter;
import com.tournaments.chachhaesports.Models.UserModel;
import com.tournaments.chachhaesports.Models.chatModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AiAgentActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    EditText messageInput;
    ImageButton sendButton;
    Toolbar toolbar;
    ChatAdapter adapter;
    List<chatModel> messageList;
    ImageView back_btn, btnClearChat;
    LinearLayout bottomBar;
    Handler handler = new Handler(Looper.getMainLooper());

    // User live stats from Firebase
    double userDeposit = 0.0;
    double userWinnings = 0.0;
    double userBonus = 0.0;
    String userName = "Gamer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_agent);

        back_btn = findViewById(R.id.back_button);
        back_btn.setOnClickListener(v -> finish());

        btnClearChat = findViewById(R.id.btnClearChat);
        btnClearChat.setOnClickListener(v -> {
            messageList.clear();
            messageList.add(new chatModel("Chachha AI", "Arey chat saaf ho gayi! 🧹 Batao bhai, ab kya help karun aapki?"));
            adapter.notifyDataSetChanged();
        });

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
        adapter.setCurrentUserName("Chachha AI");
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Fetch live user stats from Firebase
        fetchUserData();

        // Initial Greeting from AI Assistant
        messageList.add(new chatModel("Chachha AI", "Arre bhai! 👋 Welcome to Chachha Esports. Main hoon aapka personal AI Gaming buddy! App ke kisi bhi screen, match, wallet ya rules ke baare mein kuch bhi poocho, sab bataunga! 😎"));
        adapter.notifyDataSetChanged();

        // Quick Suggestion Chips setup
        setupChip(R.id.chipJoin, "Match kaise join karein?");
        setupChip(R.id.chipBalance, "Mera wallet balance kitna hai?");
        setupChip(R.id.chipWithdraw, "Paisa kaise withdraw karein?");
        setupChip(R.id.chipRefer, "Refer & Earn kaise kaam karta hai?");
        setupChip(R.id.chipRules, "App ke rules kya hain?");

        sendButton.setOnClickListener(v -> {
            String text = messageInput.getText().toString().trim();
            if (TextUtils.isEmpty(text)) {
                Toast.makeText(this, "Kuch toh type karo bhai!", Toast.LENGTH_SHORT).show();
                return;
            }
            sendUserQuery(text);
        });
    }

    private void setupChip(int chipId, String queryText) {
        TextView chip = findViewById(chipId);
        if (chip != null) {
            chip.setOnClickListener(v -> sendUserQuery(queryText));
        }
    }

    private void sendUserQuery(String text) {
        messageList.add(new chatModel("You", text));
        adapter.notifyDataSetChanged();
        recyclerView.scrollToPosition(messageList.size() - 1);
        messageInput.setText("");

        // Generate friendly AI Response after a brief delay
        handler.postDelayed(() -> {
            String aiResponse = getAiResponse(text);
            messageList.add(new chatModel("Chachha AI", aiResponse));
            adapter.notifyDataSetChanged();
            recyclerView.scrollToPosition(messageList.size() - 1);
        }, 500);
    }

    private void fetchUserData() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            FirebaseDatabase.getInstance().getReference("users")
                    .child(auth.getCurrentUser().getUid())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                UserModel model = snapshot.getValue(UserModel.class);
                                if (model != null) {
                                    userDeposit = model.getDeposit();
                                    userWinnings = model.getWinnings();
                                    userBonus = model.getBonus();
                                    if (model.getUsername() != null) {
                                        userName = model.getUsername();
                                    }
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
        }
    }

    private String getAiResponse(String query) {
        String q = query.toLowerCase().replaceAll("[^a-z0-9 ]", "").trim();

        // 0. Bonus Cash
        if (q.contains("bonus") || q.contains("bons")) {
            return String.format(Locale.getDefault(),
                    "🎁 Bonus Cash Info:\nBhai, aapke paas abhi ₹%.2f bonus cash hai! Isko aap selected tournament matches mein entry fees ke liye use kar sakte ho (har match mein rule ke hisaab se fixed %% apply hota hai). 🎮",
                    userBonus);
        } 
        
        // 0.1. Deposit Cash
        else if (q.contains("deposit") || q.contains("depost")) {
            return String.format(Locale.getDefault(),
                    "💳 Deposit Cash Info:\nAapke wallet mein abhi ₹%.2f deposit cash available hai. Aap isse tournaments join karne ke liye use kar sakte ho. 🚀",
                    userDeposit);
        } 
        
        // 0.2. Winnings
        else if (q.contains("winning") || q.contains("winnings") || q.contains("jeet")) {
            return String.format(Locale.getDefault(),
                    "🏆 Winnings Balance:\nAapne matches jeet kar total ₹%.2f winnings collect ki hain! Aap inhein kabhi bhi 'Withdraw' karke apne UPI ya bank account mein transfer kar sakte ho. ⚡",
                    userWinnings);
        } 
        
        // 1. Wallet / Total Balance / Money
        else if (q.contains("wallet") || q.contains("walet") || q.contains("bal") || q.contains("money") || q.contains("paisa") || q.contains("cash") || q.contains("rupee")) {
            double total = userDeposit + userWinnings + userBonus;
            return String.format(Locale.getDefault(), 
                    "💰 Arre %s bhai! Yeh lo aapke wallet ka poora breakdown:\n\n• Total Balance: ₹%.2f\n• Deposit Cash: ₹%.2f\n• Winnings: ₹%.2f\n• Bonus Cash: ₹%.2f\n\nHomeScreen par top-right corner mein balance par tap karke aap aur paise add kar sakte ho! 🚀",
                    userName, total, userDeposit, userWinnings, userBonus);
        }

        // 2. Match / Tournament / Join / Game
        else if (q.contains("match") || q.contains("mach") || q.contains("tourn") || q.contains("join") || q.contains("game") || q.contains("free fire") || q.contains("bgmi") || q.contains("khel") || q.contains("play")) {
            return "🎮 Match join karna ekdam asaan hai bhai!\n\n1. HomeScreen / Dashboard par jao.\n2. Apna pasandida mode (Survival, Battle Royale, Clash Squad ya Lone Wolf ) select karo.\n3. Matches par click karke 'Join' dabao.\n\nBas dhyan rakhna ki wallet mein sufficient balance ho! 🎯";
        }

        // 3. Withdraw / Winnings / Payout
        else if (q.contains("with") || q.contains("widraw") || q.contains("nikal") || q.contains("payout") || q.contains("win") || q.contains("redeem") || q.contains("upi") || q.contains("bank")) {
            return String.format(Locale.getDefault(),
                    "💸 Arre waah %s! Winnings nikalni hain?\n\n• Aapki current Winnings: ₹%.2f\n• Wallet ya Profile section mein jao.\n• 'Withdraw' button par tap karo.\n• Apna UPI ID ya bank details daalo aur instant payout pao! ⚡",
                    userName, userWinnings);
        }

        // 4. Room ID / Password
        else if (q.contains("room") || q.contains("pass") || q.contains("id") || q.contains("code")) {
            return "🔑 Room ID aur Password ka scene ye hai bhai:\nMatch start hone se thodi der pehle Room ID & Password match details page ya Notifications mein update kar diya jata hai. Match time par active rehna! 🔔";
        }

        // 5. Missions & Rewards
        else if (q.contains("mission") || q.contains("task") || q.contains("reward") || q.contains("dail")) {
            return "🎯 Missions & Rewards screen par aapko daily challenges aur tasks milte hain! Unhe complete karke aap free bonus aur deposit cash jeet sakte ho. Ek baar home screen se Missions section zaroor check karna! 🎁";
        }

        // 6. Refer & Earn
        else if (q.contains("refer") || q.contains("refr") || q.contains("earn") || q.contains("friend") || q.contains("invite") || q.contains("share")) {
            return "🎁 Free mein cash kamana hai?\nHomeScreen par 'Refer and Earn' banner par jao, apna unique referral code dosto ke sath share karo. Jab wo join karenge aur play karenge, aapko bada bonus milega! 🤝";
        }

        // 7. Leaderboard & Results
        else if (q.contains("leader") || q.contains("rank") || q.contains("result") || q.contains("rsult") || q.contains("score")) {
            return "🏆 Leaderboard & Results:\nMatch khatam hote hi results aur rankings turant update ho jati hain. Aap Leaderboard section mein jaakar top gamers ki list dekh sakte ho ki kaun no. 1 par hai! 🥇";
        }

        // 8. Gamer Card & Profile
        else if (q.contains("gamer") || q.contains("card") || q.contains("profile") || q.contains("profl") || q.contains("search")) {
            return "👤 Gamer Card & Profile:\nAap apni profile mein jaakar apna custom Gamer Card dekh sakte ho, stats check kar sakte ho, aur Search Users icon par tap karke dusre players ko dhoondh kar unke sath private chat bhi kar sakte ho! 💬";
        }

        // 9. Chat / World Chat
        else if (q.contains("chat") || q.contains("msg") || q.contains("message") || q.contains("talk") || q.contains("baat")) {
            return "💬 World Chat & Private Chat:\nApp ke chat section mein aap saare global gamers ke sath 'World Chat' mein baat kar sakte ho ya fir kisi specific player ko search karke personal chat kar sakte ho! 🌐";
        }

        // 10. Rules / Fair Play / Hack
        else if (q.contains("rule") || q.contains("fair") || q.contains("hack") || q.contains("ban") || q.contains("cheat") || q.contains("suspend")) {
            return "⚠️ Fair Play Warning bhai!\nChachha Esports par hacking ya unfair means bilkul allowed nahi hai. Agar koi bhi rule break karta hai ya chat mein gaali galoj karta hai, toh account permanently suspend ho sakta hai. Clean khelo, safe raho! 🛡️";
        }

        // 11. Support / Contact
        else if (q.contains("support") || q.contains("help") || q.contains("contact") || q.contains("admin") || q.contains("issue")) {
            return "📞 Koi bhi problem ho toh tension mat lo!\nAap Profile ya Contact Us section mein jaakar 24/7 hamari support team ya admins se direct contact kar sakte ho. Hum turant help karenge! 🤝";
        }

        // 12. Lucky Draw
        else if (q.contains("lucky") || q.contains("draw") || q.contains("spin")) {
            return "🍀 Lucky Draw section mein aap participate karke exciting lucky prizes aur bonus jeet sakte ho. Try your luck today! ✨";
        }

        // 13. Greetings
        else if (q.contains("hi") || q.contains("hello") || q.contains("hey") || q.contains("namaste") || q.contains("sup")) {
            return "Hello " + userName + "! 👋 Batao bhai, aaj kaun sa tournament khelna hai? Main sab mein aapki help karne ke liye taiyar hoon! 😎";
        }

        // Fallback
        else {
            return "🤖 Arre bhai, thoda spelling ya dusre shabdon mein poochoge toh main turant samajh jaunga! \n\nAap mujhse inke baare mein pooch sakte ho:\n• Matches & Tournaments 🎮\n• Wallet & Balance 💰\n• Bonus Cash usage 🎁\n• Withdrawals 💸\n• Refer & Earn 🤝\n• Room ID & Password 🔑\n• Leaderboard & Results 🏆\n• Gamer Card & Profile 👤\n• World Chat 💬\n• Fair Play Rules ⚠️\n\nBatao kya janna hai?";
        }
    }
}
