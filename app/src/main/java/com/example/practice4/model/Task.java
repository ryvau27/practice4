//package com.example.practice4.model;
//
//import com.google.firebase.Timestamp;
//import com.google.firebase.firestore.Exclude;
//import com.google.firebase.firestore.ServerTimestamp;
//
///**
// * To-do item, stored in the top-level tasks collection
// * scoped to its owner via userId.
// *
// * Superseded by Place.java for Practice 5 ("Places to Visit"); kept
// * commented out for reference rather than deleted.
// */
//public class Task {
//
//    private String title;
//    private String description;
//    private String priority;
//    private boolean done;
//    private String userId;
//
//    // Left null on insert, Firestore fills it in with the server time on write.
//    @ServerTimestamp
//    private Timestamp createdAt;
//
//    // The Firestore document ID is attached after a read.
//    @Exclude
//    private String id;
//
//    // Required no-arg constructor for Firestore deserialization.
//    public Task() {
//    }
//
//    public Task(String title, String description, String priority, String userId) {
//        this.title = title;
//        this.description = description;
//        this.priority = priority;
//        this.userId = userId;
//        this.done = false;
//    }
//
//    public String getTitle() {
//        return title;
//    }
//
//    public void setTitle(String title) {
//        this.title = title;
//    }
//
//    public String getDescription() {
//        return description;
//    }
//
//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    public String getPriority() {
//        return priority;
//    }
//
//    public void setPriority(String priority) {
//        this.priority = priority;
//    }
//
//    public boolean isDone() {
//        return done;
//    }
//
//    public void setDone(boolean done) {
//        this.done = done;
//    }
//
//    public String getUserId() {
//        return userId;
//    }
//
//    public void setUserId(String userId) {
//        this.userId = userId;
//    }
//
//    public Timestamp getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(Timestamp createdAt) {
//        this.createdAt = createdAt;
//    }
//
//    @Exclude
//    public String getId() {
//        return id;
//    }
//
//    @Exclude
//    public void setId(String id) {
//        this.id = id;
//    }
//}
