USE bank_exam;

-- Passwords are BCrypt hashes of 'Password123'
INSERT INTO `user` (`user_name`, `phone`, `email`, `password`, `biography`) VALUES
('Alice Wang', '0912345678', 'alice@example.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
 'Hello, I am Alice!'),
('Bob Chen',   '0923456789', 'bob@example.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
 'Hi there, Bob here!');

INSERT INTO `post` (`user_id`, `content`, `created_at`) VALUES
(1, 'Hello World! This is my first post.', NOW()),
(2, 'Spring Boot is awesome!',             NOW());

INSERT INTO `comment` (`user_id`, `post_id`, `content`, `created_at`) VALUES
(2, 1, 'Welcome Alice!', NOW()),
(1, 2, 'Totally agree!', NOW());
