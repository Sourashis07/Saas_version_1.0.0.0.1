package com.collabsphere.dao;

import com.collabsphere.model.Announcement;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDAO {
    
    public boolean createAnnouncement(Announcement announcement) {
        String sql = "INSERT INTO announcements(team_id, title, content, posted_by, posted_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, announcement.getTeamId());
            stmt.setString(2, announcement.getTitle());
            stmt.setString(3, announcement.getContent());
            stmt.setInt(4, announcement.getPostedBy());
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Announcement> getTeamAnnouncements(int teamId) {
        List<Announcement> announcements = new ArrayList<>();
        String sql = "SELECT * FROM announcements WHERE team_id = ? ORDER BY posted_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                announcements.add(new Announcement(
                    rs.getInt("id"),
                    rs.getInt("team_id"),
                    rs.getString("title"),
                    rs.getString("content"),
                    rs.getInt("posted_by"),
                    rs.getTimestamp("posted_at").toLocalDateTime()
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return announcements;
    }
}