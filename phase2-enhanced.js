// phase2-enhanced.js - 第二阶段增强版测试页面的JavaScript功能

const API_BASE = 'http://43.134.76.150:8080/api';

function showResult(elementId, message, type = 'info') {
    const element = document.getElementById(elementId);
    element.innerHTML = message;
    element.className = 'test-result ' + type;
}

function formatStockData(stock) {
    const changeClass = stock.changePercent >= 0 ? 'positive' : 'negative';
    const changeSign = stock.changePercent >= 0 ? '+' : '';
    
    return `
        <tr>
            <td><strong>${stock.symbol}</strong></td>
            <td>${stock.name}</td>
            <td>${stock.close || stock.price || 'N/A'}</td>
            <td class="${changeClass}">${changeSign}${stock.changePercent || 0}%</td>
            <td>${(stock.volume / 10000).toFixed(0)}万</td>
            <td>
                <button class="btn" style="padding: 5px 10px; font-size: 0.8rem;" 
                        onclick="viewStockDetail('${stock.symbol}')">详情</button>
                <button class="btn btn-secondary" style="padding: 5px 10px; font-size: 0.8rem;" 
                        onclick="addToWatchlist('${stock.symbol}')">加自选</button>
            </td>
        </tr>
    `;
}

// API测试函数
function testAPIStatus() {
    showResult('api-status', '测试中...', 'info');
    
    fetch(`${API_BASE}/status`)
        .then(response => response.json())
        .then(data => {
            showResult('api-status', 
                `✅ API状态正常<br>
                服务: ${data.service}<br>
                版本: ${data.version}<br>
                数据源: ${data.dataSource}<br>
                状态: ${data.status}`, 'success');
        })
        .catch(error => {
            showResult('api-status', 
                `❌ API连接失败: ${error.message}`, 'error');
        });
}

function testAllAPIs() {
    showResult('api-status', '测试所有API接口...', 'info');
    
    const tests = [
        { name: '状态接口', url: '/status' },
        { name: '股票列表', url: '/stocks?limit=5' },
        { name: '实时行情', url: '/quotes/000001.SZ' },
        { name: '股票搜索', url: '/search?q=银行&limit=3' }
    ];
    
    let results = [];
    let completed = 0;
    
    tests.forEach(test => {
        fetch(`${API_BASE}${test.url}`)
            .then(response => response.json())
            .then(data => {
                results.push(`✅ ${test.name}: 成功`);
                completed++;
                
                if (completed === tests.length) {
                    showResult('api-status', results.join('<br>'), 'success');
                }
            })
            .catch(error => {
                results.push(`❌ ${test.name}: 失败 (${error.message})`);
                completed++;
                
                if (completed === tests.length) {
                    showResult('api-status', results.join('<br>'), 'error');
                }
            });
    });
}

function testStockList() {
    showResult('tushare-test', '获取股票列表中...', 'info');
    
    fetch(`${API_BASE}/stocks?limit=10`)
        .then(response => response.json())
        .then(data => {
            let html = `✅ 获取到 ${data.stocks.length} 只股票<br>`;
            data.stocks.forEach(stock => {
                html += `• ${stock.symbol} ${stock.name}<br>`;
            });
            showResult('tushare-test', html, 'success');
        })
        .catch(error => {
            showResult('tushare-test', `❌ 获取失败: ${error.message}`, 'error');
        });
}

function testRealtimeQuotes() {
    showResult('tushare-test', '获取实时行情中...', 'info');
    
    fetch(`${API_BASE}/quotes/000001.SZ`)
        .then(response => response.json())
        .then(data => {
            const quote = data.quote;
            showResult('tushare-test', 
                `✅ 实时行情获取成功<br>
                股票: ${quote.symbol}<br>
                最新价: ${quote.close}<br>
                涨跌幅: ${quote.changePercent}%<br>
                成交量: ${(quote.volume / 10000).toFixed(0)}万手`, 'success');
        })
        .catch(error => {
            showResult('tushare-test', `❌ 获取失败: ${error.message}`, 'error');
        });
}

function testSearchStocks() {
    showResult('tushare-test', '搜索股票中...', 'info');
    
    fetch(`${API_BASE}/search?q=银行&limit=5`)
        .then(response => response.json())
        .then(data => {
            let html = `✅ 搜索到 ${data.count} 只相关股票<br>`;
            data.results.forEach(stock => {
                html += `• ${stock.symbol} ${stock.name}<br>`;
            });
            showResult('tushare-test', html, 'success');
        })
        .catch(error => {
            showResult('tushare-test', `❌ 搜索失败: ${error.message}`, 'error');
        });
}

function searchStocks() {
    const keyword = document.getElementById('search-input').value;
    if (!keyword) {
        showResult('search-results', '请输入搜索关键词', 'error');
        return;
    }
    
    showResult('search-results', '搜索中...', 'info');
    
    fetch(`${API_BASE}/search?q=${encodeURIComponent(keyword)}&limit=10`)
        .then(response => response.json())
        .then(data => {
            if (data.results && data.results.length > 0) {
                let html = `✅ 搜索到 ${data.count} 只相关股票<br><br>`;
                data.results.forEach(stock => {
                    const changeClass = stock.changePercent >= 0 ? 'positive' : 'negative';
                    const changeSign = stock.changePercent >= 0 ? '+' : '';
                    html += `
                        <div style="padding: 8px; border-bottom: 1px solid #eee;">
                            <strong>${stock.symbol}</strong> ${stock.name}<br>
                            价格: ${stock.close || 'N/A'} | 
                            涨跌: <span class="${changeClass}">${changeSign}${stock.changePercent || 0}%</span>
                            <button class="btn" style="padding: 3px 8px; font-size: 0.8rem; float: right;" 
                                    onclick="addToWatchlist('${stock.symbol}')">加自选</button>
                        </div>
                    `;
                });
                showResult('search-results', html, 'success');
            } else {
                showResult('search-results', '未找到相关股票', 'info');
            }
        })
        .catch(error => {
            showResult('search-results', `❌ 搜索失败: ${error.message}`, 'error');
        });
}

function testWatchlist() {
    showResult('watchlist-test', '获取自选股列表中...', 'info');
    
    fetch(`${API_BASE}/watchlist`)
        .then(response => response.json())
        .then(data => {
            let html = `✅ 获取到 ${data.count} 只自选股<br><br>`;
            data.watchlist.forEach(stock => {
                const changeClass = stock.changePercent >= 0 ? 'positive' : 'negative';
                const changeSign = stock.changePercent >= 0 ? '+' : '';
                html += `
                    <div style="padding: 8px; border-bottom: 1px solid #eee;">
                        <strong>${stock.symbol}</strong> ${stock.name}<br>
                        价格: ${stock.close || 'N/A'} | 
                        涨跌: <span class="${changeClass}">${changeSign}${stock.changePercent || 0}%</span>
                        <button class="btn btn-secondary" style="padding: 3px 8px; font-size: 0.8rem; float: right;" 
                                onclick="removeFromWatchlist('${stock.symbol}')">移除</button>
                    </div>
                `;
            });
            showResult('watchlist-test', html, 'success');
        })
        .catch(error => {
            showResult('watchlist-test', `❌ 获取失败: ${error.message}`, 'error');
        });
}

function addToWatchlist(symbol = '000001.SZ') {
    showResult('watchlist-test', '添加自选股中...', 'info');
    
    fetch(`${API_BASE}/watchlist/add`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ symbol: symbol })
    })
    .then(response => response.json())
    .then(data => {
        showResult('watchlist-test', 
            `✅ ${data.message}<br>
            股票: ${data.symbol}<br>
            添加时间: ${data.addedAt}`, 'success');
        
        // 刷新自选股列表
        setTimeout(testWatchlist, 1000);
    })
    .catch(error => {
        showResult('watchlist-test', `❌ 添加失败: ${error.message}`, 'error');
    });
}

function removeFromWatchlist(symbol) {
    showResult('watchlist-test', '移除自选股中...', 'info');
    
    fetch(`${API_BASE}/watchlist/remove`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ symbol: symbol })
    })
    .then(response => response.json())
    .then(data => {
        showResult('watchlist-test', 
            `✅ ${data.message}<br>
            股票: ${data.symbol}<br>
            移除时间: ${data.removedAt}`, 'success');
        
        // 刷新自选股列表
        setTimeout(testWatchlist, 1000);
    })
    .catch(error => {
        showResult('watchlist-test', `❌ 移除失败: ${error.message}`, 'error');
    });
}

function loadStockTable() {
    const tableBody = document.getElementById('stock-table-body');
    tableBody.innerHTML = '<tr><td colspan="6" style="text-align: center;">加载中...</td></tr>';
    
    fetch(`${API_BASE}/stocks?limit=20`)
        .then(response => response.json())
        .then(data => {
            if (data.stocks && data.stocks.length > 0) {
                let html = '';
                data.stocks.forEach(stock => {
                    html += formatStockData(stock);
                });
                tableBody.innerHTML = html;
            } else {
                tableBody.innerHTML = '<tr><td colspan="6" style="text-align: center;">未获取到股票数据</td></tr>';
            }
        })
        .catch(error => {
            tableBody.innerHTML = `<tr><td colspan="6" style="text-align: center; color: #dc3545;">加载失败: ${error.message}</td></tr>`;
        });
}

function clearStockTable() {
    document.getElementById('stock-table-body').innerHTML = '';
}

function viewStockDetail(symbol) {
    alert(`查看股票详情: ${symbol}\n\n功能开发中，即将上线...`);
}

// 页面加载时自动测试API状态
window.onload = function() {
    setTimeout(testAPIStatus, 1000);
    
    // 自动加载股票表格
    setTimeout(loadStockTable, 2000);
};