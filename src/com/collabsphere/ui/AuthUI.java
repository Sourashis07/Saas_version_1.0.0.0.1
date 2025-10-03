package com.collabsphere.ui;

import com.collabsphere.dao.UserDAO;
import com.collabsphere.model.User;

import javax.swing.*;
import java.awt.*;

public class AuthUI extends JFrame {
    private UserDAO userDAO = new UserDAO();

    public AuthUI() {
        setTitle("CollabSphere - Login / Signup");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        JTabbedPane tabbedPane = new JTabbedPane();

        // Login Panel
        JPanel loginPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JTextField loginUser = new JTextField();
        JPasswordField loginPass = new JPasswordField();
        JButton loginBtn = new JButton("Login");

        loginPanel.add(new JLabel("Username:"));
        loginPanel.add(loginUser);
        loginPanel.add(new JLabel("Password:"));
        loginPanel.add(loginPass);
        loginPanel.add(new JLabel());
        loginPanel.add(loginBtn);

        loginBtn.addActionListener(e -> {
            String user = loginUser.getText();
            String pass = new String(loginPass.getPassword());
            if (userDAO.login(user, pass)) {
                JOptionPane.showMessageDialog(this, "✅ Login Successful!");
                dispose(); // close login window
                // TODO: Open Dashboard here
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid credentials");
            }
        });

        // Signup Panel
        JPanel signupPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        JTextField signupUser = new JTextField();
        JTextField signupEmail = new JTextField();
        JPasswordField signupPass = new JPasswordField();
        JButton signupBtn = new JButton("Sign Up");

        signupPanel.add(new JLabel("Username:"));
        signupPanel.add(signupUser);
        signupPanel.add(new JLabel("Email:"));
        signupPanel.add(signupEmail);
        signupPanel.add(new JLabel("Password:"));
        signupPanel.add(signupPass);
        signupPanel.add(new JLabel());
        signupPanel.add(signupBtn);

        signupBtn.addActionListener(e -> {
            String user = signupUser.getText();
            String email = signupEmail.getText();
            String pass = new String(signupPass.getPassword());
            User newUser = new User(0, user, email, pass);

            if (userDAO.addUser(newUser)) {
                JOptionPane.showMessageDialog(this, "✅ Signup Successful! You can now login.");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Signup Failed! Username/Email may exist.");
            }
        });

        tabbedPane.add("Login", loginPanel);
        tabbedPane.add("Signup", signupPanel);

        add(tabbedPane);
        setVisible(true);
    }
}
