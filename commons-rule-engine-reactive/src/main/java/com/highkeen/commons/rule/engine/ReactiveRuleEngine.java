package com.highkeen.commons.rule.engine;

import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class ReactiveRuleEngine {

    public <T,R> Mono<R> run(ReactiveInferenceEngine<T, R> inferenceEngine, T inputData) {
         return run(inferenceEngine,inputData,Map.of());
    }
    
    public <T,R> Mono<R> run(ReactiveInferenceEngine<T, R> inferenceEngine, T inputData,Map<String, Object> contextData) {
        return inferenceEngine.run(inputData,contextData);
    }
    
    

}
