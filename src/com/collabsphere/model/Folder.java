package com.collabsphere.model;

public class Folder {
    private int id;
    private int repoId;
    private String folderName;
    private String folderPath;
    private String parentPath;
    private int createdBy;
    
    public Folder(int id, int repoId, String folderName, String folderPath, String parentPath, int createdBy) {
        this.id = id;
        this.repoId = repoId;
        this.folderName = folderName;
        this.folderPath = folderPath;
        this.parentPath = parentPath;
        this.createdBy = createdBy;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getRepoId() { return repoId; }
    public void setRepoId(int repoId) { this.repoId = repoId; }
    
    public String getFolderName() { return folderName; }
    public void setFolderName(String folderName) { this.folderName = folderName; }
    
    public String getFolderPath() { return folderPath; }
    public void setFolderPath(String folderPath) { this.folderPath = folderPath; }
    
    public String getParentPath() { return parentPath; }
    public void setParentPath(String parentPath) { this.parentPath = parentPath; }
    
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
}