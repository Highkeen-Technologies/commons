package com.highkeen.commons.rule.engine;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.util.CollectionUtils;

import com.highkeen.commons.rule.engine.ReactiveRuleEngine;

import lombok.extern.slf4j.Slf4j;
import reactor.test.StepVerifier;

//@SpringBootTest
//@SpringBootConfiguration
//@ComponentScan(basePackageClasses = RuleEngineTest.class)
@Slf4j
public class RuleEngineTest {
	
	@Autowired
	private SampleReactiveInferenceEngine sampleReactiveInferenceEngine;

	@Autowired
	private ReactiveRuleEngine reactiveRuleEngine;  
	
	@Test
	public void test() {
		/*
		 * log.info("test all rule passed"); Map<String,Object> data=Map.of("name",
		 * "samik");
		 * 
		 * var sub=reactiveRuleEngine.run(sampleReactiveInferenceEngine, data);
		 * 
		 * StepVerifier.create(sub) .expectNextMatches(res->{ List<?> erros=(List<?>)
		 * res.get("fails"); return CollectionUtils.isEmpty(erros); }) .expectComplete()
		 * .verify();
		 */

	}
	
	
	@Test
	public void testRuleFails() {
		/*
		 * log.info("test rule fails"); Map<String,Object> data=Map.of("name", "ajay");
		 * 
		 * var sub=reactiveRuleEngine.run(sampleReactiveInferenceEngine, data);
		 * 
		 * StepVerifier.create(sub) .expectNextMatches(res->{ List<?> erros=(List<?>)
		 * res.get("fails"); return !CollectionUtils.isEmpty(erros); })
		 * .expectComplete() .verify();
		 */
	}
}
