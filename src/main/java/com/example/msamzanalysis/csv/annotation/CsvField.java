package com.example.msamzanalysis.csv.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * CSV字段注解
 * 用于标记实体类字段与CSV列的映射关系
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CsvField {
    
    /**
     * CSV列名，如果不指定则使用字段名
     */
    String name() default "";
    
    /**
     * 列索引，从0开始，如果指定则优先使用索引而不是列名
     */
    int index() default -1;
    
    /**
     * 是否必填字段
     */
    boolean required() default false;
    
    /**
     * 默认值，当字段为空时使用
     */
    String defaultValue() default "";
    
    /**
     * 日期格式，用于日期类型字段的解析
     */
    String dateFormat() default "";
    
    /**
     * 是否忽略该字段
     */
    boolean ignore() default false;
    
    /**
     * 字段描述
     */
    String description() default "";
}
