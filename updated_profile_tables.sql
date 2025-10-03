-- Drop existing user_profiles table and create new structure
DROP TABLE IF EXISTS user_profiles;

-- Basic profile info
CREATE TABLE user_profiles (
    user_id INT PRIMARY KEY,
    name VARCHAR(100),
    intro VARCHAR(255),
    location VARCHAR(100),
    about TEXT,
    skills TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Work experience
CREATE TABLE work_experience (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    company VARCHAR(100),
    work_type VARCHAR(50),
    role VARCHAR(100),
    duration VARCHAR(50),
    description TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Education
CREATE TABLE education (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    level VARCHAR(20), -- '10th', '12th', 'degree'
    school_name VARCHAR(100),
    percentage DECIMAL(5,2),
    location VARCHAR(100),
    year_completed INT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);