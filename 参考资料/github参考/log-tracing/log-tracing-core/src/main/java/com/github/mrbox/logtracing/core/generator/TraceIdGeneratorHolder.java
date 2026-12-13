package com.github.mrbox.logtracing.core.generator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.ServiceLoader;
import java.util.stream.StreamSupport;

/**
 * TraceId 生成器持有者
 * <p>
 * 负责管理和提供 {@link TraceIdGenerator} 实例，支持多种获取方式（优先级从高到低）：
 * <ol>
 *     <li>手动设置：通过 {@link #setGenerator(TraceIdGenerator)} 设置</li>
 *     <li>Spring Bean：由 Spring 自动配置注入</li>
 *     <li>SPI 加载：通过 {@link ServiceLoader} 加载</li>
 *     <li>默认实现：使用 {@link DefaultTraceIdGenerator}</li>
 * </ol>
 *
 * @author Zwk
 */
public class TraceIdGeneratorHolder {

    private static final Logger logger = LoggerFactory.getLogger(TraceIdGeneratorHolder.class);

    /**
     * 当前使用的生成器实例
     */
    private static volatile TraceIdGenerator instance;

    /**
     * 默认生成器实例
     */
    private static final TraceIdGenerator DEFAULT_GENERATOR = new DefaultTraceIdGenerator();

    private TraceIdGeneratorHolder() {}

    /**
     * 手动设置 TraceId 生成器
     * <p>
     * 此方法设置的生成器具有最高优先级，会覆盖 Spring Bean 和 SPI 配置
     * <p>
     * 适用场景：
     * <ul>
     *     <li>非 Spring 环境下手动配置</li>
     *     <li>需要在运行时动态切换生成器</li>
     * </ul>
     *
     * @param generator TraceId 生成器实例，不能为 null
     * @throws IllegalArgumentException 如果 generator 为 null
     */
    public static void setGenerator(TraceIdGenerator generator) {
        if (generator == null) {
            throw new IllegalArgumentException("TraceIdGenerator 不能为 null");
        }
        instance = generator;
        logger.info("TraceIdGenerator 已设置: {}", generator.getClass().getName());
    }

    /**
     * 获取当前的 TraceId 生成器
     * <p>
     * 获取顺序：
     * <ol>
     *     <li>如果已手动设置或由 Spring 注入，直接返回</li>
     *     <li>尝试通过 SPI 加载</li>
     *     <li>返回默认实现 {@link DefaultTraceIdGenerator}</li>
     * </ol>
     *
     * @return TraceId 生成器实例，永不为 null
     */
    public static TraceIdGenerator getGenerator() {
        if (instance == null) {
            synchronized (TraceIdGeneratorHolder.class) {
                if (instance == null) {
                    instance = loadFromSPI();
                }
            }
        }
        return instance;
    }

    /**
     * 生成 TraceId
     * <p>
     * 便捷方法，等同于 {@code getGenerator().generate()}
     *
     * @return 生成的 TraceId 字符串
     */
    public static String generate() {
        return getGenerator().generate();
    }

    /**
     * 通过 SPI 机制加载 TraceId 生成器
     * <p>
     * 如果存在多个实现，选择 {@link TraceIdGenerator#getOrder()} 值最小的（优先级最高）
     *
     * @return 加载的生成器实例，如果没有找到则返回默认实现
     */
    private static TraceIdGenerator loadFromSPI() {
        try {
            ServiceLoader<TraceIdGenerator> serviceLoader = ServiceLoader.load(TraceIdGenerator.class);

            TraceIdGenerator generator = StreamSupport.stream(serviceLoader.spliterator(), false)
                    .min(Comparator.comparingInt(TraceIdGenerator::getOrder))
                    .orElse(null);

            if (generator != null) {
                logger.info("通过 SPI 加载 TraceIdGenerator: {} (order={})",
                        generator.getClass().getName(), generator.getOrder());
                return generator;
            }
        } catch (Exception e) {
            logger.warn("通过 SPI 加载 TraceIdGenerator 失败，使用默认实现", e);
        }

        logger.info("使用默认 TraceIdGenerator: {}", DEFAULT_GENERATOR.getClass().getName());
        return DEFAULT_GENERATOR;
    }
}
