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
     * Run inference engine on set of rules for given data.
     * @param listOfRules
     * @param inputData
     * @return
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
     *We can use here any pattern matching algo:
     * 1. Rete
     * 2. Linear
     * 3. Treat
     * 4. Leaps
     *
     * Here we are using Linear matching algorithm for pattern matching.
     * @param listOfRules
     * @param inputData
     * @return
     */
    protected Flux<RuleCondition> match(T inputData,Map<String, Object> contextData){
    	return getRuleConditions()
    	.flatMap(ruleCondition -> parse(ruleCondition, inputData,contextData));
    }

    /**
     * We can use here any resolving techniques:
     * 1. Lex
     * 2. Recency
     * 3. MEA
     * 4. Refactor
     * 5. Priority wise
     *
     *  Here we are using find first rule logic.
     * @param conflictSet
     * @return
//     */
//    protected Rule resolve(List<Rule> conflictSet){
//        Optional<Rule> rule = conflictSet.stream()
//                .findFirst();
//        if (rule.isPresent()){
//            return rule.get();
//        }
//        return null;
//    }
    
    private Mono<RuleCondition> parse(RuleCondition ruleCondition, T inputData,Map<String, Object> contextData){
    	return ruleParser.parseCondition(ruleCondition.getCondition(), inputData,contextData)
        .map(result ->{
        	  ruleCondition.setStatus(result);
        	  return ruleCondition;
        });
    }

    /**
     * Execute selected rule on input data.
     * @param rule
     * @param inputData
     * @return
     */
    protected abstract Mono<O> populateOutput(Flux<RuleCondition> ruleConditions,T inputData);
    protected abstract Flux<RuleCondition> getRuleConditions();
    
   
} 
