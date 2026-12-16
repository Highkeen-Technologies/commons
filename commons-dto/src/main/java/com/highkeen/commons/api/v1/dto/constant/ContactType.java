package com.highkeen.commons.api.v1.dto.constant;

public enum ContactType {
	PRIMARY,ALTERNATE;
	
	
	public static ContactType findByContactType(String contactType){
        for(ContactType v : values()){
            if( v.name().equalsIgnoreCase(contactType)){
                return v;
            }
        }
        return null;
    }
}
