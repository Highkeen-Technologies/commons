package com.highkeen.commons.util.rest.api.model;

import lombok.Getter;

@Getter
public class MessageWrapper {

	private String message;

	public MessageWrapper(String message) {
		super();
		this.message = message;
	}

}
