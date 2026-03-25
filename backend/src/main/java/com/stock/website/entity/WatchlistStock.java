package com.stock.website.entity;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 自选股关联实体类
 */
@Entity
@Table(name = "watchlist_stocks", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"watchlist_id", "stock_id"})
       },
       indexes = {
           @Index(name = "idx_watchlist_stock", columnList = "watchlist_id, stock_id"),
           @Index(name = "idx_watchlist_order", columnList = "watchlist_id, order_index")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WatchlistStock {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "自选股不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "watchlist_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Watchlist watchlist;
    
    @NotNull(message = "股票不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Stock stock;
    
    @Column(name = "order_index")
    private Integer orderIndex = 0; // 排序索引
    
    @Column(name = "notes", length = 500)
    private String notes; // 备注
    
    @Column(name = "target_price", precision = 10, scale = 2)
    private Double targetPrice; // 目标价
    
    @Column(name = "stop_loss_price", precision = 10, scale = 2)
    private Double stopLossPrice; // 止损价
    
    @Column(name = "alert_price", precision = 10, scale = 2)
    private Double alertPrice; // 提醒价格
    
    @Column(name = "alert_enabled")
    private Boolean alertEnabled = false; // 是否启用提醒
    
    @Column(name = "color", length = 20)
    private String color; // 颜色标识
    
    @Column(name = "tags", length = 200)
    private String tags; // 标签，逗号分隔
    
    @CreationTimestamp
    @Column(name = "added_at", updatable = false)
    private LocalDateTime addedAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 预加载方法
    @PrePersist
    @PreUpdate
    public void prePersist() {
        this.updatedAt = LocalDateTime.now();
        if (this.addedAt == null) {
            this.addedAt = LocalDateTime.now();
        }
    }
    
    // 获取股票代码
    public String getStockSymbol() {
        return stock != null ? stock.getSymbol() : null;
    }
    
    // 获取股票名称
    public String getStockName() {
        return stock != null ? stock.getName() : null;
    }
    
    // 获取股票市场
    public String getStockMarket() {
        return stock != null ? stock.getMarket() : null;
    }
    
    // 获取完整股票代码
    public String getFullSymbol() {
        if (stock == null) {
            return null;
        }
        return stock.getMarket() + "." + stock.getSymbol();
    }
    
    // 检查是否有目标价
    public boolean hasTargetPrice() {
        return targetPrice != null && targetPrice > 0;
    }
    
    // 检查是否有止损价
    public boolean hasStopLossPrice() {
        return stopLossPrice != null && stopLossPrice > 0;
    }
    
    // 检查是否有提醒价格
    public boolean hasAlertPrice() {
        return alertPrice != null && alertPrice > 0;
    }
    
    // 获取标签列表
    public String[] getTagList() {
        if (tags == null || tags.trim().isEmpty()) {
            return new String[0];
        }
        return tags.split(",");
    }
    
    // 添加标签
    public void addTag(String tag) {
        if (tags == null || tags.trim().isEmpty()) {
            tags = tag;
        } else {
            tags += "," + tag;
        }
    }
    
    // 移除标签
    public void removeTag(String tag) {
        if (tags == null || tags.trim().isEmpty()) {
            return;
        }
        String[] tagArray = tags.split(",");
        StringBuilder newTags = new StringBuilder();
        for (String t : tagArray) {
            if (!t.trim().equals(tag.trim())) {
                if (!newTags.isEmpty()) {
                    newTags.append(",");
                }
                newTags.append(t);
            }
        }
        tags = newTags.toString();
    }
    
    // 检查是否包含标签
    public boolean containsTag(String tag) {
        if (tags == null || tags.trim().isEmpty()) {
            return false;
        }
        String[] tagArray = tags.split(",");
        for (String t : tagArray) {
            if (t.trim().equals(tag.trim())) {
                return true;
            }
        }
        return false;
    }
    
    // 获取格式化后的目标价
    public String getFormattedTargetPrice() {
        if (targetPrice == null) {
            return "-";
        }
        return String.format("%.2f", targetPrice);
    }
    
    // 获取格式化后的止损价
    public String getFormattedStopLossPrice() {
        if (stopLossPrice == null) {
            return "-";
        }
        return String.format("%.2f", stopLossPrice);
    }
    
    // 获取格式化后的提醒价格
    public String getFormattedAlertPrice() {
        if (alertPrice == null) {
            return "-";
        }
        return String.format("%.2f", alertPrice);
    }
}