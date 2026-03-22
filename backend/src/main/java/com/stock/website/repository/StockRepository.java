package com.stock.website.repository;

import com.stock.website.entity.Stock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 股票数据访问接口
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    
    /**
     * 根据股票代码查找股票
     */
    Optional<Stock> findBySymbol(String symbol);
    
    /**
     * 根据股票代码列表查找股票
     */
    List<Stock> findBySymbolIn(List<String> symbols);
    
    /**
     * 根据市场查找股票
     */
    List<Stock> findByMarket(String market);
    
    /**
     * 根据行业查找股票
     */
    List<Stock> findByIndustry(String industry);
    
    /**
     * 根据是否活跃查找股票
     */
    List<Stock> findByIsActive(Boolean isActive);
    
    /**
     * 检查股票代码是否存在
     */
    boolean existsBySymbol(String symbol);
    
    /**
     * 根据股票名称模糊搜索
     */
    @Query("SELECT s FROM Stock s WHERE s.name LIKE %:keyword% OR s.fullName LIKE %:keyword%")
    List<Stock> searchByName(@Param("keyword") String keyword);
    
    /**
     * 根据股票代码模糊搜索
     */
    @Query("SELECT s FROM Stock s WHERE s.symbol LIKE %:keyword%")
    List<Stock> searchBySymbol(@Param("keyword") String keyword);
    
    /**
     * 综合搜索（代码或名称）
     */
    @Query("SELECT s FROM Stock s WHERE s.symbol LIKE %:keyword% OR s.name LIKE %:keyword% OR s.fullName LIKE %:keyword%")
    List<Stock> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * 分页查询所有股票
     */
    Page<Stock> findAll(Pageable pageable);
    
    /**
     * 根据市场分页查询股票
     */
    Page<Stock> findByMarket(String market, Pageable pageable);
    
    /**
     * 根据行业分页查询股票
     */
    Page<Stock> findByIndustry(String industry, Pageable pageable);
    
    /**
     * 根据是否活跃分页查询股票
     */
    Page<Stock> findByIsActive(Boolean isActive, Pageable pageable);
    
    /**
     * 获取所有行业列表
     */
    @Query("SELECT DISTINCT s.industry FROM Stock s WHERE s.industry IS NOT NULL ORDER BY s.industry")
    List<String> findAllIndustries();
    
    /**
     * 获取所有市场列表
     */
    @Query("SELECT DISTINCT s.market FROM Stock s WHERE s.market IS NOT NULL ORDER BY s.market")
    List<String> findAllMarkets();
    
    /**
     * 统计股票数量
     */
    @Query("SELECT COUNT(s) FROM Stock s")
    long countAllStocks();
    
    /**
     * 按市场统计股票数量
     */
    @Query("SELECT s.market, COUNT(s) FROM Stock s GROUP BY s.market")
    List<Object[]> countStocksByMarket();
    
    /**
     * 按行业统计股票数量
     */
    @Query("SELECT s.industry, COUNT(s) FROM Stock s WHERE s.industry IS NOT NULL GROUP BY s.industry")
    List<Object[]> countStocksByIndustry();
    
    /**
     * 获取市值最大的股票
     */
    @Query("SELECT s FROM Stock s WHERE s.totalMarketCap IS NOT NULL ORDER BY s.totalMarketCap DESC")
    List<Stock> findTopByMarketCap(Pageable pageable);
    
    /**
     * 获取市盈率最低的股票
     */
    @Query("SELECT s FROM Stock s WHERE s.peRatio IS NOT NULL AND s.peRatio > 0 ORDER BY s.peRatio ASC")
    List<Stock> findTopByPERatio(Pageable pageable);
    
    /**
     * 获取股息率最高的股票
     */
    @Query("SELECT s FROM Stock s WHERE s.dividendYield IS NOT NULL ORDER BY s.dividendYield DESC")
    List<Stock> findTopByDividendYield(Pageable pageable);
    
    /**
     * 获取ROE最高的股票
     */
    @Query("SELECT s FROM Stock s WHERE s.roe IS NOT NULL ORDER BY s.roe DESC")
    List<Stock> findTopByROE(Pageable pageable);
    
    /**
     * 根据多个条件筛选股票
     */
    @Query("SELECT s FROM Stock s WHERE " +
           "(:market IS NULL OR s.market = :market) AND " +
           "(:industry IS NULL OR s.industry = :industry) AND " +
           "(:isActive IS NULL OR s.isActive = :isActive) AND " +
           "(:minMarketCap IS NULL OR s.totalMarketCap >= :minMarketCap) AND " +
           "(:maxMarketCap IS NULL OR s.totalMarketCap <= :maxMarketCap) AND " +
           "(:minPERatio IS NULL OR s.peRatio >= :minPERatio) AND " +
           "(:maxPERatio IS NULL OR s.peRatio <= :maxPERatio)")
    Page<Stock> findByCriteria(@Param("market") String market,
                              @Param("industry") String industry,
                              @Param("isActive") Boolean isActive,
                              @Param("minMarketCap") java.math.BigDecimal minMarketCap,
                              @Param("maxMarketCap") java.math.BigDecimal maxMarketCap,
                              @Param("minPERatio") java.math.BigDecimal minPERatio,
                              @Param("maxPERatio") java.math.BigDecimal maxPERatio,
                              Pageable pageable);
    
    /**
     * 更新股票状态
     */
    @Query("UPDATE Stock s SET s.isActive = :isActive WHERE s.id = :stockId")
    void updateActiveStatus(@Param("stockId") Long stockId, @Param("isActive") Boolean isActive);
    
    /**
     * 更新股票停牌状态
     */
    @Query("UPDATE Stock s SET s.isSuspended = :isSuspended WHERE s.id = :stockId")
    void updateSuspendedStatus(@Param("stockId") Long stockId, @Param("isSuspended") Boolean isSuspended);
    
    /**
     * 批量更新股票数据
     */
    @Query("UPDATE Stock s SET s.lastUpdateTime = CURRENT_TIMESTAMP WHERE s.id IN :stockIds")
    void batchUpdateLastUpdateTime(@Param("stockIds") List<Long> stockIds);
}