package com.collabsphere.dao;

import com.collabsphere.model.CodeFile;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CodeDAO {
    
    public boolean uploadCode(CodeFile codeFile) {
        String sql = "INSERT INTO code_files(repo_id, file_name, file_path, file_extension, content, comment, uploaded_by, status, uploaded_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codeFile.getRepoId());
            stmt.setString(2, codeFile.getFileName());
            stmt.setString(3, codeFile.getFilePath());
            stmt.setString(4, codeFile.getFileExtension());
            stmt.setString(5, codeFile.getContent());
            stmt.setString(6, codeFile.getComment());
            stmt.setInt(7, codeFile.getUploadedBy());
            stmt.setString(8, "PENDING");
            stmt.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<CodeFile> getRepoCodeFiles(int repoId) {
        List<CodeFile> files = new ArrayList<>();
        String sql = "SELECT * FROM code_files WHERE repo_id = ? ORDER BY uploaded_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, repoId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                files.add(new CodeFile(
                    rs.getInt("id"),
                    rs.getInt("repo_id"),
                    rs.getString("file_name"),
                    rs.getString("file_path"),
                    rs.getString("file_extension"),
                    rs.getString("content"),
                    rs.getString("comment"),
                    rs.getInt("uploaded_by"),
                    rs.getString("status"),
                    rs.getTimestamp("uploaded_at").toLocalDateTime()
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return files;
    }
    
    public boolean updateCodeStatus(int fileId, String status) {
        String sql = "UPDATE code_files SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, fileId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteCodeFile(int fileId) {
        String sql = "DELETE FROM code_files WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, fileId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateFileContent(int fileId, String newContent) {
        String sql = "UPDATE code_files SET content = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newContent);
            stmt.setInt(2, fileId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}