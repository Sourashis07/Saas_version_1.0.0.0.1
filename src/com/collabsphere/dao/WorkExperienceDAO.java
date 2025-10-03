package com.collabsphere.dao;

import com.collabsphere.model.WorkExperience;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkExperienceDAO {
    
    public boolean addWorkExperience(WorkExperience workExp) {
        String sql = "INSERT INTO work_experiences(user_id, company, start_date, end_date, position, description, comments) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, workExp.getUserId());
            stmt.setString(2, workExp.getCompany());
            stmt.setString(3, workExp.getStartDate());
            stmt.setString(4, workExp.getEndDate());
            stmt.setString(5, workExp.getPosition());
            stmt.setString(6, workExp.getDescription());
            stmt.setString(7, workExp.getComments());
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<WorkExperience> getUserWorkExperiences(int userId) {
        List<WorkExperience> workExperiences = new ArrayList<>();
        String sql = "SELECT * FROM work_experiences WHERE user_id = ? ORDER BY id DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                workExperiences.add(new WorkExperience(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("company"),
                    rs.getString("start_date"),
                    rs.getString("end_date"),
                    rs.getString("position"),
                    rs.getString("description"),
                    rs.getString("comments")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return workExperiences;
    }
    
    public boolean deleteWorkExperience(int id) {
        String sql = "DELETE FROM work_experiences WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}