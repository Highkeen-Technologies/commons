package com.highkeen.commons.rule.engine.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.highkeen.commons.rule.engine.ReactiveInferenceEngine;
import com.highkeen.commons.rule.engine.ReactiveRuleEngine;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLKeywordResolver;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLResolver;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLResolverMetaData;
import com.highkeen.commons.rule.engine.vo.RuleCondition;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class RuleEngineAutoConfigurationTest {

	/** An application's resolver: $(limits.maxClaim) is 5000. */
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

	/** An application's engine, written as the docs describe. */
	static class ClaimEngine extends ReactiveInferenceEngine<Map<String, Object>, List<String>> {
		@Override
		protected Mono<List<String>> populateOutput(Flux<RuleCondition> conditions, Map<String, Object> input) {
			return conditions.filter(RuleCondition::isStatus).map(c -> c.getErrorCode().orElseThrow()).collectList();
		}

		@Override
		protected Flux<RuleCondition> getRuleConditions() {
			return Flux.just(RuleCondition.builder().condition("input.amount > $(limits.maxClaim)")
					.errorCode(Optional.of("TOO_HIGH")).build());
		}
	}

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(RuleEngineAutoConfiguration.class));

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(RuleEngineAutoConfiguration.class.getName());
	}

	@Test
	void applicationEngineRunsWithAutoConfiguredParsers() {
		runner.withBean(LimitsResolver.class).withBean(ClaimEngine.class).run(context -> {
			ReactiveRuleEngine ruleEngine = context.getBean(ReactiveRuleEngine.class);
			ClaimEngine engine = context.getBean(ClaimEngine.class);

			assertThat(ruleEngine.run(engine, Map.<String, Object>of("amount", 6000)).block())
					.containsExactly("TOO_HIGH");
			assertThat(ruleEngine.run(engine, Map.<String, Object>of("amount", 100)).block()).isEmpty();
		});
	}

	@Test
	void startsWithoutResolvers() {
		runner.run(context -> assertThat(context.getBean(ReactiveDSLKeywordResolver.class).getDslKeywordResolverList())
				.isEmpty());
	}
}
