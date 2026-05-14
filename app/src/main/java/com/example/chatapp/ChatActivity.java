package com.example.chatapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class ChatActivity extends AppCompatActivity {

    // Top User Name
    TextView userName;

    // Chat RecyclerView
    RecyclerView chatRecyclerView;

    // Message Input
    EditText messageEditText;

    // Buttons
    Button sendButton, deleteChatButton;

    // Message List
    ArrayList<Message> messageList;

    // Adapter
    MessageAdapter adapter;

    // Firebase
    FirebaseFirestore database;
    FirebaseAuth auth;

    // Receiver UID
    String receiverUid;

    // Chat Rooms
    String senderRoom, receiverRoom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect XML Layout
        setContentView(R.layout.activity_chat);

        // Connect XML Views
        userName = findViewById(R.id.userName);

        chatRecyclerView =
                findViewById(R.id.chatRecyclerView);

        messageEditText =
                findViewById(R.id.messageEditText);

        sendButton =
                findViewById(R.id.sendButton);

        deleteChatButton =
                findViewById(R.id.deleteChatButton);

        // Initialize Firebase
        database = FirebaseFirestore.getInstance();

        auth = FirebaseAuth.getInstance();

        // Get Receiver Data
        String name =
                getIntent().getStringExtra("name");

        receiverUid =
                getIntent().getStringExtra("uid");

        // Current User UID
        String senderUid =
                auth.getCurrentUser().getUid();

        // Create Unique Chat Rooms
        senderRoom = senderUid + receiverUid;

        receiverRoom = receiverUid + senderUid;

        // Set Receiver Name
        userName.setText(name);

        // Message List
        messageList = new ArrayList<>();

        // Adapter
        adapter = new MessageAdapter(messageList);

        // RecyclerView Layout Manager
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(this);

        // Start messages from bottom
        layoutManager.setStackFromEnd(true);

        chatRecyclerView.setLayoutManager(layoutManager);

        chatRecyclerView.setAdapter(adapter);

        // Real-time Message Listener
        database.collection("chats")
                .document(senderRoom)
                .collection("messages")
                .orderBy("timestamp")
                .addSnapshotListener((value, error) -> {

                    messageList.clear();

                    if(value != null) {

                        for(var document :
                                value.getDocuments()) {

                            Message message =
                                    document.toObject(Message.class);

                            messageList.add(message);
                        }

                        adapter.notifyDataSetChanged();

                        // Auto-scroll to latest message
                        if(messageList.size() > 0) {

                            chatRecyclerView.scrollToPosition(
                                    messageList.size() - 1);
                        }
                    }

                });

        // Delete Entire Chat
        deleteChatButton.setOnClickListener(v -> {

            // Delete Sender Room Messages
            database.collection("chats")
                    .document(senderRoom)
                    .collection("messages")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {

                        for(var document :
                                queryDocumentSnapshots.getDocuments()) {

                            document.getReference().delete();
                        }

                    });

            // Delete Receiver Room Messages
            database.collection("chats")
                    .document(receiverRoom)
                    .collection("messages")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {

                        for(var document :
                                queryDocumentSnapshots.getDocuments()) {

                            document.getReference().delete();
                        }

                    });

        });

        // Send Message Button
        sendButton.setOnClickListener(v -> {

            // Get Message Text
            String messageText =
                    messageEditText.getText()
                            .toString()
                            .trim();

            // Prevent Empty Messages
            if(messageText.isEmpty()) {
                return;
            }

            // Create Message Object WITH TIMESTAMP
            Message message =
                    new Message(
                            senderUid,
                            messageText,
                            System.currentTimeMillis()
                    );

            // Save Message In Sender Room
            database.collection("chats")
                    .document(senderRoom)
                    .collection("messages")
                    .add(message);

            // Save Message In Receiver Room
            database.collection("chats")
                    .document(receiverRoom)
                    .collection("messages")
                    .add(message);

            // Clear Input Box
            messageEditText.setText("");

        });

    }
}