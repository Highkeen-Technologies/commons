package com.highkeen.commons.rule.engine.helper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.highkeen.commons.rule.engine.RuleEvaluationException;
import com.highkeen.commons.rule.engine.dsl.DSLPatternUtil;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLKeywordResolver;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

@Slf4j
@Service
public class ReactiveDSLParser {

    @Autowired
    private ReactiveDSLKeywordResolver keywordResolver;
    @Autowired
    private DSLPatternUtil dslPatternUtil;

    public Mono<String> resolveDomainSpecificKeywords(String expression,Object inputData,Map<String, Object> contextData){
    	return executeDSLResolver(expression,inputData,contextData)
    	.map(map-> replaceKeywordsWithValue(expression, map));
    }

    private Mono<Map<String, Object>> executeDSLResolver(String expression,Object inputData,Map<String, Object> contextData) {
        List<String> listOfDslKeyword = dslPatternUtil.getListOfDslKeywords(expression);
        return Flux.fromIterable(listOfDslKeyword)
        .flatMap( dslKeyword -> {
                            String extractedDslKeyword = dslPatternUtil.extractKeyword(dslKeyword);
                            String keyResolver = dslPatternUtil.getKeywordResolver(extractedDslKeyword);
                            String keywordValue = dslPatternUtil.getKeywordValue(extractedDslKeyword);
                            return keywordResolver.getResolver(keyResolver)
                                    .map(resolver -> Mono.just(dslKeyword)
                                            .zipWith(resolver.resolveValue(keywordValue, inputData, contextData)))
                                    .orElseGet(() -> Mono.error(new RuleEvaluationException(
                                            "No DSL resolver registered for namespace '" + keyResolver + "' in "
                                                    + dslKeyword)));
                        })
        .collectMap(Tuple2::getT1, Tuple2::getT2);
    }

    private String replaceKeywordsWithValue(String expression, Map<String, Object> dslKeywordToResolverValueMap){
        List<String> keyList = dslKeywordToResolverValueMap.keySet().stream().collect(Collectors.toList());
        for (int index = 0; index < keyList.size(); index++){
            String key = keyList.get(index);
            String dslResolveValue = String.valueOf(dslKeywordToResolverValueMap.get(key));
            expression = expression.replace(key, dslResolveValue);
        }
        return expression;
    }
}
