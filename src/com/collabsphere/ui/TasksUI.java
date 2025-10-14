package com.collabsphere.ui;

import com.collabsphere.dao.*;
import com.collabsphere.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.ArrayList;

public class TasksUI extends JPanel {
    private String currentUser;
    private int currentUserId;
    private TaskDAO taskDAO = new TaskDAO();
    private WorkAssignmentDAO workAssignmentDAO = new WorkAssignmentDAO();
    private TeamDAO teamDAO = new TeamDAO();
    private JPanel taskDetailsPanel;

    public TasksUI(String username, int userId) {
        this.currentUser = username;
        this.currentUserId = userId;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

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
        
        add(title, BorderLayout.NORTH);
        add(mainContent, BorderLayout.CENTER);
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
                    refreshTasks();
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
                    refreshTasks();
                }
            });
            rightPanel.add(completeBtn);
        }
        
        item.add(leftPanel, BorderLayout.CENTER);
        item.add(rightPanel, BorderLayout.EAST);
        return item;
    }
    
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
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Personal Task", true);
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
                    refreshTasks();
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
    
    private void resetTabButtons(JButton... buttons) {
        for (JButton button : buttons) {
            button.setBackground(Color.WHITE);
            button.setForeground(Color.BLACK);
        }
    }
    
    public void refreshTasks() {
        removeAll();
        initializeUI();
        revalidate();
        repaint();
    }
}