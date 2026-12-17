package com.highkeen.commons.rule.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.highkeen.commons.rule.engine.dsl.DSLPatternUtil;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLKeywordResolver;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLResolver;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLResolverMetaData;
import com.highkeen.commons.rule.engine.helper.MVELParser;
import com.highkeen.commons.rule.engine.helper.ReactiveDSLParser;
import com.highkeen.commons.rule.engine.helper.ReactiveRuleParser;
import com.highkeen.commons.rule.engine.vo.RuleCondition;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class ReactiveInferenceEngineTest {

	/** Resolves $(limits.maxClaim) to 5000. */
	static class LimitsResolver implements ReactiveDSLResolver {
		@Override
		public Mono<Object> resolveValue(String keyword, Object inputData, Map<String, Object> contextData) {
			return Mono.just(5000);
		}

		@Override
		public ReactiveDSLResolverMetaData getMetaData() {
			return ReactiveDSLResolverMetaData.builder().groupName("limits").resolverKeyword("limits").build();
		}
	}

	/** Rules shared between runs, as a cache would hand them out. */
	static final List<RuleCondition> SHARED_RULES = List.of(
			RuleCondition.builder().condition("input.amount > $(limits.maxClaim)").errorCode(Optional.of("TOO_HIGH"))
					.build());

	static class ClaimEngine extends ReactiveInferenceEngine<Map<String, Object>, List<String>> {
		List<RuleCondition> rules = SHARED_RULES;

		@Override
		protected Mono<List<String>> populateOutput(Flux<RuleCondition> conditions, Map<String, Object> input) {
			return conditions.filter(RuleCondition::isStatus).map(c -> c.getErrorCode().orElseThrow()).collectList();
		}

		@Override
		protected Flux<RuleCondition> getRuleConditions() {
			return Flux.fromIterable(rules);
		}
	}

	AnnotationConfigApplicationContext context;
	ClaimEngine engine;

	@BeforeEach
	void start() {
		context = new AnnotationConfigApplicationContext(LimitsResolver.class, DSLPatternUtil.class,
				ReactiveDSLKeywordResolver.class, ReactiveDSLParser.class, MVELParser.class, ReactiveRuleParser.class,
				ClaimEngine.class);
		engine = context.getBean(ClaimEngine.class);
	}

	@AfterEach
	void stop() {
		context.close();
	}

	@Test
	void evaluatesRulesWithDslKeywords() {
		StepVerifier.create(engine.run(Map.of("amount", 6000), Map.of())).expectNext(List.of("TOO_HIGH"))
				.verifyComplete();
		StepVerifier.create(engine.run(Map.of("amount", 100), Map.of())).expectNext(List.of()).verifyComplete();
	}

	@Test
	void sharedRuleConditionsAreNeverModified() {
		engine.run(Map.of("amount", 6000), Map.of()).block();
		assertThat(SHARED_RULES.get(0).isStatus()).isFalse();
	}

	@Test
	void unknownDslNamespaceIsAClearError() {
		engine.rules = List.of(RuleCondition.builder().condition("input.amount > $(unknown.x)").build());
		StepVerifier.create(engine.run(Map.of("amount", 1), Map.of()))
				.expectErrorSatisfies(e -> assertThat(e).isInstanceOf(RuleEvaluationException.class)
						.hasMessageContaining("namespace 'unknown'"))
				.verify();
	}

	@Test
	void brokenRuleFailsTheRunInsteadOfCountingAsNotMatched() {
		engine.rules = List.of(RuleCondition.builder().condition("input.amount >").build());
		StepVerifier.create(engine.run(Map.of("amount", 1), Map.of())).expectError(RuleEvaluationException.class)
				.verify();
	}
}
