package com.example.msamzanalysis.csv.model;

import java.util.List;
import java.util.Map;

/**
 * CSV解析结果包装类
 * 封装解析结果和相关信息
 */
public class CsvParseResult<T> {
    
    private final List<T> data;                    // 解析后的数据列表
    private final List<String> headers;           // 表头信息
    private final int totalRows;                  // 总行数（包含表头）
    private final int dataRows;                   // 数据行数（不包含表头）
    private final int skippedRows;                // 跳过的行数
    private final List<String> errors;            // 解析错误信息
    private final Map<String, Object> metadata;   // 额外的元数据
    private final long parseTimeMs;               // 解析耗时（毫秒）
    
    private CsvParseResult(Builder<T> builder) {
        this.data = builder.data;
        this.headers = builder.headers;
        this.totalRows = builder.totalRows;
        this.dataRows = builder.dataRows;
        this.skippedRows = builder.skippedRows;
        this.errors = builder.errors;
        this.metadata = builder.metadata;
        this.parseTimeMs = builder.parseTimeMs;
    }
    
    // 建造者模式
    public static class Builder<T> {
        private List<T> data;
        private List<String> headers;
        private int totalRows;
        private int dataRows;
        private int skippedRows;
        private List<String> errors;
        private Map<String, Object> metadata;
        private long parseTimeMs;
        
        public Builder<T> data(List<T> data) {
            this.data = data;
            return this;
        }
        
        public Builder<T> headers(List<String> headers) {
            this.headers = headers;
            return this;
        }
        
        public Builder<T> totalRows(int totalRows) {
            this.totalRows = totalRows;
            return this;
        }
        
        public Builder<T> dataRows(int dataRows) {
            this.dataRows = dataRows;
            return this;
        }
        
        public Builder<T> skippedRows(int skippedRows) {
            this.skippedRows = skippedRows;
            return this;
        }
        
        public Builder<T> errors(List<String> errors) {
            this.errors = errors;
            return this;
        }
        
        public Builder<T> metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }
        
        public Builder<T> parseTimeMs(long parseTimeMs) {
            this.parseTimeMs = parseTimeMs;
            return this;
        }
        
        public CsvParseResult<T> build() {
            return new CsvParseResult<>(this);
        }
    }
    
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }
    
    // Getters
    public List<T> getData() {
        return data;
    }
    
    public List<String> getHeaders() {
        return headers;
    }
    
    public int getTotalRows() {
        return totalRows;
    }
    
    public int getDataRows() {
        return dataRows;
    }
    
    public int getSkippedRows() {
        return skippedRows;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public long getParseTimeMs() {
        return parseTimeMs;
    }
    
    // 便利方法
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }
    
    public boolean isEmpty() {
        return data == null || data.isEmpty();
    }
    
    public int size() {
        return data != null ? data.size() : 0;
    }
    
    public double getSuccessRate() {
        if (dataRows == 0) return 0.0;
        int successRows = dataRows - (errors != null ? errors.size() : 0);
        return (double) successRows / dataRows * 100.0;
    }
    
    @Override
    public String toString() {
        return "CsvParseResult{" +
                "dataSize=" + (data != null ? data.size() : 0) +
                ", totalRows=" + totalRows +
                ", dataRows=" + dataRows +
                ", skippedRows=" + skippedRows +
                ", errorCount=" + (errors != null ? errors.size() : 0) +
                ", parseTimeMs=" + parseTimeMs +
                ", successRate=" + String.format("%.2f", getSuccessRate()) + "%" +
                '}';
    }
}
