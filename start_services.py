#!/usr/bin/env python3
"""
启动股票投资网站所有服务
"""

import subprocess
import time
import os
import sys
import signal

def start_backend():
    """启动后端API服务"""
    print("🚀 启动后端API服务 (端口8080)...")
    
    # 切换到项目目录
    os.chdir('/root/.openclaw/workspace-dev/stock-website')
    
    # 启动后端
    backend_cmd = [sys.executable, 'backend_v2.py']
    backend_proc = subprocess.Popen(
        backend_cmd,
        stdout=open('/tmp/backend-service.log', 'w'),
        stderr=subprocess.STDOUT
    )
    
    print(f"   后端进程ID: {backend_proc.pid}")
    return backend_proc

def start_web():
    """启动Web服务器"""
    print("🌐 启动Web服务器 (端口3000)...")
    
    # 切换到项目目录
    os.chdir('/root/.openclaw/workspace-dev/stock-website')
    
    # 启动Web服务器
    web_cmd = [sys.executable, '-m', 'http.server', '3000']
    web_proc = subprocess.Popen(
        web_cmd,
        stdout=open('/tmp/web-service.log', 'w'),
        stderr=subprocess.STDOUT
    )
    
    print(f"   Web进程ID: {web_proc.pid}")
    return web_proc

def check_service(port, path='', timeout=5):
    """检查服务是否可用"""
    import urllib.request
    import urllib.error
    
    url = f"http://localhost:{port}{path}"
    
    try:
        req = urllib.request.Request(url)
        response = urllib.request.urlopen(req, timeout=timeout)
        return response.getcode() == 200
    except Exception as e:
        return False

def main():
    print("=" * 50)
    print("股票投资网站服务启动器")
    print("=" * 50)
    
    # 清理可能存在的进程
    print("\n1. 清理现有服务...")
    subprocess.run(['pkill', '-f', 'python.*backend_v2'], stderr=subprocess.DEVNULL)
    subprocess.run(['pkill', '-f', 'python.*http.server.*3000'], stderr=subprocess.DEVNULL)
    time.sleep(2)
    
    # 清理端口
    print("2. 清理端口占用...")
    for port in [3000, 8080]:
        # 使用lsof查找并kill占用端口的进程
        try:
            result = subprocess.run(['lsof', '-ti', f':{port}'], capture_output=True, text=True)
            if result.stdout:
                pids = result.stdout.strip().split()
                for pid in pids:
                    subprocess.run(['kill', '-9', pid], stderr=subprocess.DEVNULL)
                    print(f"   已清理端口 {port} 的进程 {pid}")
        except:
            pass
    time.sleep(2)
    
    # 启动服务
    print("\n3. 启动服务...")
    backend_proc = start_backend()
    time.sleep(3)
    
    web_proc = start_web()
    time.sleep(3)
    
    # 检查服务
    print("\n4. 检查服务状态...")
    
    max_retries = 5
    for i in range(max_retries):
        print(f"   第 {i+1}/{max_retries} 次检查...")
        
        backend_ok = check_service(8080, '/api/status', 2)
        web_ok = check_service(3000, '/phase2-enhanced.html', 2)
        
        if backend_ok and web_ok:
            print("   ✅ 所有服务启动成功!")
            break
        else:
            print(f"   ⏳ 后端API: {'✅' if backend_ok else '❌'}, Web服务: {'✅' if web_ok else '❌'}")
            if i < max_retries - 1:
                time.sleep(2)
    else:
        print("   ⚠️ 服务启动较慢，请稍后访问...")
    
    # 显示访问信息
    print("\n" + "=" * 50)
    print("🎉 服务启动完成!")
    print("=" * 50)
    print("\n🔗 访问地址:")
    print("   增强版测试页面: http://43.134.76.150:3000/phase2-enhanced.html")
    print("   后端API状态: http://43.134.76.150:8080/api/status")
    print("   基础测试页面: http://43.134.76.150:3000/phase2-test.html")
    print("   股票应用: http://43.134.76.150:3000/stock-app-simple.html")
    
    print("\n📊 服务信息:")
    print("   后端版本: V2.0.0 (集成Tushare)")
    print("   数据源: Tushare Pro (模拟模式)")
    print("   进程ID: 后端={}, Web={}".format(backend_proc.pid, web_proc.pid))
    
    print("\n📝 日志文件:")
    print("   后端日志: /tmp/backend-service.log")
    print("   Web日志: /tmp/web-service.log")
    
    print("\n🔄 维护命令:")
    print("   停止服务: pkill -f 'python.*(backend_v2|http.server)'")
    print("   查看日志: tail -f /tmp/backend-service.log")
    print("   测试API: curl http://43.134.76.150:8080/api/status")
    
    print("\n" + "=" * 50)
    
    # 保持脚本运行以维持子进程
    try:
        print("服务运行中... 按 Ctrl+C 停止所有服务")
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        print("\n正在停止服务...")
        backend_proc.terminate()
        web_proc.terminate()
        backend_proc.wait()
        web_proc.wait()
        print("服务已停止")

if __name__ == '__main__':
    main()