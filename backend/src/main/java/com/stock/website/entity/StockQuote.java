package com.stock.website.entity;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 股票行情实体类
 */
@Entity
@Table(name = "stock_quotes", 
       indexes = {
           @Index(name = "idx_stock_date", columnList = "stock_id, date"),
           @Index(name = "idx_date", columnList = "date")
       },
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"stock_id", "date"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockQuote {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "股票不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;
    
    @NotNull(message = "日期不能为空")
    @Column(nullable = false)
    private LocalDate date;
    
    @Column(name = "open_price", precision = 10, scale = 2)
    private BigDecimal openPrice; // 开盘价
    
    @Column(name = "close_price", precision = 10, scale = 2)
    private BigDecimal closePrice; // 收盘价
    
    @Column(name = "high_price", precision = 10, scale = 2)
    private BigDecimal highPrice; // 最高价
    
    @Column(name = "low_price", precision = 10, scale = 2)
    private BigDecimal lowPrice; // 最低价
    
    @Column(name = "pre_close", precision = 10, scale = 2)
    private BigDecimal preClose; // 前收盘价
    
    @Column(name = "change", precision = 10, scale = 2)
    private BigDecimal change; // 涨跌额
    
    @Column(name = "change_percent", precision = 10, scale = 4)
    private BigDecimal changePercent; // 涨跌幅
    
    @Column(name = "volume", precision = 20, scale = 0)
    private BigDecimal volume; // 成交量
    
    @Column(name = "amount", precision = 20, scale = 2)
    private BigDecimal amount; // 成交额
    
    @Column(name = "turnover_rate", precision = 10, scale = 4)
    private BigDecimal turnoverRate; // 换手率
    
    @Column(name = "amplitude", precision = 10, scale = 4)
    private BigDecimal amplitude; // 振幅
    
    @Column(name = "pe_ratio", precision = 10, scale = 2)
    private BigDecimal peRatio; // 市盈率
    
    @Column(name = "pb_ratio", precision = 10, scale = 2)
    private BigDecimal pbRatio; // 市净率
    
    @Column(name = "ps_ratio", precision = 10, scale = 2)
    private BigDecimal psRatio; // 市销率
    
    @Column(name = "pcf_ratio", precision = 10, scale = 2)
    private BigDecimal pcfRatio; // 市现率
    
    @Column(name = "market_cap", precision = 20, scale = 2)
    private BigDecimal marketCap; // 总市值
    
    @Column(name = "float_market_cap", precision = 20, scale = 2)
    private BigDecimal floatMarketCap; // 流通市值
    
    @Column(name = "total_shares", precision = 20, scale = 0)
    private BigDecimal totalShares; // 总股本
    
    @Column(name = "float_shares", precision = 20, scale = 0)
    private BigDecimal floatShares; // 流通股本
    
    @Column(name = "eps", precision = 10, scale = 2)
    private BigDecimal eps; // 每股收益
    
    @Column(name = "bps", precision = 10, scale = 2)
    private BigDecimal bps; // 每股净资产
    
    @Column(name = "dividend", precision = 10, scale = 4)
    private BigDecimal dividend; // 股息
    
    @Column(name = "dividend_yield", precision = 10, scale = 4)
    private BigDecimal dividendYield; // 股息率
    
    @Column(name = "roe", precision = 10, scale = 2)
    private BigDecimal roe; // 净资产收益率
    
    @Column(name = "roa", precision = 10, scale = 2)
    private BigDecimal roa; // 总资产收益率
    
    @Column(name = "gross_margin", precision = 10, scale = 2)
    private BigDecimal grossMargin; // 毛利率
    
    @Column(name = "net_margin", precision = 10, scale = 2)
    private BigDecimal netMargin; // 净利率
    
    @Column(name = "debt_ratio", precision = 10, scale = 2)
    private BigDecimal debtRatio; // 资产负债率
    
    @Column(name = "current_ratio", precision = 10, scale = 2)
    private BigDecimal currentRatio; // 流动比率
    
    @Column(name = "quick_ratio", precision = 10, scale = 2)
    private BigDecimal quickRatio; // 速动比率
    
    @Column(name = "data_source", length = 50)
    private String dataSource; // 数据来源
    
    @Column(name = "is_latest")
    private Boolean isLatest = false; // 是否最新行情
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 计算涨跌状态
    public String getChangeStatus() {
        if (changePercent == null) {
            return "flat";
        }
        if (changePercent.compareTo(BigDecimal.ZERO) > 0) {
            return "up";
        } else if (changePercent.compareTo(BigDecimal.ZERO) < 0) {
            return "down";
        } else {
            return "flat";
        }
    }
    
    // 获取涨跌幅颜色
    public String getChangeColor() {
        String status = getChangeStatus();
        switch (status) {
            case "up":
                return "red";
            case "down":
                return "green";
            default:
                return "gray";
        }
    }
    
    // 格式化涨跌幅
    public String getFormattedChangePercent() {
        if (changePercent == null) {
            return "0.00%";
        }
        return String.format("%.2f%%", changePercent);
    }
    
    // 格式化成交额（单位：亿）
    public String getFormattedAmount() {
        if (amount == null) {
            return "0.00";
        }
        BigDecimal amountInYi = amount.divide(new BigDecimal("100000000"), 2, BigDecimal.ROUND_HALF_UP);
        return amountInYi.toString() + "亿";
    }
    
    // 格式化成交量（单位：万手）
    public String getFormattedVolume() {
        if (volume == null) {
            return "0.00";
        }
        BigDecimal volumeInWanShou = volume.divide(new BigDecimal("10000"), 2, BigDecimal.ROUND_HALF_UP);
        return volumeInWanShou.toString() + "万手";
    }
}