package com.highkeen.commons.util.vo;

import java.util.List;
import java.util.Optional;

import com.highkeen.commons.util.validator.DataType;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@AllArgsConstructor
@Builder
public class Field {
	@NotEmpty(message = "name cannot be null")
	@NotNull(message = "name cannot be null")
	private String name;
	private boolean required;
	@NotNull(message = "dataType cannot be null")
	private DataType dataType;
	private String format;
	private Optional<String> sourceApiId;
	private List<String> customValues;
	private boolean systemGenerated;

}
