package com.highkeen.commons.util.vo;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class FieldAndRule {
	@NotNull(message = "fields cannot be null")
	@NotEmpty(message = "fields cannot be empty")
	@Builder.Default
	private List<@Valid Field> fields = new ArrayList<>();
	@Builder.Default
	private List<@Valid Rule> rules = new ArrayList<>();
	private boolean stopIfFirstRuleFail;
	@Min(value = 0,message = "Header Row Num must be positive")
	@Builder.Default
	private int headerRowNum=0;
	@Min(value = 1,message = "Data Row Num must be positive and must be greater than Header Row Num")
	@Builder.Default
	private int startDataRowNum=1;

}
