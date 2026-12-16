package com.highkeen.commons.rule.engine.dsl;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReactiveDSLResolverMetaData {

	private String groupName;
	private String resolverKeyword;
	private String source;
	private String dataType;
	private String pattern;
	private String dispName;
	
	

}
