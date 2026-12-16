package com.highkeen.commons.api.v1.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import lombok.Data;

// TODO: Auto-generated Javadoc
/**
 * Instantiates a new page request.
 */

/**
 * Instantiates a new page request.
 */
@Data
public class PageRequest {

	/** The page. */
	@Min(0)
	private int page=0;
	
	/** The size. */
	@Min(1)
	private int size=10;
	
	
	private boolean summary=true;
	
	private Boolean active;
	private List<String> sort;
}
