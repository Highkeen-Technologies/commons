package com.highkeen.commons.security.resource.authorization.constant;

public enum IdentityTeminologyPrefix {
	RESOURCE("urn:fettle:resources"),
	RESOURCE_TYPE("urn:fettle:resources"),
	SCOPE("urn:fettle:scopes"),
	PERMISSION("urn:fettle:permissions"),
	POLICY("urn:fettle:polcies");
	
	private String prefix;
	
	IdentityTeminologyPrefix(String prefix){
		this.prefix = prefix;
	}

	public String prefix() {
		return prefix;
	}
	
	
}
