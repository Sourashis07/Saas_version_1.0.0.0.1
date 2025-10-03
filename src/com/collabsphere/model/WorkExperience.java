package com.collabsphere.model;

public class WorkExperience {
    private int id;
    private int userId;
    private String company;
    private String startDate;
    private String endDate;
    private String position;
    private String description;
    private String comments;
    
    public WorkExperience(int id, int userId, String company, String startDate, String endDate, String position, String description, String comments) {
        this.id = id;
        this.userId = userId;
        this.company = company;
        this.startDate = startDate;
        this.endDate = endDate;
        this.position = position;
        this.description = description;
        this.comments = comments;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}