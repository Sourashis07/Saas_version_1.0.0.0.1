package com.collabsphere.dao;

import com.collabsphere.model.Education;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EducationDAO {
    
    public boolean addEducation(Education education) {
        String sql = "INSERT INTO educations(user_id, degree, school_name, year, grade) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, education.getUserId());
            stmt.setString(2, education.getDegree());
            stmt.setString(3, education.getSchoolName());
            stmt.setInt(4, education.getYear());
            stmt.setString(5, education.getGrade());
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Education> getUserEducations(int userId) {
        List<Education> educations = new ArrayList<>();
        String sql = "SELECT * FROM educations WHERE user_id = ? ORDER BY year DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                educations.add(new Education(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("degree"),
                    rs.getString("school_name"),
                    rs.getInt("year"),
                    rs.getString("grade")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return educations;
    }
    
    public boolean deleteEducation(int id) {
        String sql = "DELETE FROM educations WHERE id = ?";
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