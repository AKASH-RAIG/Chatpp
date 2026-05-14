package com.example.chatapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    ArrayList<Message> messageList;

    FirebaseAuth auth;

    // View Types
    int SENDER_VIEW_TYPE = 1;
    int RECEIVER_VIEW_TYPE = 2;

    public MessageAdapter(ArrayList<Message> messageList) {
        this.messageList = messageList;

        auth = FirebaseAuth.getInstance();
    }

    @Override
    public int getItemViewType(int position) {

        Message message = messageList.get(position);

        // If current user sent the message
        if(auth.getCurrentUser().getUid().equals(message.getSenderId())) {

            return SENDER_VIEW_TYPE;

        } else {

            return RECEIVER_VIEW_TYPE;
        }
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view;

        // Sender Layout
        if(viewType == SENDER_VIEW_TYPE) {

            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.sender_message_item,
                            parent,
                            false);

        }

        // Receiver Layout
        else {

            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.receiver_message_item,
                            parent,
                            false);
        }

        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {

        Message message = messageList.get(position);

        holder.messageText.setText(message.getMessage());

    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {

        TextView messageText;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);

            messageText = itemView.findViewById(R.id.messageText);
        }
    }
}