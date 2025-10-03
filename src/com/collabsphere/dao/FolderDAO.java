package com.collabsphere.dao;

import com.collabsphere.model.Folder;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FolderDAO {
    
    public boolean createFolder(Folder folder) {
        String sql = "INSERT INTO folders(repo_id, folder_name, folder_path, parent_path, created_by, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, folder.getRepoId());
            stmt.setString(2, folder.getFolderName());
            stmt.setString(3, folder.getFolderPath());
            stmt.setString(4, folder.getParentPath());
            stmt.setInt(5, folder.getCreatedBy());
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Folder> getRepoFolders(int repoId) {
        List<Folder> folders = new ArrayList<>();
        String sql = "SELECT * FROM folders WHERE repo_id = ? ORDER BY folder_path";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, repoId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                folders.add(new Folder(
                    rs.getInt("id"),
                    rs.getInt("repo_id"),
                    rs.getString("folder_name"),
                    rs.getString("folder_path"),
                    rs.getString("parent_path"),
                    rs.getInt("created_by")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return folders;
    }
    
    public boolean deleteFolder(int folderId) {
        String sql = "DELETE FROM folders WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, folderId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}