package com.highkeen.commons.rule.engine;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.highkeen.commons.rule.engine.helper.ReactiveRuleParser;
import com.highkeen.commons.rule.engine.vo.RuleCondition;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public abstract class ReactiveInferenceEngine<T, O> {

    @Autowired
    private ReactiveRuleParser<T, O> ruleParser;

    /**
     * Runs the engine: evaluates every rule condition against the input and builds the output.
     *
     * @param inputData   the data the rule conditions are evaluated against
     * @param contextData extra variables available to the rule expressions
     * @return the output built by {@link #populateOutput(Flux, Object)}
     */
    public final Mono<O> run (T inputData,Map<String, Object> contextData){
    	
        //STEP 1 (MATCH) : Match the facts and data against the set of rules.
    	Flux<RuleCondition> matches=match(inputData,contextData);
        //STEP 2 (RESOLVE) : Resolve the conflict and give the selected one rule.
        /*Rule resolvedRule = resolve(conflictSet);
        if (null == resolvedRule){
            return null;
        }*/

        //STEP 3 (EXECUTE) : Run the action of the selected rule on given data and return the output.
        return populateOutput(matches, inputData);
    }

    /**
     * Matches the input against all rule conditions. Any pattern-matching algorithm could be used:
     * 1. Rete
     * 2. Linear
     * 3. Treat
     * 4. Leaps
     *
     * Here we are using Linear matching algorithm for pattern matching.
     *
     * @param inputData   the data the rule conditions are evaluated against
     * @param contextData extra variables available to the rule expressions
     * @return every rule condition, with its status set to the evaluation result
     */
    protected Flux<RuleCondition> match(T inputData,Map<String, Object> contextData){
    	return getRuleConditions()
    	.flatMap(ruleCondition -> parse(ruleCondition, inputData,contextData));
    }

    
    private Mono<RuleCondition> parse(RuleCondition ruleCondition, T inputData,Map<String, Object> contextData){
    	return ruleParser.parseCondition(ruleCondition.getCondition(), inputData,contextData)
        // a copy per run: rule conditions are often cached and shared between concurrent runs
        .map(result -> ruleCondition.toBuilder().status(result).build());
    }

    /**
     * Builds the output from the evaluated rule conditions.
     *
     * @param ruleConditions the rule conditions with their evaluation status set
     * @param inputData      the data the conditions were evaluated against
     * @return the engine output
     */
    protected abstract Mono<O> populateOutput(Flux<RuleCondition> ruleConditions,T inputData);
    protected abstract Flux<RuleCondition> getRuleConditions();
    
   
} 
