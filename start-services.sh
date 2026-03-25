#!/bin/bash

echo "🚀 开始部署股票投资平台服务..."

# 清理旧进程
pkill -f "python3.*(test-server|http.server)" 2>/dev/null || true
lsof -ti:3000,8080 | xargs kill -9 2>/dev/null || true
sleep 2

echo "1. 启动后端API服务..."
cd /root/.openclaw/workspace-dev/stock-website
python3 test-server.py > backend.log 2>&1 &
BACKEND_PID=$!
sleep 3

echo "2. 启动Web服务器..."
python3 -m http.server 3000 > web.log 2>&1 &
WEB_PID=$!
sleep 3

echo "3. 检查服务状态..."
echo ""

# 检查后端
if curl -s http://localhost:8080/api/status > /dev/null 2>&1; then
    echo "✅ 后端API服务: 运行正常 (端口: 8080)"
    curl -s http://localhost:8080/api/status | python3 -c "
import sys, json
data = json.load(sys.stdin)
print(f'   服务名称: {data[\"service\"]}')
print(f'   版本: {data[\"version\"]}')
print(f'   状态: {data[\"status\"]}')
"
else
    echo "❌ 后端API服务: 启动失败"
fi

echo ""

# 检查Web服务器
if curl -s http://localhost:3000/stock-app-fixed.html > /dev/null 2>&1; then
    echo "✅ Web服务器: 运行正常 (端口: 3000)"
    echo "   可访问文件:"
    echo "   • stock-app-fixed.html - 完整股票应用"
    echo "   • test-page.html - API测试页面"
    echo "   • stock-app.html - 原始应用"
else
    echo "❌ Web服务器: 启动失败"
fi

echo ""
echo "🌐 访问地址:"
echo "1. 完整股票应用: http://43.134.76.150:3000/stock-app-fixed.html"
echo "2. API测试页面: http://43.134.76.150:3000/test-page.html"
echo "3. 后端API状态: http://43.134.76.150:8080/api/status"
echo ""
echo "🔑 测试账户:"
echo "   用户名: testuser"
echo "   密码: 123456"
echo ""
echo "📱 功能列表:"
echo "   • 用户登录/退出"
echo "   • 股票行情查看"
echo "   • 自选股管理"
echo "   • 热门股票排行"
echo "   • API连接测试"
echo ""
echo "🚀 部署完成！现在可以打开浏览器测试了。"