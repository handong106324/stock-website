package com.stock.website.entity;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 股票基本信息实体类
 */
@Entity
@Table(name = "stocks", uniqueConstraints = {
    @UniqueConstraint(columnNames = "symbol")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "股票代码不能为空")
    @Size(min = 1, max = 10, message = "股票代码长度必须在1-10个字符之间")
    @Column(nullable = false, unique = true, length = 10)
    private String symbol;
    
    @NotBlank(message = "股票名称不能为空")
    @Size(min = 1, max = 50, message = "股票名称长度必须在1-50个字符之间")
    @Column(nullable = false, length = 50)
    private String name;
    
    @Column(name = "full_name", length = 100)
    private String fullName;
    
    @Column(name = "market", length = 10)
    private String market; // 市场：SH, SZ, BJ, HK等
    
    @Column(name = "industry", length = 50)
    private String industry; // 行业
    
    @Column(name = "sub_industry", length = 50)
    private String subIndustry; // 子行业
    
    @Column(name = "area", length = 50)
    private String area; // 地区
    
    @Column(name = "listing_date")
    private LocalDate listingDate; // 上市日期
    
    @Column(name = "total_shares", precision = 20, scale = 0)
    private BigDecimal totalShares; // 总股本
    
    @Column(name = "float_shares", precision = 20, scale = 0)
    private BigDecimal floatShares; // 流通股本
    
    @Column(name = "total_market_cap", precision = 20, scale = 2)
    private BigDecimal totalMarketCap; // 总市值
    
    @Column(name = "float_market_cap", precision = 20, scale = 2)
    private BigDecimal floatMarketCap; // 流通市值
    
    @Column(name = "pe_ratio", precision = 10, scale = 2)
    private BigDecimal peRatio; // 市盈率
    
    @Column(name = "pb_ratio", precision = 10, scale = 2)
    private BigDecimal pbRatio; // 市净率
    
    @Column(name = "dividend_yield", precision = 10, scale = 4)
    private BigDecimal dividendYield; // 股息率
    
    @Column(name = "eps", precision = 10, scale = 2)
    private BigDecimal eps; // 每股收益
    
    @Column(name = "bps", precision = 10, scale = 2)
    private BigDecimal bps; // 每股净资产
    
    @Column(name = "roe", precision = 10, scale = 2)
    private BigDecimal roe; // 净资产收益率
    
    @Column(name = "is_active")
    private Boolean isActive = true; // 是否活跃
    
    @Column(name = "is_st", length = 1)
    private String isST; // 是否ST股：Y/N
    
    @Column(name = "is_suspended")
    private Boolean isSuspended = false; // 是否停牌
    
    @Column(name = "data_source", length = 50)
    private String dataSource; // 数据来源
    
    @Column(name = "last_update_time")
    private LocalDateTime lastUpdateTime; // 最后更新时间
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 枚举：市场类型
    public enum Market {
        SH("上海证券交易所"),
        SZ("深圳证券交易所"),
        BJ("北京证券交易所"),
        HK("香港交易所"),
        US("美国交易所");
        
        private final String description;
        
        Market(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 获取完整股票代码（市场+代码）
    public String getFullSymbol() {
        return market + "." + symbol;
    }
    
    // 判断是否为A股
    public boolean isAShare() {
        return "SH".equals(market) || "SZ".equals(market) || "BJ".equals(market);
    }
    
    // 判断是否为港股
    public boolean isHShare() {
        return "HK".equals(market);
    }
    
    // 判断是否为美股
    public boolean isUSShare() {
        return "US".equals(market);
    }
}