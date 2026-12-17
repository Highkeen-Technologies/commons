package com.highkeen.commons.rule.engine;

import com.highkeen.commons.util.business.exception.HighkeenInternalErrorException;

/**
 * A rule could not be evaluated: invalid MVEL, a non-boolean condition, or a DSL keyword without a resolver. This is
 * a rule-configuration error, so it maps to HTTP 500 rather than silently counting as "rule not matched".
 */
public class RuleEvaluationException extends HighkeenInternalErrorException {

	private static final long serialVersionUID = 1L;

	public static final String ERROR_CODE = "ERR-RULE-01";

	public RuleEvaluationException(String message) {
		super(ERROR_CODE, message);
	}

	public RuleEvaluationException(String message, Throwable cause) {
		super(ERROR_CODE, message, cause);
	}
}
