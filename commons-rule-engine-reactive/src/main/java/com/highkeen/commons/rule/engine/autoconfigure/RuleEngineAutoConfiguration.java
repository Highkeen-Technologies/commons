package com.highkeen.commons.rule.engine.autoconfigure;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.highkeen.commons.rule.engine.ReactiveRuleEngine;
import com.highkeen.commons.rule.engine.dsl.DSLPatternUtil;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLKeywordResolver;
import com.highkeen.commons.rule.engine.dsl.ReactiveDSLResolver;
import com.highkeen.commons.rule.engine.helper.MVELParser;
import com.highkeen.commons.rule.engine.helper.ReactiveDSLParser;
import com.highkeen.commons.rule.engine.helper.ReactiveRuleParser;

/**
 * Provides the rule engine's parsers and the {@link ReactiveRuleEngine} façade. The application supplies its
 * {@code ReactiveInferenceEngine} subclasses and {@link ReactiveDSLResolver} beans; the keyword resolver collects every
 * resolver bean (none is fine).
 */
@AutoConfiguration
public class RuleEngineAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	DSLPatternUtil dslPatternUtil() {
		return new DSLPatternUtil();
	}

	@Bean
	@ConditionalOnMissingBean
	ReactiveDSLKeywordResolver reactiveDSLKeywordResolver(ObjectProvider<ReactiveDSLResolver> resolvers) {
		return new ReactiveDSLKeywordResolver(resolvers.orderedStream().toList());
	}

	@Bean
	@ConditionalOnMissingBean
	ReactiveDSLParser reactiveDSLParser() {
		return new ReactiveDSLParser();
	}

	@Bean
	@ConditionalOnMissingBean
	MVELParser mvelParser() {
		return new MVELParser();
	}

	/** Raw type, so it can be injected into every {@code ReactiveInferenceEngine<T, O>}. */
	@Bean
	@ConditionalOnMissingBean
	@SuppressWarnings("rawtypes")
	ReactiveRuleParser reactiveRuleParser() {
		return new ReactiveRuleParser();
	}

	@Bean
	@ConditionalOnMissingBean
	ReactiveRuleEngine reactiveRuleEngine() {
		return new ReactiveRuleEngine();
	}
}
