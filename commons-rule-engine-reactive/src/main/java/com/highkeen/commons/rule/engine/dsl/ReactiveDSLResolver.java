package com.highkeen.commons.rule.engine.dsl;

import java.util.Map;

import reactor.core.publisher.Mono;

public interface ReactiveDSLResolver {
    Mono<Object> resolveValue(String keyword,Object inputData,Map<String, Object> contextData);
    ReactiveDSLResolverMetaData getMetaData();
    
    			
}
