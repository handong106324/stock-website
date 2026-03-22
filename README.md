# 个人A股投资网站 - MVP版本

## 📋 项目简介

这是一个个人A股投资网站的MVP（最小可行产品）版本，旨在为个人投资者提供股票行情查看、自选股管理和投资组合跟踪等功能。

## 🎯 功能特性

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

## 🏗️ 技术栈

### 后端
- **框架**: Spring Boot 3.2+
- **数据库**: PostgreSQL 14+
- **缓存**: Redis 7+
- **ORM**: Spring Data JPA + Hibernate
- **认证**: Spring Security + JWT
- **API文档**: SpringDoc OpenAPI 3

### 前端
- **框架**: Vue.js 3.3+
- **构建工具**: Vite 5+
- **UI组件库**: Element Plus
- **图表库**: ECharts 5+
- **状态管理**: Pinia 2+
- **路由**: Vue Router 4+

### 开发工具
- **代码质量**: Checkstyle + SpotBugs + SonarLint
- **测试框架**: JUnit 5 + Mockito + Testcontainers
- **容器化**: Docker + Docker Compose
- **CI/CD**: GitHub Actions
- **部署**: Nginx + Gunicorn

## 🚀 快速开始

### 环境要求
- Java 17+
- Node.js 18+
- PostgreSQL 14+
- Redis 7+
- Docker 24+ (可选)
- Maven 3.9+

### 开发环境设置

1. **克隆项目**
   ```bash
   git clone https://github.com/handong106324/stock-website.git
   cd stock-website
   ```

2. **后端设置**
   ```bash
   cd backend
   mvn clean install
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
   java -jar target/stock-website-backend-1.0.0.jar --spring.profiles.active=dev
   ```

5. **启动服务**
   ```bash
   # 启动后端（在backend目录）
   mvn spring-boot:run
   
   # 启动前端（在frontend目录）
   npm run dev
   ```

6. **访问应用**
   - 前端: http://localhost:5173
   - 后端API: http://localhost:8080/api
   - API文档: http://localhost:8080/swagger-ui.html
   - H2控制台: http://localhost:8080/h2-console

## 📁 项目结构

```
stock-website/
├── backend/                    # Java Spring Boot后端
│   ├── src/main/java/com/stock/website/
│   │   ├── controller/        # 控制器层
│   │   ├── service/          # 服务层
│   │   ├── repository/       # 数据访问层
│   │   ├── entity/           # 实体类
│   │   ├── dto/              # 数据传输对象
│   │   └── config/           # 配置类
│   ├── src/main/resources/   # 资源文件
│   │   ├── application.yml   # 主配置文件
│   │   ├── application-dev.yml # 开发环境配置
│   │   └── application-prod.yml # 生产环境配置
│   └── pom.xml               # Maven配置
├── frontend/                  # Vue.js前端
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
│   ├── requirements/         # 需求文档
│   │   ├── README.md         # 需求文档索引
│   │   ├── 个人A股投资网站MVP开发计划表.md
│   │   ├── MVP开发每日任务清单.md
│   │   ├── MVP开发详细任务分解.md
│   │   ├── MVP开发详细任务分解完整版.md
│   │   ├── MVP开发甘特图.md
│   │   ├── 第1周详细任务分解.md
│   │   ├── 第1天详细任务.md
│   │   └── 项目启动检查清单.md
│   ├── api/                  # API文档
│   ├── database/             # 数据库文档
│   ├── deployment/           # 部署文档
│   └── development/          # 开发指南
├── docker/                   # Docker配置
│   ├── backend.Dockerfile    # 后端Dockerfile
│   ├── frontend.Dockerfile   # 前端Dockerfile
│   ├── docker-compose.yml    # Docker Compose配置
│   └── nginx.conf            # Nginx配置
├── scripts/                  # 实用脚本
├── tests/                    # 测试文件
└── .vscode/                  # VS Code配置
```

## 📚 需求文档

详细的需求文档和开发计划可在 [docs/requirements/](docs/requirements/) 目录查看：

### 主要文档
- [📋 项目开发计划表](docs/requirements/个人A股投资网站MVP开发计划表.md)
- [📅 每日任务清单](docs/requirements/MVP开发每日任务清单.md)
- [🔧 详细任务分解](docs/requirements/MVP开发详细任务分解.md)
- [📊 开发甘特图](docs/requirements/MVP开发甘特图.md)
- [🗓️ 第1周任务](docs/requirements/第1周详细任务分解.md)
- [🌅 第1天任务](docs/requirements/第1天详细任务.md)

## 🔧 API接口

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

## 🗄️ 数据库设计

### 核心表结构
1. **users** - 用户表
2. **stocks** - 股票基本信息表
3. **stock_quotes** - 实时行情表
4. **watchlists** - 自选股表
5. **watchlist_stocks** - 自选股关联表
6. **portfolios** - 投资组合表
7. **portfolio_positions** - 持仓表

详细数据库设计见 `docs/database/schema.sql`

## 📖 开发指南

### 代码规范
- Java代码遵循Google Java Style Guide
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
mvn test

# 运行前端测试
cd frontend
npm test

# 运行端到端测试
npm run test:e2e
```

## 🚢 部署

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
   git clone https://github.com/handong106324/stock-website.git
   
   # 2. 构建Docker镜像
   docker-compose build
   
   # 3. 启动服务
   docker-compose up -d
   
   # 4. 初始化数据库
   docker-compose exec backend java -jar app.jar --spring.profiles.active=prod
   ```

### 环境变量配置
创建 `.env` 文件：
```env
# 数据库配置
DATABASE_URL=jdbc:postgresql://localhost:5432/stock_db
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=your-password

# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# JWT配置
JWT_SECRET=your-jwt-secret-key
JWT_EXPIRATION=86400000

# 数据源配置
TUSHARE_TOKEN=your-tushare-pro-token

# 邮件配置（可选）
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
```

## 📊 监控与维护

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

## 👥 贡献指南

1. Fork本仓库
2. 创建功能分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'feat: add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 开启Pull Request

## 📄 许可证

本项目采用MIT许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📞 联系方式

- 项目维护者：handong106324
- 邮箱：handong106324@users.noreply.github.com
- 问题反馈：[GitHub Issues](https://github.com/handong106324/stock-website/issues)

## 📝 更新日志

### v1.0.0 (计划中)
- [ ] 用户认证系统
- [ ] 股票行情查看
- [ ] 自选股管理
- [ ] 投资组合跟踪
- [ ] 基础图表展示

### 2024-03-22 更新
- ✅ 项目初始化完成
- ✅ 后端改为Java Spring Boot实现
- ✅ 需求文档整合到项目中
- ✅ 基础项目结构创建

---

**免责声明**：本项目为个人学习项目，不提供任何投资建议。股票市场有风险，投资需谨慎。