package com.stock.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 股票行情数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockQuoteDTO {
    
    private Long id;
    
    private String symbol;
    
    private String stockName;
    
    private BigDecimal openPrice;
    
    private BigDecimal highPrice;
    
    private BigDecimal lowPrice;
    
    private BigDecimal closePrice;
    
    private BigDecimal previousClose;
    
    private BigDecimal change;
    
    private BigDecimal changePercent;
    
    private BigDecimal volume;
    
    private BigDecimal amount;
    
    private BigDecimal turnoverRate;
    
    private BigDecimal peRatio;
    
    private BigDecimal pbRatio;
    
    private BigDecimal marketCap;
    
    private BigDecimal circulatingMarketCap;
    
    private BigDecimal amplitude;
    
    private String market;
    
    private String industry;
    
    private String quoteDate;
    
    private LocalDateTime quoteTime;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // 技术指标
    private BigDecimal ma5;
    
    private BigDecimal ma10;
    
    private BigDecimal ma20;
    
    private BigDecimal ma30;
    
    private BigDecimal ma60;
    
    private BigDecimal upperLimit;
    
    private BigDecimal lowerLimit;
    
    private Boolean isSuspended;
    
    private Boolean isSt;
}