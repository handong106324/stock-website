package com.stock.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 股票数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockDTO {
    
    private Long id;
    
    private String symbol;
    
    private String name;
    
    private String market;
    
    private String industry;
    
    private String fullName;
    
    private String listingDate;
    
    private BigDecimal totalShares;
    
    private BigDecimal circulatingShares;
    
    private BigDecimal totalMarketCap;
    
    private BigDecimal circulatingMarketCap;
    
    private BigDecimal peRatio;
    
    private BigDecimal pbRatio;
    
    private BigDecimal dividendYield;
    
    private BigDecimal eps;
    
    private BigDecimal bvps;
    
    private BigDecimal roe;
    
    private String companyProfile;
    
    private String businessScope;
    
    private Boolean isActive;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // 实时行情数据
    private BigDecimal currentPrice;
    
    private BigDecimal change;
    
    private BigDecimal changePercent;
    
    private BigDecimal openPrice;
    
    private BigDecimal highPrice;
    
    private BigDecimal lowPrice;
    
    private BigDecimal previousClose;
    
    private BigDecimal volume;
    
    private BigDecimal amount;
    
    private BigDecimal turnoverRate;
    
    private LocalDateTime quoteTime;
}