package com.highkeen.commons.rule.engine.helper;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Evaluates rule conditions and actions: first resolves {@code $(namespace.keyword)} DSL keywords, then runs the
 * MVEL expression with the variables {@code input} (and {@code output} for actions).
 */
@Slf4j
@Component
public class ReactiveRuleParser<T, O> {

	@Autowired
	protected ReactiveDSLParser dslParser;

	@Autowired
	protected MVELParser mvelParser;

	private static final String INPUT_KEYWORD = "input";
	private static final String OUTPUT_KEYWORD = "output";

	/**
	 * @param expression  the condition, e.g. {@code input.amount > $(limits.maxClaim)}
	 * @param inputData   the data the condition is evaluated against
	 * @param contextData extra data passed to the DSL resolvers
	 * @return the condition's result; a {@code RuleEvaluationException} error if it cannot be evaluated
	 */
	public Mono<Boolean> parseCondition(String expression, T inputData, Map<String, Object> contextData) {
		return dslParser.resolveDomainSpecificKeywords(expression, inputData, contextData).map(resolved -> {
			// expressions are logged, never the input or context data (they may contain personal data)
			log.debug("evaluating condition {}", resolved);
			Map<String, Object> variables = new HashMap<>();
			variables.put(INPUT_KEYWORD, inputData);
			return mvelParser.parseMvelExpression(resolved, variables);
		});
	}

	/**
	 * Runs an action expression; it can modify {@code output} (a {@code Map} or any mutable object).
	 *
	 * @param expression   the action, e.g. {@code output.put('discount', 10)}
	 * @param inputData    the input data
	 * @param outputResult the object the action writes to
	 * @param contextData  extra data passed to the DSL resolvers
	 * @return {@code outputResult} after the action ran
	 */
	public Mono<O> parseAction(String expression, T inputData, O outputResult, Map<String, Object> contextData) {
		return dslParser.resolveDomainSpecificKeywords(expression, inputData, contextData).map(resolved -> {
			log.debug("executing action {}", resolved);
			Map<String, Object> variables = new HashMap<>();
			variables.put(INPUT_KEYWORD, inputData);
			variables.put(OUTPUT_KEYWORD, outputResult);
			mvelParser.execute(resolved, variables);
			return outputResult;
		});
	}
}
