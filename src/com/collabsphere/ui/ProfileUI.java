package com.collabsphere.ui;

import com.collabsphere.dao.*;
import com.collabsphere.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ProfileUI extends JPanel {
    private int currentUserId;
    private UserProfileDAO userProfileDAO = new UserProfileDAO();
    private WorkExperienceDAO workExperienceDAO = new WorkExperienceDAO();
    private EducationDAO educationDAO = new EducationDAO();

    public ProfileUI(int userId) {
        this.currentUserId = userId;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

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

        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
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
    
    private void showEditBasicInfoDialog(UserProfile profile) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Basic Info", true);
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
                refreshProfile();
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(saveBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditAboutDialog(UserProfile profile) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit About", true);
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
                refreshProfile();
            }
        });
        
        panel.add(new JLabel("About yourself:"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(saveBtn, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditSkillsDialog(UserProfile profile) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Skills", true);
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
                refreshProfile();
            }
        });
        
        panel.add(new JLabel("Your skills and expertise:"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(saveBtn, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showAddWorkExperienceDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Work Experience", true);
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
                refreshProfile();
            }
        });
        
        gbc.gridx = 1; gbc.gridy = 6;
        panel.add(saveBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showAddEducationDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Education", true);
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
                    refreshProfile();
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
    
    public void refreshProfile() {
        removeAll();
        initializeUI();
        revalidate();
        repaint();
    }
}