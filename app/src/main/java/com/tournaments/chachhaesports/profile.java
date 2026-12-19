package com.tournaments.chachhaesports;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;

import de.hdodenhof.circleimageview.CircleImageView;

public class profile extends AppCompatActivity {

    EditText fname, lname, etBio, etPrimaryRole, etInGameId;
    TextView mobile, gmail, username, tvProfilePlayerTag;
    Button saveBtn;
    Toolbar toolbar;
    ImageView back_btn;
    CircleImageView profileImage;
    FirebaseUser currentUser;
    DatabaseReference userRef;
    Uri imageUri;
    ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        back_btn = findViewById(R.id.back_button);
        back_btn.setOnClickListener(v -> finish());

        // Toolbar setup
        toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
            int statusBarHeight = (resourceId > 0) ? getResources().getDimensionPixelSize(resourceId) : 0;
            toolbar.setPadding(0, statusBarHeight, 0, 0);
            toolbar.setClipToPadding(false);
        }
        getSupportActionBar().hide();

        // Firebase setup
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());

        // Views
        fname = findViewById(R.id.fname);
        lname = findViewById(R.id.lname);
        username = findViewById(R.id.username);
        mobile = findViewById(R.id.mobile);
        gmail = findViewById(R.id.gmail);
        etBio = findViewById(R.id.etBio);
        etPrimaryRole = findViewById(R.id.etPrimaryRole);
        etInGameId = findViewById(R.id.etInGameId);
        tvProfilePlayerTag = findViewById(R.id.tvProfilePlayerTag);
        saveBtn = findViewById(R.id.saveBtn);
        profileImage = findViewById(R.id.profileImage);

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        if (imageUri != null) {
                            profileImage.setImageURI(imageUri);
                            uploadImageToImgBB(imageUri);
                        }
                    }
                }
        );

        profileImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        // Fetch and show user data
        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    fname.setText(snapshot.child("fname").getValue(String.class));
                    lname.setText(snapshot.child("lname").getValue(String.class));
                    username.setText(snapshot.child("username").getValue(String.class));
                    gmail.setText(snapshot.child("email").getValue(String.class));
                    mobile.setText(snapshot.child("phone").getValue(String.class));

                    String playerTag = snapshot.child("playerTag").getValue(String.class);
                    if (playerTag == null || playerTag.isEmpty()) {
                        playerTag = "GC-" + (10000 + new java.util.Random().nextInt(90000));
                        userRef.child("playerTag").setValue(playerTag);
                    }
                    tvProfilePlayerTag.setText("Player Tag: " + playerTag);

                    String bio = snapshot.child("bio").getValue(String.class);
                    if (bio != null) etBio.setText(bio);

                    String primaryRole = snapshot.child("primaryRole").getValue(String.class);
                    if (primaryRole == null) {
                        primaryRole = snapshot.child("primaryGame").getValue(String.class);
                    }
                    if (primaryRole != null) etPrimaryRole.setText(primaryRole);

                    String inGameId = snapshot.child("inGameId").getValue(String.class);
                    if (inGameId != null) etInGameId.setText(inGameId);

                    String profileUrl = snapshot.child("profileImg").getValue(String.class);
                    if (profileUrl == null || profileUrl.isEmpty()) {
                        profileUrl = snapshot.child("profile").getValue(String.class);
                    }
                    if (profileUrl != null && !profileUrl.isEmpty()) {
                        if (!isFinishing() && !isDestroyed()) {
                            Glide.with(profile.this)
                                    .load(profileUrl)
                                    .placeholder(R.drawable.user)
                                    .error(R.drawable.user)
                                    .into(profileImage);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(profile.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
            }
        });

        // Save updated data
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfileData();
            }
        });
    }

    private void saveProfileData() {
        String first = fname.getText().toString().trim();
        String last = lname.getText().toString().trim();
        String user = username.getText().toString().trim();
        String bio = etBio.getText().toString().trim();
        String primaryRole = etPrimaryRole.getText().toString().trim();
        String inGameId = etInGameId.getText().toString().trim();

        if (first.isEmpty() || last.isEmpty() || user.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> updatedData = new HashMap<>();
        updatedData.put("fname", first);
        updatedData.put("lname", last);
        updatedData.put("username", user);
        updatedData.put("bio", bio);
        updatedData.put("primaryRole", primaryRole);
        updatedData.put("primaryGame", primaryRole);
        updatedData.put("inGameId", inGameId);

        userRef.updateChildren(updatedData).addOnSuccessListener(unused -> {
            Toast.makeText(profile.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(profile.this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void uploadImageToImgBB(Uri uri) {
        Toast.makeText(this, "Uploading image", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                InputStream inputStream = getContentResolver().openInputStream(uri);
                byte[] bytes = getBytes(inputStream);
                String base64Image = Base64.encodeToString(bytes, Base64.DEFAULT);

                // ImgBB API Key (Free API key from https://api.imgbb.com/)
                String apiKey = "bb970f20a18fa13d841b63542b95815b";
                String urlString = "https://api.imgbb.com/1/upload?key=" + apiKey;

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setDoInput(true);

                String postData = "image=" + URLEncoder.encode(base64Image, "UTF-8");
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes("UTF-8"));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    boolean success = jsonResponse.getBoolean("success");
                    if (success) {
                        JSONObject dataObj = jsonResponse.getJSONObject("data");
                        String imageUrl = dataObj.getString("url");

                        runOnUiThread(() -> {
                            userRef.child("profileImg").setValue(imageUrl);
                        });
                    } else {
                        runOnUiThread(() -> Toast.makeText(profile.this, "Image upload failed", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = errorReader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    errorReader.close();
                    runOnUiThread(() -> Toast.makeText(profile.this, "Upload error: " + errorResponse.toString(), Toast.LENGTH_LONG).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(profile.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }
}
