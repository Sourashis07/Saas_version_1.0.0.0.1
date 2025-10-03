package com.collabsphere.dao;

import com.collabsphere.model.WorkAssignment;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WorkAssignmentDAO {
    
    public boolean createAssignment(WorkAssignment assignment) {
        String sql = "INSERT INTO work_assignments(team_id, assigned_by, assigned_to, title, description, due_date, repository_id, folder_path, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, assignment.getTeamId());
            stmt.setInt(2, assignment.getAssignedBy());
            stmt.setInt(3, assignment.getAssignedTo());
            stmt.setString(4, assignment.getTitle());
            stmt.setString(5, assignment.getDescription());
            stmt.setDate(6, Date.valueOf(assignment.getDueDate()));
            stmt.setInt(7, assignment.getRepositoryId());
            stmt.setString(8, assignment.getFolderPath());
            stmt.setString(9, assignment.getStatus());
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<WorkAssignment> getAssignmentsForUser(int userId, int teamId) {
        List<WorkAssignment> assignments = new ArrayList<>();
        String sql = "SELECT * FROM work_assignments WHERE (assigned_to = ? OR assigned_by = ?) AND team_id = ? ORDER BY due_date ASC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, teamId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                assignments.add(new WorkAssignment(
                    rs.getInt("id"),
                    rs.getInt("team_id"),
                    rs.getInt("assigned_by"),
                    rs.getInt("assigned_to"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getDate("due_date").toLocalDate(),
                    rs.getInt("repository_id"),
                    rs.getString("folder_path"),
                    rs.getString("status"),
                    rs.getString("submission_changes"),
                    rs.getString("submission_comments"),
                    rs.getString("submission_path")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return assignments;
    }
    
    public boolean submitWork(int assignmentId, String changes, String comments, String path) {
        String sql = "UPDATE work_assignments SET status = 'SUBMITTED', submission_changes = ?, submission_comments = ?, submission_path = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, changes);
            stmt.setString(2, comments);
            stmt.setString(3, path);
            stmt.setInt(4, assignmentId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateAssignmentStatus(int assignmentId, String status) {
        String sql = "UPDATE work_assignments SET status = ? WHERE id = ?";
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
    
    public List<WorkAssignment> getAssignmentsByAssigner(int assignerId, int teamId) {
        List<WorkAssignment> assignments = new ArrayList<>();
        String sql = "SELECT * FROM work_assignments WHERE assigned_by = ? AND team_id = ? ORDER BY due_date ASC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, assignerId);
            stmt.setInt(2, teamId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                assignments.add(new WorkAssignment(
                    rs.getInt("id"),
                    rs.getInt("team_id"),
                    rs.getInt("assigned_by"),
                    rs.getInt("assigned_to"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getDate("due_date").toLocalDate(),
                    rs.getInt("repository_id"),
                    rs.getString("folder_path"),
                    rs.getString("status"),
                    rs.getString("submission_changes"),
                    rs.getString("submission_comments"),
                    rs.getString("submission_path")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return assignments;
    }
    
    public List<WorkAssignment> getAssignmentsByAssignee(int assigneeId, int teamId) {
        List<WorkAssignment> assignments = new ArrayList<>();
        String sql = "SELECT * FROM work_assignments WHERE assigned_to = ? AND team_id = ? ORDER BY due_date ASC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, assigneeId);
            stmt.setInt(2, teamId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                assignments.add(new WorkAssignment(
                    rs.getInt("id"),
                    rs.getInt("team_id"),
                    rs.getInt("assigned_by"),
                    rs.getInt("assigned_to"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getDate("due_date").toLocalDate(),
                    rs.getInt("repository_id"),
                    rs.getString("folder_path"),
                    rs.getString("status"),
                    rs.getString("submission_changes"),
                    rs.getString("submission_comments"),
                    rs.getString("submission_path")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return assignments;
    }
}