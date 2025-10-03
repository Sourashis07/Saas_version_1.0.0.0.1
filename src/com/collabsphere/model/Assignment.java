package com.collabsphere.model;

import java.time.LocalDateTime;

public class Assignment {
    private int id;
    private int teamId;
    private String title;
    private String description;
    private int assignedBy;
    private int assignedTo; // 0 for everyone
    private Integer repoId;
    private String folderPath;
    private String status; // PENDING, COMPLETED
    private LocalDateTime createdAt;
    private LocalDateTime dueDate;

    public Assignment(int id, int teamId, String title, String description, int assignedBy, int assignedTo, Integer repoId, String folderPath, String status, LocalDateTime createdAt, LocalDateTime dueDate) {
        this.id = id;
        this.teamId = teamId;
        this.title = title;
        this.description = description;
        this.assignedBy = assignedBy;
        this.assignedTo = assignedTo;
        this.repoId = repoId;
        this.folderPath = folderPath;
        this.status = status;
        this.createdAt = createdAt;
        this.dueDate = dueDate;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getAssignedBy() { return assignedBy; }
    public void setAssignedBy(int assignedBy) { this.assignedBy = assignedBy; }
    
    public int getAssignedTo() { return assignedTo; }
    public void setAssignedTo(int assignedTo) { this.assignedTo = assignedTo; }
    
    public Integer getRepoId() { return repoId; }
    public void setRepoId(Integer repoId) { this.repoId = repoId; }
    
    public String getFolderPath() { return folderPath; }
    public void setFolderPath(String folderPath) { this.folderPath = folderPath; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
}