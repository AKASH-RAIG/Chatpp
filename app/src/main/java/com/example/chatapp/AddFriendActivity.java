package com.example.chatapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;

public class AddFriendActivity extends AppCompatActivity {

    EditText emailEditText;
    Button searchButton, addFriendButton;

    TextView nameText, emailText;

    LinearLayout userLayout;

    FirebaseFirestore database;
    FirebaseAuth auth;

    String foundUserUid = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_friend);

        // Initialize Firebase
        database = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Connect XML Views
        emailEditText = findViewById(R.id.emailEditText);
        searchButton = findViewById(R.id.searchButton);
        addFriendButton = findViewById(R.id.addFriendButton);

        nameText = findViewById(R.id.nameText);
        emailText = findViewById(R.id.emailText);

        userLayout = findViewById(R.id.userLayout);

        // Search Button Click
        searchButton.setOnClickListener(v -> {

            String email = emailEditText.getText().toString().trim();

            if(email.isEmpty()) {

                Toast.makeText(this,
                        "Enter Email",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // Search User in Firestore
            database.collection("users")
                    .whereEqualTo("email", email)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {

                        if(queryDocumentSnapshots.isEmpty()) {

                            Toast.makeText(this,
                                    "User Not Found",
                                    Toast.LENGTH_SHORT).show();

                            return;
                        }

                        for(QueryDocumentSnapshot document : queryDocumentSnapshots) {

                            User user = document.toObject(User.class);

                            foundUserUid = user.getUid();

                            nameText.setText(user.getName());
                            emailText.setText(user.getEmail());

                            userLayout.setVisibility(View.VISIBLE);
                        }

                    });

        });

        // Send Friend Request
        addFriendButton.setOnClickListener(v -> {

            String currentUserUid = auth.getCurrentUser().getUid();

            HashMap<String, Object> requestMap = new HashMap<>();

            requestMap.put("from", currentUserUid);

            database.collection("friend_requests")
                    .document(foundUserUid)
                    .collection("requests")
                    .document(currentUserUid)
                    .set(requestMap)

                    .addOnSuccessListener(unused -> {

                        Toast.makeText(this,
                                "Friend Request Sent",
                                Toast.LENGTH_SHORT).show();

                    });

        });
    }
}