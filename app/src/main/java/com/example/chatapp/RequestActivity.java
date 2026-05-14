package com.example.chatapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class RequestActivity extends AppCompatActivity {

    RecyclerView requestRecyclerView;

    ArrayList<User> requestList;

    RequestAdapter adapter;

    FirebaseFirestore database;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect XML Layout
        setContentView(R.layout.activity_request);

        // Connect RecyclerView
        requestRecyclerView = findViewById(R.id.requestRecyclerView);

        // Setup List
        requestList = new ArrayList<>();

        adapter = new RequestAdapter(requestList);

        requestRecyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        requestRecyclerView.setAdapter(adapter);

        // Firebase
        database = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String currentUid = auth.getCurrentUser().getUid();

        // Listen for incoming requests
        database.collection("friend_requests")
                .document(currentUid)
                .collection("requests")
                .addSnapshotListener((value, error) -> {

                    requestList.clear();

                    for(var document : value.getDocuments()) {

                        Request request =
                                document.toObject(Request.class);

                        database.collection("users")
                                .document(request.getFrom())
                                .get()
                                .addOnSuccessListener(userDoc -> {

                                    User user =
                                            userDoc.toObject(User.class);

                                    requestList.add(user);

                                    adapter.notifyDataSetChanged();

                                });

                    }

                });

    }
}