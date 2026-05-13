CREATE DATABASE IF NOT EXISTS galgame_site DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE galgame_site;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY,
    username VARCHAR(32) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(32) NOT NULL,
    avatar VARCHAR(255) NULL,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY,
    name VARCHAR(32) NOT NULL UNIQUE,
    sort INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_categories_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS games (
    id BIGINT PRIMARY KEY,
    title VARCHAR(80) NOT NULL,
    description VARCHAR(500) NOT NULL,
    cover_url VARCHAR(500) NOT NULL,
    download_url VARCHAR(500) NOT NULL,
    download_count BIGINT NOT NULL DEFAULT 0,
    category_id BIGINT NOT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_games_category_status (category_id, status),
    INDEX idx_games_download_count (download_count),
    INDEX idx_games_created_at (created_at),
    CONSTRAINT fk_games_category_id FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO categories (id, name, sort) VALUES
(1900000000000000001, '恋爱纯爱', 10),
(1900000000000000002, '悬疑推理', 20),
(1900000000000000003, '校园日常', 30),
(1900000000000000004, '奇幻冒险', 40)
ON DUPLICATE KEY UPDATE name = VALUES(name), sort = VALUES(sort);

INSERT INTO games (id, title, description, cover_url, download_url, download_count, category_id, status) VALUES
(1900000000000000101, '星雨回廊', '在夏末的海边小镇，与旧日约定再次相遇。', 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=900&q=80', '#', 98231, 1900000000000000001, 1),
(1900000000000000102, '黄昏侦探社', '围绕失踪信件展开的青春悬疑故事。', 'https://images.unsplash.com/photo-1493246507139-91e8fad9978e?auto=format&fit=crop&w=900&q=80', '#', 75642, 1900000000000000002, 1),
(1900000000000000103, '樱色课后', '轻松明亮的校园群像，记录社团与成长。', 'https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=900&q=80', '#', 63890, 1900000000000000003, 1),
(1900000000000000104, '月海旅人', '穿越月海边境的奇幻冒险，寻找失落的歌。', 'https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?auto=format&fit=crop&w=900&q=80', '#', 121204, 1900000000000000004, 1)
ON DUPLICATE KEY UPDATE
title = VALUES(title),
description = VALUES(description),
cover_url = VALUES(cover_url),
download_url = VALUES(download_url),
download_count = VALUES(download_count),
category_id = VALUES(category_id),
status = VALUES(status);

CREATE TABLE IF NOT EXISTS game_details (
    id BIGINT PRIMARY KEY,
    game_id BIGINT NOT NULL UNIQUE,
    story_intro TEXT NOT NULL,
    route_intro TEXT NOT NULL,
    character_intro TEXT NOT NULL,
    system_requirement VARCHAR(500) NOT NULL,
    developer VARCHAR(80) NOT NULL,
    release_date DATE NULL,
    language VARCHAR(80) NOT NULL,
    file_size VARCHAR(40) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_game_details_game_id FOREIGN KEY (game_id) REFERENCES games (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    game_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_favorites_user_game (user_id, game_id),
    INDEX idx_favorites_user (user_id),
    CONSTRAINT fk_favorites_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_favorites_game_id FOREIGN KEY (game_id) REFERENCES games (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS download_records (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    game_id BIGINT NOT NULL,
    ip_address VARCHAR(64) NOT NULL,
    region VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_download_records_user (user_id),
    INDEX idx_download_records_game (game_id),
    CONSTRAINT fk_download_records_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_download_records_game_id FOREIGN KEY (game_id) REFERENCES games (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS comments (
    id BIGINT PRIMARY KEY,
    game_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    parent_id BIGINT NULL,
    content VARCHAR(1000) NOT NULL,
    like_count INT NOT NULL DEFAULT 0,
    ip_address VARCHAR(64) NOT NULL,
    region VARCHAR(64) NOT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_comments_game_parent_time (game_id, parent_id, created_at),
    INDEX idx_comments_parent (parent_id),
    CONSTRAINT fk_comments_game_id FOREIGN KEY (game_id) REFERENCES games (id),
    CONSTRAINT fk_comments_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_comments_parent_id FOREIGN KEY (parent_id) REFERENCES comments (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS comment_likes (
    id BIGINT PRIMARY KEY,
    comment_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_comment_likes_comment_user (comment_id, user_id),
    CONSTRAINT fk_comment_likes_comment_id FOREIGN KEY (comment_id) REFERENCES comments (id),
    CONSTRAINT fk_comment_likes_user_id FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO games (id, title, description, cover_url, download_url, download_count, category_id, status) VALUES
(1900000000000000201, '夏空告白线', '恋爱纯爱路线，围绕青梅竹马、夏日祭和未送出的情书展开。', '', '#', 143210, 1900000000000000001, 1),
(1900000000000000202, '白砂糖恋曲', '轻甜日常向纯爱作品，关键词包含约会、咖啡店、毕业前的约定。', '', '#', 119870, 1900000000000000001, 1),
(1900000000000000203, '雨后与你相遇', '雨季小镇的慢节奏恋爱故事，适合喜欢治愈和双向奔赴的玩家。', '', '#', 98420, 1900000000000000001, 1),
(1900000000000000204, '星灯恋人', '以天文社为舞台的纯爱剧情，描写星空观测和暗恋成长。', '', '#', 87560, 1900000000000000001, 1),
(1900000000000000205, '海风邮差', '海边邮局、旧信件与初恋重逢构成的温柔恋爱故事。', '', '#', 76540, 1900000000000000001, 1),
(1900000000000000206, '薄荷色约定', '校园恋爱作品，关键词包括社团、考试、告白和青春遗憾。', '', '#', 69230, 1900000000000000001, 1),
(1900000000000000207, '樱花树下的名字', '以毕业季为背景的纯爱路线，多个女主分支但主线轻松。', '', '#', 132450, 1900000000000000001, 1),
(1900000000000000208, '午后三点的她', '咖啡馆打工、偶然相遇和慢热恋爱的日常系 galgame。', '', '#', 59120, 1900000000000000001, 1),
(1900000000000000209, '风铃与白衬衫', '清爽校园纯爱，讲述转学生和班长之间的夏日故事。', '', '#', 103880, 1900000000000000001, 1),
(1900000000000000210, '恋色电台', '广播社主题恋爱故事，通过深夜节目连接不同角色的心事。', '', '#', 84810, 1900000000000000001, 1),
(1900000000000000211, '晚霞便利店', '便利店夜班、邻家少女和小镇传闻交织的轻恋爱剧情。', '', '#', 72490, 1900000000000000001, 1),
(1900000000000000212, '透明伞下', '雨天、借伞和错过多年的告白组成的短篇纯爱作品。', '', '#', 55670, 1900000000000000001, 1),
(1900000000000000213, '青空婚礼预演', '以校园文化祭婚礼企划为核心的喜剧纯爱路线。', '', '#', 91340, 1900000000000000001, 1),
(1900000000000000214, '第七封遗书', '悬疑推理向作品，玩家需要解开七封遗书背后的真实动机。', '', '#', 158900, 1900000000000000002, 1),
(1900000000000000215, '雾港零点钟', '海港城市连续失踪案，包含推理、证词矛盾和多结局真相。', '', '#', 147620, 1900000000000000002, 1),
(1900000000000000216, '镜中审判', '围绕旧校舍镜子传闻展开的心理悬疑和密室推理。', '', '#', 135760, 1900000000000000002, 1),
(1900000000000000217, '黑猫档案室', '侦探社档案、匿名委托和校园怪谈结合的悬疑 galgame。', '', '#', 102340, 1900000000000000002, 1),
(1900000000000000218, '无人车站的来信', '废弃车站收到不存在之人的来信，主打线索收集和反转。', '', '#', 93620, 1900000000000000002, 1),
(1900000000000000219, '雨夜证言', '雨夜凶案中每个人的证言都不完整，需要玩家还原时间线。', '', '#', 124880, 1900000000000000002, 1),
(1900000000000000220, '钟楼密室', '古老钟楼发生密室事件，关键词包括机关、暗号和双重身份。', '', '#', 111230, 1900000000000000002, 1),
(1900000000000000221, '灰色放映室', '电影社遗失胶片引出十年前的事故真相。', '', '#', 77440, 1900000000000000002, 1),
(1900000000000000222, '沉默的班会', '全班共同隐瞒的秘密被一封匿名邮件揭开。', '', '#', 88910, 1900000000000000002, 1),
(1900000000000000223, '旧馆回声', '旧图书馆夜晚传来的声音，连接失踪学生和禁书记录。', '', '#', 96700, 1900000000000000002, 1),
(1900000000000000224, '红线嫌疑人', '恋爱表象下的推理故事，所有约会路线都隐藏关键证据。', '', '#', 118450, 1900000000000000002, 1),
(1900000000000000225, '月台十三号', '末班车、错位记忆和多视角叙事组成的悬疑作品。', '', '#', 82460, 1900000000000000002, 1),
(1900000000000000226, '蓝色课桌', '校园日常作品，描写班级活动、午休聊天和普通却珍贵的青春。', '', '#', 101120, 1900000000000000003, 1),
(1900000000000000227, '轻音社未完成', '轻音社成员为了最后一次舞台演出努力排练的日常群像。', '', '#', 93440, 1900000000000000003, 1),
(1900000000000000228, '今天也要值日', '围绕值日、补习和同桌互动展开的轻喜剧校园 galgame。', '', '#', 68120, 1900000000000000003, 1),
(1900000000000000229, '三年二班日志', '用班级日志串联多个角色日常，剧情轻松温暖。', '', '#', 77510, 1900000000000000003, 1),
(1900000000000000230, '放学后的天台', '校园天台、社团会议和青春烦恼构成的日常向故事。', '', '#', 117800, 1900000000000000003, 1),
(1900000000000000231, '文化祭倒计时', '全班筹备文化祭的热闹剧情，包含料理、舞台和鬼屋企划。', '', '#', 129330, 1900000000000000003, 1),
(1900000000000000232, '隔壁座位的笔记', '从借笔记开始的校园日常，偏轻松互动和角色陪伴。', '', '#', 54680, 1900000000000000003, 1),
(1900000000000000233, '午休广播站', '广播站主题校园故事，每天午休都有新的小事件。', '', '#', 74320, 1900000000000000003, 1),
(1900000000000000234, '社团招新日', '多个社团路线和校园喜剧事件组成的轻量 galgame。', '', '#', 61890, 1900000000000000003, 1),
(1900000000000000235, '操场边的汽水', '运动会、社团训练和青涩友情构成的校园日常作品。', '', '#', 70450, 1900000000000000003, 1),
(1900000000000000236, '毕业前的黑板', '围绕毕业留言、班级照片和最后一课展开的青春故事。', '', '#', 99990, 1900000000000000003, 1),
(1900000000000000237, '猫与图书委员', '图书馆、流浪猫和借书卡引发的温柔校园日常。', '', '#', 58310, 1900000000000000003, 1),
(1900000000000000238, '银月边境', '奇幻冒险作品，玩家将穿越边境寻找失落王国的月之遗物。', '', '#', 166420, 1900000000000000004, 1),
(1900000000000000239, '龙眠之森', '森林、龙族契约和古代魔法构成的冒险长篇。', '', '#', 152880, 1900000000000000004, 1),
(1900000000000000240, '魔女的航海图', '跟随魔女船长航行浮空海，寻找被封印的星图。', '', '#', 138760, 1900000000000000004, 1),
(1900000000000000241, '星门巡礼', '围绕星门遗迹展开的奇幻旅程，包含队伍养成和多结局。', '', '#', 126340, 1900000000000000004, 1),
(1900000000000000242, '苍翼旅团', '冒险旅团、空岛城市和失落机械文明交织的幻想剧情。', '', '#', 115670, 1900000000000000004, 1),
(1900000000000000243, '琥珀王冠', '寻找王冠碎片的奇幻冒险，关键词包括骑士、预言和背叛。', '', '#', 108220, 1900000000000000004, 1),
(1900000000000000244, '迷宫里的歌姬', '地下迷宫与神秘歌姬的故事，剧情偏冒险和解谜。', '', '#', 96430, 1900000000000000004, 1),
(1900000000000000245, '风之大陆纪行', '开放旅途感的奇幻 galgame，主角记录大陆各地见闻。', '', '#', 87450, 1900000000000000004, 1),
(1900000000000000246, '夜鸦与圣剑', '圣剑传说、夜鸦佣兵团和王都阴谋组成的冒险故事。', '', '#', 133580, 1900000000000000004, 1),
(1900000000000000247, '水晶塔远征', '远征队攀登水晶塔，逐层揭开世界崩坏原因。', '', '#', 121760, 1900000000000000004, 1),
(1900000000000000248, '精灵邮路', '帮助精灵信使穿越危险区域，主打轻奇幻和旅途羁绊。', '', '#', 79640, 1900000000000000004, 1),
(1900000000000000249, '暮色炼金铺', '炼金术、委托任务和小镇冒险结合的温暖奇幻作品。', '', '#', 91120, 1900000000000000004, 1),
(1900000000000000250, '终焉花园', '末世花园、古代神话和少女骑士组成的幻想冒险终章。', '', '#', 145900, 1900000000000000004, 1)
ON DUPLICATE KEY UPDATE
title = VALUES(title),
description = VALUES(description),
cover_url = VALUES(cover_url),
download_url = VALUES(download_url),
download_count = VALUES(download_count),
category_id = VALUES(category_id),
status = VALUES(status);
