package com.example.msamzanalysis.csv.config;

/**
 * CSV解析配置类
 * 提供CSV文件解析的各种配置选项
 */
public class CsvConfig {
    
    private char delimiter = ',';           // 分隔符，默认逗号
    private char quoteChar = '"';          // 引号字符，默认双引号
    private char escapeChar = '\\';        // 转义字符，默认反斜杠
    private boolean hasHeader = true;       // 是否包含表头
    private boolean skipEmptyLines = true;  // 是否跳过空行
    private boolean trimWhitespace = true;  // 是否去除空白字符
    private String encoding = "UTF-8";      // 文件编码
    private int skipLines = 0;             // 跳过的行数
    private boolean strictQuotes = false;   // 是否严格引号模式
    private boolean removeBOM = true;       // 是否去掉BOM，默认true
    
    // 默认构造函数
    public CsvConfig() {}
    
    // 建造者模式
    public static class Builder {
        private CsvConfig config = new CsvConfig();
        
        public Builder delimiter(char delimiter) {
            config.delimiter = delimiter;
            return this;
        }
        
        public Builder quoteChar(char quoteChar) {
            config.quoteChar = quoteChar;
            return this;
        }
        
        public Builder escapeChar(char escapeChar) {
            config.escapeChar = escapeChar;
            return this;
        }
        
        public Builder hasHeader(boolean hasHeader) {
            config.hasHeader = hasHeader;
            return this;
        }
        
        public Builder skipEmptyLines(boolean skipEmptyLines) {
            config.skipEmptyLines = skipEmptyLines;
            return this;
        }
        
        public Builder trimWhitespace(boolean trimWhitespace) {
            config.trimWhitespace = trimWhitespace;
            return this;
        }
        
        public Builder encoding(String encoding) {
            config.encoding = encoding;
            return this;
        }
        
        public Builder skipLines(int skipLines) {
            config.skipLines = skipLines;
            return this;
        }
        
        public Builder strictQuotes(boolean strictQuotes) {
            config.strictQuotes = strictQuotes;
            return this;
        }
        
        public Builder removeBOM(boolean removeBOM) {
            config.removeBOM = removeBOM;
            return this;
        }
        
        public CsvConfig build() {
            return config;
        }
    }
    
    // 静态方法创建默认配置
    public static CsvConfig defaultConfig() {
        return new CsvConfig();
    }
    
    // 静态方法创建建造者
    public static Builder builder() {
        return new Builder();
    }
    
    // Getters
    public char getDelimiter() {
        return delimiter;
    }
    
    public char getQuoteChar() {
        return quoteChar;
    }
    
    public char getEscapeChar() {
        return escapeChar;
    }
    
    public boolean hasHeader() {
        return hasHeader;
    }
    
    public boolean isSkipEmptyLines() {
        return skipEmptyLines;
    }
    
    public boolean isTrimWhitespace() {
        return trimWhitespace;
    }
    
    public String getEncoding() {
        return encoding;
    }
    
    public int getSkipLines() {
        return skipLines;
    }
    
    public boolean isStrictQuotes() {
        return strictQuotes;
    }
    
    public boolean isRemoveBOM() {
        return removeBOM;
    }
    
    // Setters
    public void setDelimiter(char delimiter) {
        this.delimiter = delimiter;
    }
    
    public void setQuoteChar(char quoteChar) {
        this.quoteChar = quoteChar;
    }
    
    public void setEscapeChar(char escapeChar) {
        this.escapeChar = escapeChar;
    }
    
    public void setHasHeader(boolean hasHeader) {
        this.hasHeader = hasHeader;
    }
    
    public void setSkipEmptyLines(boolean skipEmptyLines) {
        this.skipEmptyLines = skipEmptyLines;
    }
    
    public void setTrimWhitespace(boolean trimWhitespace) {
        this.trimWhitespace = trimWhitespace;
    }
    
    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }
    
    public void setSkipLines(int skipLines) {
        this.skipLines = skipLines;
    }
    
    public void setStrictQuotes(boolean strictQuotes) {
        this.strictQuotes = strictQuotes;
    }
    
    public void setRemoveBOM(boolean removeBOM) {
        this.removeBOM = removeBOM;
    }
    
    @Override
    public String toString() {
        return "CsvConfig{" +
                "delimiter=" + delimiter +
                ", quoteChar=" + quoteChar +
                ", escapeChar=" + escapeChar +
                ", hasHeader=" + hasHeader +
                ", skipEmptyLines=" + skipEmptyLines +
                ", trimWhitespace=" + trimWhitespace +
                ", encoding='" + encoding + '\'' +
                ", skipLines=" + skipLines +
                ", strictQuotes=" + strictQuotes +
                ", removeBOM=" + removeBOM +
                '}';
    }
}
