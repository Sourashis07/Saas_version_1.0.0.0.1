package com.collabsphere.model;

public class TeamMember {
    private int id;
    private int teamId;
    private int userId;
    private String username;
    private String role; // LEADER, MANAGER, MEMBER
    
    public TeamMember(int id, int teamId, int userId, String username, String role) {
        this.id = id;
        this.teamId = teamId;
        this.userId = userId;
        this.username = username;
        this.role = role;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}