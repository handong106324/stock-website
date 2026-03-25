package com.stock.website.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_stocks")
@Data
public class TestSimpleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String symbol;
    
    private String name;
    
    // 使用简单的Double类型避免精度问题
    private Double price;
    
    private Double change;
    
    private LocalDateTime createdAt;
}
