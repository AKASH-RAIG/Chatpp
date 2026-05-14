package com.example.chatapp;

public class Message {

    String senderId;
    String message;

    long timestamp;

    public Message() {
    }

    public Message(String senderId,
                   String message,
                   long timestamp) {

        this.senderId = senderId;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }
}