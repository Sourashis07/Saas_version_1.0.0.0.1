package com.collabsphere.model;

import java.time.LocalDateTime;

public class Announcement {
    private int id;
    private int teamId;
    private String title;
    private String content;
    private int postedBy;
    private LocalDateTime postedAt;

    public Announcement(int id, int teamId, String title, String content, int postedBy, LocalDateTime postedAt) {
        this.id = id;
        this.teamId = teamId;
        this.title = title;
        this.content = content;
        this.postedBy = postedBy;
        this.postedAt = postedAt;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public int getPostedBy() { return postedBy; }
    public void setPostedBy(int postedBy) { this.postedBy = postedBy; }
    
    public LocalDateTime getPostedAt() { return postedAt; }
    public void setPostedAt(LocalDateTime postedAt) { this.postedAt = postedAt; }
}