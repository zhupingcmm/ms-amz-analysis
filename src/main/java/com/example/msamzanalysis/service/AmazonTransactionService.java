package com.example.msamzanalysis.service;

import com.example.msamzanalysis.entity.AmazonTransactionDO;

import java.util.List;

/**
 * Amazon交易数据服务接口
 * 提供业务逻辑处理方法
 */
public interface AmazonTransactionService {
    
    /**
     * 批量上传Amazon交易数据
     * 
     * @param transactions 待上传的交易数据集合
     * @return 成功上传的记录数量
     */
    int batchUpload(List<AmazonTransactionDO> transactions);
}
