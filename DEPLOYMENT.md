# Cloudflare Pages 部署指南

## 前置要求

1. **Cloudflare 账户** - 注册并登录 [Cloudflare Dashboard](https://dash.cloudflare.com)
2. **GitHub 仓库** - 代码已推送到 GitHub
3. **GitHub Personal Access Token** - 用于 Cloudflare 访问你的仓库

## 步骤 1: 创建 GitHub Token

1. 访问 https://github.com/settings/tokens
2. 点击 "Generate new token" → "Generate new token (classic)"
3. 配置：
   - **Token name**: `Cloudflare Pages Deploy`
   - **Expiration**: 建议选择 "No expiration" 或设置较长时间
   - **Select scopes**:
     - `repo` (完全控制私有仓库)
     - `workflow` (可选，用于 GitHub Actions)
4. 点击 "Generate token" 并**立即复制保存**

## 步骤 2: Cloudflare Pages 配置

### 方法 A: 通过 Cloudflare Dashboard（推荐）

1. 登录 [Cloudflare Dashboard](https://dash.cloudflare.com)
2. 导航到 Workers & Pages → Overview
3. 点击 "Create application" → "Pages"
4. 选择 "Connect to Git"
5. 选择 GitHub 并授权
6. 选择你的仓库：`stock-website`
7. 配置构建设置：
   - **Project name**: `stock-website`
   - **Production branch**: `main`
   - **Build command**: `npm run build`
   - **Build output directory**: `dist`
   - **Root directory**: `stock-website/frontend`
8. 点击 "Save and Deploy"

### 方法 B: 通过 Wrangler CLI

```bash
# 安装 Wrangler CLI
npm install -g wrangler

# 登录 Cloudflare
wrangler login

# 在项目目录中初始化 Pages
cd stock-website/frontend
wrangler pages project create stock-website --production-branch=main

# 部署
wrangler pages deploy dist --project-name=stock-website
```

## 步骤 3: 环境变量配置

在 Cloudflare Pages 设置中设置环境变量：

1. 进入 Pages 项目 → Settings → Environment variables
2. 添加以下变量：

| 变量名 | 值 | 环境 |
|--------|-----|------|
| `NODE_VERSION` | `18` | Production, Preview |
| `VITE_API_URL` | 你的后端 API URL | Production, Preview |

## 步骤 4: 自定义域名（可选）

1. 进入 Pages 项目 → Settings → Custom domains
2. 点击 "Set up a custom domain"
3. 输入你的域名并按照指引配置 DNS

## 步骤 5: 自动部署配置

### GitHub Actions 自动部署

仓库已包含 `.github/workflows/deploy-cloudflare.yml`，需要在 GitHub 仓库设置 Secrets：

1. `CLOUDFLARE_API_TOKEN` - Cloudflare API Token
2. `CLOUDFLARE_ACCOUNT_ID` - Cloudflare Account ID
3. `VITE_API_URL` - 前端 API 地址

### Cloudflare Pages 原生集成

Cloudflare Pages 会自动监听 GitHub 仓库的 push 事件并触发部署。

## 故障排除

### 构建失败
1. 检查 `npm run build` 在本地是否正常工作
2. 查看 Cloudflare Pages 的构建日志
3. 确保 `node_modules` 没有提交到 Git

### 部署后页面空白
1. 检查构建输出目录是否正确（应为 `dist`）
2. 检查 `index.html` 中的资源路径
3. 查看浏览器控制台错误

### GitHub 集成问题
1. 重新授权 GitHub 连接
2. 检查 GitHub token 权限
3. 确保仓库是公开的或 token 有私有仓库权限

## 常用命令

```bash
# 本地开发
cd stock-website/frontend
npm install
npm run dev

# 本地构建测试
npm run build
npm run preview

# 查看构建输出
ls -la dist/
```

## 监控和日志

- **构建日志**: Cloudflare Dashboard → Pages → 项目 → Deployments
- **访问日志**: Cloudflare Analytics → Pages
- **错误监控**: 可集成 Sentry 或其他错误监控服务