package com.highkeen.commons.rule.engine.helper;

import java.util.Map;

import org.mvel2.MVEL;
import org.springframework.stereotype.Component;

import com.highkeen.commons.rule.engine.RuleEvaluationException;

/** Evaluates MVEL expressions. Errors are thrown as {@link RuleEvaluationException}, never swallowed. */
@Component
public class MVELParser {

	/**
	 * Evaluates a condition with {@code input} (and any other entries) as variables; properties of the
	 * {@code input} object can also be referenced directly, e.g. {@code amount > 5000}.
	 *
	 * @param expression  the MVEL condition
	 * @param inputObject variables, normally {@code input} and optionally {@code output}
	 * @return the condition's result
	 * @throws RuleEvaluationException when the expression is invalid or doesn't produce a boolean
	 */
	public boolean parseMvelExpression(String expression, Map<String, Object> inputObject) {
		return toBoolean(expression, () -> MVEL.eval(expression, inputObject.get("input"), inputObject));
	}

	/**
	 * Evaluates a condition against an object's properties.
	 *
	 * @param expression  the MVEL condition
	 * @param inputObject the object whose properties the expression references
	 * @return the condition's result
	 * @throws RuleEvaluationException when the expression is invalid or doesn't produce a boolean
	 */
	public boolean parseMvelExpression(String expression, Object inputObject) {
		return toBoolean(expression, () -> MVEL.eval(expression, inputObject));
	}

	/**
	 * Runs an action expression (e.g. {@code output.put('discount', input.amount * 0.1)}) for its side effects.
	 *
	 * @param expression the MVEL statement(s)
	 * @param variables  variables, normally {@code input} and {@code output}
	 * @throws RuleEvaluationException when the expression fails
	 */
	public void execute(String expression, Map<String, Object> variables) {
		try {
			MVEL.eval(expression, variables);
		} catch (RuntimeException e) {
			throw new RuleEvaluationException("Cannot execute rule action '" + expression + "': " + e.getMessage(), e);
		}
	}

	private static boolean toBoolean(String expression, java.util.function.Supplier<Object> evaluation) {
		Object result;
		try {
			result = evaluation.get();
		} catch (RuntimeException e) {
			throw new RuleEvaluationException("Cannot evaluate rule '" + expression + "': " + e.getMessage(), e);
		}
		if (result instanceof Boolean value) {
			return value;
		}
		throw new RuleEvaluationException("Rule '" + expression + "' must evaluate to true or false but gave " + result);
	}
}
