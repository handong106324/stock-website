#!/usr/bin/env python3
"""
股票投资网站后端启动脚本
"""

import os
import sys
from pathlib import Path

# 添加项目根目录到Python路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from app import create_app
from app.models import db
from app.utils.logger import setup_logging

def main():
    """主函数"""
    # 设置日志
    setup_logging()
    
    # 创建应用
    app = create_app()
    
    # 获取配置
    config_name = os.environ.get('FLASK_CONFIG', 'development')
    
    # 如果是开发环境，创建数据库表
    if config_name == 'development':
        with app.app_context():
            db.create_all()
            print("数据库表创建完成")
    
    # 启动应用
    host = os.environ.get('FLASK_HOST', '0.0.0.0')
    port = int(os.environ.get('FLASK_PORT', 5000))
    debug = os.environ.get('FLASK_DEBUG', 'True').lower() == 'true'
    
    print(f"启动股票投资网站后端...")
    print(f"环境: {config_name}")
    print(f"地址: http://{host}:{port}")
    print(f"调试模式: {debug}")
    print(f"API文档: http://{host}:{port}/api/docs")
    
    app.run(host=host, port=port, debug=debug)

if __name__ == '__main__':
    main()