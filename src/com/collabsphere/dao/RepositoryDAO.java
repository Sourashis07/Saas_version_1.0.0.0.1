package com.collabsphere.dao;

import com.collabsphere.model.Repository;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RepositoryDAO {
    
    public boolean createRepository(Repository repo) {
        String sql = "INSERT INTO repositories(team_id, name, description, created_by, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, repo.getTeamId());
            stmt.setString(2, repo.getName());
            stmt.setString(3, repo.getDescription());
            stmt.setInt(4, repo.getCreatedBy());
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Repository> getTeamRepositories(int teamId) {
        List<Repository> repos = new ArrayList<>();
        String sql = "SELECT * FROM repositories WHERE team_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                repos.add(new Repository(
                    rs.getInt("id"),
                    rs.getInt("team_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("created_by"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return repos;
    }
    
    public Repository getRepositoryById(int repoId) {
        String sql = "SELECT * FROM repositories WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, repoId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Repository(
                    rs.getInt("id"),
                    rs.getInt("team_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("created_by"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}