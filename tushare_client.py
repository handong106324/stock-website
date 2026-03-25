#!/usr/bin/env python3
"""
Tushare客户端服务
用于获取真实的A股市场数据
"""

import os
import json
import time
import logging
from datetime import datetime, timedelta
from typing import List, Dict, Any, Optional
import hashlib
import pickle

# 配置日志
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

class TushareClient:
    """Tushare API客户端"""
    
    def __init__(self, token: str = None, cache_dir: str = "/tmp/tushare_cache"):
        """
        初始化Tushare客户端
        
        Args:
            token: Tushare API Token
            cache_dir: 缓存目录
        """
        self.token = token or os.getenv("TUSHARE_TOKEN")
        self.cache_dir = cache_dir
        self._init_cache()
        self._init_tushare()
        
    def _init_tushare(self):
        """初始化Tushare库"""
        try:
            import tushare as ts
            if self.token:
                ts.set_token(self.token)
                self.pro = ts.pro_api()
                logger.info("Tushare客户端初始化成功")
            else:
                logger.warning("未设置Tushare Token，使用模拟模式")
                self.pro = None
        except ImportError:
            logger.error("未安装tushare库，使用模拟模式")
            self.pro = None
        except Exception as e:
            logger.error(f"Tushare初始化失败: {e}")
            self.pro = None
    
    def _init_cache(self):
        """初始化缓存目录"""
        os.makedirs(self.cache_dir, exist_ok=True)
    
    def _get_cache_key(self, func_name: str, params: Dict) -> str:
        """生成缓存键"""
        param_str = json.dumps(params, sort_keys=True)
        key = f"{func_name}:{hashlib.md5(param_str.encode()).hexdigest()}"
        return key
    
    def _get_cache_file(self, key: str) -> str:
        """获取缓存文件路径"""
        return os.path.join(self.cache_dir, f"{key}.pkl")
    
    def _load_from_cache(self, key: str, ttl_seconds: int = 300) -> Optional[Any]:
        """从缓存加载数据"""
        cache_file = self._get_cache_file(key)
        
        if not os.path.exists(cache_file):
            return None
        
        try:
            with open(cache_file, 'rb') as f:
                cached_data = pickle.load(f)
            
            # 检查缓存是否过期
            cache_time = cached_data.get('timestamp')
            if cache_time and time.time() - cache_time > ttl_seconds:
                os.remove(cache_file)
                return None
            
            logger.debug(f"从缓存加载数据: {key}")
            return cached_data.get('data')
        except Exception as e:
            logger.warning(f"加载缓存失败: {e}")
            return None
    
    def _save_to_cache(self, key: str, data: Any):
        """保存数据到缓存"""
        try:
            cache_file = self._get_cache_file(key)
            cache_data = {
                'timestamp': time.time(),
                'data': data
            }
            with open(cache_file, 'wb') as f:
                pickle.dump(cache_data, f)
            logger.debug(f"数据保存到缓存: {key}")
        except Exception as e:
            logger.warning(f"保存缓存失败: {e}")
    
    def get_stock_basic(self, market: str = "主板", list_status: str = "L") -> List[Dict]:
        """
        获取股票基本信息
        
        Args:
            market: 市场类型 (主板/创业板/科创板)
            list_status: 上市状态 (L上市 D退市 P暂停上市)
        
        Returns:
            股票基本信息列表
        """
        cache_key = self._get_cache_key("stock_basic", {"market": market, "list_status": list_status})
        
        # 尝试从缓存加载（缓存7天）
        cached_data = self._load_from_cache(cache_key, ttl_seconds=7*24*3600)
        if cached_data:
            return cached_data
        
        if self.pro:
            try:
                # 调用真实Tushare API
                df = self.pro.stock_basic(
                    exchange='',
                    list_status=list_status,
                    fields='ts_code,symbol,name,area,industry,market,list_date'
                )
                
                # 过滤市场类型
                if market == "主板":
                    df = df[~df['market'].isin(['创业板', '科创板'])]
                elif market == "创业板":
                    df = df[df['market'] == '创业板']
                elif market == "科创板":
                    df = df[df['market'] == '科创板']
                
                # 转换为字典列表
                stocks = []
                for _, row in df.iterrows():
                    stock = {
                        'symbol': row['ts_code'],
                        'code': row['symbol'],
                        'name': row['name'],
                        'region': row['area'],
                        'industry': row['industry'],
                        'market': row['market'],
                        'listDate': row['list_date'],
                        'type': 'stock'
                    }
                    stocks.append(stock)
                
                # 保存到缓存
                self._save_to_cache(cache_key, stocks)
                return stocks
                
            except Exception as e:
                logger.error(f"获取股票基本信息失败: {e}")
        
        # 模拟数据（备用）
        return self._get_mock_stock_basic(market)
    
    def get_realtime_quotes(self, symbols: List[str]) -> List[Dict]:
        """
        获取实时行情数据
        
        Args:
            symbols: 股票代码列表
        
        Returns:
            实时行情数据列表
        """
        if not symbols:
            return []
        
        cache_key = self._get_cache_key("realtime_quotes", {"symbols": sorted(symbols)})
        
        # 尝试从缓存加载（缓存1分钟）
        cached_data = self._load_from_cache(cache_key, ttl_seconds=60)
        if cached_data:
            return cached_data
        
        if self.pro:
            try:
                # 调用真实Tushare API
                # 注意：实时数据接口可能需要不同的调用方式
                # 这里使用日线数据作为示例
                today = datetime.now().strftime("%Y%m%d")
                
                quotes = []
                for symbol in symbols:
                    try:
                        df = self.pro.daily(
                            ts_code=symbol,
                            trade_date=today
                        )
                        
                        if not df.empty:
                            row = df.iloc[0]
                            quote = {
                                'symbol': symbol,
                                'open': float(row['open']),
                                'high': float(row['high']),
                                'low': float(row['low']),
                                'close': float(row['close']),
                                'prevClose': float(row['pre_close']),
                                'change': float(row['change']),
                                'changePercent': float(row['pct_chg']),
                                'volume': float(row['vol']),
                                'amount': float(row['amount']),
                                'tradeDate': row['trade_date'],
                                'updateTime': datetime.now().strftime("%H:%M:%S")
                            }
                            quotes.append(quote)
                    except Exception as e:
                        logger.warning(f"获取股票 {symbol} 行情失败: {e}")
                        continue
                
                # 保存到缓存
                self._save_to_cache(cache_key, quotes)
                return quotes
                
            except Exception as e:
                logger.error(f"获取实时行情失败: {e}")
        
        # 模拟数据（备用）
        return self._get_mock_realtime_quotes(symbols)
    
    def get_daily_data(self, symbol: str, start_date: str, end_date: str) -> List[Dict]:
        """
        获取日K线数据
        
        Args:
            symbol: 股票代码
            start_date: 开始日期 (YYYYMMDD)
            end_date: 结束日期 (YYYYMMDD)
        
        Returns:
            日K线数据列表
        """
        cache_key = self._get_cache_key("daily_data", {
            "symbol": symbol, 
            "start_date": start_date, 
            "end_date": end_date
        })
        
        # 尝试从缓存加载（缓存1小时）
        cached_data = self._load_from_cache(cache_key, ttl_seconds=3600)
        if cached_data:
            return cached_data
        
        if self.pro:
            try:
                df = self.pro.daily(
                    ts_code=symbol,
                    start_date=start_date,
                    end_date=end_date
                )
                
                # 转换为字典列表
                daily_data = []
                for _, row in df.iterrows():
                    data = {
                        'date': row['trade_date'],
                        'open': float(row['open']),
                        'high': float(row['high']),
                        'low': float(row['low']),
                        'close': float(row['close']),
                        'volume': float(row['vol']),
                        'amount': float(row['amount']),
                        'change': float(row['change']),
                        'changePercent': float(row['pct_chg'])
                    }
                    daily_data.append(data)
                
                # 按日期排序
                daily_data.sort(key=lambda x: x['date'])
                
                # 保存到缓存
                self._save_to_cache(cache_key, daily_data)
                return daily_data
                
            except Exception as e:
                logger.error(f"获取日K线数据失败: {e}")
        
        # 模拟数据（备用）
        return self._get_mock_daily_data(symbol, start_date, end_date)
    
    def search_stocks(self, keyword: str, limit: int = 20) -> List[Dict]:
        """
        搜索股票
        
        Args:
            keyword: 搜索关键词（代码或名称）
            limit: 返回结果数量限制
        
        Returns:
            搜索结果列表
        """
        logger.info(f"搜索股票: keyword={keyword}, limit={limit}")
        
        try:
            # 获取所有股票
            all_stocks = self.get_stock_basic()
            logger.info(f"获取到 {len(all_stocks)} 只股票基本信息")
            
            # 搜索逻辑
            results = []
            keyword_lower = keyword.lower()
            
            for stock in all_stocks:
                # 匹配代码或名称
                if (keyword_lower in stock['code'].lower() or 
                    keyword_lower in stock['name'].lower() or
                    keyword_lower in stock['symbol'].lower()):
                    
                    logger.info(f"匹配到股票: {stock['symbol']} {stock['name']}")
                    
                    # 获取实时行情
                    try:
                        quotes = self.get_realtime_quotes([stock['symbol']])
                        if quotes:
                            stock.update(quotes[0])
                            logger.info(f"获取到行情: {stock['symbol']} 价格={stock.get('close')}")
                    except Exception as e:
                        logger.warning(f"获取股票 {stock['symbol']} 行情失败: {e}")
                    
                    results.append(stock)
                    
                    if len(results) >= limit:
                        break
            
            logger.info(f"搜索完成，找到 {len(results)} 个结果")
            return results
            
        except Exception as e:
            logger.error(f"搜索股票失败: {e}", exc_info=True)
            # 返回空列表而不是抛出异常
            return []
    
    def _get_mock_stock_basic(self, market: str) -> List[Dict]:
        """获取模拟股票基本信息"""
        mock_stocks = [
            {
                'symbol': '000001.SZ',
                'code': '000001',
                'name': '平安银行',
                'region': '广东',
                'industry': '银行',
                'market': '主板',
                'listDate': '19910403',
                'type': 'stock'
            },
            {
                'symbol': '000002.SZ',
                'code': '000002',
                'name': '万科A',
                'region': '广东',
                'industry': '房地产',
                'market': '主板',
                'listDate': '19910129',
                'type': 'stock'
            },
            {
                'symbol': '600000.SH',
                'code': '600000',
                'name': '浦发银行',
                'region': '上海',
                'industry': '银行',
                'market': '主板',
                'listDate': '19991110',
                'type': 'stock'
            },
            {
                'symbol': '600036.SH',
                'code': '600036',
                'name': '招商银行',
                'region': '广东',
                'industry': '银行',
                'market': '主板',
                'listDate': '20020409',
                'type': 'stock'
            },
            {
                'symbol': '300750.SZ',
                'code': '300750',
                'name': '宁德时代',
                'region': '福建',
                'industry': '电气设备',
                'market': '创业板',
                'listDate': '20180611',
                'type': 'stock'
            }
        ]
        
        # 过滤市场类型
        if market == "主板":
            return [s for s in mock_stocks if s['market'] == '主板']
        elif market == "创业板":
            return [s for s in mock_stocks if s['market'] == '创业板']
        else:
            return mock_stocks
    
    def _get_mock_realtime_quotes(self, symbols: List[str]) -> List[Dict]:
        """获取模拟实时行情数据"""
        import random
        from datetime import datetime
        
        quotes = []
        base_prices = {
            '000001.SZ': 10.5,
            '000002.SZ': 8.2,
            '600000.SH': 7.8,
            '600036.SH': 32.5,
            '300750.SZ': 180.3
        }
        
        for symbol in symbols:
            base_price = base_prices.get(symbol, 10.0)
            
            # 生成随机波动
            change_percent = random.uniform(-5, 5)
            change = base_price * change_percent / 100
            current_price = base_price + change
            
            quote = {
                'symbol': symbol,
                'open': round(base_price * random.uniform(0.98, 1.02), 2),
                'high': round(current_price * random.uniform(1.0, 1.03), 2),
                'low': round(current_price * random.uniform(0.97, 1.0), 2),
                'close': round(current_price, 2),
                'prevClose': round(base_price, 2),
                'change': round(change, 2),
                'changePercent': round(change_percent, 2),
                'volume': random.randint(1000000, 50000000),
                'amount': random.randint(50000000, 2000000000),
                'tradeDate': datetime.now().strftime("%Y%m%d"),
                'updateTime': datetime.now().strftime("%H:%M:%S")
            }
            quotes.append(quote)
        
        return quotes
    
    def _get_mock_daily_data(self, symbol: str, start_date: str, end_date: str) -> List[Dict]:
        """获取模拟日K线数据"""
        import random
        from datetime import datetime, timedelta
        
        # 解析日期
        start = datetime.strptime(start_date, "%Y%m%d")
        end = datetime.strptime(end_date, "%Y%m%d")
        
        daily_data = []
        current = start
        base_price = 10.0
        
        while current <= end:
            # 生成随机价格
            open_price = base_price * random.uniform(0.95, 1.05)
            close_price = open_price * random.uniform(0.97, 1.03)
            high_price = max(open_price, close_price) * random.uniform(1.0, 1.05)
            low_price = min(open_price, close_price) * random.uniform(0.95, 1.0)
            
            data = {
                'date': current.strftime("%Y%m%d"),
                'open': round(open_price, 2),
                'high': round(high_price, 2),
                'low': round(low_price, 2),
                'close': round(close_price, 2),
                'volume': random.randint(1000000, 50000000),
                'amount': random.randint(50000000, 2000000000),
                'change': round(close_price - base_price, 2),
                'changePercent': round((close_price - base_price) / base_price * 100, 2)
            }
            daily_data.append(data)
            
            # 更新基础价格
            base_price = close_price
            current += timedelta(days=1)
        
        return daily_data


# 测试函数
def test_tushare_client():
    """测试Tushare客户端"""
    print("🧪 测试Tushare客户端...")
    
    # 创建客户端（使用模拟模式）
    client = TushareClient()
    
    # 测试获取股票基本信息
    print("1. 测试获取股票基本信息...")
    stocks = client.get_stock_basic()
    print(f"   获取到 {len(stocks)} 只股票")
    for stock in stocks[:3]:
        print(f"   - {stock['symbol']} {stock['name']}")
    
    # 测试获取实时行情
    print("\n2. 测试获取实时行情...")
    symbols = ['000001.SZ', '000002.SZ', '600000.SH']
    quotes = client.get_realtime_quotes(symbols)
    print(f"   获取到 {len(quotes)} 只股票的行情")
    for quote in quotes:
        print(f"   - {quote['symbol']}: {quote['close']} ({quote['changePercent']}%)")
    
    # 测试搜索股票
    print("\n3. 测试搜索股票...")
    results = client.search_stocks("银行", limit=3)
    print(f"   搜索到 {len(results)} 只相关股票")
    for stock in results:
        print(f"   - {stock['symbol']} {stock['name']}")
    
    # 测试获取历史数据
    print("\n4. 测试获取历史数据...")
    history = client.get_daily_data('000001.SZ', '20240101', '20240110')
    print(f"   获取到 {len(history)} 天的历史数据")
    if history:
        print(f"   最近一天: {history[-1]['date']} 收盘价: {history[-1]['close']}")
    
    print("\n✅ Tushare客户端测试完成")


if __name__ == "__main__":
    test_tushare_client()