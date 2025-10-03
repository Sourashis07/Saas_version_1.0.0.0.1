package com.collabsphere.dao;

import com.collabsphere.model.TeamMember;
import com.collabsphere.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeamMemberDAO {
    
    public List<TeamMember> getTeamMembers(int teamId) {
        List<TeamMember> members = new ArrayList<>();
        String sql = "SELECT tm.*, u.username FROM team_members tm JOIN users u ON tm.user_id = u.id WHERE tm.team_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                members.add(new TeamMember(
                    rs.getInt("id"),
                    rs.getInt("team_id"),
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("role")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return members;
    }
    
    public boolean updateMemberRole(int memberId, String role) {
        String sql = "UPDATE team_members SET role = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, role);
            stmt.setInt(2, memberId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean removeMember(int memberId) {
        String sql = "DELETE FROM team_members WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}