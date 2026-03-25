#!/bin/bash
# Cloudflare Pages 构建脚本
set -e

echo "=== Cloudflare Pages 构建开始 ==="
echo "Node版本: $(node --version)"
echo "NPM版本: $(npm --version)"
echo "当前目录: $(pwd)"

# 安装依赖
echo "安装依赖..."
npm ci --only=production

# 构建
echo "开始构建..."
npm run build

echo "=== 构建完成 ==="
echo "输出目录内容:"
ls -la dist/