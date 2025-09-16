package com.example.msamzanalysis.entity;

import com.example.msamzanalysis.csv.annotation.CsvField;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Amazon交易数据实体类
 * 对应CSV文件的交易记录结构
 */
@Entity
@Table(name = "amazon_transaction")
public class AmazonTransactionDO {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @CsvField(name = "日期", required = true, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date", nullable = false)
    private LocalDate date;
    
    @CsvField(name = "交易状态")
    @Column(name = "transaction_status", length = 100)
    private String transactionStatus;
    
    @CsvField(name = "交易类型")
    @Column(name = "transaction_type", length = 100)
    private String transactionType;
    
    @CsvField(name = "订单编号")
    @Column(name = "order_number", length = 255)
    private String orderNumber;
    
    @CsvField(name = "商品详情")
    @Column(name = "product_details", columnDefinition = "TEXT")
    private String productDetails;
    
    @CsvField(name = "商品价格总额")
    @Column(name = "product_price_total", precision = 15, scale = 2)
    private BigDecimal productPriceTotal;
    
    @CsvField(name = "促销返点总额")
    @Column(name = "promotion_rebate_total", precision = 15, scale = 2)
    private BigDecimal promotionRebateTotal;
    
    @CsvField(name = "亚马逊所收费用")
    @Column(name = "amazon_fees", precision = 15, scale = 2)
    private BigDecimal amazonFees;
    
    @CsvField(name = "其他")
    @Column(name = "other", precision = 15, scale = 2)
    private BigDecimal other;
    
    @CsvField(name = "总计 (USD)")
    @Column(name = "total_usd", precision = 15, scale = 2)
    private BigDecimal totalUsd;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 默认构造函数
    public AmazonTransactionDO() {}
    
    // 全参构造函数
    public AmazonTransactionDO(LocalDate date, String transactionStatus, String transactionType,
                               String orderNumber, String productDetails, BigDecimal productPriceTotal,
                               BigDecimal promotionRebateTotal, BigDecimal amazonFees,
                               BigDecimal other, BigDecimal totalUsd) {
        this.date = date;
        this.transactionStatus = transactionStatus;
        this.transactionType = transactionType;
        this.orderNumber = orderNumber;
        this.productDetails = productDetails;
        this.productPriceTotal = productPriceTotal;
        this.promotionRebateTotal = promotionRebateTotal;
        this.amazonFees = amazonFees;
        this.other = other;
        this.totalUsd = totalUsd;
    }
    
    // Getters and Setters
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public String getTransactionStatus() {
        return transactionStatus;
    }
    
    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }
    
    public String getTransactionType() {
        return transactionType;
    }
    
    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }
    
    public String getOrderNumber() {
        return orderNumber;
    }
    
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    public String getProductDetails() {
        return productDetails;
    }
    
    public void setProductDetails(String productDetails) {
        this.productDetails = productDetails;
    }
    
    public BigDecimal getProductPriceTotal() {
        return productPriceTotal;
    }
    
    public void setProductPriceTotal(BigDecimal productPriceTotal) {
        this.productPriceTotal = productPriceTotal;
    }
    
    public BigDecimal getPromotionRebateTotal() {
        return promotionRebateTotal;
    }
    
    public void setPromotionRebateTotal(BigDecimal promotionRebateTotal) {
        this.promotionRebateTotal = promotionRebateTotal;
    }
    
    public BigDecimal getAmazonFees() {
        return amazonFees;
    }
    
    public void setAmazonFees(BigDecimal amazonFees) {
        this.amazonFees = amazonFees;
    }
    
    public BigDecimal getOther() {
        return other;
    }
    
    public void setOther(BigDecimal other) {
        this.other = other;
    }
    
    public BigDecimal getTotalUsd() {
        return totalUsd;
    }
    
    public void setTotalUsd(BigDecimal totalUsd) {
        this.totalUsd = totalUsd;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "AmazonTransaction{" +
                "id=" + id +
                ", date=" + date +
                ", transactionStatus='" + transactionStatus + '\'' +
                ", transactionType='" + transactionType + '\'' +
                ", orderNumber='" + orderNumber + '\'' +
                ", productDetails='" + productDetails + '\'' +
                ", productPriceTotal=" + productPriceTotal +
                ", promotionRebateTotal=" + promotionRebateTotal +
                ", amazonFees=" + amazonFees +
                ", other=" + other +
                ", totalUsd=" + totalUsd +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
