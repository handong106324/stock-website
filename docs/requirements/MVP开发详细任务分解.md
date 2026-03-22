# MVP开发详细任务分解（40个工作日）

## 第1周：项目准备与环境搭建

### 第1天（3月23日，周一）：项目初始化

#### 任务1.1：创建Git仓库
**详细步骤**：
1. 在GitHub创建新仓库：`stock-website`
2. 设置仓库为Private（后期可改为Public）
3. 添加README模板
4. 添加.gitignore模板（Python + Node.js）
5. 添加LICENSE文件（MIT License）

**代码示例**：
```bash
# 本地初始化
mkdir stock-website
cd stock-website
git init
git remote add origin https://github.com/yourusername/stock-website.git
```

#### 任务1.2：初始化项目结构
**详细步骤**：
1. 创建项目目录结构：
```
stock-website/
├── backend/                 # 后端代码
│   ├── app/                # 应用代码
│   │   ├── __init__.py
│   │   ├── models.py       # 数据模型
│   │   ├── routes/         # 路由模块
│   │   │   ├── auth.py
│   │   │   ├── stocks.py
│   │   │   └── __init__.py
│   │   ├── services/       # 业务逻辑
│   │   │   ├── stock_service.py
│   │   │   └── __init__.py
│   │   ├── utils/          # 工具函数
│   │   │   ├── auth.py
│   │   │   └── __init__.py
│   │   └── extensions.py   # 扩展初始化
│   ├── config.py           # 配置文件
│   ├── requirements.txt    # 依赖列表
│   └── run.py              # 启动文件
├── frontend/               # 前端代码
│   ├── public/             # 静态资源
│   └── src/                # 源代码
│       ├── assets/         # 资源文件
│       ├── components/     # 组件
│       ├── router/         # 路由配置
│       ├── stores/         # 状态管理
│       ├── views/          # 页面组件
│       └── main.js         # 入口文件
├── docs/                   # 项目文档
│   ├── api/               # API文档
│   ├── database/          # 数据库设计
│   └── deployment/        # 部署文档
├── scripts/               # 脚本文件
│   ├── init_db.py         # 数据库初始化
│   ├── fetch_data.py      # 数据采集
│   └── deploy.sh          # 部署脚本
├── tests/                 # 测试文件
│   ├── backend/           # 后端测试
│   └── frontend/          # 前端测试
└── docker/                # Docker配置
    ├── backend.Dockerfile
    ├── frontend.Dockerfile
    └── docker-compose.yml
```

2. 创建README.md：
```markdown
# 个人A股投资网站

## 项目简介
一个为个人投资者提供的A股投资分析网站，包含实时行情、自选股管理、投资组合等功能。

## 技术栈
- 后端：Python Flask + PostgreSQL + Redis
- 前端：Vue.js 3 + Element Plus + ECharts
- 部署：Docker + Nginx

## 快速开始
1. 克隆项目：`git clone https://github.com/yourusername/stock-website.git`
2. 安装依赖：`cd backend && pip install -r requirements.txt`
3. 启动服务：`python run.py`
```

#### 任务1.3：配置开发工具
**详细步骤**：
1. 安装VS Code扩展：
   - Python
   - Vue Language Features (Volar)
   - ESLint
   - Prettier
   - GitLens
   - Docker

2. 配置VS Code工作区设置：
```json
{
  "editor.formatOnSave": true,
  "editor.codeActionsOnSave": {
    "source.fixAll.eslint": true
  },
  "python.linting.enabled": true,
  "python.linting.flake8Enabled": true
}
```

### 第2天（3月24日，周二）：技术栈确定与文档

#### 任务2.1：确定技术版本
**详细步骤**：
1. 创建技术选型文档：`docs/tech-stack.md`
2. 确定具体版本：
```markdown
## 技术选型

### 后端技术栈
- Python 3.9.0
- Flask 2.3.0
- SQLAlchemy 2.0.0
- Redis 7.0.0
- PostgreSQL 14.0

### 前端技术栈
- Vue.js 3.3.0
- Vue Router 4.2.0
- Pinia 2.1.0
- Element Plus 2.3.0
- ECharts 5.4.0
- Axios 1.4.0

### 开发工具
- VS Code 1.78+
- Git 2.40+
- Node.js 18.16+
- Docker 24.0+
```

#### 任务2.2：创建开发环境配置文档
**详细步骤**：
1. 创建`docs/dev-environment.md`：
```markdown
# 开发环境配置指南

## 1. 系统要求
- 操作系统：Windows 10+/macOS 11+/Ubuntu 20.04+
- 内存：8GB+
- 磁盘空间：10GB+

## 2. 安装步骤

### 2.1 安装Python
```bash
# Windows：从官网下载安装包
# macOS：brew install python@3.9
# Ubuntu：sudo apt install python3.9 python3.9-venv
```

### 2.2 安装Node.js
```bash
# 使用nvm安装
nvm install 18.16.0
nvm use 18.16.0
```

### 2.3 安装PostgreSQL
```bash
# macOS：brew install postgresql@14
# Ubuntu：sudo apt install postgresql-14
```

### 2.4 安装Redis
```bash
# macOS：brew install redis
# Ubuntu：sudo apt install redis-server
```
```

#### 任务2.3：设置代码规范
**详细步骤**：
1. 后端代码规范配置：
```bash
# 创建backend/.flake8
echo "[flake8]
max-line-length = 88
extend-ignore = E203
exclude = .git,__pycache__,venv
per-file-ignores =
    __init__.py:F401" > backend/.flake8

# 创建backend/.pre-commit-config.yaml
echo "repos:
  - repo: https://github.com/psf/black
    rev: 23.3.0
    hooks:
      - id: black
  - repo: https://github.com/pycqa/isort
    rev: 5.12.0
    hooks:
      - id: isort
        args: [--profile=black]
  - repo: https://github.com/pycqa/flake8
    rev: 6.0.0
    hooks:
      - id: flake8" > backend/.pre-commit-config.yaml
```

2. 前端代码规范配置：
```bash
# 创建frontend/.eslintrc.js
echo "module.exports = {
  root: true,
  env: {
    node: true,
    'vue/setup-compiler-macros': true
  },
  extends: [
    'eslint:recommended',
    'plugin:vue/vue3-recommended',
    '@vue/typescript/recommended'
  ],
  parserOptions: {
    ecmaVersion: 2020
  },
  rules: {
    'no-console': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
    'no-debugger': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
    'vue/multi-word-component-names': 'off'
  }
}" > frontend/.eslintrc.js

# 创建frontend/.prettierrc
echo "{
  \"semi\": false,
  \"singleQuote\": true,
  \"printWidth\": 80,
  \"trailingComma\": \"none\",
  \"htmlWhitespaceSensitivity\": \"ignore\"
}" > frontend/.prettierrc
```

### 第3天（3月25日，周三）：数据库设计

#### 任务3.1：设计用户表
**详细步骤**：
1. 创建数据库设计文档：`docs/database/design.md`
2. 设计users表：
```sql
-- docs/database/schema.sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    subscription_tier VARCHAR(20) DEFAULT 'free',
    settings JSONB DEFAULT '{}'::jsonb
);

-- 创建索引
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_created_at ON users(created_at);
```

#### 任务3.2：设计股票相关表
**详细步骤**：
1. 设计stocks表：
```sql
CREATE TABLE stocks (
    symbol VARCHAR(10) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    market VARCHAR(10) NOT NULL,
    industry VARCHAR(50),
    listing_date DATE,
    total_shares BIGINT,
    circulating_shares BIGINT,
    market_cap DECIMAL(20,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_stocks_name ON stocks(name);
CREATE INDEX idx_stocks_market ON stocks(market);
CREATE INDEX idx_stocks_industry ON stocks(industry);
```

2. 设计stock_quotes表：
```sql
CREATE TABLE stock_quotes (
    id SERIAL PRIMARY KEY,
    symbol VARCHAR(10) REFERENCES stocks(symbol) ON DELETE CASCADE,
    timestamp TIMESTAMP NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    open DECIMAL(10,2),
    high DECIMAL(10,2),
    low DECIMAL(10,2),
    close DECIMAL(10,2),
    volume BIGINT,
    amount DECIMAL(15,2),
    change DECIMAL(10,2),
    change_percent DECIMAL(5,2),
    bid1_price DECIMAL(10,2),
    bid1_volume INTEGER,
    ask1_price DECIMAL(10,2),
    ask1_volume INTEGER
);

-- 创建复合索引
CREATE INDEX idx_quotes_symbol_time ON stock_quotes(symbol, timestamp DESC);
CREATE INDEX idx_quotes_timestamp ON stock_quotes(timestamp);
```

#### 任务3.3：设计自选股相关表
**详细步骤**：
1. 设计watchlists表：
```sql
CREATE TABLE watchlists (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(50) NOT NULL,
    description TEXT,
    is_default BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, name)
);

CREATE TABLE watchlist_items (
    id SERIAL PRIMARY KEY,
    watchlist_id INTEGER REFERENCES watchlists(id) ON DELETE CASCADE,
    symbol VARCHAR(10) REFERENCES stocks(symbol) ON DELETE CASCADE,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    sort_order INTEGER DEFAULT 0,
    UNIQUE(watchlist_id, symbol)
);

-- 创建索引
CREATE INDEX idx_watchlists_user ON watchlists(user_id);
CREATE INDEX idx_watchlist_items_watchlist ON watchlist_items(watchlist_id);
CREATE INDEX idx_watchlist_items_symbol ON watchlist_items(symbol);
```

### 第4天（3月26日，周四）：数据库搭建

#### 任务4.1：安装和配置PostgreSQL
**详细步骤**：
1. 安装PostgreSQL：
```bash
# macOS
brew install postgresql@14
brew services start postgresql@14

# Ubuntu
sudo apt update
sudo apt install postgresql-14 postgresql-client-14
sudo systemctl start postgresql
```

2. 创建数据库和用户：
```sql
-- 以postgres用户登录
sudo -u postgres psql

-- 创建数据库
CREATE DATABASE stock_db;
CREATE DATABASE stock_test_db;

-- 创建用户
CREATE USER stock_user WITH PASSWORD 'secure_password_123';

-- 授权
GRANT ALL PRIVILEGES ON DATABASE stock_db TO stock_user;
GRANT ALL PRIVILEGES ON DATABASE stock_test_db TO stock_user;

-- 退出
\q
```

#### 任务4.2：创建数据库初始化脚本
**详细步骤**：
1. 创建`scripts/init_database.py`：
```python
#!/usr/bin/env python3
"""
数据库初始化脚本
"""
import psycopg2
from psycopg2 import sql
import os
from dotenv import load_dotenv

load_dotenv()

def read_sql_file(filepath):
    """读取SQL文件"""
    with open(filepath, 'r', encoding='utf-8') as f:
        return f.read()

def init_database():
    """初始化数据库"""
    # 数据库连接参数
    db_params = {
        'host': os.getenv('DB_HOST', 'localhost'),
        'port': os.getenv('DB_PORT', '5432'),
        'database': os.getenv('DB_NAME', 'stock_db'),
        'user': os.getenv('DB_USER', 'stock_user'),
        'password': os.getenv('DB_PASSWORD', '')
    }
    
    try:
        # 连接数据库
        conn = psycopg2.connect(**db_params)
        conn.autocommit = False
        cursor = conn.cursor()
        
        print("连接数据库成功")
        
        # 读取并执行SQL文件
        sql_file = 'docs/database/schema.sql'
        if os.path.exists(sql_file):
            sql_commands = read_sql_file(sql_file)
            cursor.execute(sql_commands)
            print("数据库表创建成功")
        else:
            print(f"SQL文件不存在: {sql_file}")
            return False
        
        # 提交事务
        conn.commit()
        print("数据库初始化完成")
        
        # 关闭连接
        cursor.close()
        conn.close()
        
        return True
        
    except Exception as e:
        print(f"数据库初始化失败: {e}")
        if 'conn' in locals():
            conn.rollback()
        return False

if __name__ == '__main__':
    if init_database():
        print("✅ 数据库初始化成功")
    else:
        print("❌ 数据库初始化失败")
        exit(1)
```

2. 创建`scripts/init_database.sh`：
```bash
#!/bin/bash
# 数据库初始化脚本

echo "开始初始化数据库..."

# 检查Python环境
if ! command -v python3 &> /dev/null; then
    echo "错误: Python3未安装"
    exit 1
fi

# 检查PostgreSQL是否运行
if ! pg_isready -h localhost -p 5432 &> /dev/null; then
    echo "错误: PostgreSQL服务未运行"
    exit 1
fi

# 执行Python脚本
python3 scripts/init_database.py

if [ $? -eq 0 ]; then
    echo "✅ 数据库初始化完成"
else
    echo "❌ 数据库初始化失败"
    exit 1
fi
```

#### 任务4.3：配置数据库连接测试
**详细步骤**：
1. 创建`scripts/test_db_connection.py`：
```python
#!/usr/bin/env python3
"""
测试数据库连接
"""
import psycopg2
import os
from dotenv import load_dotenv
import sys

load_dotenv()

def test_connection():
    """测试数据库连接"""
    db_params = {
        'host': os.getenv('DB_HOST', 'localhost'),
        'port': os.getenv('DB_PORT', '5432'),
        'database': os.getenv('DB_NAME', 'stock_db'),
        'user': os.getenv('DB_USER', 'stock_user'),
        'password': os.getenv('DB_PASSWORD', '')
    }
    
    try:
        conn = psycopg2.connect(**db_params)
        cursor = conn.cursor()
        
        # 测试查询
        cursor.execute("SELECT version();")
        db_version = cursor.fetchone()
        print(f"✅ 数据库连接成功")
        print(f"   PostgreSQL版本: {db_version[0]}")
        
        # 测试表是否存在
        cursor.execute("""
            SELECT table_name 
            FROM information_schema.tables 
            WHERE table_schema = 'public'
            ORDER BY table_name;
        """)
        tables = cursor.fetchall()
        print(f"   现有表: {[table[0] for table in tables]}")
        
        cursor.close()
        conn.close()
        return True
        
    except psycopg2.Error as e:
        print(f"❌ 数据库连接失败: {e}")
        return False

if __name__ == '__main__':
    if test_connection():
        sys.exit(0)
    else:
        sys.exit(1)
```

### 第5天（3月27日，周五）：测试数据准备

#### 任务5.1：编写测试数据插入脚本
**详细步骤**：
1. 创建`scripts/insert_test_data.py`：
```python
#!/usr/bin/env python3
"""
插入测试数据
"""
import psycopg2
import os
import json
from datetime import datetime, timedelta
from dotenv import load_d