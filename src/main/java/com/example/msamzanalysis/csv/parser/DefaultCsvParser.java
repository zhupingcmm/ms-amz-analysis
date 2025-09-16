package com.example.msamzanalysis.csv.parser;

import com.example.msamzanalysis.csv.annotation.CsvField;
import com.example.msamzanalysis.csv.config.CsvConfig;
import com.example.msamzanalysis.csv.converter.TypeConverter;
import com.example.msamzanalysis.csv.exception.CsvParseException;
import com.example.msamzanalysis.csv.model.CsvParseResult;
import org.springframework.stereotype.Component;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * 默认CSV解析器实现
 * 提供完整的CSV解析功能
 */
@Component
public class DefaultCsvParser implements CsvParser {
    
    @Override
    public CsvParseResult<Map<String, String>> parseToMap(Path filePath) throws CsvParseException {
        return parseToMap(filePath, CsvConfig.defaultConfig());
    }
    
    @Override
    public CsvParseResult<Map<String, String>> parseToMap(Path filePath, CsvConfig config) throws CsvParseException {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            return parseToMap(inputStream, config);
        } catch (IOException e) {
            throw new CsvParseException("无法读取文件: " + filePath, e);
        }
    }
    
    @Override
    public CsvParseResult<Map<String, String>> parseToMap(InputStream inputStream) throws CsvParseException {
        return parseToMap(inputStream, CsvConfig.defaultConfig());
    }
    
    @Override
    public CsvParseResult<Map<String, String>> parseToMap(InputStream inputStream, CsvConfig config) throws CsvParseException {
        try {
            // 使用指定编码创建InputStreamReader
            InputStreamReader reader = new InputStreamReader(inputStream, config.getEncoding());
            return parseToMap(reader, config);
        } catch (IOException e) {
            throw new CsvParseException("读取输入流失败，可能是编码问题: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new CsvParseException("解析失败，请检查文件编码是否为: " + config.getEncoding(), e);
        }
    }
    
    @Override
    public CsvParseResult<Map<String, String>> parseToMap(Reader reader) throws CsvParseException {
        return parseToMap(reader, CsvConfig.defaultConfig());
    }
    
    @Override
    public CsvParseResult<Map<String, String>> parseToMap(Reader reader, CsvConfig config) throws CsvParseException {
        long startTime = System.currentTimeMillis();
        
        List<Map<String, String>> data = new ArrayList<>();
        List<String> headers = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int totalRows = 0;
        int skippedRows = 0;
        
        try (BufferedReader bufferedReader = new BufferedReader(reader)) {
            String line;
            int lineNumber = 0;
            boolean isFirstLine = true;
            
            // 跳过指定行数
            for (int i = 0; i < config.getSkipLines(); i++) {
                if (bufferedReader.readLine() != null) {
                    skippedRows++;
                }
            }
            
            while ((line = bufferedReader.readLine()) != null) {
                lineNumber++;
                totalRows++;
                
                // 处理第一行的BOM
                if (isFirstLine && config.isRemoveBOM()) {
                    line = removeBOM(line);
                    isFirstLine = false;
                }
                
                // 跳过空行
                if (config.isSkipEmptyLines() && line.trim().isEmpty()) {
                    skippedRows++;
                    continue;
                }
                
                try {
                    String[] fields = parseLine(line, config);
                    
                    // 处理表头
                    if (config.hasHeader() && lineNumber == 1) {
                        headers.addAll(Arrays.asList(fields));
                        continue;
                    }
                    
                    // 创建行数据映射
                    Map<String, String> rowData = new LinkedHashMap<>();
                    for (int i = 0; i < fields.length; i++) {
                        String key = headers.isEmpty() ? "column_" + i : 
                                    (i < headers.size() ? headers.get(i) : "column_" + i);
                        rowData.put(key, fields[i]);
                    }
                    
                    data.add(rowData);
                } catch (Exception e) {
                    errors.add("行 " + lineNumber + ": " + e.getMessage());
                }
            }
            
        } catch (IOException e) {
            throw new CsvParseException("读取数据失败", e);
        }
        
        long parseTime = System.currentTimeMillis() - startTime;
        
        return CsvParseResult.<Map<String, String>>builder()
                .data(data)
                .headers(headers)
                .totalRows(totalRows)
                .dataRows(data.size())
                .skippedRows(skippedRows)
                .errors(errors)
                .parseTimeMs(parseTime)
                .build();
    }
    
    @Override
    public <T> CsvParseResult<T> parseToObject(Path filePath, Class<T> targetClass) throws CsvParseException {
        return parseToObject(filePath, targetClass, CsvConfig.defaultConfig());
    }
    
    @Override
    public <T> CsvParseResult<T> parseToObject(Path filePath, Class<T> targetClass, CsvConfig config) throws CsvParseException {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            return parseToObject(inputStream, targetClass, config);
        } catch (IOException e) {
            throw new CsvParseException("无法读取文件: " + filePath, e);
        }
    }
    
    @Override
    public <T> CsvParseResult<T> parseToObject(InputStream inputStream, Class<T> targetClass) throws CsvParseException {
        return parseToObject(inputStream, targetClass, CsvConfig.defaultConfig());
    }
    
    @Override
    public <T> CsvParseResult<T> parseToObject(InputStream inputStream, Class<T> targetClass, CsvConfig config) throws CsvParseException {
        try {
            // 使用指定编码创建InputStreamReader
            InputStreamReader reader = new InputStreamReader(inputStream, config.getEncoding());
            return parseToObject(reader, targetClass, config);
        } catch (IOException e) {
            throw new CsvParseException("读取输入流失败，可能是编码问题: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new CsvParseException("解析失败，请检查文件编码是否为: " + config.getEncoding(), e);
        }
    }
    
    @Override
    public <T> CsvParseResult<T> parseToObject(Reader reader, Class<T> targetClass) throws CsvParseException {
        return parseToObject(reader, targetClass, CsvConfig.defaultConfig());
    }
    
    @Override
    public <T> CsvParseResult<T> parseToObject(Reader reader, Class<T> targetClass, CsvConfig config) throws CsvParseException {
        // 首先解析为Map
        CsvParseResult<Map<String, String>> mapResult = parseToMap(reader, config);
        
        // 转换为目标对象
        List<T> objects = new ArrayList<>();
        List<String> errors = new ArrayList<>(mapResult.getErrors());
        
        Field[] fields = targetClass.getDeclaredFields();
        // 创建CSV列名到字段的映射
        Map<String, Field> csvColumnToFieldMap = new HashMap<>();
        
        for (Field field : fields) {
            field.setAccessible(true);
            
            // 检查是否有@CsvField注解
            CsvField csvField = field.getAnnotation(CsvField.class);
            if (csvField != null && !csvField.ignore()) {
                // 如果有注解且指定了name，使用注解中的name
                if (!csvField.name().isEmpty()) {
                    csvColumnToFieldMap.put(csvField.name().toLowerCase(), field);
                } else {
                    // 如果注解没有指定name，使用字段名
                    csvColumnToFieldMap.put(field.getName().toLowerCase(), field);
                }
            } else {
                // 没有注解，使用字段名
                csvColumnToFieldMap.put(field.getName().toLowerCase(), field);
            }
        }
        
        for (Map<String, String> row : mapResult.getData()) {
            try {
                T object = targetClass.getDeclaredConstructor().newInstance();
                
                for (Map.Entry<String, String> entry : row.entrySet()) {
                    String csvColumnName = entry.getKey().toLowerCase(); // CSV文件的列名
                    String fieldValue = entry.getValue();
                    
                    // 通过CSV列名找到对应的字段
                    Field field = csvColumnToFieldMap.get(csvColumnName);
                    if (field != null && fieldValue != null && !fieldValue.trim().isEmpty()) {
                        try {
                            Object convertedValue = TypeConverter.convert(fieldValue, field.getType());
                            field.set(object, convertedValue);
                        } catch (CsvParseException e) {
                            errors.add("字段转换失败 [" + csvColumnName + " -> " + field.getName() + "]: " + e.getMessage());
                        }
                    }
                }
                
                objects.add(object);
                
            } catch (Exception e) {
                errors.add("对象创建失败: " + e.getMessage());
            }
        }
        
        return CsvParseResult.<T>builder()
                .data(objects)
                .headers(mapResult.getHeaders())
                .totalRows(mapResult.getTotalRows())
                .dataRows(objects.size())
                .skippedRows(mapResult.getSkippedRows())
                .errors(errors)
                .parseTimeMs(mapResult.getParseTimeMs())
                .build();
    }
    
    @Override
    public CsvParseResult<String[]> parseToArray(Path filePath) throws CsvParseException {
        return parseToArray(filePath, CsvConfig.defaultConfig());
    }
    
    @Override
    public CsvParseResult<String[]> parseToArray(Path filePath, CsvConfig config) throws CsvParseException {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            return parseToArray(inputStream, config);
        } catch (IOException e) {
            throw new CsvParseException("无法读取文件: " + filePath, e);
        }
    }
    
    @Override
    public CsvParseResult<String[]> parseToArray(InputStream inputStream) throws CsvParseException {
        return parseToArray(inputStream, CsvConfig.defaultConfig());
    }
    
    @Override
    public CsvParseResult<String[]> parseToArray(InputStream inputStream, CsvConfig config) throws CsvParseException {
        try {
            // 使用指定编码创建InputStreamReader
            InputStreamReader reader = new InputStreamReader(inputStream, config.getEncoding());
            return parseToArray(reader, config);
        } catch (IOException e) {
            throw new CsvParseException("读取输入流失败，可能是编码问题: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new CsvParseException("解析失败，请检查文件编码是否为: " + config.getEncoding(), e);
        }
    }
    
    @Override
    public CsvParseResult<String[]> parseToArray(Reader reader) throws CsvParseException {
        return parseToArray(reader, CsvConfig.defaultConfig());
    }
    
    @Override
    public CsvParseResult<String[]> parseToArray(Reader reader, CsvConfig config) throws CsvParseException {
        long startTime = System.currentTimeMillis();
        
        List<String[]> data = new ArrayList<>();
        List<String> headers = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int totalRows = 0;
        int skippedRows = 0;
        
        try (BufferedReader bufferedReader = new BufferedReader(reader)) {
            String line;
            int lineNumber = 0;
            boolean isFirstLine = true;
            
            // 跳过指定行数
            for (int i = 0; i < config.getSkipLines(); i++) {
                if (bufferedReader.readLine() != null) {
                    skippedRows++;
                }
            }
            
            while ((line = bufferedReader.readLine()) != null) {
                lineNumber++;
                totalRows++;
                
                // 处理第一行的BOM
                if (isFirstLine && config.isRemoveBOM()) {
                    line = removeBOM(line);
                    isFirstLine = false;
                }
                
                // 跳过空行
                if (config.isSkipEmptyLines() && line.trim().isEmpty()) {
                    skippedRows++;
                    continue;
                }
                
                try {
                    String[] fields = parseLine(line, config);
                    
                    if (config.hasHeader() && headers.isEmpty()) {
                        // 处理表头
                        for (String field : fields) {
                            headers.add(config.isTrimWhitespace() ? field.trim() : field);
                        }
                    } else {
                        // 处理数据行
                        if (config.isTrimWhitespace()) {
                            for (int i = 0; i < fields.length; i++) {
                                fields[i] = fields[i].trim();
                            }
                        }
                        data.add(fields);
                    }
                } catch (Exception e) {
                    errors.add("行 " + lineNumber + ": " + e.getMessage());
                }
            }
            
        } catch (IOException e) {
            throw new CsvParseException("读取数据失败", e);
        }
        
        long parseTime = System.currentTimeMillis() - startTime;
        
        return CsvParseResult.<String[]>builder()
                .data(data)
                .headers(headers)
                .totalRows(totalRows)
                .dataRows(data.size())
                .skippedRows(skippedRows)
                .errors(errors)
                .parseTimeMs(parseTime)
                .build();
    }
    
    @Override
    public boolean validateCsvFormat(Path filePath) throws CsvParseException {
        return validateCsvFormat(filePath, CsvConfig.defaultConfig());
    }
    
    @Override
    public boolean validateCsvFormat(Path filePath, CsvConfig config) throws CsvParseException {
        try {
            CsvParseResult<String[]> result = parseToArray(filePath, config);
            return !result.hasErrors();
        } catch (CsvParseException e) {
            return false;
        }
    }
    
    @Override
    public List<String> getHeaders(Path filePath) throws CsvParseException {
        return getHeaders(filePath, CsvConfig.defaultConfig());
    }
    
    @Override
    public List<String> getHeaders(Path filePath, CsvConfig config) throws CsvParseException {
        CsvParseResult<String[]> result = parseToArray(filePath, config);
        return result.getHeaders();
    }
    
    @Override
    public int getRowCount(Path filePath) throws CsvParseException {
        return getRowCount(filePath, CsvConfig.defaultConfig());
    }
    
    @Override
    public int getRowCount(Path filePath, CsvConfig config) throws CsvParseException {
        CsvParseResult<String[]> result = parseToArray(filePath, config);
        return result.getDataRows();
    }
    
    /**
     * 移除BOM（Byte Order Mark）
     * 支持多种BOM格式：UTF-8, UTF-16 BE, UTF-16 LE, UTF-32 BE, UTF-32 LE
     */
    private String removeBOM(String line) {
        if (line == null || line.isEmpty()) {
            return line;
        }
        
        char firstChar = line.charAt(0);
        
        // UTF-8 BOM: EF BB BF (显示为 \uFEFF)
        if (firstChar == '\uFEFF') {
            return line.substring(1);
        }
        
        // UTF-16 LE BOM: FF FE (显示为 \uFFFE)
        if (firstChar == '\uFFFE') {
            return line.substring(1);
        }
        
        // 检查其他可能的BOM模式
        if (line.length() >= 2) {
            String first2Chars = line.substring(0, 2);
            // UTF-16 BE BOM: FE FF
            if ("\uFEFF".equals(first2Chars)) {
                return line.substring(2);
            }
        }
        
        // 检查UTF-32 BOM（4字节）
        if (line.length() >= 4) {
            String first4Chars = line.substring(0, 4);
            // UTF-32 BE BOM: 00 00 FE FF
            // UTF-32 LE BOM: FF FE 00 00
            if (first4Chars.contains("\uFEFF") || first4Chars.contains("\uFFFE")) {
                // 简化处理：如果前4个字符中包含BOM，移除包含BOM的部分
                return line.replaceFirst("^[\uFEFF\uFFFE]+", "");
            }
        }
        
        return line;
    }
    
    /**
     * 解析单行CSV数据
     */
    private String[] parseLine(String line, CsvConfig config) throws CsvParseException {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        boolean escapeNext = false;
        
        char delimiter = config.getDelimiter();
        char quoteChar = config.getQuoteChar();
        char escapeChar = config.getEscapeChar();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (escapeNext) {
                currentField.append(c);
                escapeNext = false;
                continue;
            }
            
            if (c == escapeChar) {
                escapeNext = true;
                continue;
            }
            
            if (c == quoteChar) {
                if (config.isStrictQuotes()) {
                    inQuotes = !inQuotes;
                } else {
                    if (inQuotes) {
                        // 检查是否是转义的引号
                        if (i + 1 < line.length() && line.charAt(i + 1) == quoteChar) {
                            currentField.append(quoteChar);
                            i++; // 跳过下一个引号
                        } else {
                            inQuotes = false;
                        }
                    } else {
                        inQuotes = true;
                    }
                }
            } else if (c == delimiter && !inQuotes) {
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        // 添加最后一个字段
        fields.add(currentField.toString());
        
        if (inQuotes) {
            throw new CsvParseException("未闭合的引号");
        }
        
        return fields.toArray(new String[0]);
    }
}
