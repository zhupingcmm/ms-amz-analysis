package com.example.msamzanalysis.csv.converter;

import com.example.msamzanalysis.csv.exception.CsvParseException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 数据类型转换器
 * 提供字符串到各种数据类型的转换功能
 */
public class TypeConverter {
    
    private static final Map<Class<?>, Function<String, Object>> converters = new HashMap<>();
    
    // 默认日期格式
    private static final DateTimeFormatter DEFAULT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/M/d");
    private static final DateTimeFormatter DEFAULT_DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    static {
        // 注册基本类型转换器
        converters.put(String.class, value -> value);
        converters.put(Integer.class, Integer::valueOf);
        converters.put(int.class, Integer::valueOf);
        converters.put(Long.class, Long::valueOf);
        converters.put(long.class, Long::valueOf);
        converters.put(Double.class, Double::valueOf);
        converters.put(double.class, Double::valueOf);
        converters.put(Float.class, Float::valueOf);
        converters.put(float.class, Float::valueOf);
        converters.put(Boolean.class, TypeConverter::parseBoolean);
        converters.put(boolean.class, TypeConverter::parseBoolean);
        converters.put(BigDecimal.class, BigDecimal::new);
        converters.put(LocalDate.class, value -> LocalDate.parse(value, DEFAULT_DATE_FORMATTER));
        converters.put(LocalDateTime.class, value -> LocalDateTime.parse(value, DEFAULT_DATETIME_FORMATTER));
    }
    
    /**
     * 转换字符串值到指定类型
     */
    @SuppressWarnings("unchecked")
    public static <T> T convert(String value, Class<T> targetType) throws CsvParseException {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        value = value.trim();
        
        Function<String, Object> converter = converters.get(targetType);
        if (converter == null) {
            throw new CsvParseException("不支持的数据类型: " + targetType.getName());
        }
        
        try {
            return (T) converter.apply(value);
        } catch (Exception e) {
            throw new CsvParseException("类型转换失败: " + value + " -> " + targetType.getSimpleName(), e);
        }
    }
    
    /**
     * 转换字符串值到指定类型（带自定义格式）
     */
    @SuppressWarnings("unchecked")
    public static <T> T convert(String value, Class<T> targetType, String format) throws CsvParseException {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        value = value.trim();
        
        try {
            if (targetType == LocalDate.class) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                return (T) LocalDate.parse(value, formatter);
            } else if (targetType == LocalDateTime.class) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                return (T) LocalDateTime.parse(value, formatter);
            } else {
                // 对于其他类型，使用默认转换器
                return convert(value, targetType);
            }
        } catch (DateTimeParseException e) {
            throw new CsvParseException("日期格式转换失败: " + value + " (格式: " + format + ")", e);
        } catch (Exception e) {
            throw new CsvParseException("类型转换失败: " + value + " -> " + targetType.getSimpleName(), e);
        }
    }
    
    /**
     * 注册自定义类型转换器
     */
    public static <T> void registerConverter(Class<T> type, Function<String, T> converter) {
        converters.put(type, value -> converter.apply(value));
    }
    
    /**
     * 解析布尔值
     */
    private static Boolean parseBoolean(String value) {
        String lowerValue = value.toLowerCase();
        switch (lowerValue) {
            case "true":
            case "1":
            case "yes":
            case "y":
            case "是":
                return true;
            case "false":
            case "0":
            case "no":
            case "n":
            case "否":
                return false;
            default:
                throw new IllegalArgumentException("无法解析布尔值: " + value);
        }
    }
    
    /**
     * 检查类型是否支持转换
     */
    public static boolean isSupported(Class<?> type) {
        return converters.containsKey(type);
    }
    
    /**
     * 获取所有支持的类型
     */
    public static Class<?>[] getSupportedTypes() {
        return converters.keySet().toArray(new Class<?>[0]);
    }
}
