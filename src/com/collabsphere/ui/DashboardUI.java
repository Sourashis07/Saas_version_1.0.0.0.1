package com.collabsphere.ui;

import com.collabsphere.dao.*;
import com.collabsphere.model.*;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.ArrayList;
import java.util.Calendar;

public class DashboardUI extends JFrame {
    private String currentUser;
    private int currentUserId;
    private ActivityDAO activityDAO = new ActivityDAO();
    private TeamDAO teamDAO = new TeamDAO();
    private AssignmentDAO assignmentDAO = new AssignmentDAO();
    private RepositoryDAO repositoryDAO = new RepositoryDAO();
    private CodeDAO codeDAO = new CodeDAO();
    private AnnouncementDAO announcementDAO = new AnnouncementDAO();
    private UserDAO userDAO = new UserDAO();
    private TeamMemberDAO teamMemberDAO = new TeamMemberDAO();
    private FolderDAO folderDAO = new FolderDAO();
    private UserProfileDAO userProfileDAO = new UserProfileDAO();
    private WorkExperienceDAO workExperienceDAO = new WorkExperienceDAO();
    private EducationDAO educationDAO = new EducationDAO();
    private TaskDAO taskDAO = new TaskDAO();
    private WorkAssignmentDAO workAssignmentDAO = new WorkAssignmentDAO();
    private FolderAccessDAO folderAccessDAO = new FolderAccessDAO();
    private JPanel contentPanel;
    private CardLayout contentLayout;

    public DashboardUI(String username, int userId) {
        this.currentUser = username;
        this.currentUserId = userId;
        
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("CollabSphere - Dashboard");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set title bar color to dark blue
        getRootPane().putClientProperty("JRootPane.titleBarBackground", new Color(25, 50, 120));
        getRootPane().putClientProperty("JRootPane.titleBarForeground", Color.WHITE);

        initializeUI();
        setVisible(true);
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);

        // Main content area
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Left sidebar
        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);

        // Content area with CardLayout
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.add(createActivityPanel(), "Activity");
        contentPanel.add(createTeamsPanel(), "Teams");
        contentPanel.add(createTasksPanel(), "Tasks");
        contentPanel.add(createProfilePanel(), "Profile");
        contentPanel.add(createSettingsPanel(), "Settings");
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // Show Activity tab by default
        contentLayout.show(contentPanel, "Activity");
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(64, 128, 255));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("CollabSphere");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("Welcome, " + currentUser + "!");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        userLabel.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(userLabel, BorderLayout.EAST);

        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(25, 50, 120));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));
        sidebar.setPreferredSize(new Dimension(200, 0));

        String[] menuItems = {"Activity", "Teams", "Tasks", "Profile", "Settings"};
        for (int i = 0; i < menuItems.length; i++) {
            JButton menuBtn = createMenuButton(menuItems[i], menuItems[i]);
            sidebar.add(menuBtn);
            sidebar.add(Box.createVerticalStrut(5));
        }
        
        // Push logout button to bottom
        sidebar.add(Box.createVerticalGlue());
        
        // Add logout button
        JButton logoutBtn = createMenuButton("Logout", "Logout");
        logoutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutBtn.setBackground(new Color(220, 53, 69));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutBtn.setBackground(Color.WHITE);
            }
        });
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JButton createMenuButton(String text, String action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setBorder(new EmptyBorder(12, 10, 12, 10));
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(180, btn.getPreferredSize().height));

        btn.addActionListener(e -> {
            if (action.equals("Logout")) {
                dispose();
                new AppUI();
            } else {
                contentLayout.show(contentPanel, action);
                // Reset all button colors
                Container parent = btn.getParent();
                for (Component comp : parent.getComponents()) {
                    if (comp instanceof JButton) {
                        comp.setBackground(Color.WHITE);
                    }
                }
                // Highlight selected button
                btn.setBackground(new Color(230, 240, 255));
            }
        });

        return btn;
    }

    private JPanel createActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Recent Activity");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel activityList = new JPanel();
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
        activityList.setBackground(Color.WHITE);

        // Load recent activities for user's teams only
        List<Activity> activities = getTeamActivitiesForUser(currentUserId);
        if (activities.isEmpty()) {
            JLabel noActivity = new JLabel("No recent activity to display");
            noActivity.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noActivity.setForeground(Color.GRAY);
            activityList.add(noActivity);
        } else {
            for (Activity activity : activities) {
                JPanel activityItem = createActivityItem(activity);
                activityList.add(activityItem);
                activityList.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scrollPane = new JScrollPane(activityList);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActivityItem(Activity activity) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel userAction = new JLabel(activity.getUsername() + " " + activity.getAction());
        userAction.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel details = new JLabel(activity.getDetails());
        details.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        details.setForeground(Color.GRAY);

        JLabel timestamp = new JLabel(activity.getTimestamp().format(DateTimeFormatter.ofPattern("MMM dd, HH:mm")));
        timestamp.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timestamp.setForeground(Color.GRAY);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(userAction);
        leftPanel.add(details);

        item.add(leftPanel, BorderLayout.CENTER);
        item.add(timestamp, BorderLayout.EAST);

        return item;
    }

    private JPanel createTeamsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        JLabel title = new JLabel("Teams");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JButton createTeamBtn = new JButton("+ Create Team");
        createTeamBtn.setBackground(new Color(40, 167, 69));
        createTeamBtn.setForeground(Color.WHITE);
        createTeamBtn.setFocusPainted(false);
        createTeamBtn.setBorderPainted(false);
        createTeamBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createTeamBtn.setPreferredSize(new Dimension(140, 35));

        JButton joinTeamBtn = new JButton("Join Team");
        joinTeamBtn.setBackground(new Color(0, 123, 255));
        joinTeamBtn.setForeground(Color.WHITE);
        joinTeamBtn.setFocusPainted(false);
        joinTeamBtn.setBorderPainted(false);
        joinTeamBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        joinTeamBtn.setPreferredSize(new Dimension(120, 35));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(createTeamBtn);
        buttonPanel.add(joinTeamBtn);

        header.add(title, BorderLayout.WEST);
        header.add(buttonPanel, BorderLayout.EAST);

        // Teams list
        JPanel teamsList = new JPanel();
        teamsList.setLayout(new BoxLayout(teamsList, BoxLayout.Y_AXIS));
        teamsList.setBackground(Color.WHITE);

        List<Team> userTeams = teamDAO.getUserTeams(currentUserId);
        if (userTeams.isEmpty()) {
            JLabel noTeams = new JLabel("You're not part of any teams yet. Create or join a team to get started!");
            noTeams.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noTeams.setForeground(Color.GRAY);
            teamsList.add(noTeams);
        } else {
            for (Team team : userTeams) {
                JPanel teamItem = createTeamItem(team);
                teamsList.add(teamItem);
                teamsList.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scrollPane = new JScrollPane(teamsList);
        scrollPane.setBorder(null);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Add action listeners
        createTeamBtn.addActionListener(e -> showCreateTeamDialog());
        joinTeamBtn.addActionListener(e -> showJoinTeamDialog());

        return panel;
    }

    private JPanel createTeamItem(Team team) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel teamName = new JLabel(team.getName());
        teamName.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel description = new JLabel(team.getDescription());
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(Color.GRAY);

        JLabel role = new JLabel(team.getLeaderId() == currentUserId ? "Leader" : "Member");
        role.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        role.setForeground(team.getLeaderId() == currentUserId ? new Color(40, 167, 69) : new Color(108, 117, 125));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(teamName);
        leftPanel.add(description);

        item.add(leftPanel, BorderLayout.CENTER);
        item.add(role, BorderLayout.EAST);

        // Add click listener to open team view
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showTeamView(team);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(230, 240, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(248, 249, 250));
            }
        });

        return item;
    }

    private void showCreateTeamDialog() {
        JDialog dialog = new JDialog(this, "Create New Team", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(descArea);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Team Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(descScroll, gbc);

        JButton createBtn = new JButton("Create Team");
        createBtn.setBackground(new Color(40, 167, 69));
        createBtn.setForeground(Color.WHITE);
        createBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String desc = descArea.getText().trim();
            if (!name.isEmpty()) {
                Team newTeam = new Team(0, name, desc, currentUserId, null, null);
                if (teamDAO.createTeam(newTeam)) {
                    activityDAO.addActivity(currentUserId, currentUser, "created team", name);
                    JOptionPane.showMessageDialog(dialog, "Team created successfully!");
                    dialog.dispose();
                    // Refresh teams panel
                    refreshTeamsPanel();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to create team!");
                }
            }
        });

        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(createBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showJoinTeamDialog() {
        String teamCode = JOptionPane.showInputDialog(this, "Enter Team Code:");
        if (teamCode != null && !teamCode.trim().isEmpty()) {
            if (teamDAO.joinTeam(teamCode.trim(), currentUserId)) {
                Team joinedTeam = teamDAO.getTeamByCode(teamCode.trim());
                if (joinedTeam != null) {
                    activityDAO.addActivity(currentUserId, currentUser, "joined team", joinedTeam.getName());
                    JOptionPane.showMessageDialog(this, "Successfully joined team: " + joinedTeam.getName());
                    refreshTeamsPanel();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid team code or already a member!");
            }
        }
    }
    
    private void showTeamView(Team team) {
        JPanel teamViewPanel = createTeamViewPanel(team);
        contentPanel.add(teamViewPanel, "TeamView_" + team.getId());
        contentLayout.show(contentPanel, "TeamView_" + team.getId());
    }
    
    private JPanel createTeamViewPanel(Team team) {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Team header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(64, 128, 255));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JButton backBtn = new JButton("← Back to Teams");
        backBtn.setBackground(Color.WHITE);
        backBtn.setForeground(Color.BLACK);
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setPreferredSize(new Dimension(140, 45));
        backBtn.addActionListener(e -> contentLayout.show(contentPanel, "Teams"));
        
        JLabel teamTitle = new JLabel(team.getName() + " (" + team.getTeamCode() + ")");
        teamTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        teamTitle.setForeground(Color.WHITE);
        
        // Change header background to grey
        header.setBackground(Color.LIGHT_GRAY);
        
        boolean isLeader = team.getLeaderId() == currentUserId;
        JLabel roleLabel = new JLabel(isLeader ? "Team Leader" : "Team Member");
        roleLabel.setForeground(Color.WHITE);
        
        header.add(teamTitle, BorderLayout.CENTER);
        header.add(roleLabel, BorderLayout.EAST);
        
        // Team navigation
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navPanel.setBackground(new Color(248, 249, 250));
        
        navPanel.add(backBtn);
        
        JButton assignmentsBtn = new JButton("Assignments");
        assignmentsBtn.setBackground(new Color(15, 40, 100));
        assignmentsBtn.setForeground(Color.WHITE);
        assignmentsBtn.setFocusPainted(false);
        assignmentsBtn.setBorderPainted(false);
        assignmentsBtn.setPreferredSize(new Dimension(120, 45));
        
        JButton codeBtn = new JButton("Repository");
        codeBtn.setBackground(Color.WHITE);
        codeBtn.setForeground(Color.BLACK);
        codeBtn.setFocusPainted(false);
        codeBtn.setBorderPainted(false);
        codeBtn.setPreferredSize(new Dimension(100, 45));
        
        JButton membersBtn = new JButton("Members");
        membersBtn.setBackground(Color.WHITE);
        membersBtn.setForeground(Color.BLACK);
        membersBtn.setFocusPainted(false);
        membersBtn.setBorderPainted(false);
        membersBtn.setPreferredSize(new Dimension(90, 45));
        
        JButton announcementsBtn = new JButton("Announcements");
        announcementsBtn.setBackground(Color.WHITE);
        announcementsBtn.setForeground(Color.BLACK);
        announcementsBtn.setFocusPainted(false);
        announcementsBtn.setBorderPainted(false);
        announcementsBtn.setPreferredSize(new Dimension(140, 45));
        
        navPanel.add(assignmentsBtn);
        navPanel.add(codeBtn);
        navPanel.add(membersBtn);
        navPanel.add(announcementsBtn);
        
        // Content area for team sections with CardLayout
        CardLayout teamContentLayout = new CardLayout();
        JPanel teamContent = new JPanel(teamContentLayout);
        teamContent.add(createTeamAssignmentsPanel(team), "Assignments");
        teamContent.add(createTeamCodePanel(team), "Repository");
        teamContent.add(createTeamMembersPanel(team), "Members");
        teamContent.add(createTeamAnnouncementsPanel(team), "Announcements");
        
        // Add action listeners with tab highlighting
        assignmentsBtn.addActionListener(e -> {
            teamContentLayout.show(teamContent, "Assignments");
            resetTabButtons(assignmentsBtn, codeBtn, membersBtn, announcementsBtn);
            assignmentsBtn.setBackground(new Color(15, 40, 100));
            assignmentsBtn.setForeground(Color.WHITE);
        });
        codeBtn.addActionListener(e -> {
            teamContentLayout.show(teamContent, "Repository");
            resetTabButtons(assignmentsBtn, codeBtn, membersBtn, announcementsBtn);
            codeBtn.setBackground(new Color(15, 40, 100));
            codeBtn.setForeground(Color.WHITE);
        });
        membersBtn.addActionListener(e -> {
            teamContentLayout.show(teamContent, "Members");
            resetTabButtons(assignmentsBtn, codeBtn, membersBtn, announcementsBtn);
            membersBtn.setBackground(new Color(15, 40, 100));
            membersBtn.setForeground(Color.WHITE);
        });
        announcementsBtn.addActionListener(e -> {
            teamContentLayout.show(teamContent, "Announcements");
            resetTabButtons(assignmentsBtn, codeBtn, membersBtn, announcementsBtn);
            announcementsBtn.setBackground(new Color(15, 40, 100));
            announcementsBtn.setForeground(Color.WHITE);
        });
        
        // Show assignments by default
        teamContentLayout.show(teamContent, "Assignments");
        
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.add(navPanel, BorderLayout.NORTH);
        mainContent.add(teamContent, BorderLayout.CENTER);
        
        panel.add(header, BorderLayout.NORTH);
        panel.add(mainContent, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Tasks");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Main content area
        JPanel mainContent = new JPanel(new BorderLayout());
        
        // Left side - Task tabs
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(600, 0));
        
        // Tab buttons
        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tabPanel.setBackground(new Color(248, 249, 250));
        
        JButton myTasksBtn = new JButton("My Tasks");
        myTasksBtn.setBackground(new Color(15, 40, 100));
        myTasksBtn.setForeground(Color.WHITE);
        myTasksBtn.setFocusPainted(false);
        myTasksBtn.setBorderPainted(false);
        
        JButton assignedTasksBtn = new JButton("Assigned Tasks");
        assignedTasksBtn.setBackground(Color.WHITE);
        assignedTasksBtn.setForeground(Color.BLACK);
        assignedTasksBtn.setFocusPainted(false);
        assignedTasksBtn.setBorderPainted(false);
        
        tabPanel.add(myTasksBtn);
        tabPanel.add(assignedTasksBtn);
        
        // Task content area
        CardLayout taskContentLayout = new CardLayout();
        JPanel taskContent = new JPanel(taskContentLayout);
        taskContent.add(createMyTasksPanel(), "MyTasks");
        taskContent.add(createAssignedTasksPanel(), "AssignedTasks");
        
        // Tab button actions
        myTasksBtn.addActionListener(e -> {
            taskContentLayout.show(taskContent, "MyTasks");
            resetTabButtons(myTasksBtn, assignedTasksBtn);
            myTasksBtn.setBackground(new Color(15, 40, 100));
            myTasksBtn.setForeground(Color.WHITE);
        });
        assignedTasksBtn.addActionListener(e -> {
            taskContentLayout.show(taskContent, "AssignedTasks");
            resetTabButtons(myTasksBtn, assignedTasksBtn);
            assignedTasksBtn.setBackground(new Color(15, 40, 100));
            assignedTasksBtn.setForeground(Color.WHITE);
        });
        
        leftPanel.add(tabPanel, BorderLayout.NORTH);
        leftPanel.add(taskContent, BorderLayout.CENTER);
        
        // Right side - Calendar
        JPanel rightPanel = createCalendarPanel();
        rightPanel.setPreferredSize(new Dimension(300, 0));
        
        mainContent.add(leftPanel, BorderLayout.CENTER);
        mainContent.add(rightPanel, BorderLayout.EAST);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(mainContent, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Profile Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Profile display
        JPanel profileContent = new JPanel();
        profileContent.setLayout(new BoxLayout(profileContent, BoxLayout.Y_AXIS));
        profileContent.setBackground(Color.WHITE);
        
        UserProfile profile = userProfileDAO.getUserProfile(currentUserId);
        if (profile == null) {
            profile = new UserProfile(currentUserId, null, null, null, null, null);
        }
        profileContent.add(createProfileInfoPanel(profile));
        
        JScrollPane scrollPane = new JScrollPane(profileContent);
        scrollPane.setBorder(null);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel comingSoon = new JLabel("Settings coming soon!");
        comingSoon.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        comingSoon.setForeground(Color.GRAY);
        comingSoon.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(title, BorderLayout.NORTH);
        panel.add(comingSoon, BorderLayout.CENTER);

        return panel;
    }
    
    private JPanel createTeamAssignmentsPanel(Team team) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        String userRole = getUserRoleInTeam(team.getId(), currentUserId);
        
        if (userRole.equals("MANAGER")) {
            // Managers get two tabs: Assigned (by them) and Assignments (to them)
            return createManagerAssignmentsPanel(team);
        } else {
            // Leaders and Members get single view
            return createSingleAssignmentsPanel(team, userRole);
        }
    }
    
    private JPanel createManagerAssignmentsPanel(Team team) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        // Tab buttons
        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tabPanel.setBackground(new Color(248, 249, 250));
        
        JButton assignedBtn = new JButton("Assigned");
        assignedBtn.setBackground(new Color(15, 40, 100));
        assignedBtn.setForeground(Color.WHITE);
        assignedBtn.setFocusPainted(false);
        assignedBtn.setBorderPainted(false);
        assignedBtn.setPreferredSize(new Dimension(100, 45));
        
        JButton assignmentsBtn = new JButton("Assignments");
        assignmentsBtn.setBackground(Color.WHITE);
        assignmentsBtn.setForeground(Color.BLACK);
        assignmentsBtn.setFocusPainted(false);
        assignmentsBtn.setBorderPainted(false);
        assignmentsBtn.setPreferredSize(new Dimension(120, 45));
        
        tabPanel.add(assignedBtn);
        tabPanel.add(assignmentsBtn);
        
        // Content area
        CardLayout assignmentContentLayout = new CardLayout();
        JPanel assignmentContent = new JPanel(assignmentContentLayout);
        assignmentContent.add(createAssignmentsToManagerPanel(team), "Assigned");
        assignmentContent.add(createAssignedByManagerPanel(team), "Assignments");
        
        // Tab actions
        assignedBtn.addActionListener(e -> {
            assignmentContentLayout.show(assignmentContent, "Assigned");
            resetTabButtons(assignedBtn, assignmentsBtn);
            assignedBtn.setBackground(new Color(15, 40, 100));
            assignedBtn.setForeground(Color.WHITE);
        });
        assignmentsBtn.addActionListener(e -> {
            assignmentContentLayout.show(assignmentContent, "Assignments");
            resetTabButtons(assignedBtn, assignmentsBtn);
            assignmentsBtn.setBackground(new Color(15, 40, 100));
            assignmentsBtn.setForeground(Color.WHITE);
        });
        
        panel.add(tabPanel, BorderLayout.NORTH);
        panel.add(assignmentContent, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createSingleAssignmentsPanel(Team team, String userRole) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Assignments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        if (userRole.equals("LEADER")) {
            JButton createBtn = new JButton("+ Create Assignment");
            createBtn.setBackground(new Color(40, 167, 69));
            createBtn.setForeground(Color.WHITE);
            createBtn.setFocusPainted(false);
            createBtn.setBorderPainted(false);
            createBtn.setPreferredSize(new Dimension(160, 35));
            createBtn.addActionListener(e -> showCreateAssignmentDialog(team));
            header.add(createBtn, BorderLayout.EAST);
        }
        
        header.setBackground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JPanel assignmentsList = new JPanel();
        assignmentsList.setLayout(new BoxLayout(assignmentsList, BoxLayout.Y_AXIS));
        assignmentsList.setBackground(Color.WHITE);
        
        List<WorkAssignment> assignments = workAssignmentDAO.getAssignmentsForUser(currentUserId, team.getId());
        if (assignments.isEmpty()) {
            JLabel noAssignments = new JLabel("No work assignments yet.");
            noAssignments.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noAssignments.setForeground(Color.GRAY);
            assignmentsList.add(noAssignments);
        } else {
            for (WorkAssignment assignment : assignments) {
                JPanel assignmentItem = createWorkAssignmentItem(assignment, team);
                assignmentsList.add(assignmentItem);
                assignmentsList.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(assignmentsList);
        scrollPane.setBorder(null);
        
        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createAssignedByManagerPanel(Team team) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        JButton createBtn = new JButton("+ Create Assignment");
        createBtn.setBackground(new Color(40, 167, 69));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);
        createBtn.setBorderPainted(false);
        createBtn.setPreferredSize(new Dimension(160, 45));
        createBtn.addActionListener(e -> showCreateAssignmentDialog(team));
        header.add(createBtn, BorderLayout.EAST);
        
        JPanel assignmentsList = new JPanel();
        assignmentsList.setLayout(new BoxLayout(assignmentsList, BoxLayout.Y_AXIS));
        assignmentsList.setBackground(Color.WHITE);
        
        List<WorkAssignment> assignedByManager = workAssignmentDAO.getAssignmentsByAssigner(currentUserId, team.getId());
        if (assignedByManager.isEmpty()) {
            JLabel noAssignments = new JLabel("No assignments created yet.");
            noAssignments.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noAssignments.setForeground(Color.GRAY);
            assignmentsList.add(noAssignments);
        } else {
            for (WorkAssignment assignment : assignedByManager) {
                JPanel assignmentItem = createWorkAssignmentItem(assignment, team);
                assignmentsList.add(assignmentItem);
                assignmentsList.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(assignmentsList);
        scrollPane.setBorder(null);
        
        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createAssignmentsToManagerPanel(Team team) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel assignmentsList = new JPanel();
        assignmentsList.setLayout(new BoxLayout(assignmentsList, BoxLayout.Y_AXIS));
        assignmentsList.setBackground(Color.WHITE);
        
        List<WorkAssignment> assignmentsToManager = workAssignmentDAO.getAssignmentsByAssignee(currentUserId, team.getId());
        if (assignmentsToManager.isEmpty()) {
            JLabel noAssignments = new JLabel("No assignments from leaders.");
            noAssignments.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noAssignments.setForeground(Color.GRAY);
            assignmentsList.add(noAssignments);
        } else {
            for (WorkAssignment assignment : assignmentsToManager) {
                JPanel assignmentItem = createWorkAssignmentItem(assignment, team);
                assignmentsList.add(assignmentItem);
                assignmentsList.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(assignmentsList);
        scrollPane.setBorder(null);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createTeamCodePanel(Team team) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Code Repository");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        boolean isLeader = team.getLeaderId() == currentUserId;
        if (isLeader) {
            JButton createRepoBtn = new JButton("+ Create Repository");
            createRepoBtn.setBackground(new Color(0, 123, 255));
            createRepoBtn.setForeground(Color.WHITE);
            createRepoBtn.setFocusPainted(false);
            createRepoBtn.setBorderPainted(false);
            createRepoBtn.setPreferredSize(new Dimension(160, 35));
            createRepoBtn.addActionListener(e -> showCreateRepositoryDialog(team));
            header.add(createRepoBtn, BorderLayout.EAST);
        }
        
        header.setBackground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JPanel reposList = new JPanel();
        reposList.setLayout(new BoxLayout(reposList, BoxLayout.Y_AXIS));
        reposList.setBackground(Color.WHITE);
        
        List<Repository> repositories = repositoryDAO.getTeamRepositories(team.getId());
        if (repositories.isEmpty()) {
            JLabel noRepos = new JLabel("No repositories yet. Create one to start coding!");
            noRepos.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noRepos.setForeground(Color.GRAY);
            reposList.add(noRepos);
        } else {
            for (Repository repo : repositories) {
                JPanel repoItem = createRepositoryItem(repo, team);
                reposList.add(repoItem);
                reposList.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(reposList);
        scrollPane.setBorder(null);
        
        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createTeamMembersPanel(Team team) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("Team Members");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JPanel membersList = new JPanel();
        membersList.setLayout(new BoxLayout(membersList, BoxLayout.Y_AXIS));
        membersList.setBackground(Color.WHITE);
        
        // Add team leader first
        JPanel leaderItem = createMemberItem(new TeamMember(0, team.getId(), team.getLeaderId(), "Leader", "LEADER"), team, true);
        membersList.add(leaderItem);
        membersList.add(Box.createVerticalStrut(10));
        
        // Add other team members
        List<TeamMember> members = teamMemberDAO.getTeamMembers(team.getId());
        for (TeamMember member : members) {
            JPanel memberItem = createMemberItem(member, team, false);
            membersList.add(memberItem);
            membersList.add(Box.createVerticalStrut(10));
        }
        
        JScrollPane scrollPane = new JScrollPane(membersList);
        scrollPane.setBorder(null);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createTeamAnnouncementsPanel(Team team) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Announcements");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        boolean isLeader = team.getLeaderId() == currentUserId;
        if (isLeader) {
            JButton postBtn = new JButton("+ Post Announcement");
            postBtn.setBackground(new Color(255, 193, 7));
            postBtn.setForeground(Color.BLACK);
            postBtn.setFocusPainted(false);
            postBtn.setBorderPainted(false);
            postBtn.setPreferredSize(new Dimension(170, 35));
            postBtn.addActionListener(e -> showPostAnnouncementDialog(team));
            header.add(postBtn, BorderLayout.EAST);
        }
        
        header.setBackground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JPanel announcementsList = new JPanel();
        announcementsList.setLayout(new BoxLayout(announcementsList, BoxLayout.Y_AXIS));
        announcementsList.setBackground(Color.WHITE);
        
        List<Announcement> announcements = announcementDAO.getTeamAnnouncements(team.getId());
        if (announcements.isEmpty()) {
            JLabel noAnnouncements = new JLabel("No announcements yet.");
            noAnnouncements.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noAnnouncements.setForeground(Color.GRAY);
            announcementsList.add(noAnnouncements);
        } else {
            for (Announcement announcement : announcements) {
                JPanel announcementItem = createAnnouncementItem(announcement);
                announcementsList.add(announcementItem);
                announcementsList.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(announcementsList);
        scrollPane.setBorder(null);
        
        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void refreshTeamsPanel() {
        contentPanel.removeAll();
        contentPanel.add(createActivityPanel(), "Activity");
        contentPanel.add(createTeamsPanel(), "Teams");
        contentPanel.add(createTasksPanel(), "Tasks");
        contentPanel.add(createProfilePanel(), "Profile");
        contentPanel.add(createSettingsPanel(), "Settings");
        contentLayout.show(contentPanel, "Teams");
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JPanel createWorkAssignmentItem(WorkAssignment assignment, Team team) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        
        JLabel titleLabel = new JLabel(assignment.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel descLabel = new JLabel(assignment.getDescription());
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);
        
        JLabel dueDateLabel = new JLabel("Due: " + assignment.getDueDate().toString());
        dueDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dueDateLabel.setForeground(new Color(220, 53, 69));
        
        JLabel folderLabel = new JLabel("Folder: " + assignment.getFolderPath());
        folderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        folderLabel.setForeground(new Color(0, 123, 255));
        
        JLabel assignedFromLabel = new JLabel("From: " + getUsernameById(assignment.getAssignedBy()));
        assignedFromLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        assignedFromLabel.setForeground(Color.GRAY);
        
        JLabel repoLabel = new JLabel("Repo: " + getRepositoryNameById(assignment.getRepositoryId()));
        repoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        repoLabel.setForeground(new Color(108, 117, 125));
        
        JLabel statusLabel = new JLabel(assignment.getStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        Color statusColor = assignment.getStatus().equals("ACCEPTED") ? new Color(40, 167, 69) :
                           assignment.getStatus().equals("REJECTED") ? new Color(220, 53, 69) :
                           assignment.getStatus().equals("SUBMITTED") ? new Color(0, 123, 255) :
                           new Color(255, 193, 7);
        statusLabel.setForeground(statusColor);
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(titleLabel);
        leftPanel.add(descLabel);
        leftPanel.add(dueDateLabel);
        leftPanel.add(folderLabel);
        leftPanel.add(assignedFromLabel);
        leftPanel.add(repoLabel);
        
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        rightPanel.add(statusLabel);
        
        // Show buttons based on user role and assignment status
        if (assignment.getAssignedTo() == currentUserId && assignment.getStatus().equals("ASSIGNED")) {
            JButton submitBtn = new JButton("Submit Work");
            submitBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            submitBtn.setBackground(new Color(0, 123, 255));
            submitBtn.setForeground(Color.WHITE);
            submitBtn.setFocusPainted(false);
            submitBtn.setBorderPainted(false);
            submitBtn.setPreferredSize(new Dimension(120, 45));
            submitBtn.addActionListener(e -> showSubmitWorkDialog(assignment, team));
            rightPanel.add(submitBtn);
        } else if (assignment.getAssignedBy() == currentUserId && assignment.getStatus().equals("SUBMITTED")) {
            JButton acceptBtn = new JButton("Accept");
            acceptBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            acceptBtn.setBackground(new Color(40, 167, 69));
            acceptBtn.setForeground(Color.WHITE);
            acceptBtn.setFocusPainted(false);
            acceptBtn.setBorderPainted(false);
            acceptBtn.addActionListener(e -> {
                if (workAssignmentDAO.updateAssignmentStatus(assignment.getId(), "ACCEPTED")) {
                    refreshTeamView(team);
                }
            });
            
            JButton rejectBtn = new JButton("Reject");
            rejectBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            rejectBtn.setBackground(new Color(220, 53, 69));
            rejectBtn.setForeground(Color.WHITE);
            rejectBtn.setFocusPainted(false);
            rejectBtn.setBorderPainted(false);
            rejectBtn.addActionListener(e -> {
                if (workAssignmentDAO.updateAssignmentStatus(assignment.getId(), "ASSIGNED")) {
                    refreshTeamView(team);
                }
            });
            
            rightPanel.add(acceptBtn);
            rightPanel.add(rejectBtn);
        }
        
        item.add(leftPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        return item;
    }
    
    private JPanel createRepositoryItem(Repository repo, Team team) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel repoName = new JLabel(repo.getName());
        repoName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel description = new JLabel(repo.getDescription());
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(Color.GRAY);
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(repoName);
        leftPanel.add(description);
        
        item.add(leftPanel, BorderLayout.CENTER);
        
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (hasRepositoryAccess(repo, team)) {
                    showRepositoryBrowser(repo, team);
                } else {
                    JOptionPane.showMessageDialog(null, "No permission to open this repository!");
                }
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(230, 240, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(248, 249, 250));
            }
        });
        
        return item;
    }
    
    private JPanel createAnnouncementItem(Announcement announcement) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        
        JLabel titleLabel = new JLabel(announcement.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel contentLabel = new JLabel("<html>" + announcement.getContent() + "</html>");
        contentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentLabel.setForeground(Color.GRAY);
        
        JLabel timeLabel = new JLabel(announcement.getPostedAt().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, HH:mm")));
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(Color.GRAY);
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(titleLabel);
        leftPanel.add(contentLabel);
        
        item.add(leftPanel, BorderLayout.CENTER);
        item.add(timeLabel, BorderLayout.EAST);
        return item;
    }
    
    private void showCreateAssignmentDialog(Team team) {
        JDialog dialog = new JDialog(this, "Create Work Assignment", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField titleField = new JTextField(20);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        
        // Get user role to determine who can be assigned
        String userRole = getUserRoleInTeam(team.getId(), currentUserId);
        JComboBox<String> assignToCombo = new JComboBox<>();
        
        if (userRole.equals("LEADER")) {
            // Leaders can assign to managers and members
            List<TeamMember> members = teamMemberDAO.getTeamMembers(team.getId());
            for (TeamMember member : members) {
                if (!member.getRole().equals("LEADER")) {
                    assignToCombo.addItem(member.getUsername() + " (" + member.getRole() + ")");
                }
            }
        } else if (userRole.equals("MANAGER")) {
            // Managers can only assign to members
            List<TeamMember> members = teamMemberDAO.getTeamMembers(team.getId());
            for (TeamMember member : members) {
                if (member.getRole().equals("MEMBER")) {
                    assignToCombo.addItem(member.getUsername() + " (MEMBER)");
                }
            }
        }
        
        JComboBox<String> repoCombo = new JComboBox<>();
        if (userRole.equals("LEADER")) {
            List<Repository> repos = repositoryDAO.getTeamRepositories(team.getId());
            for (Repository repo : repos) {
                repoCombo.addItem(repo.getName());
            }
        } else if (userRole.equals("MANAGER")) {
            List<WorkAssignment> managerAssignments = workAssignmentDAO.getAssignmentsForUser(currentUserId, team.getId());
            for (WorkAssignment assignment : managerAssignments) {
                Repository repo = repositoryDAO.getRepositoryById(assignment.getRepositoryId());
                if (repo != null) {
                    repoCombo.addItem(repo.getName());
                }
            }
        }
        
        JTextField folderField = new JTextField(20);
        JTextField dueDateField = new JTextField(20);
        dueDateField.setText(LocalDate.now().plusDays(7).toString());
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(descScroll, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Assign to:"), gbc);
        gbc.gridx = 1;
        panel.add(assignToCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Repository:"), gbc);
        gbc.gridx = 1;
        panel.add(repoCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Folder Path:"), gbc);
        gbc.gridx = 1;
        panel.add(folderField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Due Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        panel.add(dueDateField, gbc);
        
        JButton createBtn = new JButton("Create Assignment");
        createBtn.setBackground(new Color(40, 167, 69));
        createBtn.setForeground(Color.WHITE);
        createBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String desc = descArea.getText().trim();
            String assignedToStr = (String) assignToCombo.getSelectedItem();
            String repoName = (String) repoCombo.getSelectedItem();
            String folderPath = folderField.getText().trim();
            
            if (!title.isEmpty() && assignedToStr != null && repoName != null) {
                try {
                    int assignedToId = getUserIdFromComboString(assignedToStr, team.getId());
                    int repoId = getRepositoryIdByName(repoName, team.getId());
                    
                    WorkAssignment assignment = new WorkAssignment(0, team.getId(), currentUserId, assignedToId,
                        title, desc, LocalDate.parse(dueDateField.getText()), repoId, folderPath, "ASSIGNED",
                        null, null, null);
                    
                    if (workAssignmentDAO.createAssignment(assignment)) {
                        // Grant folder access to assigned user
                        FolderAccess access = new FolderAccess(0, assignedToId, repoId, folderPath, "FOLDER_ONLY");
                        folderAccessDAO.grantAccess(access);
                        
                        activityDAO.addActivity(currentUserId, currentUser, "assigned work", title + " in team " + team.getName());
                        JOptionPane.showMessageDialog(dialog, "Work assignment created successfully!");
                        dialog.dispose();
                        refreshTeamView(team);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Please enter valid date and details!");
                }
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 6;
        panel.add(createBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showCreateRepositoryDialog(Team team) {
        JDialog dialog = new JDialog(this, "Create Repository", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField nameField = new JTextField(20);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Repository Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(descScroll, gbc);
        
        JButton createBtn = new JButton("Create Repository");
        createBtn.setBackground(new Color(0, 123, 255));
        createBtn.setForeground(Color.WHITE);
        createBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String desc = descArea.getText().trim();
            if (!name.isEmpty()) {
                Repository repo = new Repository(0, team.getId(), name, desc, currentUserId, null);
                if (repositoryDAO.createRepository(repo)) {
                    activityDAO.addActivity(currentUserId, currentUser, "created repository", name + " in team " + team.getName());
                    JOptionPane.showMessageDialog(dialog, "Repository created successfully!");
                    dialog.dispose();
                    refreshTeamView(team);
                }
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(createBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showPostAnnouncementDialog(Team team) {
        JDialog dialog = new JDialog(this, "Post Announcement", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField titleField = new JTextField(20);
        JTextArea contentArea = new JTextArea(6, 20);
        contentArea.setLineWrap(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Content:"), gbc);
        gbc.gridx = 1;
        panel.add(contentScroll, gbc);
        
        JButton postBtn = new JButton("Post Announcement");
        postBtn.setBackground(new Color(255, 193, 7));
        postBtn.setForeground(Color.BLACK);
        postBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String content = contentArea.getText().trim();
            if (!title.isEmpty() && !content.isEmpty()) {
                Announcement announcement = new Announcement(0, team.getId(), title, content, currentUserId, null);
                if (announcementDAO.createAnnouncement(announcement)) {
                    activityDAO.addActivity(currentUserId, currentUser, "posted announcement", title + " in team " + team.getName());
                    JOptionPane.showMessageDialog(dialog, "Announcement posted successfully!");
                    dialog.dispose();
                    refreshTeamView(team);
                }
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(postBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void refreshTeamView(Team team) {
        contentPanel.remove(contentPanel.getComponentCount() - 1); // Remove last added team view
        JPanel teamViewPanel = createTeamViewPanel(team);
        contentPanel.add(teamViewPanel, "TeamView_" + team.getId());
        contentLayout.show(contentPanel, "TeamView_" + team.getId());
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JPanel createMemberItem(TeamMember member, Team team, boolean isTeamLeader) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JLabel nameLabel = new JLabel(member.getUsername());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nameLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showUserProfile(member.getUserId(), member.getUsername());
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                nameLabel.setForeground(new Color(0, 123, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                nameLabel.setForeground(Color.BLACK);
            }
        });
        
        JLabel roleLabel = new JLabel(member.getRole());
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        Color roleColor = member.getRole().equals("LEADER") ? new Color(220, 53, 69) :
                         member.getRole().equals("MANAGER") ? new Color(255, 193, 7) :
                         new Color(108, 117, 125);
        roleLabel.setForeground(roleColor);
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(nameLabel);
        leftPanel.add(roleLabel);
        
        JPanel rightPanel = new JPanel(new FlowLayout());
        rightPanel.setOpaque(false);
        
        boolean currentUserIsLeader = team.getLeaderId() == currentUserId;
        if (currentUserIsLeader && !isTeamLeader && member.getUserId() != currentUserId) {
            JButton promoteBtn = new JButton("Promote");
            promoteBtn.setBackground(new Color(40, 167, 69));
            promoteBtn.setForeground(Color.WHITE);
            promoteBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            promoteBtn.setPreferredSize(new Dimension(80, 30));
            promoteBtn.setFocusPainted(false);
            promoteBtn.setBorderPainted(false);
            promoteBtn.addActionListener(e -> {
                String newRole = member.getRole().equals("MEMBER") ? "MANAGER" : "LEADER";
                if (teamMemberDAO.updateMemberRole(member.getId(), newRole)) {
                    refreshTeamView(team);
                }
            });
            
            JButton removeBtn = new JButton("Remove");
            removeBtn.setBackground(new Color(220, 53, 69));
            removeBtn.setForeground(Color.WHITE);
            removeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            removeBtn.setPreferredSize(new Dimension(80, 30));
            removeBtn.setFocusPainted(false);
            removeBtn.setBorderPainted(false);
            removeBtn.addActionListener(e -> {
                if (teamMemberDAO.removeMember(member.getId())) {
                    refreshTeamView(team);
                }
            });
            
            rightPanel.add(promoteBtn);
            rightPanel.add(removeBtn);
        }
        
        item.add(leftPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        return item;
    }
    
    private void showRepositoryBrowser(Repository repo, Team team) {
        showRepositoryBrowser(repo, team, "/");
    }
    
    private void showRepositoryBrowser(Repository repo, Team team, String currentPath) {
        // Check folder access for non-leaders
        if (!hasFolderAccess(repo.getId(), currentPath, team)) {
            JOptionPane.showMessageDialog(this, "No permission to access this folder!");
            return;
        }
        
        JDialog dialog = new JDialog(this, repo.getName() + " - " + currentPath, true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout());
        
        // Header with navigation and create buttons
        JPanel header = new JPanel(new BorderLayout());
        
        // Navigation panel
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if (!currentPath.equals("/")) {
            JButton backBtn = new JButton("← Back");
            backBtn.setBackground(new Color(108, 117, 125));
            backBtn.setForeground(Color.WHITE);
            backBtn.addActionListener(e -> {
                dialog.dispose();
                String parentPath = getParentPath(currentPath);
                showRepositoryBrowser(repo, team, parentPath);
            });
            navPanel.add(backBtn);
        }
        
        JLabel pathLabel = new JLabel("Path: " + currentPath);
        pathLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        navPanel.add(pathLabel);
        
        // Create buttons panel
        JPanel createPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        String userRole = getUserRoleInTeam(team.getId(), currentUserId);
        boolean canCreateDelete = canCreateDeleteInPath(repo.getId(), currentPath, team);
        
        JButton copyPathBtn = new JButton("Copy Path");
        copyPathBtn.setBackground(new Color(108, 117, 125));
        copyPathBtn.setForeground(Color.WHITE);
        copyPathBtn.setFocusPainted(false);
        copyPathBtn.setBorderPainted(false);
        copyPathBtn.addActionListener(e -> {
            java.awt.datatransfer.StringSelection stringSelection = new java.awt.datatransfer.StringSelection(currentPath);
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
            JOptionPane.showMessageDialog(dialog, "Path copied to clipboard: " + currentPath);
        });
        
        JButton createFolderBtn = new JButton("+ Create Folder");
        createFolderBtn.setBackground(new Color(255, 193, 7));
        createFolderBtn.setForeground(Color.BLACK);
        createFolderBtn.addActionListener(e -> {
            dialog.dispose();
            showCreateFolderDialog(repo, team, currentPath);
        });
        
        JButton createFileBtn = new JButton("+ Create File");
        createFileBtn.setBackground(new Color(40, 167, 69));
        createFileBtn.setForeground(Color.WHITE);
        createFileBtn.addActionListener(e -> {
            dialog.dispose();
            showCreateFileDialog(repo, team, currentPath);
        });
        
        createPanel.add(copyPathBtn);
        if (canCreateDelete) {
            createPanel.add(createFolderBtn);
            createPanel.add(createFileBtn);
        }
        
        header.add(navPanel, BorderLayout.WEST);
        header.add(createPanel, BorderLayout.EAST);
        
        // File tree
        JPanel fileTree = new JPanel();
        fileTree.setLayout(new BoxLayout(fileTree, BoxLayout.Y_AXIS));
        fileTree.setBackground(Color.WHITE);
        fileTree.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Show folders in current path
        List<Folder> folders = getFoldersInPath(repo.getId(), currentPath);
        for (Folder folder : folders) {
            JPanel folderItem = createFolderItem(folder, repo, team, dialog);
            fileTree.add(folderItem);
            fileTree.add(Box.createVerticalStrut(5)); // Gap between items
        }
        
        // Show files in current path
        List<CodeFile> files = getFilesInPath(repo.getId(), currentPath);
        for (CodeFile file : files) {
            JPanel fileItem = createFileItem(file, team);
            fileTree.add(fileItem);
            fileTree.add(Box.createVerticalStrut(5)); // Gap between items
        }
        
        if (folders.isEmpty() && files.isEmpty()) {
            JLabel emptyLabel = new JLabel("This folder is empty. Create folders and files to get started.");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            emptyLabel.setForeground(Color.GRAY);
            fileTree.add(emptyLabel);
        }
        
        JScrollPane treeScroll = new JScrollPane(fileTree);
        treeScroll.setBorder(null);
        
        panel.add(header, BorderLayout.NORTH);
        panel.add(treeScroll, BorderLayout.CENTER);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showCreateFolderDialog(Repository repo, Team team, String currentPath) {
        String folderName = JOptionPane.showInputDialog(this, "Enter folder name:");
        if (folderName != null && !folderName.trim().isEmpty()) {
            String folderPath = currentPath.equals("/") ? "/" + folderName : currentPath + "/" + folderName;
            Folder folder = new Folder(0, repo.getId(), folderName, folderPath, currentPath, currentUserId);
            if (folderDAO.createFolder(folder)) {
                activityDAO.addActivity(currentUserId, currentUser, "created folder", folderName + " in " + repo.getName());
                JOptionPane.showMessageDialog(this, "Folder '" + folderName + "' created successfully!");
                showRepositoryBrowser(repo, team, currentPath);
            }
        }
    }
    
    private void showCreateFileDialog(Repository repo, Team team, String currentPath) {
        JDialog dialog = new JDialog(this, "Create File", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField fileNameField = new JTextField(20);
        
        JComboBox<String> extensionCombo = new JComboBox<>();
        extensionCombo.addItem("cpp");
        extensionCombo.addItem("c");
        extensionCombo.addItem("java");
        extensionCombo.addItem("py");
        extensionCombo.addItem("r");
        extensionCombo.addItem("js");
        extensionCombo.addItem("html");
        extensionCombo.addItem("css");
        
        JTextArea codeArea = new JTextArea(15, 40);
        codeArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        JScrollPane codeScroll = new JScrollPane(codeArea);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("File Name:"), gbc);
        gbc.gridx = 1;
        panel.add(fileNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Extension:"), gbc);
        gbc.gridx = 1;
        panel.add(extensionCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(new JLabel("Code:"), gbc);
        
        gbc.gridy = 3;
        panel.add(codeScroll, gbc);
        
        JButton createBtn = new JButton("Create File");
        createBtn.setBackground(new Color(40, 167, 69));
        createBtn.setForeground(Color.WHITE);
        createBtn.addActionListener(e -> {
            String fileName = fileNameField.getText().trim();
            String extension = (String) extensionCombo.getSelectedItem();
            String code = codeArea.getText();
            
            if (!fileName.isEmpty() && !code.isEmpty()) {
                boolean isLeader = team.getLeaderId() == currentUserId;
                String status = isLeader ? "APPROVED" : "PENDING";
                CodeFile codeFile = new CodeFile(0, repo.getId(), fileName + "." + extension, currentPath, extension, code, "Initial commit", currentUserId, status, null);
                if (codeDAO.uploadCode(codeFile)) {
                    activityDAO.addActivity(currentUserId, currentUser, "created file", fileName + "." + extension + " in " + repo.getName());
                    JOptionPane.showMessageDialog(dialog, "File created successfully!");
                    dialog.dispose();
                    showRepositoryBrowser(repo, team, currentPath);
                }
            }
        });
        
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.gridx = 1;
        panel.add(createBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private JPanel createFolderItem(Folder folder, Repository repo, Team team, JDialog currentDialog) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(10, 15, 10, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        JLabel folderLabel = new JLabel(folder.getFolderName());
        folderLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        folderLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        folderLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                currentDialog.dispose();
                showRepositoryBrowser(repo, team, folder.getFolderPath());
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(230, 240, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(248, 249, 250));
            }
        });
        
        JPanel rightPanel = new JPanel(new FlowLayout());
        rightPanel.setOpaque(false);
        
        if (canCreateDeleteInPath(repo.getId(), folder.getFolderPath(), team)) {
            JButton deleteBtn = new JButton("Delete");
            deleteBtn.setBackground(new Color(220, 53, 69));
            deleteBtn.setForeground(Color.WHITE);
            deleteBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            deleteBtn.setFocusPainted(false);
            deleteBtn.setBorderPainted(false);
            deleteBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(currentDialog, "Delete folder '" + folder.getFolderName() + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (folderDAO.deleteFolder(folder.getId())) {
                        currentDialog.dispose();
                        showRepositoryBrowser(repo, team, getParentPath(folder.getFolderPath()));
                    }
                }
            });
            rightPanel.add(deleteBtn);
        }
        
        item.add(folderLabel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        
        return item;
    }
    
    private JPanel createFileItem(CodeFile file, Team team) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(10, 15, 10, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        JLabel fileLabel = new JLabel(file.getFileName());
        fileLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        fileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        fileLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showFileViewer(file, team);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(230, 240, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(248, 249, 250));
            }
        });
        
        JPanel rightPanel = new JPanel(new FlowLayout());
        rightPanel.setOpaque(false);
        
        // Only show status if it's PENDING (not approved yet)
        if (file.getStatus().equals("PENDING")) {
            JLabel statusLabel = new JLabel("PENDING");
            statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
            statusLabel.setForeground(new Color(255, 193, 7));
            rightPanel.add(statusLabel);
        } else if (file.getStatus().equals("REJECTED")) {
            JLabel statusLabel = new JLabel("REJECTED");
            statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
            statusLabel.setForeground(new Color(220, 53, 69));
            rightPanel.add(statusLabel);
        }
        
        if (canCreateDeleteInPath(file.getRepoId(), file.getFilePath(), team)) {
            JButton deleteBtn = new JButton("Delete");
            deleteBtn.setBackground(new Color(220, 53, 69));
            deleteBtn.setForeground(Color.WHITE);
            deleteBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            deleteBtn.setFocusPainted(false);
            deleteBtn.setBorderPainted(false);
            deleteBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(null, "Delete file '" + file.getFileName() + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (codeDAO.deleteCodeFile(file.getId())) {
                        JOptionPane.showMessageDialog(null, "File deleted successfully!");
                    }
                }
            });
            rightPanel.add(deleteBtn);
        }
        
        item.add(fileLabel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        
        return item;
    }
    
    private String getFileIcon(String extension) {
        return "";
    }
    
    private void showFileViewer(CodeFile file, Team team) {
        JDialog dialog = new JDialog(this, file.getFileName() + " - File Viewer", true);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(this);
        
        JTextArea codeArea = new JTextArea(file.getContent());
        codeArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        
        // Allow editing based on role and folder access
        boolean canEdit = canCreateDeleteInPath(file.getRepoId(), file.getFilePath(), team) || 
                         file.getUploadedBy() == currentUserId;
        codeArea.setEditable(canEdit);
        
        JScrollPane scrollPane = new JScrollPane(codeArea);
        
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(new JLabel("Status: " + file.getStatus()));
        infoPanel.add(new JLabel("Comment: " + (file.getComment() != null ? file.getComment() : "None")));
        
        if (canEdit) {
            JButton saveBtn = new JButton("Save Changes");
            saveBtn.setBackground(new Color(0, 123, 255));
            saveBtn.setForeground(Color.WHITE);
            saveBtn.setFocusPainted(false);
            saveBtn.setBorderPainted(false);
            saveBtn.addActionListener(e -> {
                String newContent = codeArea.getText();
                if (codeDAO.updateFileContent(file.getId(), newContent)) {
                    JOptionPane.showMessageDialog(dialog, "File saved successfully!");
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to save file!");
                }
            });
            infoPanel.add(saveBtn);
        }
        
        dialog.add(infoPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setVisible(true);
    }
    
    private String getParentPath(String currentPath) {
        if (currentPath.equals("/")) return "/";
        int lastSlash = currentPath.lastIndexOf("/");
        if (lastSlash <= 0) return "/";
        return currentPath.substring(0, lastSlash);
    }
    
    private List<Folder> getFoldersInPath(int repoId, String currentPath) {
        List<Folder> allFolders = folderDAO.getRepoFolders(repoId);
        List<Folder> foldersInPath = new ArrayList<>();
        
        for (Folder folder : allFolders) {
            if (folder.getParentPath().equals(currentPath)) {
                foldersInPath.add(folder);
            }
        }
        return foldersInPath;
    }
    
    private List<CodeFile> getFilesInPath(int repoId, String currentPath) {
        List<CodeFile> allFiles = codeDAO.getRepoCodeFiles(repoId);
        List<CodeFile> filesInPath = new ArrayList<>();
        
        for (CodeFile file : allFiles) {
            if (file.getFilePath().equals(currentPath)) {
                filesInPath.add(file);
            }
        }
        return filesInPath;
    }
    
    private List<Activity> getTeamActivitiesForUser(int userId) {
        List<Activity> teamActivities = new ArrayList<>();
        List<Team> userTeams = teamDAO.getUserTeams(userId);
        
        // Get team names user is part of
        List<String> userTeamNames = new ArrayList<>();
        for (Team team : userTeams) {
            userTeamNames.add(team.getName());
        }
        
        // Get all activities and filter by team-related activities only
        List<Activity> allActivities = activityDAO.getRecentActivities(100);
        for (Activity activity : allActivities) {
            String details = activity.getDetails();
            boolean isTeamRelated = false;
            
            // Check if activity is related to user's teams
            for (String teamName : userTeamNames) {
                if (details != null && details.contains("in team " + teamName)) {
                    isTeamRelated = true;
                    break;
                }
            }
            
            // Include team creation/joining activities for user's teams
            if (activity.getAction().equals("created team") || activity.getAction().equals("joined team")) {
                for (String teamName : userTeamNames) {
                    if (details != null && details.equals(teamName)) {
                        isTeamRelated = true;
                        break;
                    }
                }
            }
            
            // Always include user's own activities
            if (activity.getUserId() == userId || isTeamRelated) {
                teamActivities.add(activity);
            }
        }
        
        return teamActivities.size() > 20 ? teamActivities.subList(0, 20) : teamActivities;
    }
    
    private JPanel createProfileInfoPanel(UserProfile profile) {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        
        // Section 1: Basic Info
        mainPanel.add(createBasicInfoSection(profile));
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Section 2: About
        mainPanel.add(createAboutSection(profile));
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Section 3: Work Experience
        mainPanel.add(createWorkExperienceSection(profile.getUserId()));
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Section 4: Education
        mainPanel.add(createEducationSection(profile.getUserId()));
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Section 5: Skills
        mainPanel.add(createSkillsSection(profile));
        
        return mainPanel;
    }
    
    private JPanel createBasicInfoSection(UserProfile profile) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(new Color(230, 230, 230));
        section.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header with title and edit button
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel sectionTitle = new JLabel("Basic Information");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JButton editBtn = new JButton("Edit");
        editBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        editBtn.setPreferredSize(new Dimension(60, 25));
        editBtn.setBackground(new Color(0, 123, 255));
        editBtn.setForeground(Color.WHITE);
        editBtn.setFocusPainted(false);
        editBtn.addActionListener(e -> showEditBasicInfoDialog(profile));
        
        header.add(sectionTitle, BorderLayout.WEST);
        header.add(editBtn, BorderLayout.EAST);
        
        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        
        JLabel nameLabel = new JLabel(profile.getName() != null ? profile.getName() : "Your Name");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        
        JLabel introLabel = new JLabel(profile.getIntro() != null ? profile.getIntro() : "Add a brief introduction about yourself");
        introLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        introLabel.setForeground(profile.getIntro() != null ? Color.BLACK : Color.GRAY);
        
        JLabel locationLabel = new JLabel(profile.getLocation() != null ? profile.getLocation() : "Add your location");
        locationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        locationLabel.setForeground(profile.getLocation() != null ? Color.GRAY : Color.LIGHT_GRAY);
        
        content.add(Box.createVerticalStrut(10));
        content.add(nameLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(introLabel);
        content.add(Box.createVerticalStrut(5));
        content.add(locationLabel);
        
        section.add(header, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        
        return section;
    }
    
    private JPanel createAboutSection(UserProfile profile) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(new Color(230, 230, 230));
        section.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header with title and edit button
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel sectionTitle = new JLabel("About");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JButton editBtn = new JButton("Edit");
        editBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        editBtn.setPreferredSize(new Dimension(60, 25));
        editBtn.setBackground(new Color(0, 123, 255));
        editBtn.setForeground(Color.WHITE);
        editBtn.setFocusPainted(false);
        editBtn.addActionListener(e -> showEditAboutDialog(profile));
        
        header.add(sectionTitle, BorderLayout.WEST);
        header.add(editBtn, BorderLayout.EAST);
        
        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        
        JLabel aboutText = new JLabel("<html>" + (profile.getAbout() != null ? profile.getAbout() : "Tell us about yourself, your interests, and what drives you.") + "</html>");
        aboutText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        aboutText.setForeground(profile.getAbout() != null ? Color.BLACK : Color.GRAY);
        
        content.add(Box.createVerticalStrut(10));
        content.add(aboutText);
        
        section.add(header, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        
        return section;
    }
    

    
    private JPanel createWorkExperienceSection(int userId) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(new Color(230, 230, 230));
        section.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header with title and add button
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel sectionTitle = new JLabel("Work Experience");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JButton addBtn = new JButton("Add");
        addBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        addBtn.setPreferredSize(new Dimension(60, 25));
        addBtn.setBackground(new Color(40, 167, 69));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        addBtn.addActionListener(e -> showAddWorkExperienceDialog());
        
        header.add(sectionTitle, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);
        
        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        
        List<WorkExperience> workExperiences = workExperienceDAO.getUserWorkExperiences(userId);
        if (workExperiences.isEmpty()) {
            JLabel placeholder = new JLabel("No work experience added yet");
            placeholder.setForeground(Color.GRAY);
            content.add(Box.createVerticalStrut(10));
            content.add(placeholder);
        } else {
            for (WorkExperience workExp : workExperiences) {
                JPanel workExpItem = createWorkExperienceItem(workExp);
                content.add(Box.createVerticalStrut(10));
                content.add(workExpItem);
            }
        }
        
        section.add(header, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        
        return section;
    }
    
    private JPanel createEducationSection(int userId) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(new Color(230, 230, 230));
        section.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header with title and add button
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel sectionTitle = new JLabel("Education");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JButton addBtn = new JButton("Add");
        addBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        addBtn.setPreferredSize(new Dimension(60, 25));
        addBtn.setBackground(new Color(40, 167, 69));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        addBtn.addActionListener(e -> showAddEducationDialog());
        
        header.add(sectionTitle, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);
        
        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        
        List<Education> educations = educationDAO.getUserEducations(userId);
        if (educations.isEmpty()) {
            JLabel placeholder = new JLabel("No education details added yet");
            placeholder.setForeground(Color.GRAY);
            content.add(Box.createVerticalStrut(10));
            content.add(placeholder);
        } else {
            for (Education education : educations) {
                JPanel educationItem = createEducationItem(education);
                content.add(Box.createVerticalStrut(10));
                content.add(educationItem);
            }
        }
        
        section.add(header, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        
        return section;
    }
    
    private JPanel createSkillsSection(UserProfile profile) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(new Color(230, 230, 230));
        section.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header with title and edit button
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel sectionTitle = new JLabel("Skills");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JButton editBtn = new JButton("Edit");
        editBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        editBtn.setPreferredSize(new Dimension(60, 25));
        editBtn.setBackground(new Color(0, 123, 255));
        editBtn.setForeground(Color.WHITE);
        editBtn.setFocusPainted(false);
        editBtn.addActionListener(e -> showEditSkillsDialog(profile));
        
        header.add(sectionTitle, BorderLayout.WEST);
        header.add(editBtn, BorderLayout.EAST);
        
        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        
        JLabel skillsText = new JLabel("<html>" + (profile.getSkills() != null ? profile.getSkills() : "Add your skills and expertise") + "</html>");
        skillsText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        skillsText.setForeground(profile.getSkills() != null ? Color.BLACK : Color.GRAY);
        
        content.add(Box.createVerticalStrut(10));
        content.add(skillsText);
        
        section.add(header, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        
        return section;
    }
    
    private void showEditProfileDialog() {
        JOptionPane.showMessageDialog(this, "Use the individual section edit buttons to update your profile!");
    }
    
    private void refreshProfilePanel() {
        contentPanel.removeAll();
        contentPanel.add(createActivityPanel(), "Activity");
        contentPanel.add(createTeamsPanel(), "Teams");
        contentPanel.add(createTasksPanel(), "Tasks");
        contentPanel.add(createProfilePanel(), "Profile");
        contentPanel.add(createSettingsPanel(), "Settings");
        contentLayout.show(contentPanel, "Profile");
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showEditBasicInfoDialog(UserProfile profile) {
        JDialog dialog = new JDialog(this, "Edit Basic Info", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField nameField = new JTextField(profile.getName(), 20);
        JTextField introField = new JTextField(profile.getIntro(), 20);
        JTextField locationField = new JTextField(profile.getLocation(), 20);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Intro:"), gbc);
        gbc.gridx = 1;
        panel.add(introField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        panel.add(locationField, gbc);
        
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(40, 167, 69));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            UserProfile updatedProfile = new UserProfile(profile.getUserId(), nameField.getText(), introField.getText(), locationField.getText(), profile.getAbout(), profile.getSkills());
            if (userProfileDAO.saveProfile(updatedProfile)) {
                JOptionPane.showMessageDialog(dialog, "Basic info updated successfully!");
                dialog.dispose();
                refreshProfilePanel();
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(saveBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditAboutDialog(UserProfile profile) {
        JDialog dialog = new JDialog(this, "Edit About", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout());
        
        JTextArea aboutArea = new JTextArea(profile.getAbout(), 8, 30);
        aboutArea.setLineWrap(true);
        aboutArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(aboutArea);
        
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(40, 167, 69));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            UserProfile updatedProfile = new UserProfile(profile.getUserId(), profile.getName(), profile.getIntro(), profile.getLocation(), aboutArea.getText(), profile.getSkills());
            if (userProfileDAO.saveProfile(updatedProfile)) {
                JOptionPane.showMessageDialog(dialog, "About section updated successfully!");
                dialog.dispose();
                refreshProfilePanel();
            }
        });
        
        panel.add(new JLabel("About yourself:"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(saveBtn, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditSkillsDialog(UserProfile profile) {
        JDialog dialog = new JDialog(this, "Edit Skills", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout());
        
        JTextArea skillsArea = new JTextArea(profile.getSkills(), 8, 30);
        skillsArea.setLineWrap(true);
        skillsArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(skillsArea);
        
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(40, 167, 69));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            UserProfile updatedProfile = new UserProfile(profile.getUserId(), profile.getName(), profile.getIntro(), profile.getLocation(), profile.getAbout(), skillsArea.getText());
            if (userProfileDAO.saveProfile(updatedProfile)) {
                JOptionPane.showMessageDialog(dialog, "Skills updated successfully!");
                dialog.dispose();
                refreshProfilePanel();
            }
        });
        
        panel.add(new JLabel("Your skills and expertise:"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(saveBtn, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showUserProfile(int userId, String username) {
        JDialog dialog = new JDialog(this, username + "'s Profile", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);
        
        UserProfile profile = userProfileDAO.getUserProfile(userId);
        if (profile == null) {
            profile = new UserProfile(userId, username, null, null, null, null);
        }
        
        JPanel profilePanel = createProfileInfoPanel(profile);
        JScrollPane scrollPane = new JScrollPane(profilePanel);
        scrollPane.setBorder(null);
        
        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
    
    private void resetTabButtons(JButton... buttons) {
        for (JButton button : buttons) {
            button.setBackground(Color.WHITE);
            button.setForeground(Color.BLACK);
        }
    }
    
    private JPanel createWorkExperienceItem(WorkExperience workExp) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        
        JLabel companyLabel = new JLabel(workExp.getCompany());
        companyLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel positionLabel = new JLabel(workExp.getPosition());
        positionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        positionLabel.setForeground(new Color(0, 123, 255));
        
        JLabel durationLabel = new JLabel(workExp.getStartDate() + " - " + workExp.getEndDate());
        durationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        durationLabel.setForeground(Color.GRAY);
        
        JLabel descLabel = new JLabel("<html>" + workExp.getDescription() + "</html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(companyLabel);
        leftPanel.add(positionLabel);
        leftPanel.add(durationLabel);
        leftPanel.add(descLabel);
        
        item.add(leftPanel, BorderLayout.CENTER);
        return item;
    }
    
    private JPanel createEducationItem(Education education) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        JLabel schoolLabel = new JLabel(education.getSchoolName());
        schoolLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel degreeLabel = new JLabel(education.getDegree());
        degreeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        degreeLabel.setForeground(new Color(0, 123, 255));
        
        JLabel yearLabel = new JLabel(String.valueOf(education.getYear()));
        yearLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        yearLabel.setForeground(Color.GRAY);
        
        JLabel gradeLabel = new JLabel("Grade: " + education.getGrade());
        gradeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(schoolLabel);
        leftPanel.add(degreeLabel);
        leftPanel.add(yearLabel);
        leftPanel.add(gradeLabel);
        
        item.add(leftPanel, BorderLayout.CENTER);
        return item;
    }
    
    private void showAddWorkExperienceDialog() {
        JDialog dialog = new JDialog(this, "Add Work Experience", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField companyField = new JTextField(20);
        JTextField startDateField = new JTextField(20);
        JTextField endDateField = new JTextField(20);
        JTextField positionField = new JTextField(20);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextArea commentsArea = new JTextArea(2, 20);
        commentsArea.setLineWrap(true);
        JScrollPane commentsScroll = new JScrollPane(commentsArea);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Company:"), gbc);
        gbc.gridx = 1;
        panel.add(companyField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Start Date:"), gbc);
        gbc.gridx = 1;
        panel.add(startDateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("End Date:"), gbc);
        gbc.gridx = 1;
        panel.add(endDateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Position:"), gbc);
        gbc.gridx = 1;
        panel.add(positionField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(descScroll, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Comments:"), gbc);
        gbc.gridx = 1;
        panel.add(commentsScroll, gbc);
        
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(40, 167, 69));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            WorkExperience workExp = new WorkExperience(0, currentUserId, companyField.getText(), 
                startDateField.getText(), endDateField.getText(), positionField.getText(), 
                descArea.getText(), commentsArea.getText());
            if (workExperienceDAO.addWorkExperience(workExp)) {
                JOptionPane.showMessageDialog(dialog, "Work experience added successfully!");
                dialog.dispose();
                refreshProfilePanel();
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 6;
        panel.add(saveBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showAddEducationDialog() {
        JDialog dialog = new JDialog(this, "Add Education", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField degreeField = new JTextField(20);
        JTextField schoolField = new JTextField(20);
        JTextField yearField = new JTextField(20);
        JTextField gradeField = new JTextField(20);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Degree:"), gbc);
        gbc.gridx = 1;
        panel.add(degreeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("School Name:"), gbc);
        gbc.gridx = 1;
        panel.add(schoolField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        panel.add(yearField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Grade:"), gbc);
        gbc.gridx = 1;
        panel.add(gradeField, gbc);
        
        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(40, 167, 69));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            try {
                Education education = new Education(0, currentUserId, degreeField.getText(), 
                    schoolField.getText(), Integer.parseInt(yearField.getText()), gradeField.getText());
                if (educationDAO.addEducation(education)) {
                    JOptionPane.showMessageDialog(dialog, "Education added successfully!");
                    dialog.dispose();
                    refreshProfilePanel();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid year!");
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 4;
        panel.add(saveBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private JPanel createMyTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header with add button
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        
        JButton addTaskBtn = new JButton("+ Add Task");
        addTaskBtn.setBackground(new Color(40, 167, 69));
        addTaskBtn.setForeground(Color.WHITE);
        addTaskBtn.setFocusPainted(false);
        addTaskBtn.setBorderPainted(false);
        addTaskBtn.addActionListener(e -> showAddTaskDialog());
        
        header.add(addTaskBtn, BorderLayout.EAST);
        
        // Tasks list
        JPanel tasksList = new JPanel();
        tasksList.setLayout(new BoxLayout(tasksList, BoxLayout.Y_AXIS));
        tasksList.setBackground(Color.WHITE);
        
        List<Task> myTasks = taskDAO.getUserTasks(currentUserId, "PERSONAL");
        if (myTasks.isEmpty()) {
            JLabel noTasks = new JLabel("No personal tasks yet. Create one to get started!");
            noTasks.setForeground(Color.GRAY);
            tasksList.add(noTasks);
        } else {
            for (Task task : myTasks) {
                JPanel taskItem = createTaskItem(task, true);
                tasksList.add(taskItem);
                tasksList.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(tasksList);
        scrollPane.setBorder(null);
        
        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createAssignedTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Tasks list
        JPanel tasksList = new JPanel();
        tasksList.setLayout(new BoxLayout(tasksList, BoxLayout.Y_AXIS));
        tasksList.setBackground(Color.WHITE);
        
        List<Team> userTeams = teamDAO.getUserTeams(currentUserId);
        List<WorkAssignment> allAssignments = new ArrayList<>();
        for (Team team : userTeams) {
            List<WorkAssignment> teamAssignments = workAssignmentDAO.getAssignmentsForUser(currentUserId, team.getId());
            allAssignments.addAll(teamAssignments);
        }
        
        if (allAssignments.isEmpty()) {
            JLabel noTasks = new JLabel("No assigned tasks from teams.");
            noTasks.setForeground(Color.GRAY);
            tasksList.add(noTasks);
        } else {
            for (WorkAssignment assignment : allAssignments) {
                JPanel taskItem = createWorkAssignmentTaskItem(assignment);
                tasksList.add(taskItem);
                tasksList.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(tasksList);
        scrollPane.setBorder(null);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createTaskItem(Task task, boolean isPersonal) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        
        JLabel titleLabel = new JLabel(task.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel descLabel = new JLabel(task.getDescription());
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);
        
        JLabel dueDateLabel = new JLabel("Due: " + task.getDueDate().toString());
        dueDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dueDateLabel.setForeground(new Color(220, 53, 69));
        
        JLabel priorityLabel = new JLabel("Priority: " + task.getPriority());
        priorityLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        Color priorityColor = task.getPriority().equals("HIGH") ? new Color(220, 53, 69) :
                             task.getPriority().equals("MEDIUM") ? new Color(255, 193, 7) :
                             new Color(40, 167, 69);
        priorityLabel.setForeground(priorityColor);
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(titleLabel);
        leftPanel.add(descLabel);
        leftPanel.add(dueDateLabel);
        leftPanel.add(priorityLabel);
        
        if (!isPersonal && task.getTeamName() != null) {
            JLabel teamLabel = new JLabel("Team: " + task.getTeamName());
            teamLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            teamLabel.setForeground(new Color(0, 123, 255));
            leftPanel.add(teamLabel);
        }
        
        JPanel rightPanel = new JPanel(new FlowLayout());
        rightPanel.setOpaque(false);
        
        if (!isPersonal) {
            JButton moveBtn = new JButton("Move to My Tasks");
            moveBtn.setBackground(new Color(0, 123, 255));
            moveBtn.setForeground(Color.WHITE);
            moveBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            moveBtn.setFocusPainted(false);
            moveBtn.setBorderPainted(false);
            moveBtn.addActionListener(e -> {
                if (taskDAO.moveTaskToPersonal(task.getId())) {
                    refreshTasksPanel();
                }
            });
            rightPanel.add(moveBtn);
        }
        
        if (!task.getStatus().equals("COMPLETED")) {
            JButton completeBtn = new JButton("Mark Complete");
            completeBtn.setBackground(new Color(40, 167, 69));
            completeBtn.setForeground(Color.WHITE);
            completeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            completeBtn.setFocusPainted(false);
            completeBtn.setBorderPainted(false);
            completeBtn.addActionListener(e -> {
                if (taskDAO.updateTaskStatus(task.getId(), "COMPLETED")) {
                    refreshTasksPanel();
                }
            });
            rightPanel.add(completeBtn);
        }
        
        item.add(leftPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        return item;
    }
    
    private JPanel taskDetailsPanel;
    
    private JPanel createCalendarPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel calendarTitle = new JLabel("Calendar");
        calendarTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        calendarTitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Simple calendar grid
        JPanel calendarGrid = createCalendarGrid();
        
        // Task details area
        taskDetailsPanel = new JPanel();
        taskDetailsPanel.setLayout(new BoxLayout(taskDetailsPanel, BoxLayout.Y_AXIS));
        taskDetailsPanel.setBackground(Color.WHITE);
        taskDetailsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        taskDetailsPanel.setPreferredSize(new Dimension(0, 150));
        
        JLabel detailsTitle = new JLabel("Tasks for selected date:");
        detailsTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        taskDetailsPanel.add(detailsTitle);
        
        JLabel noSelection = new JLabel("Click on a date to view tasks");
        noSelection.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        noSelection.setForeground(Color.GRAY);
        taskDetailsPanel.add(noSelection);
        
        JScrollPane detailsScroll = new JScrollPane(taskDetailsPanel);
        detailsScroll.setBorder(null);
        detailsScroll.setPreferredSize(new Dimension(0, 150));
        
        panel.add(calendarTitle, BorderLayout.NORTH);
        panel.add(calendarGrid, BorderLayout.CENTER);
        panel.add(detailsScroll, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createCalendarGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 7, 1, 1));
        grid.setBackground(Color.WHITE);
        grid.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : days) {
            JLabel dayLabel = new JLabel(day);
            dayLabel.setHorizontalAlignment(SwingConstants.CENTER);
            dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 9));
            dayLabel.setOpaque(true);
            dayLabel.setBackground(new Color(230, 230, 230));
            dayLabel.setBorder(new EmptyBorder(3, 3, 3, 3));
            dayLabel.setPreferredSize(new Dimension(35, 20));
            grid.add(dayLabel);
        }
        
        YearMonth currentMonth = YearMonth.now();
        LocalDate firstDay = currentMonth.atDay(1);
        int startDayOfWeek = firstDay.getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();
        
        // Empty cells before first day
        for (int i = 0; i < startDayOfWeek; i++) {
            JLabel emptyLabel = new JLabel();
            emptyLabel.setPreferredSize(new Dimension(35, 25));
            grid.add(emptyLabel);
        }
        
        // Days of month
        for (int day = 1; day <= daysInMonth; day++) {
            JButton dayBtn = new JButton(String.valueOf(day));
            dayBtn.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            dayBtn.setFocusPainted(false);
            dayBtn.setBorderPainted(true);
            dayBtn.setBackground(Color.WHITE);
            dayBtn.setPreferredSize(new Dimension(35, 25));
            dayBtn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            
            final int dayNum = day;
            dayBtn.addActionListener(e -> showTasksForDate(currentMonth.atDay(dayNum)));
            grid.add(dayBtn);
        }
        
        return grid;
    }
    
    private void showTasksForDate(LocalDate date) {
        taskDetailsPanel.removeAll();
        
        JLabel detailsTitle = new JLabel("Tasks for " + date + ":");
        detailsTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        taskDetailsPanel.add(detailsTitle);
        taskDetailsPanel.add(Box.createVerticalStrut(5));
        
        List<Task> tasksForDate = taskDAO.getTasksByDate(currentUserId, date);
        
        if (tasksForDate.isEmpty()) {
            JLabel noTasks = new JLabel("No tasks");
            noTasks.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            noTasks.setForeground(Color.GRAY);
            taskDetailsPanel.add(noTasks);
        } else {
            for (Task task : tasksForDate) {
                JPanel taskBox = createCalendarTaskBox(task);
                taskDetailsPanel.add(taskBox);
                taskDetailsPanel.add(Box.createVerticalStrut(5));
            }
        }
        
        taskDetailsPanel.revalidate();
        taskDetailsPanel.repaint();
    }
    
    private JPanel createCalendarTaskBox(Task task) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(new Color(240, 248, 255));
        box.setBorder(BorderFactory.createLineBorder(new Color(0, 123, 255), 1));
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        JLabel titleLabel = new JLabel(task.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        
        JLabel priorityLabel = new JLabel(task.getPriority());
        priorityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        Color priorityColor = task.getPriority().equals("HIGH") ? new Color(220, 53, 69) :
                             task.getPriority().equals("MEDIUM") ? new Color(255, 193, 7) :
                             new Color(40, 167, 69);
        priorityLabel.setForeground(priorityColor);
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(titleLabel);
        leftPanel.add(priorityLabel);
        
        box.add(leftPanel, BorderLayout.CENTER);
        return box;
    }
    
    private void showAddTaskDialog() {
        JDialog dialog = new JDialog(this, "Add Personal Task", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField titleField = new JTextField(20);
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        JTextField dueDateField = new JTextField(20);
        dueDateField.setText(LocalDate.now().toString());
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH"});
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(descScroll, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Due Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        panel.add(dueDateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1;
        panel.add(priorityCombo, gbc);
        
        JButton saveBtn = new JButton("Save Task");
        saveBtn.setBackground(new Color(40, 167, 69));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            try {
                Task task = new Task(0, currentUserId, titleField.getText(), descArea.getText(),
                    LocalDate.parse(dueDateField.getText()), (String)priorityCombo.getSelectedItem(),
                    "PENDING", "PERSONAL", null);
                if (taskDAO.addTask(task)) {
                    JOptionPane.showMessageDialog(dialog, "Task added successfully!");
                    dialog.dispose();
                    refreshTasksPanel();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid date (YYYY-MM-DD)!");
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 4;
        panel.add(saveBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void refreshTasksPanel() {
        contentPanel.removeAll();
        contentPanel.add(createActivityPanel(), "Activity");
        contentPanel.add(createTeamsPanel(), "Teams");
        contentPanel.add(createTasksPanel(), "Tasks");
        contentPanel.add(createProfilePanel(), "Profile");
        contentPanel.add(createSettingsPanel(), "Settings");
        contentLayout.show(contentPanel, "Tasks");
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private String getUserRoleInTeam(int teamId, int userId) {
        Team team = teamDAO.getTeamById(teamId);
        if (team != null && team.getLeaderId() == userId) {
            return "LEADER";
        }
        
        List<TeamMember> members = teamMemberDAO.getTeamMembers(teamId);
        for (TeamMember member : members) {
            if (member.getUserId() == userId) {
                return member.getRole();
            }
        }
        return "MEMBER";
    }
    
    private int getUserIdFromComboString(String comboString, int teamId) {
        String username = comboString.split(" \\(")[0];
        List<TeamMember> members = teamMemberDAO.getTeamMembers(teamId);
        for (TeamMember member : members) {
            if (member.getUsername().equals(username)) {
                return member.getUserId();
            }
        }
        return 0;
    }
    
    private int getRepositoryIdByName(String repoName, int teamId) {
        List<Repository> repos = repositoryDAO.getTeamRepositories(teamId);
        for (Repository repo : repos) {
            if (repo.getName().equals(repoName)) {
                return repo.getId();
            }
        }
        return 0;
    }
    
    private void showSubmitWorkDialog(WorkAssignment assignment, Team team) {
        JDialog dialog = new JDialog(this, "Submit Work", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextArea changesArea = new JTextArea(4, 30);
        changesArea.setLineWrap(true);
        JScrollPane changesScroll = new JScrollPane(changesArea);
        
        JTextArea commentsArea = new JTextArea(3, 30);
        commentsArea.setLineWrap(true);
        JScrollPane commentsScroll = new JScrollPane(commentsArea);
        
        JTextField pathField = new JTextField(30);
        pathField.setText(assignment.getFolderPath());
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("What changes did you make?"), gbc);
        gbc.gridy = 1;
        panel.add(changesScroll, gbc);
        
        gbc.gridy = 2;
        panel.add(new JLabel("Comments:"), gbc);
        gbc.gridy = 3;
        panel.add(commentsScroll, gbc);
        
        gbc.gridy = 4;
        panel.add(new JLabel("Path to folder/file:"), gbc);
        gbc.gridy = 5;
        panel.add(pathField, gbc);
        
        JButton submitBtn = new JButton("Submit");
        submitBtn.setBackground(new Color(0, 123, 255));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setPreferredSize(new Dimension(120, 45));
        submitBtn.addActionListener(e -> {
            String changes = changesArea.getText().trim();
            String comments = commentsArea.getText().trim();
            String path = pathField.getText().trim();
            
            if (!changes.isEmpty()) {
                if (workAssignmentDAO.submitWork(assignment.getId(), changes, comments, path)) {
                    JOptionPane.showMessageDialog(dialog, "Work submitted successfully!");
                    dialog.dispose();
                    refreshTeamView(team);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please describe what changes you made!");
            }
        });
        
        gbc.gridy = 6;
        panel.add(submitBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private boolean hasRepositoryAccess(Repository repo, Team team) {
        String userRole = getUserRoleInTeam(team.getId(), currentUserId);
        
        // Leaders have access to all repositories
        if (userRole.equals("LEADER")) {
            return true;
        }
        
        // Managers and Members need to be assigned to the repository
        List<WorkAssignment> assignments = workAssignmentDAO.getAssignmentsForUser(currentUserId, team.getId());
        for (WorkAssignment assignment : assignments) {
            if (assignment.getRepositoryId() == repo.getId()) {
                return true;
            }
        }
        
        // Also check folder access table for members
        List<FolderAccess> folderAccess = folderAccessDAO.getUserAccess(currentUserId, repo.getId());
        return !folderAccess.isEmpty();
    }
    
    private boolean hasFolderAccess(int repoId, String folderPath, Team team) {
        String userRole = getUserRoleInTeam(team.getId(), currentUserId);
        
        // Leaders have access to all folders
        if (userRole.equals("LEADER")) {
            return true;
        }
        
        // Managers have access to entire assigned repository
        if (userRole.equals("MANAGER")) {
            List<WorkAssignment> assignments = workAssignmentDAO.getAssignmentsForUser(currentUserId, team.getId());
            for (WorkAssignment assignment : assignments) {
                if (assignment.getRepositoryId() == repoId) {
                    return true;
                }
            }
            return false;
        }
        
        // Members can browse repository but only access assigned folders
        // Allow access to root and parent folders for navigation
        if (folderPath.equals("/")) {
            return true; // Allow root access for navigation
        }
        
        // Check if user has access to this specific folder or any subfolder
        List<FolderAccess> userAccess = folderAccessDAO.getUserAccess(currentUserId, repoId);
        for (FolderAccess access : userAccess) {
            // Allow access if current path is parent of assigned folder (for navigation)
            if (access.getFolderPath().startsWith(folderPath)) {
                return true;
            }
            // Allow access if current path matches assigned folder
            if (folderPath.equals(access.getFolderPath())) {
                return true;
            }
        }
        
        return false;
    }
    
    private boolean canCreateDeleteInPath(int repoId, String folderPath, Team team) {
        String userRole = getUserRoleInTeam(team.getId(), currentUserId);
        
        // Leaders can create/delete anywhere
        if (userRole.equals("LEADER")) {
            return true;
        }
        
        // Managers can create/delete in assigned repositories
        if (userRole.equals("MANAGER")) {
            List<WorkAssignment> assignments = workAssignmentDAO.getAssignmentsForUser(currentUserId, team.getId());
            for (WorkAssignment assignment : assignments) {
                if (assignment.getRepositoryId() == repoId) {
                    return true;
                }
            }
            return false;
        }
        
        // Members can create/delete only in assigned folders
        return folderAccessDAO.hasAccess(currentUserId, repoId, folderPath);
    }
    
    private String getUsernameById(int userId) {
        try {
            return userDAO.getUserById(userId).getUsername();
        } catch (Exception e) {
            return "Unknown";
        }
    }
    
    private String getRepositoryNameById(int repoId) {
        try {
            return repositoryDAO.getRepositoryById(repoId).getName();
        } catch (Exception e) {
            return "Unknown";
        }
    }
    
    private JPanel createWorkAssignmentTaskItem(WorkAssignment assignment) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        
        JLabel titleLabel = new JLabel(assignment.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel descLabel = new JLabel(assignment.getDescription());
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);
        
        JLabel dueDateLabel = new JLabel("Due: " + assignment.getDueDate().toString());
        dueDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dueDateLabel.setForeground(new Color(220, 53, 69));
        
        Team team = teamDAO.getTeamById(assignment.getTeamId());
        JLabel teamLabel = new JLabel("Team: " + (team != null ? team.getName() : "Unknown"));
        teamLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        teamLabel.setForeground(new Color(0, 123, 255));
        
        JLabel statusLabel = new JLabel(assignment.getStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        Color statusColor = assignment.getStatus().equals("ACCEPTED") ? new Color(40, 167, 69) :
                           assignment.getStatus().equals("REJECTED") ? new Color(220, 53, 69) :
                           assignment.getStatus().equals("SUBMITTED") ? new Color(0, 123, 255) :
                           new Color(255, 193, 7);
        statusLabel.setForeground(statusColor);
        
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(titleLabel);
        leftPanel.add(descLabel);
        leftPanel.add(dueDateLabel);
        leftPanel.add(teamLabel);
        
        JPanel rightPanel = new JPanel(new FlowLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(statusLabel);
        
        item.add(leftPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        return item;
    }
}