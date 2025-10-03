package com.collabsphere.model;

public class FolderAccess {
    private int id;
    private int userId;
    private int repositoryId;
    private String folderPath;
    private String accessLevel; // FULL, FOLDER_ONLY
    
    public FolderAccess(int id, int userId, int repositoryId, String folderPath, String accessLevel) {
        this.id = id;
        this.userId = userId;
        this.repositoryId = repositoryId;
        this.folderPath = folderPath;
        this.accessLevel = accessLevel;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public int getRepositoryId() { return repositoryId; }
    public void setRepositoryId(int repositoryId) { this.repositoryId = repositoryId; }
    
    public String getFolderPath() { return folderPath; }
    public void setFolderPath(String folderPath) { this.folderPath = folderPath; }
    
    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }
}