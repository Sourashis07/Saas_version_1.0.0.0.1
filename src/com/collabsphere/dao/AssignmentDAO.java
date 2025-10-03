package com.collabsphere.dao;

import com.collabsphere.model.Assignment;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {
    
    public boolean createAssignment(Assignment assignment) {
        String sql = "INSERT INTO assignments(team_id, title, description, assigned_by, assigned_to, status, created_at, due_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, assignment.getTeamId());
            stmt.setString(2, assignment.getTitle());
            stmt.setString(3, assignment.getDescription());
            stmt.setInt(4, assignment.getAssignedBy());
            stmt.setInt(5, assignment.getAssignedTo());
            stmt.setString(6, "PENDING");
            stmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(8, assignment.getDueDate() != null ? Timestamp.valueOf(assignment.getDueDate()) : null);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Assignment> getTeamAssignments(int teamId) {
        List<Assignment> assignments = new ArrayList<>();
        String sql = "SELECT * FROM assignments WHERE team_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                assignments.add(new Assignment(
                    rs.getInt("id"),
                    rs.getInt("team_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getInt("assigned_by"),
                    rs.getInt("assigned_to"),
                    rs.getObject("repo_id") != null ? rs.getInt("repo_id") : null,
                    rs.getString("folder_path"),
                    rs.getString("status"),
                    rs.getTimestamp("created_at").toLocalDateTime(),
                    rs.getTimestamp("due_date") != null ? rs.getTimestamp("due_date").toLocalDateTime() : null
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return assignments;
    }
    
    public boolean updateAssignmentStatus(int assignmentId, String status) {
        String sql = "UPDATE assignments SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, assignmentId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}