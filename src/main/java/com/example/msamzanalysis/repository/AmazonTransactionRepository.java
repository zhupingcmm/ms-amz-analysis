package com.example.msamzanalysis.repository;

import com.example.msamzanalysis.entity.AmazonTransactionDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Amazon交易数据仓库接口
 * 提供数据库操作方法
 */
@Repository
public interface AmazonTransactionRepository extends JpaRepository<AmazonTransactionDO, Long> {
    
    /**
     * 根据日期范围查询交易记录
     */
    List<AmazonTransactionDO> findByDateBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * 根据复合条件查询是否存在记录
     * 使用日期、交易状态、交易类型和订单编号作为唯一标识
     */
    boolean existsByDateAndTransactionStatusAndTransactionTypeAndOrderNumber(
            LocalDate date, 
            String transactionStatus, 
            String transactionType, 
            String orderNumber
    );
    
    /**
     * 批量查询已存在的记录
     */
    @Query("SELECT t FROM AmazonTransactionDO t WHERE " +
           "(t.date, t.transactionStatus, t.transactionType, t.orderNumber) IN " +
           "(:compositeKeys)")
    List<AmazonTransactionDO> findExistingRecords(@Param("compositeKeys") List<Object[]> compositeKeys);

}
