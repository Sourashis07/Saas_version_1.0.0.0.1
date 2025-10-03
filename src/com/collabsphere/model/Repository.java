package com.collabsphere.model;

import java.time.LocalDateTime;

public class Repository {
    private int id;
    private int teamId;
    private String name;
    private String description;
    private int createdBy;
    private LocalDateTime createdAt;

    public Repository(int id, int teamId, String name, String description, int createdBy, LocalDateTime createdAt) {
        this.id = id;
        this.teamId = teamId;
        this.name = name;
        this.description = description;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}