package com.highkeen.commons.rule.engine.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.highkeen.commons.rule.engine.RuleEvaluationException;

import lombok.AllArgsConstructor;
import lombok.Data;

class MVELParserTest {

	private final MVELParser parser = new MVELParser();

	@Data
	@AllArgsConstructor
	public static class Provider {
		private String providerLevel;
		private String gender;
	}

	@Test
	void evaluatesConditionsOnObjects() {
		String expression = "gender=='Female' && (providerLevel=='3' || providerLevel=='5')";
		assertThat(parser.parseMvelExpression(expression, new Provider("5", "Female"))).isTrue();
		assertThat(parser.parseMvelExpression(expression, (Object) new Provider("4", "Female"))).isFalse();
	}

	@Test
	void evaluatesConditionsOnInputVariable() {
		Map<String, Object> vars = Map.of("input", Map.of("amount", 6000));
		assertThat(parser.parseMvelExpression("input.amount > 5000", vars)).isTrue();
		assertThat(parser.parseMvelExpression("amount > 5000", vars)).isTrue();
	}

	@Test
	void invalidOrNonBooleanExpressionsAreErrorsNotFalse() {
		Map<String, Object> vars = Map.of("input", Map.of("amount", 6000));
		assertThatThrownBy(() -> parser.parseMvelExpression("input.amount >", vars))
				.isInstanceOf(RuleEvaluationException.class);
		assertThatThrownBy(() -> parser.parseMvelExpression("input.amount + 1", vars))
				.isInstanceOf(RuleEvaluationException.class).hasMessageContaining("must evaluate to true or false");
	}

	@Test
	void actionsModifyOutput() {
		Map<String, Object> output = new HashMap<>();
		parser.execute("output.put('discount', input.amount * 0.1)", Map.of("input", Map.of("amount", 1000), "output", output));
		assertThat(output).containsEntry("discount", 100.0);
	}
}
