package com.github.mrbox.logtracing.core.generator;

/**
 * TraceId 生成器接口
 * <p>
 * 用户可以通过以下方式自定义 TraceId 生成策略：
 * <ul>
 *     <li>Spring 环境：定义 {@code @Bean} 类型的 TraceIdGenerator</li>
 *     <li>非 Spring 环境：通过 SPI 机制注册实现类</li>
 *     <li>手动设置：调用 {@link TraceIdGeneratorHolder#setGenerator(TraceIdGenerator)}</li>
 * </ul>
 * <p>
 * 优先级：手动设置 > Spring Bean > SPI > 默认实现
 *
 * @author Zwk
 * @see TraceIdGeneratorHolder
 * @see DefaultTraceIdGenerator
 */
public interface TraceIdGenerator {

    /**
     * 生成 TraceId
     *
     * @return 生成的 TraceId 字符串，不能为 null 或空字符串
     */
    String generate();

    /**
     * 获取优先级顺序
     * <p>
     * 当存在多个 SPI 实现时，数值越小优先级越高
     * <p>
     * 默认实现 {@link DefaultTraceIdGenerator} 的优先级为 {@link Integer#MAX_VALUE}
     *
     * @return 优先级数值，默认为 0
     */
    default int getOrder() {
        return 0;
    }
}
