package com.highkeen.commons.util.validator;

public interface DataTypeValidator {
	Object validateAndConvert(Object data,String pattern) throws Exception; 
}
