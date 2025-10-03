-- Work Assignments Table
CREATE TABLE work_assignments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    team_id INT NOT NULL,
    assigned_by INT NOT NULL,
    assigned_to INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATE,
    repository_id INT,
    folder_path VARCHAR(500),
    status ENUM('ASSIGNED', 'SUBMITTED', 'ACCEPTED', 'REJECTED') DEFAULT 'ASSIGNED',
    submission_changes TEXT,
    submission_comments TEXT,
    submission_path VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_by) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_to) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (repository_id) REFERENCES repositories(id) ON DELETE CASCADE
);

-- Folder Access Table
CREATE TABLE folder_access (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    repository_id INT NOT NULL,
    folder_path VARCHAR(500) NOT NULL,
    access_level ENUM('FULL', 'FOLDER_ONLY') DEFAULT 'FOLDER_ONLY',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (repository_id) REFERENCES repositories(id) ON DELETE CASCADE,
    UNIQUE KEY unique_access (user_id, repository_id, folder_path)
);