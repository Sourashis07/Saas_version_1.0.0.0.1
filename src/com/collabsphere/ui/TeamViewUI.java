package com.collabsphere.ui;

import com.collabsphere.dao.*;
import com.collabsphere.model.*;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TeamViewUI extends JFrame {
    private Team currentTeam;
    private String currentUser;
    private int currentUserId;
    private boolean isLeader;
    private AssignmentDAO assignmentDAO = new AssignmentDAO();
    private CodeDAO codeDAO = new CodeDAO();
    private UserDAO userDAO = new UserDAO();
    private ActivityDAO activityDAO = new ActivityDAO();
    
    private JPanel contentPanel;
    private CardLayout contentLayout;

    public TeamViewUI(Team team, String username, int userId) {
        this.currentTeam = team;
        this.currentUser = username;
        this.currentUserId = userId;
        this.isLeader = (team.getLeaderId() == userId);
        
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("CollabSphere - " + team.getName());
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeUI();
        setVisible(true);
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);

        // Navigation buttons
        JPanel navPanel = createNavigation();
        add(navPanel, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(64, 128, 255));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("👥 " + currentTeam.getName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel roleLabel = new JLabel(isLeader ? "Team Leader" : "Team Member");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        roleLabel.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(roleLabel, BorderLayout.EAST);

        return header;
    }

    private JPanel createNavigation() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Navigation buttons
        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navButtons.setBackground(new Color(248, 249, 250));
        navButtons.setBorder(new EmptyBorder(10, 20, 10, 20));

        JButton assignmentsBtn = createNavButton("📋 Assignments", "Assignments");
        JButton codeBtn = createNavButton("💻 Code", "Code");
        JButton membersBtn = createNavButton("👥 Team Members", "Members");

        navButtons.add(assignmentsBtn);
        navButtons.add(codeBtn);
        navButtons.add(membersBtn);

        // Content area
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.add(createAssignmentsPanel(), "Assignments");
        contentPanel.add(createCodePanel(), "Code");
        contentPanel.add(createMembersPanel(), "Members");

        mainPanel.add(navButtons, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Show Assignments by default
        contentLayout.show(contentPanel, "Assignments");
        assignmentsBtn.setBackground(new Color(230, 240, 255));

        return mainPanel;
    }

    private JButton createNavButton(String text, String action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            contentLayout.show(contentPanel, action);
            // Reset all button colors
            Container parent = btn.getParent();
            for (Component comp : parent.getComponents()) {
                if (comp instanceof JButton) {
                    comp.setBackground(Color.WHITE);
                }
            }
            btn.setBackground(new Color(230, 240, 255));
        });

        return btn;
    }

    private JPanel createAssignmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("📋 Assignments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        if (isLeader) {
            JButton createBtn = new JButton("+ Create Assignment");
            createBtn.setBackground(new Color(40, 167, 69));
            createBtn.setForeground(Color.WHITE);
            createBtn.setFocusPainted(false);
            createBtn.addActionListener(e -> showCreateAssignmentDialog());
            header.add(createBtn, BorderLayout.EAST);
        }

        header.add(title, BorderLayout.WEST);

        // Assignments list
        JPanel assignmentsList = new JPanel();
        assignmentsList.setLayout(new BoxLayout(assignmentsList, BoxLayout.Y_AXIS));
        assignmentsList.setBackground(Color.WHITE);

        List<Assignment> assignments = assignmentDAO.getTeamAssignments(currentTeam.getId());
        if (assignments.isEmpty()) {
            JLabel noAssignments = new JLabel("No assignments yet.");
            noAssignments.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noAssignments.setForeground(Color.GRAY);
            assignmentsList.add(noAssignments);
        } else {
            for (Assignment assignment : assignments) {
                JPanel assignmentItem = createAssignmentItem(assignment);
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

    private JPanel createAssignmentItem(Assignment assignment) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel titleLabel = new JLabel(assignment.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel descLabel = new JLabel(assignment.getDescription());
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);

        JLabel statusLabel = new JLabel(assignment.getStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setForeground(assignment.getStatus().equals("COMPLETED") ? new Color(40, 167, 69) : new Color(255, 193, 7));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(titleLabel);
        leftPanel.add(descLabel);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        rightPanel.add(statusLabel);

        if (!isLeader && assignment.getStatus().equals("PENDING") && 
            (assignment.getAssignedTo() == currentUserId || assignment.getAssignedTo() == 0)) {
            JButton completeBtn = new JButton("Mark Complete");
            completeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            completeBtn.setBackground(new Color(40, 167, 69));
            completeBtn.setForeground(Color.WHITE);
            completeBtn.addActionListener(e -> {
                if (assignmentDAO.updateAssignmentStatus(assignment.getId(), "COMPLETED")) {
                    activityDAO.addActivity(currentUserId, currentUser, "completed assignment", assignment.getTitle());
                    refreshAssignmentsPanel();
                }
            });
            rightPanel.add(completeBtn);
        }

        item.add(leftPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);

        return item;
    }

    private JPanel createCodePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("💻 Code Repository");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JButton uploadBtn = new JButton("+ Upload Code");
        uploadBtn.setBackground(new Color(0, 123, 255));
        uploadBtn.setForeground(Color.WHITE);
        uploadBtn.setFocusPainted(false);
        uploadBtn.addActionListener(e -> showUploadCodeDialog());

        header.add(title, BorderLayout.WEST);
        header.add(uploadBtn, BorderLayout.EAST);

        // Code files list
        JPanel codeList = new JPanel();
        codeList.setLayout(new BoxLayout(codeList, BoxLayout.Y_AXIS));
        codeList.setBackground(Color.WHITE);

        List<CodeFile> codeFiles = codeDAO.getRepoCodeFiles(1); // TODO: Use actual repo ID
        if (codeFiles.isEmpty()) {
            JLabel noCode = new JLabel("No code files uploaded yet.");
            noCode.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noCode.setForeground(Color.GRAY);
            codeList.add(noCode);
        } else {
            for (CodeFile codeFile : codeFiles) {
                JPanel codeItem = createCodeItem(codeFile);
                codeList.add(codeItem);
                codeList.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scrollPane = new JScrollPane(codeList);
        scrollPane.setBorder(null);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCodeItem(CodeFile codeFile) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 249, 250));
        item.setBorder(new EmptyBorder(15, 15, 15, 15));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel fileName = new JLabel("📄 " + codeFile.getFileName());
        fileName.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel comment = new JLabel(codeFile.getComment());
        comment.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comment.setForeground(Color.GRAY);

        JLabel status = new JLabel(codeFile.getStatus());
        status.setFont(new Font("Segoe UI", Font.BOLD, 12));
        Color statusColor = codeFile.getStatus().equals("APPROVED") ? new Color(40, 167, 69) :
                           codeFile.getStatus().equals("REJECTED") ? new Color(220, 53, 69) :
                           new Color(255, 193, 7);
        status.setForeground(statusColor);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(fileName);
        leftPanel.add(comment);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        rightPanel.add(status);

        if (isLeader && codeFile.getStatus().equals("PENDING")) {
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setOpaque(false);
            
            JButton approveBtn = new JButton("✓");
            approveBtn.setBackground(new Color(40, 167, 69));
            approveBtn.setForeground(Color.WHITE);
            approveBtn.setPreferredSize(new Dimension(30, 25));
            approveBtn.addActionListener(e -> {
                if (codeDAO.updateCodeStatus(codeFile.getId(), "APPROVED")) {
                    refreshCodePanel();
                }
            });

            JButton rejectBtn = new JButton("✗");
            rejectBtn.setBackground(new Color(220, 53, 69));
            rejectBtn.setForeground(Color.WHITE);
            rejectBtn.setPreferredSize(new Dimension(30, 25));
            rejectBtn.addActionListener(e -> {
                if (codeDAO.updateCodeStatus(codeFile.getId(), "REJECTED")) {
                    refreshCodePanel();
                }
            });

            buttonPanel.add(approveBtn);
            buttonPanel.add(rejectBtn);
            rightPanel.add(buttonPanel);
        }

        item.add(leftPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);

        return item;
    }

    private JPanel createMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("👥 Team Members");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel comingSoon = new JLabel("Team members management coming soon!");
        comingSoon.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        comingSoon.setForeground(Color.GRAY);
        comingSoon.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(title, BorderLayout.NORTH);
        panel.add(comingSoon, BorderLayout.CENTER);

        return panel;
    }

    private void showCreateAssignmentDialog() {
        JDialog dialog = new JDialog(this, "Create Assignment", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField titleField = new JTextField(20);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(descArea);

        JComboBox<String> assignToCombo = new JComboBox<>();
        assignToCombo.addItem("Everyone");
        // TODO: Add team members to combo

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

        JButton createBtn = new JButton("Create Assignment");
        createBtn.setBackground(new Color(40, 167, 69));
        createBtn.setForeground(Color.WHITE);
        createBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String desc = descArea.getText().trim();
            if (!title.isEmpty()) {
                Assignment assignment = new Assignment(0, currentTeam.getId(), title, desc, currentUserId, 0, null, null, "PENDING", null, null);
                if (assignmentDAO.createAssignment(assignment)) {
                    activityDAO.addActivity(currentUserId, currentUser, "created assignment", title + " in team " + currentTeam.getName());
                    JOptionPane.showMessageDialog(dialog, "Assignment created successfully!");
                    dialog.dispose();
                    refreshAssignmentsPanel();
                }
            }
        });

        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(createBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showUploadCodeDialog() {
        JDialog dialog = new JDialog(this, "Upload Code", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fileNameField = new JTextField(20);
        JTextField filePathField = new JTextField(20);
        JTextArea codeArea = new JTextArea(10, 30);
        codeArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        JScrollPane codeScroll = new JScrollPane(codeArea);
        JTextArea commentArea = new JTextArea(3, 20);
        commentArea.setLineWrap(true);
        JScrollPane commentScroll = new JScrollPane(commentArea);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("File Name:"), gbc);
        gbc.gridx = 1;
        panel.add(fileNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("File Path:"), gbc);
        gbc.gridx = 1;
        panel.add(filePathField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Code:"), gbc);
        gbc.gridx = 1;
        panel.add(codeScroll, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Comment:"), gbc);
        gbc.gridx = 1;
        panel.add(commentScroll, gbc);

        JButton uploadBtn = new JButton("Upload Code");
        uploadBtn.setBackground(new Color(0, 123, 255));
        uploadBtn.setForeground(Color.WHITE);
        uploadBtn.addActionListener(e -> {
            String fileName = fileNameField.getText().trim();
            String filePath = filePathField.getText().trim();
            String code = codeArea.getText().trim();
            String comment = commentArea.getText().trim();
            
            if (!fileName.isEmpty() && !code.isEmpty()) {
                CodeFile codeFile = new CodeFile(0, 1, fileName, filePath, "txt", code, comment, currentUserId, "PENDING", null);
                if (codeDAO.uploadCode(codeFile)) {
                    activityDAO.addActivity(currentUserId, currentUser, "uploaded code", fileName + " in team " + currentTeam.getName());
                    JOptionPane.showMessageDialog(dialog, "Code uploaded successfully!");
                    dialog.dispose();
                    refreshCodePanel();
                }
            }
        });

        gbc.gridx = 1; gbc.gridy = 4;
        panel.add(uploadBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void refreshAssignmentsPanel() {
        contentPanel.remove(0);
        contentPanel.add(createAssignmentsPanel(), "Assignments", 0);
        contentLayout.show(contentPanel, "Assignments");
    }

    private void refreshCodePanel() {
        contentPanel.remove(1);
        contentPanel.add(createCodePanel(), "Code", 1);
        contentLayout.show(contentPanel, "Code");
    }
}