package com.example.practice4.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

/**
 * A saved place to visit, stored in the top-level places collection
 * scoped to its owner via userId.
 */
public class Place {

    private String title;
    private String description;
    private String category;
    private double latitude;
    private double longitude;
    private boolean visited;
    private String userId;

    // Left null on insert, Firestore fills it in with the server time on write.
    @ServerTimestamp
    private Timestamp createdAt;

    // The Firestore document ID is attached after a read.
    @Exclude
    private String id;

    // Required no-arg constructor for Firestore deserialization.
    public Place() {
    }

    public Place(String title, String description, String category,
                 double latitude, double longitude, String userId) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.latitude = latitude;
        this.longitude = longitude;
        this.userId = userId;
        this.visited = false;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }
}
