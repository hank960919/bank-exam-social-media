USE bank_exam;

DELIMITER $$

-- =============================================
-- User Procedures
-- =============================================

DROP PROCEDURE IF EXISTS sp_check_phone_exists$$
CREATE PROCEDURE sp_check_phone_exists(IN p_phone VARCHAR(20))
BEGIN
    SELECT COUNT(*) AS cnt FROM `user` WHERE `phone` = p_phone;
END$$

DROP PROCEDURE IF EXISTS sp_register_user$$
CREATE PROCEDURE sp_register_user(
    IN p_user_name  VARCHAR(45),
    IN p_phone      VARCHAR(20),
    IN p_email      VARCHAR(100),
    IN p_password   VARCHAR(255),
    IN p_biography  TEXT
)
BEGIN
    INSERT INTO `user` (`user_name`, `phone`, `email`, `password`, `biography`)
    VALUES (p_user_name, p_phone, p_email, p_password, p_biography);
    SELECT LAST_INSERT_ID() AS id;
END$$

DROP PROCEDURE IF EXISTS sp_find_user_by_phone$$
CREATE PROCEDURE sp_find_user_by_phone(IN p_phone VARCHAR(20))
BEGIN
    SELECT `id`, `user_name`, `phone`, `email`, `password`, `biography`
    FROM `user` WHERE `phone` = p_phone LIMIT 1;
END$$

-- =============================================
-- Post Procedures
-- =============================================

DROP PROCEDURE IF EXISTS sp_create_post$$
CREATE PROCEDURE sp_create_post(
    IN p_user_id INT,
    IN p_content VARCHAR(500),
    IN p_image   MEDIUMTEXT
)
BEGIN
    INSERT INTO `post` (`user_id`, `content`, `image`, `created_at`)
    VALUES (p_user_id, p_content, p_image, NOW());
    SELECT LAST_INSERT_ID() AS id;
END$$

DROP PROCEDURE IF EXISTS sp_get_all_posts$$
CREATE PROCEDURE sp_get_all_posts()
BEGIN
    SELECT p.`id`,
           p.`user_id`,
           u.`user_name`,
           p.`content`,
           p.`image`,
           p.`created_at`,
           (SELECT COUNT(*) FROM `comment` c WHERE c.`post_id` = p.`id`) AS comment_count
    FROM `post` p
    JOIN `user` u ON p.`user_id` = u.`id`
    ORDER BY p.`created_at` DESC;
END$$

DROP PROCEDURE IF EXISTS sp_get_post_by_id$$
CREATE PROCEDURE sp_get_post_by_id(IN p_post_id INT)
BEGIN
    SELECT p.`id`, p.`user_id`, u.`user_name`, p.`content`, p.`image`, p.`created_at`
    FROM `post` p
    JOIN `user` u ON p.`user_id` = u.`id`
    WHERE p.`id` = p_post_id;
END$$

DROP PROCEDURE IF EXISTS sp_update_post$$
CREATE PROCEDURE sp_update_post(
    IN p_post_id INT,
    IN p_user_id INT,
    IN p_content VARCHAR(500)
)
BEGIN
    UPDATE `post`
    SET `content` = p_content
    WHERE `id` = p_post_id AND `user_id` = p_user_id;
    SELECT ROW_COUNT() AS affected;
END$$

DROP PROCEDURE IF EXISTS sp_delete_post$$
CREATE PROCEDURE sp_delete_post(
    IN p_post_id INT,
    IN p_user_id INT
)
BEGIN
    -- 同時異動 comment 與 post 兩張表，由 @Transactional 確保原子性
    DELETE FROM `comment` WHERE `post_id` = p_post_id;
    DELETE FROM `post`    WHERE `id` = p_post_id AND `user_id` = p_user_id;
    SELECT ROW_COUNT() AS affected;
END$$

-- =============================================
-- Comment Procedures
-- =============================================

DROP PROCEDURE IF EXISTS sp_add_comment$$
CREATE PROCEDURE sp_add_comment(
    IN p_user_id INT,
    IN p_post_id INT,
    IN p_content VARCHAR(500)
)
BEGIN
    DECLARE v_post_count INT DEFAULT 0;
    SELECT COUNT(*) INTO v_post_count FROM `post` WHERE `id` = p_post_id;
    IF v_post_count = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Post not found';
    END IF;
    INSERT INTO `comment` (`user_id`, `post_id`, `content`, `created_at`)
    VALUES (p_user_id, p_post_id, p_content, NOW());
    SELECT LAST_INSERT_ID() AS id;
END$$

DROP PROCEDURE IF EXISTS sp_get_comments_by_post$$
CREATE PROCEDURE sp_get_comments_by_post(IN p_post_id INT)
BEGIN
    SELECT c.`id`, c.`user_id`, u.`user_name`, c.`post_id`, c.`content`, c.`created_at`
    FROM `comment` c
    JOIN `user` u ON c.`user_id` = u.`id`
    WHERE c.`post_id` = p_post_id
    ORDER BY c.`created_at` ASC;
END$$

DELIMITER ;
