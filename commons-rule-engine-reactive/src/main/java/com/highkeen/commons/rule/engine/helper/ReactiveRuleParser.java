package com.highkeen.commons.rule.engine.helper;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class ReactiveRuleParser<T, O> {

    @Autowired
    protected ReactiveDSLParser dslParser;
    @Autowired
    protected MVELParser mvelParser;

    private final String INPUT_KEYWORD = "input";
    private final String OUTPUT_KEYWORD = "output";

    /**
     * Parsing in given priority/steps.
     *
     * Step 1. Resolve domain specific keywords first: $(rulenamespace.keyword)
     * Step 2. Resolve MVEL expression.
     *
     * @param expression
     * @param inputData
     */
    @SuppressWarnings("unchecked")
	public Mono<Boolean> parseCondition(String expression, T inputData,Map<String, Object> contextData) {
    	
        log.info("expression 1 {} ",expression);
        
        log.info("inputData 1 {} ",inputData.toString());

        log.info("contextData 1 {} ",contextData.toString());

    	
    	return dslParser.resolveDomainSpecificKeywords(expression,inputData,contextData)
    	.map(exp->{
    		if(inputData instanceof Map) {
            	Map<String, Map<String,Object>> input = new HashMap<>();
                input.put(INPUT_KEYWORD, (Map<String,Object>)inputData);
                log.info("mvelParser.parseMvelExpression(exp,input) 4 {} ",exp);
                log.info("mvelParser.parseMvelExpression(exp,input) 5 {} ",mvelParser.parseMvelExpression(exp,input));
            	return mvelParser.parseMvelExpression(exp,input);
            }
            else {
            	Map<String, Object> input = new HashMap<>();
            	input.put(INPUT_KEYWORD,inputData);
            	return mvelParser.parseMvelExpression(exp, input);
            }
    	});
    }

    /**
     * Parsing in given priority/steps.
     *
     * Step 1. Resolve domain specific keywords: $(rulenamespace.keyword)
     * Step 2. Resolve MVEL expression.
     *
     * @param expression
     * @param inputData
     * @param outputResult
     * @return
     */
    @SuppressWarnings("unchecked")
	public Mono<O> parseAction(String expression, T inputData, O outputResult,Map<String, Object> contextData) {
    	
    	return dslParser.resolveDomainSpecificKeywords(expression,inputData,contextData)
    	    	.map(exp->{
    	    		if(inputData instanceof Map && outputResult instanceof Map) {
    	            	Map<String, Map<String,Object>> input = new HashMap<>();
    	                input.put(INPUT_KEYWORD, (Map<String,Object>)inputData);
    	                input.put(OUTPUT_KEYWORD, (Map<String,Object>)outputResult);
    	            	mvelParser.parseMvelExpression(exp,input);
    	            	
    	            }
    	            else {
    	            	Map<String, Object> input = new HashMap<>();
    	            	input.put(INPUT_KEYWORD,inputData);
    	            	input.put(OUTPUT_KEYWORD, outputResult);
    	            }
    	    		return outputResult;
    	    	});
    }

}
