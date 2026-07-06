-- ================================================
-- MentorBridge Phase 2: Mentor Level System
-- Database Migration Script
-- ================================================

-- 1. Add mentor level fields to users table
ALTER TABLE users 
ADD COLUMN mentor_points INT DEFAULT 0 AFTER reputation_points,
ADD COLUMN mentor_level INT DEFAULT 1 AFTER mentor_points,
ADD COLUMN last_active_date DATETIME AFTER mentor_level;

-- 2. Update existing SENIOR_STUDENT and ALUMNI users to have mentor level 1
UPDATE users 
SET mentor_points = 0, mentor_level = 1 
WHERE user_role IN ('SENIOR_STUDENT', 'ALUMNI');

-- 3. Create mentor_levels table
CREATE TABLE IF NOT EXISTS mentor_levels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    level_number INT NOT NULL UNIQUE,
    min_points INT NOT NULL,
    max_points INT NOT NULL,
    level_name VARCHAR(255) NOT NULL,
    description TEXT,
    unlocked_features TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_level_number (level_number),
    INDEX idx_points_range (min_points, max_points)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Create mentor_activities table
CREATE TABLE IF NOT EXISTS mentor_activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mentor_id BIGINT NOT NULL,
    activity_type ENUM('QUERY_ANSWERED', 'RESPONSE_LIKED', 'BEST_ANSWER', 'RESUME_REVIEWED', 'HELPFUL_FEEDBACK', 'DAILY_ACTIVE_BONUS') NOT NULL,
    points_earned INT NOT NULL,
    activity_date DATE NOT NULL,
    related_entity_id BIGINT,
    description VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (mentor_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_mentor_id (mentor_id),
    INDEX idx_activity_date (activity_date),
    INDEX idx_activity_type (activity_type),
    INDEX idx_related_entity (related_entity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Add comment explaining reputation_points deprecation
ALTER TABLE users MODIFY COLUMN reputation_points INT DEFAULT 0 COMMENT 'DEPRECATED - Use mentor_points instead';

-- ================================================
-- Verification Queries
-- ================================================

-- Check users table structure
DESCRIBE users;

-- Check mentor_levels table
DESCRIBE mentor_levels;

-- Check mentor_activities table
DESCRIBE mentor_activities;

-- Verify mentor level values for mentors
SELECT 
    id, 
    username, 
    user_role, 
    reputation_points AS old_reputation, 
    mentor_points, 
    mentor_level 
FROM users 
WHERE user_role IN ('SENIOR_STUDENT', 'ALUMNI')
LIMIT 10;

-- ================================================
-- Rollback Script (if needed)
-- ================================================

-- To rollback this migration, run:
-- DROP TABLE IF EXISTS mentor_activities;
-- DROP TABLE IF EXISTS mentor_levels;
-- ALTER TABLE users DROP COLUMN mentor_points;
-- ALTER TABLE users DROP COLUMN mentor_level;
-- ALTER TABLE users DROP COLUMN last_active_date;
