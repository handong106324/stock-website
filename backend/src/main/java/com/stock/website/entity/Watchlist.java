package com.stock.website.entity;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 自选股实体类
 */
@Entity
@Table(name = "watchlists")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Watchlist {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "自选股名称不能为空")
    @Size(min = 1, max = 100, message = "自选股名称长度必须在1-100个字符之间")
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @NotNull(message = "用户不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "is_default")
    private Boolean isDefault = false; // 是否为默认自选股
    
    @Column(name = "is_public")
    private Boolean isPublic = false; // 是否公开
    
    @Column(name = "color", length = 20)
    private String color; // 颜色标识
    
    @Column(name = "icon", length = 50)
    private String icon; // 图标
    
    @Column(name = "order_index")
    private Integer orderIndex = 0; // 排序索引
    
    @Column(name = "stock_count")
    private Integer stockCount = 0; // 股票数量
    
    @Column(name = "total_value", precision = 20, scale = 2)
    private Double totalValue; // 总市值
    
    @Column(name = "total_change", precision = 10, scale = 2)
    private Double totalChange; // 总涨跌额
    
    @Column(name = "total_change_percent", precision = 10, scale = 4)
    private Double totalChangePercent; // 总涨跌幅
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "watchlist", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<WatchlistStock> watchlistStocks = new ArrayList<>();
    
    // 添加股票到自选股
    public void addStock(Stock stock, Integer order) {
        WatchlistStock watchlistStock = WatchlistStock.builder()
            .watchlist(this)
            .stock(stock)
            .orderIndex(order != null ? order : this.stockCount)
            .addedAt(LocalDateTime.now())
            .build();
        
        this.watchlistStocks.add(watchlistStock);
        this.stockCount = this.watchlistStocks.size();
    }
    
    // 从自选股移除股票
    public void removeStock(Stock stock) {
        this.watchlistStocks.removeIf(ws -> ws.getStock().equals(stock));
        this.stockCount = this.watchlistStocks.size();
    }
    
    // 检查是否包含某只股票
    public boolean containsStock(Stock stock) {
        return this.watchlistStocks.stream()
            .anyMatch(ws -> ws.getStock().equals(stock));
    }
    
    // 获取股票ID列表
    public List<Long> getStockIds() {
        return this.watchlistStocks.stream()
            .map(ws -> ws.getStock().getId())
            .toList();
    }
    
    // 获取股票代码列表
    public List<String> getStockSymbols() {
        return this.watchlistStocks.stream()
            .map(ws -> ws.getStock().getSymbol())
            .toList();
    }
    
    // 更新统计信息
    public void updateStatistics(List<StockQuote> latestQuotes) {
        if (latestQuotes == null || latestQuotes.isEmpty()) {
            this.totalValue = 0.0;
            this.totalChange = 0.0;
            this.totalChangePercent = 0.0;
            return;
        }
        
        double totalValue = 0.0;
        double totalChange = 0.0;
        double totalChangePercent = 0.0;
        int count = 0;
        
        for (StockQuote quote : latestQuotes) {
            if (quote.getClosePrice() != null) {
                totalValue += quote.getClosePrice().doubleValue();
            }
            if (quote.getChange() != null) {
                totalChange += quote.getChange().doubleValue();
            }
            if (quote.getChangePercent() != null) {
                totalChangePercent += quote.getChangePercent().doubleValue();
                count++;
            }
        }
        
        this.totalValue = totalValue;
        this.totalChange = totalChange;
        this.totalChangePercent = count > 0 ? totalChangePercent / count : 0.0;
    }
    
    // 获取格式化后的总涨跌幅
    public String getFormattedTotalChangePercent() {
        if (totalChangePercent == null) {
            return "0.00%";
        }
        return String.format("%.2f%%", totalChangePercent);
    }
    
    // 获取格式化后的总市值
    public String getFormattedTotalValue() {
        if (totalValue == null) {
            return "0.00";
        }
        if (totalValue >= 100000000) {
            return String.format("%.2f亿", totalValue / 100000000);
        } else if (totalValue >= 10000) {
            return String.format("%.2f万", totalValue / 10000);
        } else {
            return String.format("%.2f", totalValue);
        }
    }
}