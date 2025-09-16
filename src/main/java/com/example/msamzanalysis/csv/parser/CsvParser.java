package com.example.msamzanalysis.csv.parser;

import com.example.msamzanalysis.csv.config.CsvConfig;
import com.example.msamzanalysis.csv.exception.CsvParseException;
import com.example.msamzanalysis.csv.model.CsvParseResult;

import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * CSV解析器接口
 * 定义CSV解析的核心方法
 */
public interface CsvParser {
    
    /**
     * 从文件路径解析CSV到Map列表
     */
    CsvParseResult<Map<String, String>> parseToMap(Path filePath) throws CsvParseException;
    
    /**
     * 从文件路径解析CSV到Map列表（带配置）
     */
    CsvParseResult<Map<String, String>> parseToMap(Path filePath, CsvConfig config) throws CsvParseException;
    
    /**
     * 从输入流解析CSV到Map列表
     */
    CsvParseResult<Map<String, String>> parseToMap(InputStream inputStream) throws CsvParseException;
    
    /**
     * 从输入流解析CSV到Map列表（带配置）
     */
    CsvParseResult<Map<String, String>> parseToMap(InputStream inputStream, CsvConfig config) throws CsvParseException;
    
    /**
     * 从Reader解析CSV到Map列表
     */
    CsvParseResult<Map<String, String>> parseToMap(Reader reader) throws CsvParseException;
    
    /**
     * 从Reader解析CSV到Map列表（带配置）
     */
    CsvParseResult<Map<String, String>> parseToMap(Reader reader, CsvConfig config) throws CsvParseException;
    
    /**
     * 从文件路径解析CSV到指定类型对象列表
     */
    <T> CsvParseResult<T> parseToObject(Path filePath, Class<T> targetClass) throws CsvParseException;
    
    /**
     * 从文件路径解析CSV到指定类型对象列表（带配置）
     */
    <T> CsvParseResult<T> parseToObject(Path filePath, Class<T> targetClass, CsvConfig config) throws CsvParseException;
    
    /**
     * 从输入流解析CSV到指定类型对象列表
     */
    <T> CsvParseResult<T> parseToObject(InputStream inputStream, Class<T> targetClass) throws CsvParseException;
    
    /**
     * 从输入流解析CSV到指定类型对象列表（带配置）
     */
    <T> CsvParseResult<T> parseToObject(InputStream inputStream, Class<T> targetClass, CsvConfig config) throws CsvParseException;
    
    /**
     * 从Reader解析CSV到指定类型对象列表
     */
    <T> CsvParseResult<T> parseToObject(Reader reader, Class<T> targetClass) throws CsvParseException;
    
    /**
     * 从Reader解析CSV到指定类型对象列表（带配置）
     */
    <T> CsvParseResult<T> parseToObject(Reader reader, Class<T> targetClass, CsvConfig config) throws CsvParseException;
    
    /**
     * 从文件路径解析CSV到字符串数组列表
     */
    CsvParseResult<String[]> parseToArray(Path filePath) throws CsvParseException;
    
    /**
     * 从文件路径解析CSV到字符串数组列表（带配置）
     */
    CsvParseResult<String[]> parseToArray(Path filePath, CsvConfig config) throws CsvParseException;
    
    /**
     * 从输入流解析CSV到字符串数组列表
     */
    CsvParseResult<String[]> parseToArray(InputStream inputStream) throws CsvParseException;
    
    /**
     * 从输入流解析CSV到字符串数组列表（带配置）
     */
    CsvParseResult<String[]> parseToArray(InputStream inputStream, CsvConfig config) throws CsvParseException;
    
    /**
     * 从Reader解析CSV到字符串数组列表
     */
    CsvParseResult<String[]> parseToArray(Reader reader) throws CsvParseException;
    
    /**
     * 从Reader解析CSV到字符串数组列表（带配置）
     */
    CsvParseResult<String[]> parseToArray(Reader reader, CsvConfig config) throws CsvParseException;
    
    /**
     * 验证CSV文件格式
     */
    boolean validateCsvFormat(Path filePath) throws CsvParseException;
    
    /**
     * 验证CSV文件格式（带配置）
     */
    boolean validateCsvFormat(Path filePath, CsvConfig config) throws CsvParseException;
    
    /**
     * 获取CSV文件的表头信息
     */
    List<String> getHeaders(Path filePath) throws CsvParseException;
    
    /**
     * 获取CSV文件的表头信息（带配置）
     */
    List<String> getHeaders(Path filePath, CsvConfig config) throws CsvParseException;
    
    /**
     * 获取CSV文件的行数统计
     */
    int getRowCount(Path filePath) throws CsvParseException;
    
    /**
     * 获取CSV文件的行数统计（带配置）
     */
    int getRowCount(Path filePath, CsvConfig config) throws CsvParseException;
}
