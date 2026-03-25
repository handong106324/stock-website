#!/bin/bash

# MySQL安装与配置脚本
# 适用于股票投资平台项目

set -e

echo "🔧 MySQL安装与配置脚本"
echo "========================"

# 检查是否以root用户运行
if [ "$EUID" -ne 0 ]; then 
    echo "⚠️  请使用sudo运行此脚本"
    exit 1
fi

# 检测操作系统
if [ -f /etc/os-release ]; then
    . /etc/os-release
    OS=$ID
    VERSION=$VERSION_ID
else
    echo "❌ 无法检测操作系统"
    exit 1
fi

echo "📋 操作系统: $OS $VERSION"

# 安装MySQL
install_mysql() {
    echo "📦 安装MySQL 8.0..."
    
    case $OS in
        ubuntu|debian)
            apt update
            apt install -y mysql-server
            systemctl start mysql
            systemctl enable mysql
            ;;
        centos|rhel|fedora)
            # 添加MySQL仓库
            rpm -Uvh https://dev.mysql.com/get/mysql80-community-release-el7-3.noarch.rpm
            yum install -y mysql-community-server
            systemctl start mysqld
            systemctl enable mysqld
            ;;
        *)
            echo "❌ 不支持的操作系统: $OS"
            exit 1
            ;;
    esac
    
    echo "✅ MySQL安装完成"
}

# 配置MySQL
configure_mysql() {
    echo "⚙️  配置MySQL..."
    
    # 获取临时root密码（CentOS/RHEL）
    if [ "$OS" = "centos" ] || [ "$OS" = "rhel" ]; then
        TEMP_PASSWORD=$(grep 'temporary password' /var/log/mysqld.log | awk '{print $NF}')
        echo "临时密码: $TEMP_PASSWORD"
        
        # 使用临时密码登录并更改
        mysql --connect-expired-password -u root -p"$TEMP_PASSWORD" <<EOF
ALTER USER 'root'@'localhost' IDENTIFIED BY 'RootPassword123!';
FLUSH PRIVILEGES;
EOF
    fi
    
    # 运行安全配置
    echo "🔐 运行安全配置..."
    mysql_secure_installation <<EOF
y
RootPassword123!
RootPassword123!
y
y
y
y
y
EOF
    
    echo "✅ MySQL配置完成"
}

# 创建数据库和用户
setup_database() {
    echo "🗄️  创建数据库和用户..."
    
    mysql -u root -pRootPassword123! <<EOF
-- 创建开发数据库
CREATE DATABASE IF NOT EXISTS stock_dev_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 创建生产数据库
CREATE DATABASE IF NOT EXISTS stock_prod_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 创建数据库用户
CREATE USER IF NOT EXISTS 'stock_user'@'localhost' IDENTIFIED BY 'stock_password';
CREATE USER IF NOT EXISTS 'stock_user'@'%' IDENTIFIED BY 'stock_password';

-- 授予权限
GRANT ALL PRIVILEGES ON stock_dev_db.* TO 'stock_user'@'localhost';
GRANT ALL PRIVILEGES ON stock_dev_db.* TO 'stock_user'@'%';
GRANT ALL PRIVILEGES ON stock_prod_db.* TO 'stock_user'@'localhost';
GRANT ALL PRIVILEGES ON stock_prod_db.* TO 'stock_user'@'%';

-- 刷新权限
FLUSH PRIVILEGES;

-- 显示数据库
SHOW DATABASES;

-- 显示用户
SELECT host, user FROM mysql.user;
EOF
    
    echo "✅ 数据库和用户创建完成"
}

# 配置MySQL参数
configure_mysql_params() {
    echo "⚙️  配置MySQL参数..."
    
    # 备份原配置文件
    if [ -f /etc/mysql/my.cnf ]; then
        cp /etc/mysql/my.cnf /etc/mysql/my.cnf.backup
    elif [ -f /etc/my.cnf ]; then
        cp /etc/my.cnf /etc/my.cnf.backup
    fi
    
    # 创建新的配置文件
    cat > /tmp/my.cnf <<EOF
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

# 查询缓存
query_cache_type = 0
query_cache_size = 0

# 日志配置
log_error = /var/log/mysql/error.log
slow_query_log = 1
slow_query_log_file = /var/log/mysql/slow.log
long_query_time = 2
log_queries_not_using_indexes = 1

# 二进制日志
server_id = 1
log_bin = /var/log/mysql/mysql-bin.log
expire_logs_days = 14
max_binlog_size = 100M
binlog_format = row

[client]
default-character-set = utf8mb4

[mysql]
default-character-set = utf8mb4
EOF
    
    # 复制配置文件
    if [ "$OS" = "ubuntu" ] || [ "$OS" = "debian" ]; then
        cp /tmp/my.cnf /etc/mysql/my.cnf
        chown mysql:mysql /etc/mysql/my.cnf
    else
        cp /tmp/my.cnf /etc/my.cnf
        chown mysql:mysql /etc/my.cnf
    fi
    
    # 创建日志目录
    mkdir -p /var/log/mysql
    chown mysql:mysql /var/log/mysql
    
    echo "✅ MySQL参数配置完成"
}

# 重启MySQL服务
restart_mysql() {
    echo "🔄 重启MySQL服务..."
    
    case $OS in
        ubuntu|debian)
            systemctl restart mysql
            systemctl status mysql
            ;;
        centos|rhel|fedora)
            systemctl restart mysqld
            systemctl status mysqld
            ;;
    esac
    
    echo "✅ MySQL服务重启完成"
}

# 测试连接
test_connection() {
    echo "🧪 测试数据库连接..."
    
    # 测试root用户连接
    mysql -u root -pRootPassword123! -e "SELECT VERSION();" && echo "✅ Root用户连接成功"
    
    # 测试stock_user连接
    mysql -u stock_user -pstock_password -e "SHOW DATABASES;" && echo "✅ Stock用户连接成功"
    
    # 测试开发数据库
    mysql -u stock_user -pstock_password stock_dev_db -e "SELECT '开发数据库连接成功' as status;" && echo "✅ 开发数据库连接成功"
    
    echo "✅ 所有连接测试通过"
}

# 创建初始化脚本
create_init_script() {
    echo "📝 创建数据库初始化脚本..."
    
    # 复制项目中的初始化脚本
    if [ -f "../docker/mysql-init/01-init.sql" ]; then
        cp ../docker/mysql-init/01-init.sql /tmp/init_stock_db.sql
        mysql -u stock_user -pstock_password stock_dev_db < /tmp/init_stock_db.sql
        echo "✅ 数据库初始化完成"
    else
        echo "⚠️  初始化脚本未找到，跳过初始化"
    fi
}

# 显示总结信息
show_summary() {
    echo ""
    echo "🎉 MySQL安装与配置完成！"
    echo "========================"
    echo ""
    echo "📊 配置信息:"
    echo "  • MySQL版本: $(mysql -u root -pRootPassword123! -e "SELECT VERSION();" -s)"
    echo "  • Root密码: RootPassword123!"
    echo "  • 数据库用户: stock_user"
    echo "  • 数据库密码: stock_password"
    echo "  • 开发数据库: stock_dev_db"
    echo "  • 生产数据库: stock_prod_db"
    echo ""
    echo "🔗 连接信息:"
    echo "  • 主机: localhost"
    echo "  • 端口: 3306"
    echo "  • 字符集: utf8mb4"
    echo ""
    echo "🚀 下一步:"
    echo "  1. 修改root密码: ALTER USER 'root'@'localhost' IDENTIFIED BY '新密码';"
    echo "  2. 修改stock_user密码: ALTER USER 'stock_user'@'%' IDENTIFIED BY '新密码';"
    echo "  3. 更新Spring Boot配置文件中的密码"
    echo "  4. 启动Spring Boot应用测试连接"
    echo ""
    echo "📞 测试命令:"
    echo "  mysql -u stock_user -pstock_password stock_dev_db -e \"SHOW TABLES;\""
    echo ""
}

# 主函数
main() {
    echo "开始MySQL安装与配置..."
    echo ""
    
    install_mysql
    configure_mysql
    setup_database
    configure_mysql_params
    restart_mysql
    sleep 5  # 等待服务完全启动
    test_connection
    create_init_script
    show_summary
    
    echo "✅ 所有步骤完成！"
}

# 执行主函数
main "$@"