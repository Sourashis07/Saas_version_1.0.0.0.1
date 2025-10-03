package com.collabsphere.model;

import java.time.LocalDate;

public class WorkAssignment {
    private int id;
    private int teamId;
    private int assignedBy;
    private int assignedTo;
    private String title;
    private String description;
    private LocalDate dueDate;
    private int repositoryId;
    private String folderPath;
    private String status; // ASSIGNED, SUBMITTED, ACCEPTED, REJECTED
    private String submissionChanges;
    private String submissionComments;
    private String submissionPath;
    
    public WorkAssignment(int id, int teamId, int assignedBy, int assignedTo, String title, String description, 
                         LocalDate dueDate, int repositoryId, String folderPath, String status, 
                         String submissionChanges, String submissionComments, String submissionPath) {
        this.id = id;
        this.teamId = teamId;
        this.assignedBy = assignedBy;
        this.assignedTo = assignedTo;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.repositoryId = repositoryId;
        this.folderPath = folderPath;
        this.status = status;
        this.submissionChanges = submissionChanges;
        this.submissionComments = submissionComments;
        this.submissionPath = submissionPath;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    
    public int getAssignedBy() { return assignedBy; }
    public void setAssignedBy(int assignedBy) { this.assignedBy = assignedBy; }
    
    public int getAssignedTo() { return assignedTo; }
    public void setAssignedTo(int assignedTo) { this.assignedTo = assignedTo; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    
    public int getRepositoryId() { return repositoryId; }
    public void setRepositoryId(int repositoryId) { this.repositoryId = repositoryId; }
    
    public String getFolderPath() { return folderPath; }
    public void setFolderPath(String folderPath) { this.folderPath = folderPath; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getSubmissionChanges() { return submissionChanges; }
    public void setSubmissionChanges(String submissionChanges) { this.submissionChanges = submissionChanges; }
    
    public String getSubmissionComments() { return submissionComments; }
    public void setSubmissionComments(String submissionComments) { this.submissionComments = submissionComments; }
    
    public String getSubmissionPath() { return submissionPath; }
    public void setSubmissionPath(String submissionPath) { this.submissionPath = submissionPath; }
}