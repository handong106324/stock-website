#!/usr/bin/env python3
"""
股票投资网站测试服务器
提供简单的API接口用于测试
"""

from http.server import HTTPServer, BaseHTTPRequestHandler
import json
import time
from urllib.parse import urlparse, parse_qs

class StockAPIHandler(BaseHTTPRequestHandler):
    
    def do_GET(self):
        parsed_path = urlparse(self.path)
        path = parsed_path.path
        
        # 设置响应头
        self.send_response(200)
        self.send_header('Content-Type', 'application/json')
        self.send_header('Access-Control-Allow-Origin', '*')
        self.end_headers()
        
        # 路由处理
        if path == '/api/status':
            response = {
                "status": "running",
                "service": "stock-website-mvp",
                "version": "1.0.0",
                "timestamp": int(time.time() * 1000),
                "apis": [
                    "GET /api/status - 服务状态",
                    "GET /api/stocks - 股票列表",
                    "GET /api/quotes/000001.SH - 股票行情",
                    "POST /api/auth/login - 用户登录",
                    "GET /api/watchlist - 自选股"
                ]
            }
        elif path == '/api/stocks':
            response = {
                "stocks": [
                    {
                        "symbol": "000001.SH",
                        "name": "上证指数",
                        "market": "SH",
                        "industry": "指数",
                        "price": 3200.15,
                        "change": 15.25,
                        "changePercent": 0.48,
                        "volume": 35000000000,
                        "amount": 420000000000
                    },
                    {
                        "symbol": "600519.SH",
                        "name": "贵州茅台",
                        "market": "SH",
                        "industry": "白酒",
                        "price": 1750.50,
                        "change": -12.30,
                        "changePercent": -0.70,
                        "volume": 8500000,
                        "amount": 14875000000
                    },
                    {
                        "symbol": "300750.SZ",
                        "name": "宁德时代",
                        "market": "SZ",
                        "industry": "新能源",
                        "price": 210.80,
                        "change": 5.20,
                        "changePercent": 2.53,
                        "volume": 12500000,
                        "amount": 2635000000
                    }
                ]
            }
        elif path.startswith('/api/quotes/'):
            symbol = path.split('/')[-1]
            response = {
                "symbol": symbol,
                "name": "测试股票" if symbol == "TEST" else symbol,
                "open": 100.0,
                "high": 105.0,
                "low": 99.5,
                "close": 102.5,
                "volume": 1000000,
                "amount": 102500000,
                "timestamp": int(time.time() * 1000)
            }
        elif path == '/api/watchlist':
            response = {
                "watchlist": [
                    {"symbol": "000001.SH", "name": "上证指数", "addedAt": "2024-03-22"},
                    {"symbol": "600519.SH", "name": "贵州茅台", "addedAt": "2024-03-21"},
                    {"symbol": "300750.SZ", "name": "宁德时代", "addedAt": "2024-03-20"}
                ]
            }
        else:
            response = {
                "error": "Not Found",
                "message": f"API endpoint {path} not found",
                "availableEndpoints": [
                    "/api/status",
                    "/api/stocks",
                    "/api/quotes/{symbol}",
                    "/api/watchlist"
                ]
            }
        
        self.wfile.write(json.dumps(response, ensure_ascii=False).encode('utf-8'))
    
    def do_POST(self):
        parsed_path = urlparse(self.path)
        path = parsed_path.path
        
        # 读取请求体
        content_length = int(self.headers['Content-Length'])
        post_data = self.rfile.read(content_length)
        
        self.send_response(200)
        self.send_header('Content-Type', 'application/json')
        self.send_header('Access-Control-Allow-Origin', '*')
        self.end_headers()
        
        if path == '/api/auth/login':
            try:
                data = json.loads(post_data)
                response = {
                    "success": True,
                    "message": "登录成功",
                    "token": "demo-jwt-token-123456",
                    "user": {
                        "id": 1,
                        "username": data.get('username', 'testuser'),
                        "email": "user@stock.com",
                        "fullName": "测试用户"
                    }
                }
            except:
                response = {"success": False, "message": "登录失败"}
        else:
            response = {"error": "Not Found", "message": f"API endpoint {path} not found"}
        
        self.wfile.write(json.dumps(response, ensure_ascii=False).encode('utf-8'))
    
    def log_message(self, format, *args):
        # 简化日志输出
        print(f"[{time.strftime('%Y-%m-%d %H:%M:%S')}] {args[0]} {args[1]} {args[2]}")

def run_server(port=8080):
    server_address = ('', port)
    httpd = HTTPServer(server_address, StockAPIHandler)
    print(f"🚀 股票投资网站测试服务器已启动!")
    print(f"🌐 访问地址: http://localhost:{port}")
    print(f"📊 API文档: http://localhost:{port}/api/status")
    print(f"📈 股票列表: http://localhost:{port}/api/stocks")
    print(f"🔐 登录测试: POST http://localhost:{port}/api/auth/login")
    print(f"⭐ 自选股: http://localhost:{port}/api/watchlist")
    print("=" * 50)
    httpd.serve_forever()

if __name__ == '__main__':
    run_server(8080)