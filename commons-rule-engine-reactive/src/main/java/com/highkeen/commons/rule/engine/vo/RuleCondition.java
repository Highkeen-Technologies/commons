package com.highkeen.commons.rule.engine.vo;

import java.util.Optional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class RuleCondition {
	 private String condition; // input.amount > 5000 / input['paylaterId'] <1000 // 
	 private boolean status;
	 @Builder.Default
	 private Optional<String> errorCode=Optional.empty();
	 @Builder.Default
	 private Optional<String> errorMessage=Optional.empty();
}
