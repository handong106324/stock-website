    // 这里应该调用搜索API
  }
}

const refreshData = () => {
  loadingWatchlist.value = true
  loadingHotStocks.value = true
  loadingChart.value = true
  
  // 模拟API调用
  setTimeout(() => {
    loadingWatchlist.value = false
    loadingHotStocks.value = false
    loadingChart.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const goToProfile = () => {
  ElMessage.info('跳转到个人资料页面')
}

const goToSettings = () => {
  ElMessage.info('跳转到设置页面')
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('已退出登录')
    router.push('/login')
  })
}

const getChangeClass = (change) => {
  return change > 0 ? 'positive' : change < 0 ? 'negative' : 'neutral'
}

const getPriceClass = (change) => {
  return change > 0 ? 'price-up' : change < 0 ? 'price-down' : 'price-neutral'
}

const getRankClass = (rank) => {
  if (rank === 1) return 'rank-1'
  if (rank === 2) return 'rank-2'
  if (rank === 3) return 'rank-3'
  return 'rank-other'
}

const formatPrice = (price) => {
  if (price >= 1000) {
    return price.toFixed(2)
  } else if (price >= 1) {
    return price.toFixed(2)
  } else {
    return price.toFixed(4)
  }
}

const formatVolume = (volume) => {
  if (volume >= 100000000) {
    return (volume / 100000000).toFixed(2) + '亿'
  } else if (volume >= 10000) {
    return (volume / 10000).toFixed(2) + '万'
  } else {
    return volume.toString()
  }
}

const isInWatchlist = (symbol) => {
  return watchlist.value.some(stock => stock.symbol === symbol)
}

const showAddStockDialog = () => {
  addForm.symbol = ''
  addForm.name = ''
  showAddDialog.value = true
}

const confirmAddStock = () => {
  if (!addForm.symbol.trim()) {
    ElMessage.warning('请输入股票代码')
    return
  }
  
  if (!addForm.name.trim()) {
    ElMessage.warning('请输入股票名称')
    return
  }
  
  // 检查是否已存在
  if (isInWatchlist(addForm.symbol)) {
    ElMessage.warning('该股票已在自选股中')
    return
  }
  
  // 添加新股票
  watchlist.value.push({
    symbol: addForm.symbol,
    name: addForm.name,
    price: 0,
    change: 0,
    changePercent: 0
  })
  
  showAddDialog.value = false
  ElMessage.success('添加成功')
}

const addToWatchlist = (stock) => {
  if (isInWatchlist(stock.symbol)) {
    ElMessage.warning('该股票已在自选股中')
    return
  }
  
  watchlist.value.push({
    symbol: stock.symbol,
    name: stock.name,
    price: stock.price,
    change: stock.change,
    changePercent: stock.changePercent
  })
  
  ElMessage.success('已添加到自选股')
}

const removeFromWatchlist = (symbol) => {
  ElMessageBox.confirm('确定要从自选股中删除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = watchlist.value.findIndex(stock => stock.symbol === symbol)
    if (index !== -1) {
      watchlist.value.splice(index, 1)
      ElMessage.success('删除成功')
    }
  })
}

// 初始化
onMounted(() => {
  refreshData()
})
</script>

<style scoped>
.dashboard-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.dashboard-header {
  background: white;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 64px;
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-input {
  width: 300px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.username {
  font-weight: 500;
  color: #303133;
}

.dashboard-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.market-indicators {
  margin-bottom: 20px;
}

.index-card {
  height: 100%;
  transition: transform 0.3s;
}

.index-card:hover {
  transform: translateY(-2px);
}

.index-info {
  text-align: center;
}

.index-name {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.index-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.index-change {
  font-size: 14px;
  font-weight: 500;
}

.index-change.positive {
  color: #f56c6c;
}

.index-change.negative {
  color: #67c23a;
}

.index-change.neutral {
  color: #909399;
}

.main-content {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.watchlist-card,
.hot-stocks-card,
.chart-card {
  height: 100%;
}

.rank-badge {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
  color: white;
}

.rank-1 {
  background-color: #f56c6c;
}

.rank-2 {
  background-color: #e6a23c;
}

.rank-3 {
  background-color: #67c23a;
}

.rank-other {
  background-color: #909399;
}

.price-up {
  color: #f56c6c;
  font-weight: 500;
}

.price-down {
  color: #67c23a;
  font-weight: 500;
}

.price-neutral {
  color: #909399;
}

.chart-section {
  margin-bottom: 20px;
}

.chart-controls {
  display: flex;
  gap: 12px;
}

.chart-container {
  height: 400px;
}

.chart-placeholder {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-demo {
  width: 100%;
  height: 100%;
  padding: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-header h3 {
  margin: 0;
  color: #303133;
}

.chart-stats {
  display: flex;
  align-items: center;
  gap: 16px;
}

.current-price {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-canvas {
  height: 300px;
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  position: relative;
  overflow: hidden;
}

.mock-chart {
  width: 100%;
  height: 100%;
  position: relative;
}

.chart-grid {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.grid-line {
  border-top: 1px dashed #e4e7ed;
  flex: 1;
}

.price-line {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.chart-point {
  position: absolute;
  width: 6px;
  height: 6px;
  background-color: #409eff;
  border-radius: 50%;
  transform: translate(-50%, 50%);
}

.chart-point::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 12px;
  height: 12px;
  background-color: rgba(64, 158, 255, 0.1);
  border-radius: 50%;
  transform: translate(-50%, -50%);
}

.chart-footer {
  margin-top: 20px;
}

.chart-indicators {
  display: flex;
  gap: 24px;
  justify-content: center;
}

.chart-indicators span {
  padding: 8px 16px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

@media (max-width: 768px) {
  .header-right {
    flex-direction: column;
    align-items: flex-end;
  }
  
  .search-input {
    width: 200px;
  }
  
  .chart-controls {
    flex-direction: column;
  }
  
  .chart-indicators {
    flex-wrap: wrap;
    gap: 12px;
  }
}
</style>