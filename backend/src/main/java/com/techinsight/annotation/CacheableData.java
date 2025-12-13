package com.techinsight.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义缓存注解
 *
 * @author TechInsight Team
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface CacheableData {

    /**
     * 缓存名称
     */
    String value();

    /**
     * 缓存键，支持 SpEL 表达式
     */
    String key() default "";

    /**
     * 缓存过期时间（秒）
     */
    long ttl() default 300;

    /**
     * 是否缓存 null 值
     */
    boolean cacheNull() default false;

    /**
     * 缓存条件，支持 SpEL 表达式
     */
    String condition() default "";

    /**
     * 缓存键生成器
     */
    String keyGenerator() default "";

    /**
     * 缓存管理器
     */
    String cacheManager() default "";
}
