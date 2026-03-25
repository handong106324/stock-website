#!/usr/bin/env python3
"""
股票投资网站后端API服务器 V2
集成Tushare真实数据
"""

from http.server import HTTPServer, BaseHTTPRequestHandler
import json
import time
import logging
from urllib.parse import urlparse, parse_qs
from datetime import datetime
from tushare_client import TushareClient

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

class StockAPIHandlerV2(BaseHTTPRequestHandler):
    
    def __init__(self, *args, **kwargs):
        # 初始化Tushare客户端
        self.tushare_client = TushareClient()
        super().__init__(*args, **kwargs)
    
    def _set_headers(self, status_code=200):
        """设置HTTP响应头"""
        self.send_response(status_code)
        self.send_header('Content-Type', 'application/json; charset=utf-8')
        self.send_header('Access-Control-Allow-Origin', '*')
        self.send_header('Access-Control-Allow-Methods', 'GET, POST, OPTIONS')
        self.send_header('Access-Control-Allow-Headers', 'Content-Type, Authorization')
        self.end_headers()
    
    def do_OPTIONS(self):
        """处理OPTIONS请求（CORS预检）"""
        self._set_headers(200)
    
    def do_GET(self):
        """处理GET请求"""
        parsed_path = urlparse(self.path)
        path = parsed_path.path
        query_params = parse_qs(parsed_path.query)
        
        logger.info(f"GET请求: {path}")
        
        try:
            # 路由处理
            if path == '/api/status':
                self._handle_status()
            elif path == '/api/stocks':
                self._handle_stocks(query_params)
            elif path.startswith('/api/quotes/'):
                symbol = path.split('/')[-1]
                self._handle_quotes(symbol)
            elif path == '/api/watchlist':
                self._handle_watchlist()
            elif path == '/api/search':
                self._handle_search(query_params)
            elif path == '/api/search/suggest':
                self._handle_search_suggest(query_params)
            elif path.startswith('/api/history/'):
                symbol = path.split('/')[-1]
                self._handle_history(symbol, query_params)
            else:
                self._handle_not_found()
                
        except Exception as e:
            logger.error(f"处理请求失败: {e}", exc_info=True)
            self._handle_error(str(e))
    
    def do_POST(self):
        """处理POST请求"""
        parsed_path = urlparse(self.path)
        path = parsed_path.path
        
        logger.info(f"POST请求: {path}")
        
        try:
            # 读取请求体
            content_length = int(self.headers['Content-Length'])
            post_data = self.rfile.read(content_length)
            request_data = json.loads(post_data.decode('utf-8'))
            
            if path == '/api/auth/register':
                self._handle_register(request_data)
            elif path == '/api/auth/login':
                self._handle_login(request_data)
            elif path == '/api/auth/refresh':
                self._handle_refresh(request_data)
            elif path == '/api/watchlist/add':
                self._handle_watchlist_add(request_data)
            elif path == '/api/watchlist/remove':
                self._handle_watchlist_remove(request_data)
            else:
                self._handle_not_found()
                
        except json.JSONDecodeError:
            self._handle_error("无效的JSON数据")
        except Exception as e:
            logger.error(f"处理POST请求失败: {e}", exc_info=True)
            self._handle_error(str(e))
    
    def _handle_status(self):
        """处理状态查询"""
        response = {
            "status": "running",
            "service": "stock-website-v2",
            "version": "2.0.0",
            "timestamp": int(time.time() * 1000),
            "dataSource": "Tushare Pro (模拟模式)",
            "apis": [
                "GET /api/status - 服务状态",
                "GET /api/stocks - 股票列表",
                "GET /api/quotes/{symbol} - 股票行情",
                "GET /api/search?q={keyword} - 搜索股票",
                "GET /api/search/suggest?q={keyword} - 搜索建议",
                "GET /api/history/{symbol}?start=YYYYMMDD&end=YYYYMMDD - 历史数据",
                "POST /api/auth/register - 用户注册",
                "POST /api/auth/login - 用户登录",
                "POST /api/auth/refresh - 刷新令牌",
                "GET /api/watchlist - 自选股列表",
                "POST /api/watchlist/add - 添加自选股（支持名称搜索）",
                "POST /api/watchlist/remove - 移除自选股"
            ]
        }
        self._send_json(response)
    
    def _handle_stocks(self, query_params):
        """处理股票列表查询"""
        # 获取查询参数
        market = query_params.get('market', ['主板'])[0]
        limit = int(query_params.get('limit', [50])[0])
        page = int(query_params.get('page', [1])[0])
        
        # 获取股票数据
        stocks = self.tushare_client.get_stock_basic(market=market)
        
        # 分页处理
        start_idx = (page - 1) * limit
        end_idx = start_idx + limit
        paged_stocks = stocks[start_idx:end_idx]
        
        # 获取实时行情
        symbols = [stock['symbol'] for stock in paged_stocks]
        quotes = self.tushare_client.get_realtime_quotes(symbols)
        
        # 合并数据
        quote_dict = {quote['symbol']: quote for quote in quotes}
        for stock in paged_stocks:
            if stock['symbol'] in quote_dict:
                stock.update(quote_dict[stock['symbol']])
        
        response = {
            "stocks": paged_stocks,
            "pagination": {
                "page": page,
                "limit": limit,
                "total": len(stocks),
                "totalPages": (len(stocks) + limit - 1) // limit
            },
            "market": market,
            "timestamp": int(time.time() * 1000)
        }
        self._send_json(response)
    
    def _handle_quotes(self, symbol):
        """处理股票行情查询"""
        quotes = self.tushare_client.get_realtime_quotes([symbol])
        
        if quotes:
            response = {
                "quote": quotes[0],
                "symbol": symbol,
                "timestamp": int(time.time() * 1000)
            }
        else:
            response = {
                "error": "股票不存在或数据获取失败",
                "symbol": symbol
            }
        
        self._send_json(response)
    
    def _handle_search(self, query_params):
        """处理股票搜索"""
        keyword = query_params.get('q', [''])[0]
        limit = int(query_params.get('limit', [20])[0])
        
        # 修复编码问题
        if isinstance(keyword, bytes):
            keyword = keyword.decode('utf-8')
        
        if not keyword:
            self._send_json({"error": "请输入搜索关键词"})
            return
        
        logger.info(f"搜索股票: keyword={keyword}, limit={limit}")
        
        try:
            # 搜索股票
            results = self.tushare_client.search_stocks(keyword, limit=limit)
            logger.info(f"搜索到 {len(results)} 个结果")
            
            response = {
                "results": results,
                "keyword": keyword,
                "count": len(results),
                "timestamp": int(time.time() * 1000)
            }
            self._send_json(response)
        except Exception as e:
            logger.error(f"搜索股票失败: {e}", exc_info=True)
            self._handle_error(f"搜索失败: {str(e)}")
    
    def _handle_search_suggest(self, query_params):
        """处理搜索建议"""
        keyword = query_params.get('q', [''])[0]
        limit = int(query_params.get('limit', [10])[0])
        
        # 修复编码问题
        if isinstance(keyword, bytes):
            keyword = keyword.decode('utf-8')
        
        if not keyword or len(keyword) < 2:
            self._send_json({"suggestions": []})
            return
        
        logger.info(f"搜索建议: keyword={keyword}, limit={limit}")
        
        try:
            # 搜索股票
            results = self.tushare_client.search_stocks(keyword, limit=limit)
            logger.info(f"搜索建议找到 {len(results)} 个结果")
            
            # 格式化建议结果
            suggestions = []
            for stock in results:
                suggestion = {
                    "symbol": stock['symbol'],
                    "name": stock['name'],
                    "display": f"{stock['symbol']} - {stock['name']}",
                    "market": stock.get('market', ''),
                    "industry": stock.get('industry', '')
                }
                suggestions.append(suggestion)
            
            response = {
                "suggestions": suggestions,
                "keyword": keyword,
                "count": len(suggestions),
                "timestamp": int(time.time() * 1000)
            }
            self._send_json(response)
        except Exception as e:
            logger.error(f"搜索建议失败: {e}", exc_info=True)
            self._send_json({"suggestions": [], "error": str(e)})
    
    def _handle_history(self, symbol, query_params):
        """处理历史数据查询"""
        # 获取查询参数
        end_date = query_params.get('end', [datetime.now().strftime("%Y%m%d")])[0]
        start_date = query_params.get('start', ['20240101'])[0]
        
        # 获取历史数据
        history = self.tushare_client.get_daily_data(symbol, start_date, end_date)
        
        response = {
            "symbol": symbol,
            "history": history,
            "startDate": start_date,
            "endDate": end_date,
            "count": len(history),
            "timestamp": int(time.time() * 1000)
        }
        self._send_json(response)
    
    def _handle_watchlist(self):
        """处理自选股列表查询"""
        # 模拟数据 - 在实际应用中应该从数据库获取
        watchlist = [
            {"symbol": "000001.SZ", "name": "平安银行", "addedAt": "2024-01-01"},
            {"symbol": "000002.SZ", "name": "万科A", "addedAt": "2024-01-02"},
            {"symbol": "600036.SH", "name": "招商银行", "addedAt": "2024-01-03"}
        ]
        
        # 获取实时行情
        symbols = [item['symbol'] for item in watchlist]
        quotes = self.tushare_client.get_realtime_quotes(symbols)
        
        # 合并数据
        quote_dict = {quote['symbol']: quote for quote in quotes}
        for item in watchlist:
            if item['symbol'] in quote_dict:
                item.update(quote_dict[item['symbol']])
        
        response = {
            "watchlist": watchlist,
            "count": len(watchlist),
            "timestamp": int(time.time() * 1000)
        }
        self._send_json(response)
    
    def _handle_register(self, request_data):
        """处理用户注册"""
        # 模拟用户注册
        response = {
            "success": True,
            "message": "注册成功",
            "user": {
                "id": 1,
                "username": request_data.get('username'),
                "email": request_data.get('email'),
                "fullName": request_data.get('fullName', ''),
                "createdAt": datetime.now().isoformat()
            },
            "token": {
                "accessToken": "mock_access_token_" + str(int(time.time())),
                "refreshToken": "mock_refresh_token_" + str(int(time.time())),
                "expiresIn": 3600
            }
        }
        self._send_json(response)
    
    def _handle_login(self, request_data):
        """处理用户登录"""
        # 模拟用户登录
        response = {
            "success": True,
            "message": "登录成功",
            "user": {
                "id": 1,
                "username": "testuser",
                "email": "test@example.com",
                "fullName": "测试用户",
                "createdAt": "2024-01-01T00:00:00"
            },
            "token": {
                "accessToken": "mock_access_token_" + str(int(time.time())),
                "refreshToken": "mock_refresh_token_" + str(int(time.time())),
                "expiresIn": 3600
            }
        }
        self._send_json(response)
    
    def _handle_refresh(self, request_data):
        """处理令牌刷新"""
        response = {
            "success": True,
            "token": {
                "accessToken": "mock_access_token_" + str(int(time.time())),
                "refreshToken": "mock_refresh_token_" + str(int(time.time())),
                "expiresIn": 3600
            }
        }
        self._send_json(response)
    
    def _handle_watchlist_add(self, request_data):
        """处理添加自选股"""
        symbol = request_data.get('symbol')
        stock_name = request_data.get('stockName')
        
        # 如果提供了股票名称，尝试通过名称查找股票代码
        if stock_name and not symbol:
            # 搜索股票
            search_results = self.tushare_client.search_stocks(stock_name, limit=1)
            if search_results:
                symbol = search_results[0]['symbol']
                stock_name = search_results[0]['name']
            else:
                response = {
                    "success": False,
                    "message": f"未找到股票: {stock_name}",
                    "error": "STOCK_NOT_FOUND"
                }
                self._send_json(response)
                return
        
        # 验证股票是否存在
        if symbol:
            # 检查股票是否存在
            quotes = self.tushare_client.get_realtime_quotes([symbol])
            if not quotes:
                response = {
                    "success": False,
                    "message": f"股票代码不存在: {symbol}",
                    "error": "INVALID_SYMBOL"
                }
                self._send_json(response)
                return
            
            # 获取股票名称
            if not stock_name:
                # 搜索股票信息
                search_results = self.tushare_client.search_stocks(symbol, limit=1)
                if search_results:
                    stock_name = search_results[0]['name']
                else:
                    stock_name = symbol
        
        response = {
            "success": True,
            "message": f"已添加 {stock_name} ({symbol}) 到自选股",
            "symbol": symbol,
            "stockName": stock_name,
            "addedAt": datetime.now().isoformat()
        }
        self._send_json(response)
    
    def _handle_watchlist_remove(self, request_data):
        """处理移除自选股"""
        symbol = request_data.get('symbol')
        
        response = {
            "success": True,
            "message": f"已从自选股移除 {symbol}",
            "symbol": symbol,
            "removedAt": datetime.now().isoformat()
        }
        self._send_json(response)
    
    def _handle_not_found(self):
        """处理404错误"""
        response = {
            "error": "接口不存在",
            "path": self.path,
            "timestamp": int(time.time() * 1000)
        }
        self._set_headers(404)
        self._send_json(response)
    
    def _handle_error(self, error_message):
        """处理错误"""
        response = {
            "error": error_message,
            "timestamp": int(time.time() * 1000)
        }
        self._set_headers(500)
        self._send_json(response)
    
    def _send_json(self, data):
        """发送JSON响应"""
        json_data = json.dumps(data, ensure_ascii=False, indent=2)
        self._set_headers()
        self.wfile.write(json_data.encode('utf-8'))


def run_server(port=8080):
    """启动服务器"""
    server_address = ('', port)
    httpd = HTTPServer(server_address, StockAPIHandlerV2)
    
    logger.info(f"🚀 股票投资网站后端API服务器 V2 已启动")
    logger.info(f"📡 监听端口: {port}")
    logger.info(f"🔗 访问地址: http://localhost:{port}/api/status")
    logger.info(f"📊 数据源: Tushare Pro (模拟模式)")
    logger.info(f"📝 按 Ctrl+C 停止服务器")
    
    try:
        httpd.serve_forever()
    except KeyboardInterrupt:
        logger.info("服务器正常关闭")
    except Exception as e:
        logger.error(f"服务器异常: {e}")


if __name__ == '__main__':
    run_server(8080)