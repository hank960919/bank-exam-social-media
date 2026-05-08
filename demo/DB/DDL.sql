CREATE DATABASE IF NOT EXISTS bank_exam
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bank_exam;

-- =============================================
-- User 使用者
-- =============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id`          INT          NOT NULL AUTO_INCREMENT,
    `user_name`   VARCHAR(45)  NOT NULL,
    `email`       VARCHAR(100),
    `password`    VARCHAR(255) NOT NULL COMMENT 'BCrypt hashed (salt embedded in hash)',
    `phone`       VARCHAR(20)  NOT NULL UNIQUE     COMMENT 'Used for login',
    `biography`   TEXT,
    `cover_image` MEDIUMBLOB,
    `created_at`  DATETIME     DEFAULT NOW(),
    PRIMARY KEY (`id`)
);

-- =============================================
-- Post 發文
-- =============================================
CREATE TABLE IF NOT EXISTS `post` (
    `id`         INT          NOT NULL AUTO_INCREMENT,
    `user_id`    INT          NOT NULL,
    `content`    VARCHAR(500) NOT NULL,
    `image`      MEDIUMBLOB,
    `created_at` DATETIME     DEFAULT NOW(),
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_post_user`
        FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
);

-- =============================================
-- Comment 留言
-- =============================================
CREATE TABLE IF NOT EXISTS `comment` (
    `id`         INT          NOT NULL AUTO_INCREMENT,
    `user_id`    INT          NOT NULL,
    `post_id`    INT          NOT NULL,
    `content`    VARCHAR(500) NOT NULL,
    `created_at` DATETIME     DEFAULT NOW(),
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_comment_user`
        FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_post`
        FOREIGN KEY (`post_id`) REFERENCES `post`(`id`) ON DELETE CASCADE
);

-- =============================================
-- 現有資料表升級
-- =============================================
-- password 擴充為 255（BCrypt 需要）
ALTER TABLE `user` MODIFY COLUMN `password` VARCHAR(255) NOT NULL;

-- 確認 post / comment 的時間欄位已為 created_at DATETIME（Workbench 建立時已正確）
