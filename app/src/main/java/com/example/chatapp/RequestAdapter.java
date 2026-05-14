package com.example.chatapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    // List of incoming friend requests
    ArrayList<User> requestList;

    // Firebase
    FirebaseFirestore database;
    FirebaseAuth auth;

    // Constructor
    public RequestAdapter(ArrayList<User> requestList) {

        this.requestList = requestList;

        database = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                int viewType) {

        // Connect request_item.xml
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.request_item,
                        parent,
                        false);

        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder,
                                 int position) {

        // Current Request User
        User user = requestList.get(position);

        // Set User Name
        holder.nameText.setText(user.getName());

        // Accept Friend Request
        holder.acceptButton.setOnClickListener(v -> {

            // Current Logged-In User UID
            String currentUid =
                    auth.getCurrentUser().getUid();

            // Get current logged-in user full data
            database.collection("users")
                    .document(currentUid)
                    .get()
                    .addOnSuccessListener(currentUserDoc -> {

                        // Convert Firestore document to User object
                        User currentUser =
                                currentUserDoc.toObject(User.class);

                        // Add sender to current user's friend list
                        database.collection("friends")
                                .document(currentUid)
                                .collection("user_friends")
                                .document(user.getUid())
                                .set(user);

                        // Add current user to sender's friend list
                        database.collection("friends")
                                .document(user.getUid())
                                .collection("user_friends")
                                .document(currentUid)
                                .set(currentUser);

                        // Remove friend request after accepting
                        database.collection("friend_requests")
                                .document(currentUid)
                                .collection("requests")
                                .document(user.getUid())
                                .delete();

                        Toast.makeText(v.getContext(),
                                "Friend Added",
                                Toast.LENGTH_SHORT).show();

                    });

        });

        // Reject Friend Request
        holder.rejectButton.setOnClickListener(v -> {

            String currentUid =
                    auth.getCurrentUser().getUid();

            // Delete request
            database.collection("friend_requests")
                    .document(currentUid)
                    .collection("requests")
                    .document(user.getUid())
                    .delete();

            Toast.makeText(v.getContext(),
                    "Request Rejected",
                    Toast.LENGTH_SHORT).show();

        });

    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    // ViewHolder Class
    public static class RequestViewHolder
            extends RecyclerView.ViewHolder {

        TextView nameText;

        Button acceptButton, rejectButton;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);

            // Connect XML Views
            nameText = itemView.findViewById(R.id.nameText);

            acceptButton =
                    itemView.findViewById(R.id.acceptButton);

            rejectButton =
                    itemView.findViewById(R.id.rejectButton);
        }
    }
}