# 数据库设置指南

## 概述

本指南说明如何为 Amazon 交易分析项目设置数据库表结构，使用 Flyway 进行数据库迁移管理。

## 数据库表结构

### amazon_transaction 表

基于 `AmazonTransaction` 实体类创建的数据库表，包含以下字段：

| 字段名 | 数据类型 | 说明 | 约束 |
|--------|----------|------|------|
| id | BIGSERIAL | 主键ID | PRIMARY KEY |
| date | DATE | 交易日期 | NOT NULL |
| transaction_status | VARCHAR(100) | 交易状态 | - |
| transaction_type | VARCHAR(100) | 交易类型 | - |
| order_number | VARCHAR(255) | 订单编号 | - |
| product_details | TEXT | 商品详情 | - |
| product_price_total | DECIMAL(15,2) | 商品价格总额 | - |
| promotion_rebate_total | DECIMAL(15,2) | 促销返点总额 | - |
| amazon_fees | DECIMAL(15,2) | 亚马逊所收费用 | - |
| other | DECIMAL(15,2) | 其他费用 | - |
| total_usd | DECIMAL(15,2) | 总计 (USD) | - |
| created_at | TIMESTAMP | 创建时间 | DEFAULT CURRENT_TIMESTAMP |
| updated_at | TIMESTAMP | 更新时间 | DEFAULT CURRENT_TIMESTAMP |

### 索引

为提高查询性能，创建了以下索引：

- `idx_amazon_transaction_date`: 日期索引
- `idx_amazon_transaction_order_number`: 订单编号索引
- `idx_amazon_transaction_status`: 交易状态索引
- `idx_amazon_transaction_type`: 交易类型索引

## Flyway 迁移

### 迁移文件位置

```
src/main/resources/db/migration/V1__Create_amazon_transaction_table.sql
```

### 运行迁移

使用 Maven 运行 Flyway 迁移：

```bash
# 检查迁移状态
mvn flyway:info

# 运行迁移
mvn flyway:migrate

# 验证迁移
mvn flyway:validate
```

### 迁移内容

迁移脚本包含：
1. 创建 `amazon_transaction` 表
2. 添加必要的索引
3. 创建字段注释
4. 创建自动更新时间戳的触发器

## JPA 实体映射

### AmazonTransaction 实体

实体类使用以下 JPA 注解：

- `@Entity`: 标记为 JPA 实体
- `@Table(name = "amazon_transaction")`: 指定表名
- `@Id` + `@GeneratedValue`: 主键自增
- `@Column`: 字段映射和约束
- `@CreationTimestamp` / `@UpdateTimestamp`: 自动时间戳

### CSV 字段映射

实体类同时支持 CSV 解析，使用 `@CsvField` 注解：

```java
@CsvField(name = "日期", required = true, dateFormat = "yyyy-MM-dd")
@Column(name = "date", nullable = false)
private LocalDate date;
```

## Repository 接口

### AmazonTransactionRepository

提供丰富的数据库操作方法：

```java
// 基本查询
List<AmazonTransaction> findByDateBetween(LocalDate startDate, LocalDate endDate);
AmazonTransaction findByOrderNumber(String orderNumber);

// 统计查询
BigDecimal calculateTotalAmountByDateRange(LocalDate startDate, LocalDate endDate);
List<Object[]> countByTransactionType();

// 模糊查询
List<AmazonTransaction> findByProductDetailsContaining(String keyword);
```

## 使用示例

### 1. 数据插入

```java
@Autowired
private AmazonTransactionRepository repository;

// 创建交易记录
AmazonTransaction transaction = new AmazonTransaction();
transaction.setDate(LocalDate.now());
transaction.setTransactionStatus("已完成");
transaction.setTransactionType("销售");
transaction.setOrderNumber("AMZ-12345");
transaction.setTotalUsd(new BigDecimal("99.99"));

// 保存到数据库
repository.save(transaction);
```

### 2. 数据查询

```java
// 查询指定日期范围的交易
LocalDate startDate = LocalDate.of(2023, 1, 1);
LocalDate endDate = LocalDate.of(2023, 12, 31);
List<AmazonTransaction> transactions = repository.findByDateBetween(startDate, endDate);

// 计算总金额
BigDecimal totalAmount = repository.calculateTotalAmountByDateRange(startDate, endDate);

// 按订单号查询
AmazonTransaction transaction = repository.findByOrderNumber("AMZ-12345");
```

### 3. CSV 数据导入

```java
// 使用 CSV 解析器解析文件
CsvConfig config = CsvConfig.builder()
    .hasHeader(true)
    .removeBOM(true)
    .encoding("UTF-8")
    .build();

CsvParseResult<AmazonTransaction> result = csvParser.parseToObject(
    inputStream, AmazonTransaction.class, config);

// 批量保存到数据库
repository.saveAll(result.getData());
```

## 配置要求

### application.yml

确保数据库连接配置正确：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/your_database
    username: your_username
    password: your_password
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: validate  # 使用 Flyway 管理表结构
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  
  flyway:
    enabled: true
    locations: classpath:db/migration
```

### Maven 依赖

确保 pom.xml 包含必要依赖：

```xml
<dependencies>
    <!-- Spring Boot JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- PostgreSQL Driver -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
    </dependency>
    
    <!-- Flyway -->
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
</dependencies>
```

## 故障排除

### 常见问题

1. **迁移失败**: 检查数据库连接和权限
2. **字段映射错误**: 确认实体类注解和数据库字段一致
3. **编码问题**: 确保数据库和应用程序都使用 UTF-8 编码

### 验证步骤

1. 运行 `mvn flyway:info` 检查迁移状态
2. 运行 `mvn test` 验证实体映射
3. 检查数据库表是否正确创建
4. 测试 CSV 数据导入功能
