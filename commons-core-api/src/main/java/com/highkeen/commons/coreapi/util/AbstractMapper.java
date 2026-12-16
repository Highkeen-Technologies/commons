package com.highkeen.commons.coreapi.util;

public interface AbstractMapper<T,R> {
	R converFromDtoToVO(T t);
}
