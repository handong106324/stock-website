# MySQL数据库安装与配置指南

## 📋 概述

本指南介绍如何在开发和生产环境中配置MySQL数据库用于股票投资平台。

## 🚀 快速开始

### 1. 安装MySQL 8.0

#### Ubuntu/Debian
```bash
# 更新包列表
sudo apt update

# 安装MySQL服务器
sudo apt install mysql-server

# 启动MySQL服务
sudo systemctl start mysql
sudo systemctl enable mysql

# 运行安全配置
sudo mysql_secure_installation
```

#### CentOS/RHEL
```bash
# 添加MySQL仓库
sudo rpm -Uvh https://dev.mysql.com/get/mysql80-community-release-el7-3.noarch.rpm

# 安装MySQL服务器
sudo yum install mysql-community-server

# 启动MySQL服务
sudo systemctl start mysqld
sudo systemctl enable mysqld

# 获取临时密码
sudo grep 'temporary password' /var/log/mysqld.log

# 运行安全配置
sudo mysql_secure_installation
```

#### macOS (使用Homebrew)
```bash
# 安装MySQL
brew install mysql

# 启动MySQL服务
brew services start mysql

# 设置root密码
mysql_secure_installation
```

### 2. 配置MySQL

#### 登录MySQL
```bash
mysql -u root -p
```

#### 创建数据库和用户
```sql
-- 创建开发数据库
CREATE DATABASE IF NOT EXISTS stock_dev_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 创建生产数据库
CREATE DATABASE IF NOT EXISTS stock_prod_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 创建数据库用户
CREATE USER 'stock_user'@'localhost' IDENTIFIED BY 'stock_password';
CREATE USER 'stock_user'@'%' IDENTIFIED BY 'stock_password';

-- 授予权限
GRANT ALL PRIVILEGES ON stock_dev_db.* TO 'stock_user'@'localhost';
GRANT ALL PRIVILEGES ON stock_dev_db.* TO 'stock_user'@'%';
GRANT ALL PRIVILEGES ON stock_prod_db.* TO 'stock_user'@'localhost';
GRANT ALL PRIVILEGES ON stock_prod_db.* TO 'stock_user'@'%';

-- 刷新权限
FLUSH PRIVILEGES;

-- 查看用户权限
SHOW GRANTS FOR 'stock_user'@'localhost';
```

#### 配置MySQL参数
编辑MySQL配置文件 `/etc/mysql/my.cnf` 或 `/etc/my.cnf`：

```ini
[mysqld]
# 字符集配置
character-set-server = utf8mb4
collation-server = utf8mb4_unicode_ci

# 连接配置
max_connections = 1000
max_connect_errors = 100000
wait_timeout = 28800
interactive_timeout = 28800

# 缓冲区配置
key_buffer_size = 256M
max_allowed_packet = 64M
thread_stack = 256K
thread_cache_size = 8

# InnoDB配置
innodb_buffer_pool_size = 1G
innodb_log_file_size = 256M
innodb_log_buffer_size = 8M
innodb_flush_log_at_trx_commit = 2
innodb_lock_wait_timeout = 50
innodb_file_per_table = 1

# 查询缓存（MySQL 8.0已移除，使用性能模式）
query_cache_type = 0
query_cache_size = 0

# 日志配置
log_error = /var/log/mysql/error.log
slow_query_log = 1
slow_query_log_file = /var/log/mysql/slow.log
long_query_time = 2
log_queries_not_using_indexes = 1

# 二进制日志（用于复制和恢复）
server_id = 1
log_bin = /var/log/mysql/mysql-bin.log
expire_logs_days = 14
max_binlog_size = 100M
binlog_format = row

[client]
default-character-set = utf8mb4

[mysql]
default-character-set = utf8mb4
```

#### 重启MySQL服务
```bash
sudo systemctl restart mysql
# 或
sudo systemctl restart mysqld
```

### 3. 测试连接

#### 使用命令行测试
```bash
# 测试本地连接
mysql -u stock_user -p -e "SHOW DATABASES;"

# 测试远程连接（如果需要）
mysql -h localhost -u stock_user -p -e "SELECT VERSION();"
```

#### 使用Spring Boot测试
创建测试配置文件 `src/test/resources/application-test.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/stock_dev_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: stock_user
    password: stock_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

## 🐳 Docker部署

### 1. 使用Docker Compose
项目已提供完整的Docker Compose配置：

```bash
# 进入项目目录
cd stock-website/docker

# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f mysql

# 停止服务
docker-compose down
```

### 2. 单独启动MySQL容器
```bash
# 启动MySQL容器
docker run -d \
  --name stock-mysql \
  -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=root123 \
  -e MYSQL_DATABASE=stock_dev_db \
  -e MYSQL_USER=stock_user \
  -e MYSQL_PASSWORD=stock_password \
  -v mysql_data:/var/lib/mysql \
  mysql:8.0 \
  --character-set-server=utf8mb4 \
  --collation-server=utf8mb4_unicode_ci

# 进入容器
docker exec -it stock-mysql mysql -u root -p
```

## 🔧 开发环境配置

### 1. 环境变量配置
创建 `.env` 文件：
```bash
# 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_NAME=stock_dev_db
DB_USERNAME=stock_user
DB_PASSWORD=stock_password

# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT配置
JWT_SECRET=your-jwt-secret-key-change-in-production

# Tushare配置
TUSHARE_TOKEN=your_tushare_token_here
```

### 2. Spring Boot配置
配置文件位于 `backend/src/main/resources/`：
- `application.yml` - 主配置文件
- `application-dev.yml` - 开发环境配置
- `application-prod.yml` - 生产环境配置

### 3. 初始化数据库
```bash
# 进入MySQL
mysql -u stock_user -p stock_dev_db

# 执行初始化脚本
source docker/mysql-init/01-init.sql

# 或使用Docker Compose自动初始化
docker-compose up -d mysql
```

## 📊 数据库管理工具

### 1. phpMyAdmin (Docker)
```bash
# 使用项目提供的Docker Compose
docker-compose up -d phpmyadmin

# 访问地址: http://localhost:8081
# 用户名: root
# 密码: root123
```

### 2. MySQL Workbench
- 下载地址: https://dev.mysql.com/downloads/workbench/
- 连接配置:
  - Host: localhost
  - Port: 3306
  - Username: stock_user
  - Password: stock_password

### 3. 命令行工具
```bash
# 备份数据库
mysqldump -u stock_user -p stock_dev_db > backup_$(date +%Y%m%d).sql

# 恢复数据库
mysql -u stock_user -p stock_dev_db < backup_file.sql

# 导出表结构
mysqldump -u stock_user -p --no-data stock_dev_db > schema.sql

# 导出数据
mysqldump -u stock_user -p --no-create-info stock_dev_db > data.sql
```

## 🚨 故障排除

### 常见问题1: 连接被拒绝
```bash
# 检查MySQL服务状态
sudo systemctl status mysql

# 检查端口监听
netstat -tlnp | grep 3306

# 检查防火墙
sudo ufw status
sudo ufw allow 3306

# 检查用户权限
mysql -u root -p -e "SELECT host, user FROM mysql.user;"
```

### 常见问题2: 字符集问题
```sql
-- 检查数据库字符集
SHOW VARIABLES LIKE 'character_set%';
SHOW VARIABLES LIKE 'collation%';

-- 修改数据库字符集
ALTER DATABASE stock_dev_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 修改表字符集
ALTER TABLE users CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 常见问题3: 性能问题
```sql
-- 查看慢查询
SHOW VARIABLES LIKE 'slow_query_log%';
SELECT * FROM mysql.slow_log ORDER BY start_time DESC LIMIT 10;

-- 查看连接数
SHOW STATUS LIKE 'Threads_connected';
SHOW PROCESSLIST;

-- 查看表状态
SHOW TABLE STATUS FROM stock_dev_db;
```

### 常见问题4: 权限问题
```sql
-- 查看用户权限
SHOW GRANTS FOR 'stock_user'@'localhost';

-- 授予权限
GRANT ALL PRIVILEGES ON stock_dev_db.* TO 'stock_user'@'localhost';
FLUSH PRIVILEGES;

-- 创建用户（如果不存在）
CREATE USER 'stock_user'@'localhost' IDENTIFIED BY 'stock_password';
```

## 🔐 安全建议

### 1. 生产环境安全配置
```sql
-- 移除匿名用户
DELETE FROM mysql.user WHERE User='';

-- 移除测试数据库
DROP DATABASE IF EXISTS test;
DELETE FROM mysql.db WHERE Db='test' OR Db='test\\_%';

-- 限制root用户远程访问
DELETE FROM mysql.user WHERE User='root' AND Host NOT IN ('localhost', '127.0.0.1', '::1');

-- 使用强密码
ALTER USER 'stock_user'@'%' IDENTIFIED BY 'StrongPassword123!@#';

-- 定期更改密码
ALTER USER 'stock_user'@'%' IDENTIFIED BY 'NewStrongPassword456!@#';
```

### 2. 备份策略
```bash
#!/bin/bash
# 每日备份脚本
BACKUP_DIR="/backup/mysql"
DATE=$(date +%Y%m%d_%H%M%S)
DB_NAME="stock_prod_db"

# 创建备份目录
mkdir -p $BACKUP_DIR

# 备份数据库
mysqldump -u backup_user -p'backup_password' --single-transaction --routines --triggers $DB_NAME | gzip > $BACKUP_DIR/${DB_NAME}_${DATE}.sql.gz

# 保留最近7天备份
find $BACKUP_DIR -name "*.sql.gz" -mtime +7 -delete

# 上传到云存储（可选）
# aws s3 cp $BACKUP_DIR/${DB_NAME}_${DATE}.sql.gz s3://your-bucket/mysql-backups/
```

### 3. 监控配置
```sql
-- 启用性能模式
UPDATE performance_schema.setup_consumers SET ENABLED = 'YES';

-- 查看性能指标
SELECT * FROM performance_schema.events_statements_summary_by_digest ORDER BY SUM_TIMER_WAIT DESC LIMIT 10;

-- 查看锁等待
SELECT * FROM performance_schema.data_locks;
SELECT * FROM performance_schema.data_lock_waits;
```

## 📈 性能优化

### 1. 索引优化
```sql
-- 分析查询性能
EXPLAIN SELECT * FROM users WHERE username = 'testuser';

-- 添加索引
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_stocks_symbol ON stocks(symbol);
CREATE INDEX idx_stock_quotes_trade_date ON stock_quotes(trade_date);

-- 复合索引
CREATE INDEX idx_watchlist_user_default ON watchlists(user_id, is_default);

-- 查看索引使用情况
SELECT * FROM sys.schema_index_statistics WHERE table_schema = 'stock_dev_db';
```

### 2. 查询优化
```sql
-- 避免SELECT *
SELECT id, username, email FROM users WHERE id = 1;

-- 使用LIMIT
SELECT * FROM stock_quotes ORDER BY trade_date DESC LIMIT 100;

-- 使用JOIN优化
SELECT s.symbol, s.name, sq.close_price, sq.change_percent
FROM stocks s
JOIN stock_quotes sq ON s.id = sq.stock_id
WHERE sq.trade_date = CURDATE()
ORDER BY sq.volume DESC
LIMIT 10;

-- 使用EXISTS代替IN
SELECT * FROM users u 
WHERE EXISTS (
  SELECT 1 FROM watchlists w 
  WHERE w.user_id = u.id AND w.is_default = TRUE
);
```

### 3. 分区表（大数据量）
```sql
-- 按日期分区股票行情表
ALTER TABLE stock_quotes 
PARTITION BY RANGE (YEAR(trade_date)) (
  PARTITION p2023 VALUES LESS THAN (2024),
  PARTITION p2024 VALUES LESS THAN (2025),
  PARTITION p2025 VALUES LESS THAN (2026),
  PARTITION p2026 VALUES LESS THAN (2027),
  PARTITION p_future VALUES LESS THAN MAXVALUE
);

-- 查看分区信息
SELECT * FROM information_schema.PARTITIONS 
WHERE TABLE_SCHEMA = 'stock_dev_db' AND TABLE_NAME = 'stock_quotes';
```

## 🎯 下一步

1. **测试数据库连接**: 运行Spring Boot应用测试数据库连接
2. **初始化数据**: 执行初始化脚本创建测试数据
3. **配置连接池**: 调整HikariCP连接池参数
4. **设置监控**: 配置Prometheus和Grafana监控
5. **制定备份策略**: 设置定期备份计划

## 📞 支持

如有问题，请参考：
- [MySQL官方文档](https://dev.mysql.com/doc/)
- [Spring Boot数据访问指南](https://spring.io/guides/gs/accessing-data-mysql/)
- [项目GitHub Issues](https://github.com/handong106324/stock-website/issues)