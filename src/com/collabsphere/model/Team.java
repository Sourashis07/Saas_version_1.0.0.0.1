package com.collabsphere.model;

import java.time.LocalDateTime;

public class Team {
    private int id;
    private String name;
    private String description;
    private int leaderId;
    private String teamCode;
    private LocalDateTime createdAt;

    public Team(int id, String name, String description, int leaderId, String teamCode, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.leaderId = leaderId;
        this.teamCode = teamCode;
        this.createdAt = createdAt;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getLeaderId() { return leaderId; }
    public void setLeaderId(int leaderId) { this.leaderId = leaderId; }
    
    public String getTeamCode() { return teamCode; }
    public void setTeamCode(String teamCode) { this.teamCode = teamCode; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}