-- 股票投资平台数据库初始化脚本
-- 创建时间: 2026-03-22

-- 创建数据库用户（如果不存在）
CREATE USER IF NOT EXISTS 'stock_user'@'%' IDENTIFIED BY 'stock_password';
GRANT ALL PRIVILEGES ON stock_dev_db.* TO 'stock_user'@'%';
GRANT ALL PRIVILEGES ON stock_dev_db.* TO 'root'@'%';
FLUSH PRIVILEGES;

-- 设置字符集
ALTER DATABASE stock_dev_db CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- 创建测试数据表（如果不存在）
USE stock_dev_db;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    phone VARCHAR(20),
    avatar_url VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    is_verified BOOLEAN DEFAULT FALSE,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建股票表
CREATE TABLE IF NOT EXISTS stocks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    market VARCHAR(10),
    industry VARCHAR(50),
    total_shares DECIMAL(20,0),
    float_shares DECIMAL(20,0),
    total_market_cap DECIMAL(20,2),
    float_market_cap DECIMAL(20,2),
    pe_ratio DECIMAL(10,2),
    pb_ratio DECIMAL(10,2),
    dividend_yield DECIMAL(10,4),
    eps DECIMAL(10,2),
    bps DECIMAL(10,2),
    roe DECIMAL(10,2),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_symbol (symbol),
    INDEX idx_market (market),
    INDEX idx_industry (industry)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建股票行情表
CREATE TABLE IF NOT EXISTS stock_quotes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_id BIGINT NOT NULL,
    trade_date DATE NOT NULL,
    open_price DECIMAL(10,2),
    close_price DECIMAL(10,2),
    high_price DECIMAL(10,2),
    low_price DECIMAL(10,2),
    pre_close DECIMAL(10,2),
    change DECIMAL(10,2),
    change_percent DECIMAL(10,4),
    volume DECIMAL(20,0),
    amount DECIMAL(20,2),
    turnover_rate DECIMAL(10,4),
    amplitude DECIMAL(10,4),
    pe_ratio DECIMAL(10,2),
    pb_ratio DECIMAL(10,2),
    ps_ratio DECIMAL(10,2),
    pcf_ratio DECIMAL(10,2),
    market_cap DECIMAL(20,2),
    float_market_cap DECIMAL(20,2),
    total_shares DECIMAL(20,0),
    float_shares DECIMAL(20,0),
    eps DECIMAL(10,2),
    bps DECIMAL(10,2),
    dividend DECIMAL(10,4),
    dividend_yield DECIMAL(10,4),
    roe DECIMAL(10,2),
    roa DECIMAL(10,2),
    gross_margin DECIMAL(10,2),
    net_margin DECIMAL(10,2),
    debt_ratio DECIMAL(10,2),
    current_ratio DECIMAL(10,2),
    quick_ratio DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE,
    UNIQUE KEY uk_stock_date (stock_id, trade_date),
    INDEX idx_trade_date (trade_date),
    INDEX idx_stock_id (stock_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建自选股表
CREATE TABLE IF NOT EXISTS watchlists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    is_default BOOLEAN DEFAULT FALSE,
    is_public BOOLEAN DEFAULT FALSE,
    total_value DECIMAL(20,2) DEFAULT 0,
    total_change DECIMAL(10,2) DEFAULT 0,
    total_change_percent DECIMAL(10,4) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建自选股-股票关联表
CREATE TABLE IF NOT EXISTS watchlist_stocks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    watchlist_id BIGINT NOT NULL,
    stock_id BIGINT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    target_price DECIMAL(10,2),
    stop_loss_price DECIMAL(10,2),
    alert_price DECIMAL(10,2),
    is_notification_enabled BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (watchlist_id) REFERENCES watchlists(id) ON DELETE CASCADE,
    FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE,
    UNIQUE KEY uk_watchlist_stock (watchlist_id, stock_id),
    INDEX idx_watchlist_id (watchlist_id),
    INDEX idx_stock_id (stock_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入测试用户数据
INSERT IGNORE INTO users (username, email, password_hash, full_name, phone, is_verified) VALUES
('testuser', 'test@example.com', '$2a$10$YourHashedPasswordHere', '测试用户', '13800138000', TRUE),
('admin', 'admin@stock.com', '$2a$10$YourHashedPasswordHere', '管理员', '13900139000', TRUE);

-- 插入测试股票数据
INSERT IGNORE INTO stocks (symbol, name, market, industry) VALUES
('000001.SH', '上证指数', 'SH', '指数'),
('399001.SZ', '深证成指', 'SZ', '指数'),
('000300.SH', '沪深300', 'SH', '指数'),
('000688.SH', '科创50', 'SH', '指数'),
('000016.SH', '上证50', 'SH', '指数');

-- 插入测试行情数据
INSERT IGNORE INTO stock_quotes (stock_id, trade_date, open_price, close_price, high_price, low_price, volume, amount) 
SELECT 
    s.id, 
    CURDATE(),
    3200.15, 
    3215.25, 
    3220.50, 
    3195.80, 
    35000000000, 
    450000000000
FROM stocks s WHERE s.symbol = '000001.SH';

-- 创建测试自选股
INSERT IGNORE INTO watchlists (user_id, name, description, is_default) 
SELECT 
    u.id, 
    '我的自选股', 
    '默认自选股列表', 
    TRUE 
FROM users u WHERE u.username = 'testuser';

-- 插入自选股股票
INSERT IGNORE INTO watchlist_stocks (watchlist_id, stock_id, notes)
SELECT 
    w.id,
    s.id,
    '关注指数表现'
FROM watchlists w 
JOIN users u ON w.user_id = u.id 
JOIN stocks s ON s.symbol IN ('000001.SH', '399001.SZ', '000300.SH')
WHERE u.username = 'testuser';

-- 显示创建的表信息
SHOW TABLES;

-- 显示各表记录数
SELECT 
    'users' as table_name, 
    COUNT(*) as record_count 
FROM users
UNION ALL
SELECT 
    'stocks', 
    COUNT(*) 
FROM stocks
UNION ALL
SELECT 
    'stock_quotes', 
    COUNT(*) 
FROM stock_quotes
UNION ALL
SELECT 
    'watchlists', 
    COUNT(*) 
FROM watchlists
UNION ALL
SELECT 
    'watchlist_stocks', 
    COUNT(*) 
FROM watchlist_stocks;