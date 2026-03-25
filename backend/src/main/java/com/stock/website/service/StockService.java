package com.stock.website.service;

import com.stock.website.dto.StockDTO;
import com.stock.website.dto.StockQuoteDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 股票服务接口
 */
public interface StockService {
    
    /**
     * 获取股票列表（分页）
     */
    Page<StockDTO> getStocks(Pageable pageable);
    
    /**
     * 搜索股票
     */
    Page<StockDTO> searchStocks(String keyword, Pageable pageable);
    
    /**
     * 获取股票详情
     */
    StockDTO getStockBySymbol(String symbol);
    
    /**
     * 获取股票详情（通过ID）
     */
    StockDTO getStockById(Long id);
    
    /**
     * 获取实时行情
     */
    StockQuoteDTO getRealTimeQuote(String symbol);
    
    /**
     * 批量获取实时行情
     */
    List<StockQuoteDTO> getBatchRealTimeQuotes(List<String> symbols);
    
    /**
     * 获取历史行情
     */
    List<StockQuoteDTO> getHistoricalQuotes(String symbol, String period);
    
    /**
     * 获取热门股票
     */
    List<StockDTO> getHotStocks(int limit);
    
    /**
     * 获取涨幅榜
     */
    List<StockDTO> getTopGainers(int limit);
    
    /**
     * 获取跌幅榜
     */
    List<StockDTO> getTopLosers(int limit);
    
    /**
     * 获取成交额榜
     */
    List<StockDTO> getTopVolume(int limit);
    
    /**
     * 获取行业列表
     */
    List<String> getIndustries();
    
    /**
     * 获取市场列表
     */
    List<String> getMarkets();
    
    /**
     * 按行业获取股票
     */
    Page<StockDTO> getStocksByIndustry(String industry, Pageable pageable);
    
    /**
     * 按市场获取股票
     */
    Page<StockDTO> getStocksByMarket(String market, Pageable pageable);
    
    /**
     * 更新股票数据
     */
    void updateStockData(String symbol);
    
    /**
     * 批量更新股票数据
     */
    void batchUpdateStockData(List<String> symbols);
    
    /**
     * 同步股票数据
     */
    void syncStockData();
}