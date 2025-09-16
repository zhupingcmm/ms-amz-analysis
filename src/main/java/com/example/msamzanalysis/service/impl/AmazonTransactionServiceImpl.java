package com.example.msamzanalysis.service.impl;

import com.example.msamzanalysis.entity.AmazonTransactionDO;
import com.example.msamzanalysis.repository.AmazonTransactionRepository;
import com.example.msamzanalysis.service.AmazonTransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Amazon交易数据服务实现类
 * 提供业务逻辑处理方法的具体实现
 */
@Service
public class AmazonTransactionServiceImpl implements AmazonTransactionService {
    
    private static final Logger logger = LoggerFactory.getLogger(AmazonTransactionServiceImpl.class);
    
    @Autowired
    private AmazonTransactionRepository amazonTransactionRepository;
    
    /**
     * 批量上传Amazon交易数据
     * 
     * @param transactions 待上传的交易数据集合
     * @return 成功上传的记录数量
     */
    @Override
    @Transactional
    public int batchUpload(List<AmazonTransactionDO> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            logger.warn("批量上传失败：交易数据集合为空");
            return 0;
        }
        
        try {
            logger.info("开始批量上传Amazon交易数据，数量：{}", transactions.size());
            
            // 过滤出不存在的记录
            List<AmazonTransactionDO> newTransactions = filterNewTransactions(transactions);
            
            if (newTransactions.isEmpty()) {
                logger.info("所有记录都已存在，无需保存");
                return 0;
            }
            
            logger.info("过滤后需要保存的新记录数量：{}", newTransactions.size());
            
            // 批量保存新记录
            List<AmazonTransactionDO> savedTransactions = amazonTransactionRepository.saveAll(newTransactions);
            
            int savedCount = savedTransactions.size();
            logger.info("批量上传完成，成功保存记录数：{}，跳过重复记录数：{}", 
                       savedCount, transactions.size() - savedCount);
            
            return savedCount;
            
        } catch (Exception e) {
            logger.error("批量上传Amazon交易数据失败", e);
            throw new RuntimeException("批量上传失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 过滤出数据库中不存在的新记录
     * 
     * @param transactions 待检查的交易记录集合
     * @return 数据库中不存在的新记录集合
     */
    private List<AmazonTransactionDO> filterNewTransactions(List<AmazonTransactionDO> transactions) {
        return transactions.stream()
                .filter(transaction -> !isTransactionExists(transaction))
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 检查交易记录是否已存在于数据库中
     * 使用日期、交易状态、交易类型和订单编号作为唯一标识
     * 
     * @param transaction 待检查的交易记录
     * @return 如果记录已存在返回true，否则返回false
     */
    private boolean isTransactionExists(AmazonTransactionDO transaction) {
        return amazonTransactionRepository.existsByDateAndTransactionStatusAndTransactionTypeAndOrderNumber(
                transaction.getDate(),
                transaction.getTransactionStatus(),
                transaction.getTransactionType(),
                transaction.getOrderNumber()
        );
    }
}
