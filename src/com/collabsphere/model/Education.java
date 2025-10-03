package com.collabsphere.model;

public class Education {
    private int id;
    private int userId;
    private String degree;
    private String schoolName;
    private int year;
    private String grade;
    
    public Education(int id, int userId, String degree, String schoolName, int year, String grade) {
        this.id = id;
        this.userId = userId;
        this.degree = degree;
        this.schoolName = schoolName;
        this.year = year;
        this.grade = grade;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
    
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}