package com.collabsphere.dao;

import com.collabsphere.model.FolderAccess;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FolderAccessDAO {
    
    public boolean grantAccess(FolderAccess access) {
        String sql = "INSERT INTO folder_access(user_id, repository_id, folder_path, access_level) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE access_level = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, access.getUserId());
            stmt.setInt(2, access.getRepositoryId());
            stmt.setString(3, access.getFolderPath());
            stmt.setString(4, access.getAccessLevel());
            stmt.setString(5, access.getAccessLevel());
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<FolderAccess> getUserAccess(int userId, int repositoryId) {
        List<FolderAccess> accessList = new ArrayList<>();
        String sql = "SELECT * FROM folder_access WHERE user_id = ? AND repository_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, repositoryId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                accessList.add(new FolderAccess(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("repository_id"),
                    rs.getString("folder_path"),
                    rs.getString("access_level")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return accessList;
    }
    
    public boolean hasAccess(int userId, int repositoryId, String folderPath) {
        String sql = "SELECT COUNT(*) FROM folder_access WHERE user_id = ? AND repository_id = ? AND (folder_path = ? OR ? LIKE CONCAT(folder_path, '%'))";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, repositoryId);
            stmt.setString(3, folderPath);
            stmt.setString(4, folderPath);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}