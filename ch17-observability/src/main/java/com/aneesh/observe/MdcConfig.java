package com.aneesh.observe;

import io.micrometer.context.ContextRegistry;

import org.slf4j.MDC;
import org.springframework.context.annotation.Configuration;

/** Copies the Reactor context value into the logging MDC. */
@Configuration
public class MdcConfig {

    public MdcConfig() {
        ContextRegistry.getInstance().registerThreadLocalAccessor(
                CorrelationFilter.KEY,
                () -> MDC.get(CorrelationFilter.KEY),
                value -> MDC.put(CorrelationFilter.KEY, value),
                () -> MDC.remove(CorrelationFilter.KEY));
    }
}
