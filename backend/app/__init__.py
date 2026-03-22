"""
股票投资网站后端应用
"""

import os
from flask import Flask
from flask_sqlalchemy import SQLAlchemy
from flask_jwt_extended import JWTManager
from flask_cors import CORS
from flask_caching import Cache
from flask_mail import Mail
from flask_socketio import SocketIO

# 初始化扩展
db = SQLAlchemy()
jwt = JWTManager()
cache = Cache()
mail = Mail()
socketio = SocketIO()

def create_app(config_name=None):
    """应用工厂函数"""
    app = Flask(__name__)
    
    # 加载配置
    if config_name is None:
        config_name = os.environ.get('FLASK_CONFIG', 'development')
    
    from config import config
    app.config.from_object(config[config_name])
    
    # 初始化扩展
    db.init_app(app)
    jwt.init_app(app)
    cache.init_app(app)
    mail.init_app(app)
    socketio.init_app(app, cors_allowed_origins="*")
    
    # 配置CORS
    CORS(app, resources={
        r"/api/*": {
            "origins": app.config['CORS_ORIGINS'],
            "methods": ["GET", "POST", "PUT", "DELETE", "OPTIONS"],
            "allow_headers": ["Content-Type", "Authorization"],
            "supports_credentials": True
        }
    })
    
    # 注册蓝图
    register_blueprints(app)
    
    # 注册错误处理器
    register_error_handlers(app)
    
    # 注册命令行命令
    register_commands(app)
    
    # 注册上下文处理器
    register_context_processors(app)
    
    # 注册SocketIO事件
    register_socketio_events()
    
    return app

def register_blueprints(app):
    """注册蓝图"""
    from .routes.auth import auth_bp
    from .routes.stocks import stocks_bp
    from .routes.watchlists import watchlists_bp
    from .routes.portfolios import portfolios_bp
    from .routes.quotes import quotes_bp
    from .routes.admin import admin_bp
    
    # API蓝图
    api_prefix = app.config['API_PREFIX']
    api_version = app.config['API_VERSION']
    base_url = f"{api_prefix}/{api_version}"
    
    app.register_blueprint(auth_bp, url_prefix=f"{base_url}/auth")
    app.register_blueprint(stocks_bp, url_prefix=f"{base_url}/stocks")
    app.register_blueprint(watchlists_bp, url_prefix=f"{base_url}/watchlists")
    app.register_blueprint(portfolios_bp, url_prefix=f"{base_url}/portfolios")
    app.register_blueprint(quotes_bp, url_prefix=f"{base_url}/quotes")
    app.register_blueprint(admin_bp, url_prefix=f"{base_url}/admin")

def register_error_handlers(app):
    """注册错误处理器"""
    from .utils.errors import (
        handle_validation_error,
        handle_auth_error,
        handle_not_found_error,
        handle_internal_error
    )
    
    app.register_error_handler(400, handle_validation_error)
    app.register_error_handler(401, handle_auth_error)
    app.register_error_handler(403, handle_auth_error)
    app.register_error_handler(404, handle_not_found_error)
    app.register_error_handler(500, handle_internal_error)

def register_commands(app):
    """注册命令行命令"""
    from .commands import init_db, create_admin, seed_data, clear_cache
    
    app.cli.add_command(init_db)
    app.cli.add_command(create_admin)
    app.cli.add_command(seed_data)
    app.cli.add_command(clear_cache)

def register_context_processors(app):
    """注册上下文处理器"""
    @app.context_processor
    def inject_config():
        """注入配置到模板"""
        return dict(
            app_name="股票投资网站",
            app_version="1.0.0"
        )

def register_socketio_events():
    """注册SocketIO事件"""
    from .services.socketio_service import (
        handle_connect,
        handle_disconnect,
        handle_subscribe_stock,
        handle_unsubscribe_stock
    )
    
    socketio.on_event('connect', handle_connect)
    socketio.on_event('disconnect', handle_disconnect)
    socketio.on_event('subscribe_stock', handle_subscribe_stock)
    socketio.on_event('unsubscribe_stock', handle_unsubscribe_stock)