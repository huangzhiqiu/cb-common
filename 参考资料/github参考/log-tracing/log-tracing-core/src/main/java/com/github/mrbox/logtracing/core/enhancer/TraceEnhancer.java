package com.github.mrbox.logtracing.core.enhancer;

/**
 *
 * 链路追踪增强器接口
 * 实现此接口的类负责为特定组件（如消息队列）添加链路追踪能力
 *
 * @author Zwk
 */
public interface TraceEnhancer {

    /**
     * 执行增强操作
     *
     * 实现类应在此方法中完成对目标组件的链路追踪能力增强
     * 例如添加拦截器、后处理器等，以实现链路追踪ID的传递和处理
     */
    void enhance();
}
