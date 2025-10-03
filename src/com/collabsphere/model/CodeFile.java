package com.collabsphere.model;

import java.time.LocalDateTime;

public class CodeFile {
    private int id;
    private int repoId;
    private String fileName;
    private String filePath;
    private String fileExtension;
    private String content;
    private String comment;
    private int uploadedBy;
    private String status; // PENDING, APPROVED, REJECTED
    private LocalDateTime uploadedAt;

    public CodeFile(int id, int repoId, String fileName, String filePath, String fileExtension, String content, String comment, int uploadedBy, String status, LocalDateTime uploadedAt) {
        this.id = id;
        this.repoId = repoId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileExtension = fileExtension;
        this.content = content;
        this.comment = comment;
        this.uploadedBy = uploadedBy;
        this.status = status;
        this.uploadedAt = uploadedAt;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getRepoId() { return repoId; }
    public void setRepoId(int repoId) { this.repoId = repoId; }
    
    public String getFileExtension() { return fileExtension; }
    public void setFileExtension(String fileExtension) { this.fileExtension = fileExtension; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    
    public int getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(int uploadedBy) { this.uploadedBy = uploadedBy; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}