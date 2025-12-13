package com.techinsight.crawler;

import reactor.core.publisher.Mono;

/**
 * 数据采集器接口
 *
 * @author TechInsight Team
 */
public interface Fetcher {

    /**
     * 执行数据采集
     *
     * @return 采集结果
     */
    Mono<FetchResult> fetch();

    /**
     * 获取采集器名称
     *
     * @return 名称
     */
    String getName();

    /**
     * 获取采集器描述
     *
     * @return 描述
     */
    String getDescription();

    /**
     * 获取支持的数据源类型
     *
     * @return 数据源类型
     */
    String getSourceType();

    /**
     * 检查采集器是否可用
     *
     * @return 是否可用
     */
    boolean isAvailable();

    /**
     * 设置采集参数
     *
     * @param params 参数字典
     */
    default void setParameters(java.util.Map<String, Object> params) {
        // 默认实现：空操作
    }
}
