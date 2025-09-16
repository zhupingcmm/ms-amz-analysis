-- 创建 Amazon 交易数据表
-- 基于 AmazonTransaction 实体类字段结构
-- PostgreSQL 版本

CREATE TABLE amazon_transaction (
    id BIGSERIAL PRIMARY KEY,
    date DATE NOT NULL,
    transaction_status VARCHAR(100),
    transaction_type VARCHAR(100),
    order_number VARCHAR(255),
    product_details TEXT,
    product_price_total DECIMAL(15,2),
    promotion_rebate_total DECIMAL(15,2),
    amazon_fees DECIMAL(15,2),
    other DECIMAL(15,2),
    total_usd DECIMAL(15,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_amazon_transaction_date ON amazon_transaction(date);
CREATE INDEX idx_amazon_transaction_order_number ON amazon_transaction(order_number);
CREATE INDEX idx_amazon_transaction_status ON amazon_transaction(transaction_status);
CREATE INDEX idx_amazon_transaction_type ON amazon_transaction(transaction_type);

-- 添加字段注释
COMMENT ON TABLE amazon_transaction IS 'Amazon交易数据表，存储从CSV文件解析的交易记录';
COMMENT ON COLUMN amazon_transaction.id IS '主键ID';
COMMENT ON COLUMN amazon_transaction.date IS '交易日期';
COMMENT ON COLUMN amazon_transaction.transaction_status IS '交易状态';
COMMENT ON COLUMN amazon_transaction.transaction_type IS '交易类型';
COMMENT ON COLUMN amazon_transaction.order_number IS '订单编号';
COMMENT ON COLUMN amazon_transaction.product_details IS '商品详情';
COMMENT ON COLUMN amazon_transaction.product_price_total IS '商品价格总额';
COMMENT ON COLUMN amazon_transaction.promotion_rebate_total IS '促销返点总额';
COMMENT ON COLUMN amazon_transaction.amazon_fees IS '亚马逊所收费用';
COMMENT ON COLUMN amazon_transaction.other IS '其他费用';
COMMENT ON COLUMN amazon_transaction.total_usd IS '总计 (USD)';
COMMENT ON COLUMN amazon_transaction.created_at IS '创建时间';
COMMENT ON COLUMN amazon_transaction.updated_at IS '更新时间';

-- 创建更新时间触发器函数
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- 创建触发器
CREATE TRIGGER update_amazon_transaction_updated_at 
    BEFORE UPDATE ON amazon_transaction 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();
