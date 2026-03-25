#!/bin/bash

# 股票投资平台 - 完整启动脚本
# 同时启动前端和后端服务

echo "🚀 启动股票投资平台完整服务..."
echo "========================================="

# 检查必要工具
check_command() {
    if ! command -v $1 &> /dev/null; then
        echo "❌ 未找到 $1，请先安装"
        exit 1
    fi
}

check_command "node"
check_command "npm"
check_command "python3"

# 清理可能占用的端口
cleanup_ports() {
    echo "🔧 清理端口..."
    for port in 8080 5173; do
        pid=$(lsof -ti:$port 2>/dev/null)
        if [ ! -z "$pid" ]; then
            echo "  停止端口 $port 的进程..."
            kill -9 $pid 2>/dev/null
        fi
    done
    sleep 1
}

# 启动后端测试服务器
start_backend() {
    echo "🖥️  启动后端测试服务器..."
    cd "$(dirname "$0")"
    python3 test-server.py > backend.log 2>&1 &
    BACKEND_PID=$!
    echo "  后端PID: $BACKEND_PID"
    
    # 等待后端启动
    echo "  等待后端服务启动..."
    sleep 3
    
    # 检查后端是否启动成功
    if curl -s http://localhost:8080/api/status > /dev/null 2>&1; then
        echo "✅ 后端服务启动成功"
        echo "  访问地址: http://localhost:8080"
    else
        echo "❌ 后端服务启动失败，请检查日志"
        cat backend.log
        exit 1
    fi
}

# 启动前端开发服务器
start_frontend() {
    echo "🎨 启动前端开发服务器..."
    cd "$(dirname "$0")/frontend"
    
    # 检查依赖
    if [ ! -d "node_modules" ]; then
        echo "📦 安装前端依赖..."
        npm install
    fi
    
    # 启动前端
    npm run dev > ../frontend.log 2>&1 &
    FRONTEND_PID=$!
    echo "  前端PID: $FRONTEND_PID"
    
    # 等待前端启动
    echo "  等待前端服务启动..."
    sleep 5
    
    # 检查前端是否启动成功
    if curl -s http://localhost:5173 > /dev/null 2>&1; then
        echo "✅ 前端服务启动成功"
        echo "  访问地址: http://localhost:5173"
    else
        echo "❌ 前端服务启动失败，请检查日志"
        cat ../frontend.log
        exit 1
    fi
}

# 显示服务信息
show_info() {
    echo ""
    echo "========================================="
    echo "🎉 股票投资平台服务已全部启动！"
    echo ""
    echo "📊 服务信息："
    echo "  前端地址: http://localhost:5173"
    echo "  后端API: http://localhost:8080"
    echo "  测试账户: testuser / 123456"
    echo ""
    echo "🔧 可用功能："
    echo "  • 用户注册和登录"
    echo "  • 股票行情查看"
    echo "  • 自选股管理"
    echo "  • 投资组合跟踪"
    echo "  • 实时数据图表"
    echo ""
    echo "📝 日志文件："
    echo "  后端日志: backend.log"
    echo "  前端日志: frontend.log"
    echo "========================================="
    echo ""
    echo "按 Ctrl+C 停止所有服务"
}

# 停止服务
stop_services() {
    echo ""
    echo "🛑 停止所有服务..."
    if [ ! -z "$BACKEND_PID" ]; then
        kill $BACKEND_PID 2>/dev/null
    fi
    if [ ! -z "$FRONTEND_PID" ]; then
        kill $FRONTEND_PID 2>/dev/null
    fi
    echo "✅ 服务已停止"
    exit 0
}

# 设置退出处理
trap stop_services INT TERM

# 执行启动流程
cleanup_ports
start_backend
start_frontend
show_info

# 等待用户中断
wait