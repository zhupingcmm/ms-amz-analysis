package com.example.msamzanalysis.csv.exception;

/**
 * CSV解析异常类
 * 用于处理CSV解析过程中的各种异常情况
 */
public class CsvParseException extends Exception {
    
    private final int lineNumber;
    private final String fieldName;
    private final String fieldValue;
    
    public CsvParseException(String message) {
        super(message);
        this.lineNumber = -1;
        this.fieldName = null;
        this.fieldValue = null;
    }
    
    public CsvParseException(String message, Throwable cause) {
        super(message, cause);
        this.lineNumber = -1;
        this.fieldName = null;
        this.fieldValue = null;
    }
    
    public CsvParseException(String message, int lineNumber) {
        super(message);
        this.lineNumber = lineNumber;
        this.fieldName = null;
        this.fieldValue = null;
    }
    
    public CsvParseException(String message, int lineNumber, String fieldName, String fieldValue) {
        super(message);
        this.lineNumber = lineNumber;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    public CsvParseException(String message, int lineNumber, String fieldName, String fieldValue, Throwable cause) {
        super(message, cause);
        this.lineNumber = lineNumber;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    public int getLineNumber() {
        return lineNumber;
    }
    
    public String getFieldName() {
        return fieldName;
    }
    
    public String getFieldValue() {
        return fieldValue;
    }
    
    @Override
    public String getMessage() {
        StringBuilder sb = new StringBuilder(super.getMessage());
        
        if (lineNumber > 0) {
            sb.append(" (行号: ").append(lineNumber).append(")");
        }
        
        if (fieldName != null) {
            sb.append(" (字段: ").append(fieldName).append(")");
        }
        
        if (fieldValue != null) {
            sb.append(" (值: ").append(fieldValue).append(")");
        }
        
        return sb.toString();
    }
}
