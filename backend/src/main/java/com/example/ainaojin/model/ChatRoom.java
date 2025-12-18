package com.example.ainaojin.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ChatRoom {
    private long roomId;
    private boolean started;
    private boolean ended;
    private String currentRiddleId;
    private Instant createdAt = Instant.now();
    private final List<Message> history = new ArrayList<>();

    public ChatRoom(long roomId) {
        this.roomId = roomId;
    }

    public long getRoomId() { return roomId; }
    public boolean isStarted() { return started; }
    public void setStarted(boolean started) { this.started = started; }
    public boolean isEnded() { return ended; }
    public void setEnded(boolean ended) { this.ended = ended; }
    public String getCurrentRiddleId() { return currentRiddleId; }
    public void setCurrentRiddleId(String currentRiddleId) { this.currentRiddleId = currentRiddleId; }
    public Instant getCreatedAt() { return createdAt; }
    public List<Message> getHistory() { return history; }

    public void addMessage(String role, String content) {
        history.add(new Message(role, content, Instant.now().toString()));
    }

    public static class Message {
        private String role; // user / host
        private String content;
        private String time;

        public Message() {}
        public Message(String role, String content, String time) {
            this.role = role;
            this.content = content;
            this.time = time;
        }
        public String getRole() { return role; }
        public String getContent() { return content; }
        public String getTime() { return time; }
    }
}
