package com.highkeen.commons.util.vo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import lombok.experimental.SuperBuilder;

class FieldAndRuleTest {

	@SuperBuilder
	static class Upload extends FieldAndRule {
	}

	@Test
	void builderKeepsDefaults() {
		Upload upload = Upload.builder().build();
		assertThat(upload.getFields()).isEmpty();
		assertThat(upload.getRules()).isEmpty();
		assertThat(upload.getStartDataRowNum()).isEqualTo(1);
	}
}
