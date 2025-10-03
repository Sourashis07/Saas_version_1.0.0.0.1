package com.collabsphere.dao;

import com.collabsphere.model.UserProfile;
import com.collabsphere.util.DBUtil;
import java.sql.*;

public class UserProfileDAO {
    
    public boolean saveProfile(UserProfile profile) {
        String sql = "INSERT INTO user_profiles(user_id, name, intro, location, about, skills) VALUES (?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE name=?, intro=?, location=?, about=?, skills=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profile.getUserId());
            stmt.setString(2, profile.getName());
            stmt.setString(3, profile.getIntro());
            stmt.setString(4, profile.getLocation());
            stmt.setString(5, profile.getAbout());
            stmt.setString(6, profile.getSkills());
            // For UPDATE part
            stmt.setString(7, profile.getName());
            stmt.setString(8, profile.getIntro());
            stmt.setString(9, profile.getLocation());
            stmt.setString(10, profile.getAbout());
            stmt.setString(11, profile.getSkills());
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public UserProfile getUserProfile(int userId) {
        String sql = "SELECT * FROM user_profiles WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new UserProfile(
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("intro"),
                    rs.getString("location"),
                    rs.getString("about"),
                    rs.getString("skills")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}