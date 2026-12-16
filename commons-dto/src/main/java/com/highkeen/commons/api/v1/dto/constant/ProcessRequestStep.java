package com.highkeen.commons.api.v1.dto.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ProcessRequestStep {

	LOAD(0), VALIDATION(1), REPORT(2);

	private int order;

	public ProcessRequestStep getNextStep() {
		switch (this) {
		case LOAD: {
			return VALIDATION;

		}
		case VALIDATION: {
			return REPORT;
		}
		case REPORT: {
			return null;
		}
		default:
			return null;
		}
	}
}
