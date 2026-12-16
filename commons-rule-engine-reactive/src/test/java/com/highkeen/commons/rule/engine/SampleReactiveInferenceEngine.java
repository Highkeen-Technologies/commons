package com.highkeen.commons.rule.engine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.highkeen.commons.rule.engine.ReactiveInferenceEngine;
import com.highkeen.commons.rule.engine.vo.RuleCondition;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class SampleReactiveInferenceEngine extends ReactiveInferenceEngine<Map<String,Object>, Map<String,Object>>{

	@Override
	protected Mono<Map<String, Object>> populateOutput(Flux<RuleCondition> ruleConditions,Map<String, Object> inputData) {
		return ruleConditions
		.filter(f-> !f.isStatus())
		.collectList()
		.map(p->{
			Map<String, Object> map=new LinkedHashMap<>();
			map.put("fails", p);
			return map;
		});
		
	}

	@Override
	protected Flux<RuleCondition> getRuleConditions() {
		return Flux.just(RuleCondition.builder().condition("input.name == \"samik\"")
				.errorCode(Optional.of("ERR01"))
				.errorMessage(Optional.of("not match"))
				.build());
	}

}
