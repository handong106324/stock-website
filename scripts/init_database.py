#!/usr/bin/env python3
"""
数据库初始化脚本
用于创建数据库表结构和插入初始数据
"""

import os
import sys
from pathlib import Path

# 添加项目根目录到Python路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from backend.app import create_app, db
from backend.app.models import (
    User, Stock, StockQuote, Watchlist, WatchlistStock,
    Portfolio, PortfolioPosition, Transaction
)
from backend.app.services.stock_service import StockService
from backend.app.utils.logger import setup_logging
import pandas as pd
from datetime import datetime, timedelta
import random

def init_database():
    """初始化数据库"""
    print("开始初始化数据库...")
    
    # 创建应用
    app = create_app()
    
    with app.app_context():
        # 创建所有表
        print("创建数据库表...")
        db.create_all()
        print("数据库表创建完成")
        
        # 插入初始数据
        print("插入初始数据...")
        insert_initial_data()
        
        print("数据库初始化完成！")

def insert_initial_data():
    """插入初始数据"""
    
    # 1. 创建测试用户
    print("创建测试用户...")
    users = [
        User(
            username='admin',
            email='admin@stock.com',
            password_hash='$2b$12$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW',  # password: admin123
            is_active=True,
            is_admin=True
        ),
        User(
            username='testuser',
            email='test@stock.com',
            password_hash='$2b$12$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW',  # password: admin123
            is_active=True,
            is_admin=False
        )
    ]
    
    for user in users:
        if not User.query.filter_by(username=user.username).first():
            db.session.add(user)
    
    db.session.commit()
    print(f"创建了 {len(users)} 个用户")
    
    # 2. 创建股票数据
    print("创建股票数据...")
    stocks_data = [
        # 沪深300成分股示例
        {'symbol': '000001', 'name': '平安银行', 'market': 'SZ', 'industry': '银行'},
        {'symbol': '000002', 'name': '万科A', 'market': 'SZ', 'industry': '房地产'},
        {'symbol': '000858', 'name': '五粮液', 'market': 'SZ', 'industry': '食品饮料'},
        {'symbol': '000333', 'name': '美的集团', 'market': 'SZ', 'industry': '家用电器'},
        {'symbol': '000651', 'name': '格力电器', 'market': 'SZ', 'industry': '家用电器'},
        {'symbol': '600519', 'name': '贵州茅台', 'market': 'SH', 'industry': '食品饮料'},
        {'symbol': '600036', 'name': '招商银行', 'market': 'SH', 'industry': '银行'},
        {'symbol': '601318', 'name': '中国平安', 'market': 'SH', 'industry': '非银金融'},
        {'symbol': '600276', 'name': '恒瑞医药', 'market': 'SH', 'industry': '医药生物'},
        {'symbol': '600887', 'name': '伊利股份', 'market': 'SH', 'industry': '食品饮料'},
        {'symbol': '601888', 'name': '中国中免', 'market': 'SH', 'industry': '商贸零售'},
        {'symbol': '300750', 'name': '宁德时代', 'market': 'SZ', 'industry': '电力设备'},
        {'symbol': '002415', 'name': '海康威视', 'market': 'SZ', 'industry': '计算机'},
        {'symbol': '002475', 'name': '立讯精密', 'market': 'SZ', 'industry': '电子'},
        {'symbol': '300059', 'name': '东方财富', 'market': 'SZ', 'industry': '非银金融'},
    ]
    
    stocks = []
    for data in stocks_data:
        stock = Stock.query.filter_by(symbol=data['symbol']).first()
        if not stock:
            stock = Stock(
                symbol=data['symbol'],
                name=data['name'],
                market=data['market'],
                industry=data['industry'],
                listing_date=datetime.now() - timedelta(days=365*5),
                total_shares=random.randint(1000000000, 10000000000),
                float_shares=random.randint(500000000, 5000000000),
                is_active=True
            )
            stocks.append(stock)
            db.session.add(stock)
    
    db.session.commit()
    print(f"创建了 {len(stocks)} 只股票")
    
    # 3. 创建股票行情数据
    print("创建股票行情数据...")
    today = datetime.now().date()
    
    for stock in stocks:
        # 创建今天的行情数据
        base_price = random.uniform(10, 500)
        change_percent = random.uniform(-0.05, 0.05)
        
        quote = StockQuote(
            stock_id=stock.id,
            date=today,
            open_price=base_price * (1 + random.uniform(-0.02, 0.02)),
            close_price=base_price * (1 + change_percent),
            high_price=base_price * (1 + random.uniform(0, 0.05)),
            low_price=base_price * (1 + random.uniform(-0.05, 0)),
            volume=random.randint(1000000, 100000000),
            amount=random.uniform(10000000, 1000000000),
            change=base_price * change_percent,
            change_percent=change_percent * 100,
            turnover_rate=random.uniform(0.5, 5.0),
            pe_ratio=random.uniform(10, 50),
            pb_ratio=random.uniform(1, 5),
            market_cap=random.uniform(10000000000, 1000000000000),
            float_market_cap=random.uniform(5000000000, 500000000000)
        )
        db.session.add(quote)
    
    db.session.commit()
    print(f"创建了 {len(stocks)} 条行情数据")
    
    # 4. 创建自选股
    print("创建自选股数据...")
    test_user = User.query.filter_by(username='testuser').first()
    
    if test_user:
        # 创建默认自选股
        default_watchlist = Watchlist(
            user_id=test_user.id,
            name='默认自选股',
            description='系统创建的默认自选股',
            is_default=True
        )
        db.session.add(default_watchlist)
        db.session.commit()
        
        # 添加股票到自选股
        watchlist_stocks = []
        for i, stock in enumerate(stocks[:5]):  # 添加前5只股票
            watchlist_stock = WatchlistStock(
                watchlist_id=default_watchlist.id,
                stock_id=stock.id,
                order_index=i
            )
            watchlist_stocks.append(watchlist_stock)
            db.session.add(watchlist_stock)
        
        db.session.commit()
        print(f"创建了1个自选股，包含 {len(watchlist_stocks)} 只股票")
    
    # 5. 创建投资组合
    print("创建投资组合数据...")
    if test_user:
        portfolio = Portfolio(
            user_id=test_user.id,
            name='我的投资组合',
            description='测试投资组合',
            initial_capital=100000.00,
            current_value=105000.00,
            total_profit=5000.00,
            total_profit_percent=5.0,
            is_default=True
        )
        db.session.add(portfolio)
        db.session.commit()
        
        # 添加持仓
        positions = []
        for i, stock in enumerate(stocks[:3]):  # 添加前3只股票
            position = PortfolioPosition(
                portfolio_id=portfolio.id,
                stock_id=stock.id,
                quantity=random.randint(100, 1000),
                avg_cost=random.uniform(10, 100),
                current_price=StockQuote.query.filter_by(stock_id=stock.id).first().close_price,
                market_value=0,  # 会在下面计算
                profit=0,  # 会在下面计算
                profit_percent=0  # 会在下面计算
            )
            
            # 计算市值和盈亏
            position.market_value = position.quantity * position.current_price
            position.profit = (position.current_price - position.avg_cost) * position.quantity
            position.profit_percent = (position.current_price - position.avg_cost) / position.avg_cost * 100
            
            positions.append(position)
            db.session.add(position)
        
        db.session.commit()
        print(f"创建了1个投资组合，包含 {len(positions)} 个持仓")
        
        # 创建交易记录
        print("创建交易记录...")
        transactions = []
        for position in positions:
            # 买入交易
            buy_transaction = Transaction(
                portfolio_id=portfolio.id,
                stock_id=position.stock_id,
                type='buy',
                quantity=position.quantity,
                price=position.avg_cost,
                amount=position.quantity * position.avg_cost,
                fee=position.quantity * position.avg_cost * 0.0003,  # 0.03%手续费
                tax=0,
                transaction_date=datetime.now() - timedelta(days=30),
                status='completed'
            )
            transactions.append(buy_transaction)
            db.session.add(buy_transaction)
        
        db.session.commit()
        print(f"创建了 {len(transactions)} 条交易记录")
    
    print("初始数据插入完成！")

def update_stock_quotes():
    """更新股票行情数据（模拟实时更新）"""
    print("更新股票行情数据...")
    
    app = create_app()
    
    with app.app_context():
        # 获取所有活跃股票
        stocks = Stock.query.filter_by(is_active=True).all()
        
        for stock in stocks:
            # 获取最新行情
            latest_quote = StockQuote.query.filter_by(stock_id=stock.id)\
                .order_by(StockQuote.date.desc()).first()
            
            if latest_quote:
                # 模拟价格波动
                change_percent = random.uniform(-0.03, 0.03)
                new_close = latest_quote.close_price * (1 + change_percent)
                new_high = max(latest_quote.high_price, new_close * (1 + random.uniform(0, 0.02)))
                new_low = min(latest_quote.low_price, new_close * (1 - random.uniform(0, 0.02)))
                
                # 创建新行情记录
                new_quote = StockQuote(
                    stock_id=stock.id,
                    date=datetime.now().date(),
                    open_price=latest_quote.close_price,
                    close_price=new_close,
                    high_price=new_high,
                    low_price=new_low,
                    volume=random.randint(1000000, 100000000),
                    amount=random.uniform(10000000, 1000000000),
                    change=new_close - latest_quote.close_price,
                    change_percent=change_percent * 100,
                    turnover_rate=random.uniform(0.5, 5.0),
                    pe_ratio=latest_quote.pe_ratio * (1 + random.uniform(-0.05, 0.05)),
                    pb_ratio=latest_quote.pb_ratio * (1 + random.uniform(-0.05, 0.05)),
                    market_cap=latest_quote.market_cap * (1 + change_percent),
                    float_market_cap=latest_quote.float_market_cap * (1 + change_percent)
                )
                db.session.add(new_quote)
        
        db.session.commit()
        print(f"更新了 {len(stocks)} 只股票的行情数据")

def main():
    """主函数"""
    try:
        # 设置日志
        setup_logging()
        
        # 初始化数据库
        init_database()
        
        # 更新行情数据
        update_stock_quotes()
        
        print("=" * 50)
        print("数据库初始化成功！")
        print("=" * 50)
        print("测试用户信息：")
        print("  用户名: admin / testuser")
        print("  密码: admin123")
        print("  管理员邮箱: admin@stock.com")
        print("  测试用户邮箱: test@stock.com")
        print("=" * 50)
        
    except Exception as e:
        print(f"数据库初始化失败: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)

if __name__ == '__main__':
    main()