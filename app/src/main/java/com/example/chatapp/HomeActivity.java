package com.example.chatapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    // RecyclerView
    RecyclerView recyclerView;

    // Floating Add Friend Button
    FloatingActionButton addFriendButton;

    // Top Buttons
    Button logoutButton, deleteButton, requestButton;

    // Firebase
    FirebaseFirestore database;
    FirebaseAuth auth;

    // User List
    ArrayList<User> userList;

    // Adapter
    UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect XML Layout
        setContentView(R.layout.activity_home);

        // Initialize Firebase
        database = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Connect XML Views
        recyclerView = findViewById(R.id.recyclerView);

        addFriendButton = findViewById(R.id.addFriendButton);

        logoutButton = findViewById(R.id.logoutButton);
        deleteButton = findViewById(R.id.deleteButton);
        requestButton = findViewById(R.id.requestButton);

        // RecyclerView Setup
        userList = new ArrayList<>();

        adapter = new UserAdapter(this, userList);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        recyclerView.setAdapter(adapter);

        // Current Logged In User UID
        String currentUid = auth.getCurrentUser().getUid();

        // Load Friends List
        database.collection("friends")
                .document(currentUid)
                .collection("user_friends")
                .addSnapshotListener((value, error) -> {

                    userList.clear();

                    if(value != null) {

                        for(var document : value.getDocuments()) {

                            User user =
                                    document.toObject(User.class);

                            userList.add(user);

                        }

                        adapter.notifyDataSetChanged();

                    }

                });

        // Open Add Friend Screen
        addFriendButton.setOnClickListener(v -> {

            startActivity(new Intent(HomeActivity.this,
                    AddFriendActivity.class));

        });

        // Open Friend Requests Screen
        requestButton.setOnClickListener(v -> {

            startActivity(new Intent(HomeActivity.this,
                    RequestActivity.class));

        });

        // Logout Button
        logoutButton.setOnClickListener(v -> {

            auth.signOut();

            startActivity(new Intent(HomeActivity.this,
                    MainActivity.class));

            finish();

        });

        // Delete Account Button
        deleteButton.setOnClickListener(v -> {

            FirebaseUser user = auth.getCurrentUser();

            if(user != null) {

                // Delete Firebase Authentication Account
                user.delete()

                        .addOnSuccessListener(unused -> {

                            // Delete Firestore User Data
                            database.collection("users")
                                    .document(user.getUid())
                                    .delete();

                            Toast.makeText(HomeActivity.this,
                                    "Account Deleted",
                                    Toast.LENGTH_SHORT).show();

                            // Go Back To Login Screen
                            startActivity(new Intent(HomeActivity.this,
                                    MainActivity.class));

                            finish();

                        })

                        .addOnFailureListener(e -> {

                            Toast.makeText(HomeActivity.this,
                                    e.getMessage(),
                                    Toast.LENGTH_SHORT).show();

                        });

            }

        });

    }
}