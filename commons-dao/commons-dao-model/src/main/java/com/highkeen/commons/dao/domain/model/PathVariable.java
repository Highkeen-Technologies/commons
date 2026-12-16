package com.highkeen.commons.dao.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PathVariable {
	private String urlPlaceholder;
	private String alias;
	private String info; 
}
