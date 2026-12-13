CREATE DATABASE IF NOT EXISTS case_db;
CREATE DATABASE IF NOT EXISTS analytics_db;
GRANT ALL PRIVILEGES ON case_db.* TO 'flowdesk'@'%';
GRANT ALL PRIVILEGES ON analytics_db.* TO 'flowdesk'@'%';