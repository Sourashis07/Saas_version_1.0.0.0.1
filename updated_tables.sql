-- Drop and recreate assignments table without foreign key constraint on assigned_to
DROP TABLE IF EXISTS assignments;
CREATE TABLE assignments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    team_id INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    assigned_by INT NOT NULL,
    assigned_to INT DEFAULT 0, -- 0 means everyone, no foreign key constraint
    repo_id INT DEFAULT NULL,
    folder_path VARCHAR(500) DEFAULT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP NULL,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_by) REFERENCES users(id) ON DELETE CASCADE
);

-- Add unique team code to teams table
ALTER TABLE teams ADD COLUMN team_code VARCHAR(10) UNIQUE;

-- Add role to team_members table
ALTER TABLE team_members ADD COLUMN role VARCHAR(20) DEFAULT 'MEMBER';

-- Create repositories table
CREATE TABLE IF NOT EXISTS repositories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    team_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
);

-- Update code_files table for repository structure
DROP TABLE IF EXISTS code_files;
CREATE TABLE code_files (
    id INT AUTO_INCREMENT PRIMARY KEY,
    repo_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_extension VARCHAR(20),
    content LONGTEXT NOT NULL,
    comment TEXT,
    uploaded_by INT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (repo_id) REFERENCES repositories(id) ON DELETE CASCADE,
    FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE CASCADE
);

-- Create announcements table
CREATE TABLE IF NOT EXISTS announcements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    team_id INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    posted_by INT NOT NULL,
    posted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    FOREIGN KEY (posted_by) REFERENCES users(id) ON DELETE CASCADE
);

-- Update teams with unique codes for existing teams
UPDATE teams SET team_code = CONCAT('T', LPAD(id, 6, '0')) WHERE team_code IS NULL;