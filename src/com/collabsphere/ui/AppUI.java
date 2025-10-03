package com.collabsphere.ui;

import com.collabsphere.dao.UserDAO;
import com.collabsphere.model.User;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public class AppUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private UserDAO userDAO = new UserDAO();

    public AppUI() {
        // Apply FlatLaf for modern look
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("CollabSphere");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set title bar color to dark blue
        getRootPane().putClientProperty("JRootPane.titleBarBackground", new Color(25, 50, 120));
        getRootPane().putClientProperty("JRootPane.titleBarForeground", Color.WHITE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Add pages
        mainPanel.add(createLandingPage(), "Landing");
        mainPanel.add(createAuthPage(), "Auth");

        add(mainPanel);
        cardLayout.show(mainPanel, "Landing");
        setVisible(true);
    }

    private JPanel createLandingPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 246, 252));

        JLabel title = new JLabel("Welcome to CollabSphere", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(60, 63, 65));

        JTextArea info = new JTextArea(
                "CollabSphere is your comprehensive platform for seamless team collaboration and project management.\n\n" +
                        "Key Features:\n" +
                        "• Create and manage teams with role-based access control\n" +
                        "• Assign tasks and track progress with real-time updates\n" +
                        "• Share and review code with GitHub-like workflows\n" +
                        "• Organize projects with repository and folder structures\n" +
                        "• Stay connected with team activity feeds and announcements\n" +
                        "• Manage comprehensive user profiles and team member information\n\n" +
                        "Perfect for development teams, project managers, and collaborative workspaces."
        );
        info.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        info.setEditable(false);
        info.setOpaque(false);
        info.setMargin(new Insets(20, 40, 20, 40));

        JButton startBtn = new JButton("Get Started");
        startBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        startBtn.setBackground(new Color(25, 50, 120));
        startBtn.setForeground(Color.WHITE);
        startBtn.setFocusPainted(false);
        startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel bottom = new JPanel();
        bottom.setBackground(panel.getBackground());
        bottom.add(startBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(info, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        startBtn.addActionListener(e -> cardLayout.show(mainPanel, "Auth"));

        return panel;
    }

    private JPanel createAuthPage() {
        JTabbedPane tabs = new JTabbedPane();

        // Login Panel
        JPanel loginPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField loginUser = new JTextField(15);
        JPasswordField loginPass = new JPasswordField(15);
        JButton loginBtn = new JButton("Login");

        gbc.gridx = 0; gbc.gridy = 0;
        loginPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        loginPanel.add(loginUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        loginPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        loginPanel.add(loginPass, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        loginPanel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> {
            String user = loginUser.getText();
            String pass = new String(loginPass.getPassword());
            if (userDAO.login(user, pass)) {
                User loggedInUser = userDAO.getUserByUsername(user);
                if (loggedInUser != null) {
                    dispose(); // Close login window
                    new DashboardUI(loggedInUser.getUsername(), loggedInUser.getId());
                }
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid credentials");
            }
        });

        // Signup Panel
        JPanel signupPanel = new JPanel(new GridBagLayout());
        JTextField signupUser = new JTextField(15);
        JTextField signupEmail = new JTextField(15);
        JPasswordField signupPass = new JPasswordField(15);
        JButton signupBtn = new JButton("Sign Up");

        gbc.gridx = 0; gbc.gridy = 0;
        signupPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        signupPanel.add(signupUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        signupPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        signupPanel.add(signupEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        signupPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        signupPanel.add(signupPass, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        signupPanel.add(signupBtn, gbc);

        signupBtn.addActionListener(e -> {
            User newUser = new User(0, signupUser.getText(), signupEmail.getText(), new String(signupPass.getPassword()));
            if (userDAO.addUser(newUser)) {
                JOptionPane.showMessageDialog(this, "✅ Signup Successful!");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Signup Failed!");
            }
        });

        tabs.add("Login", loginPanel);
        tabs.add("Signup", signupPanel);

        JPanel container = new JPanel(new BorderLayout());
        JLabel header = new JLabel("CollabSphere Authentication", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        container.add(header, BorderLayout.NORTH);
        container.add(tabs, BorderLayout.CENTER);

        return container;
    }
}
