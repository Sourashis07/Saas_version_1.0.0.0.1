package com.collabsphere.model;

public class UserProfile {
    private int userId;
    private String name;
    private String intro;
    private String location;
    private String about;
    private String skills;
    
    public UserProfile(int userId, String name, String intro, String location, String about, String skills) {
        this.userId = userId;
        this.name = name;
        this.intro = intro;
        this.location = location;
        this.about = about;
        this.skills = skills;
    }
    
    // Getters and setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getAbout() { return about; }
    public void setAbout(String about) { this.about = about; }
    
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
}