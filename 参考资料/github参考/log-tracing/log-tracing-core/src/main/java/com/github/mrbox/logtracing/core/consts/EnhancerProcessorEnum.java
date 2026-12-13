package com.github.mrbox.logtracing.core.consts;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 *
 * @author Zwk
 */
@Getter
@RequiredArgsConstructor
public enum EnhancerProcessorEnum {
    MDC("MDC"),
    SKY_WALKING("SkyWalking");


    private final String name;
}
