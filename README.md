# 个人A股投资网站 - MVP版本

## 项目简介

这是一个个人A股投资网站的MVP（最小可行产品）版本，旨在为个人投资者提供股票行情查看、自选股管理和投资组合跟踪等功能。

## 功能特性

### 核心功能
- ✅ 用户注册与登录
- ✅ A股股票列表浏览
- ✅ 实时行情查看
- ✅ 自选股管理
- ✅ 投资组合跟踪
- ✅ 基础图表展示

### 技术特性
- 🚀 前后端分离架构
- 📱 响应式设计，支持移动端
- 🔄 实时数据更新
- 🔒 用户数据安全保护
- 📊 数据可视化展示

## 技术栈

### 后端
- **框架**: Flask 2.3+
- **数据库**: PostgreSQL 14+
- **缓存**: Redis 7+
- **ORM**: SQLAlchemy 2.0+
- **认证**: JWT + bcrypt
- **API文档**: Swagger/OpenAPI

### 前端
- **框架**: Vue.js 3.3+
- **构建工具**: Vite 5+
- **UI组件库**: Element Plus
- **图表库**: ECharts 5+
- **状态管理**: Pinia 2+
- **路由**: Vue Router 4+

### 开发工具
- **代码质量**: ESLint + Prettier + Flake8
- **测试框架**: pytest + Vitest + Cypress
- **容器化**: Docker + Docker Compose
- **CI/CD**: GitHub Actions
- **部署**: Nginx + Gunicorn

## 快速开始

### 环境要求
- Python 3.9+
- Node.js 18+
- PostgreSQL 14+
- Redis 7+
- Docker 24+ (可选)

### 开发环境设置

1. **克隆项目**
   ```bash
   git clone https://github.com/yourusername/stock-website.git
   cd stock-website
   ```

2. **后端设置**
   ```bash
   cd backend
   python -m venv venv
   source venv/bin/activate  # Windows: venv\Scripts\activate
   pip install -r requirements.txt
   ```

3. **前端设置**
   ```bash
   cd frontend
   npm install
   ```

4. **数据库设置**
   ```bash
   # 创建数据库
   createdb stock_db
   
   # 运行初始化脚本
   python scripts/init_database.py
   ```

5. **启动服务**
   ```bash
   # 启动后端（在backend目录）
   python run.py
   
   # 启动前端（在frontend目录）
   npm run dev
   ```

6. **访问应用**
   - 前端: http://localhost:5173
   - 后端API: http://localhost:5000
   - API文档: http://localhost:5000/api/docs

## 项目结构

```
stock-website/
├── backend/                    # 后端代码
│   ├── app/                   # 应用核心
│   │   ├── models/           # 数据模型
│   │   ├── routes/           # API路由
│   │   ├── services/         # 业务逻辑
│   │   └── utils/            # 工具函数
│   ├── tests/                # 后端测试
│   ├── config.py             # 配置文件
│   ├── requirements.txt      # Python依赖
│   └── run.py               # 启动脚本
├── frontend/                 # 前端代码
│   ├── src/                  # 源代码
│   │   ├── assets/           # 静态资源
│   │   ├── components/       # Vue组件
│   │   ├── router/           # 路由配置
│   │   ├── stores/           # 状态管理
│   │   └── views/            # 页面视图
│   ├── public/               # 公共文件
│   ├── package.json          # 前端依赖
│   └── vite.config.js        # Vite配置
├── docs/                     # 项目文档
│   ├── api/                  # API文档
│   ├── database/             # 数据库文档
│   ├── deployment/           # 部署文档
│   └── development/          # 开发指南
├── scripts/                  # 实用脚本
├── docker/                   # Docker配置
├── tests/                    # 测试文件
└── .vscode/                  # VS Code配置
```

## API接口

### 认证相关
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出
- `GET /api/auth/profile` - 获取用户信息

### 股票相关
- `GET /api/stocks` - 获取股票列表
- `GET /api/stocks/search` - 搜索股票
- `GET /api/stocks/{symbol}` - 获取股票详情
- `GET /api/quotes/{symbol}` - 获取实时行情
- `POST /api/quotes/batch` - 批量获取行情

### 自选股相关
- `GET /api/watchlists` - 获取自选股列表
- `POST /api/watchlists` - 创建自选股
- `POST /api/watchlists/{id}/stocks` - 添加股票到自选股
- `DELETE /api/watchlists/{id}/stocks/{symbol}` - 从自选股移除股票

### 投资组合相关
- `GET /api/portfolios` - 获取投资组合列表
- `POST /api/portfolios` - 创建投资组合
- `POST /api/portfolios/{id}/positions` - 添加持仓
- `GET /api/portfolios/{id}/performance` - 获取组合绩效

## 数据库设计

### 核心表结构
1. **users** - 用户表
2. **stocks** - 股票基本信息表
3. **stock_quotes** - 实时行情表
4. **watchlists** - 自选股表
5. **watchlist_stocks** - 自选股关联表
6. **portfolios** - 投资组合表
7. **portfolio_positions** - 持仓表

详细数据库设计见 `docs/database/schema.sql`

## 开发指南

### 代码规范
- Python代码遵循PEP 8规范
- JavaScript/TypeScript代码使用ESLint + Prettier
- 提交信息遵循Conventional Commits规范
- 所有代码必须有单元测试

### 开发流程
1. 从`develop`分支创建功能分支
2. 开发完成后编写测试
3. 提交Pull Request进行代码审查
4. 通过CI/CD流水线后合并到`develop`分支

### 测试
```bash
# 运行后端测试
cd backend
pytest

# 运行前端测试
cd frontend
npm test

# 运行端到端测试
npm run test:e2e
```

## 部署

### 生产环境部署
1. **服务器要求**
   - Ubuntu 22.04 LTS
   - 2GB RAM以上
   - 20GB存储空间

2. **一键部署脚本**
   ```bash
   ./scripts/deploy_production.sh
   ```

3. **手动部署步骤**
   ```bash
   # 1. 克隆代码
   git clone https://github.com/yourusername/stock-website.git
   
   # 2. 构建Docker镜像
   docker-compose build
   
   # 3. 启动服务
   docker-compose up -d
   
   # 4. 初始化数据库
   docker-compose exec backend python scripts/init_database.py
   ```

### 环境变量配置
创建 `.env` 文件：
```env
# 数据库配置
DATABASE_URL=postgresql://user:password@localhost:5432/stock_db
REDIS_URL=redis://localhost:6379/0

# 应用配置
SECRET_KEY=your-secret-key-here
JWT_SECRET_KEY=your-jwt-secret-key

# 数据源配置
TUSHARE_TOKEN=your-tushare-pro-token

# 邮件配置（可选）
SMTP_SERVER=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=your-email@gmail.com
SMTP_PASSWORD=your-app-password
```

## 监控与维护

### 日志查看
```bash
# 查看后端日志
docker-compose logs backend

# 查看前端日志
docker-compose logs frontend

# 查看Nginx日志
docker-compose logs nginx
```

### 性能监控
- 应用性能：Prometheus + Grafana
- 日志管理：ELK Stack
- 错误追踪：Sentry

### 备份策略
- 数据库每日自动备份
- 备份文件保留30天
- 定期测试恢复流程

## 贡献指南

1. Fork本仓库
2. 创建功能分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'feat: add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 开启Pull Request

## 许可证

本项目采用MIT许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 联系方式

- 项目维护者：Your Name
- 邮箱：your.email@example.com
- 问题反馈：[GitHub Issues](https://github.com/yourusername/stock-website/issues)

## 更新日志

### v1.0.0 (计划中)
- [ ] 用户认证系统
- [ ] 股票行情查看
- [ ] 自选股管理
- [ ] 投资组合跟踪
- [ ] 基础图表展示

---

**注意**：本项目为个人学习项目，不提供任何投资建议。股票市场有风险，投资需谨慎。