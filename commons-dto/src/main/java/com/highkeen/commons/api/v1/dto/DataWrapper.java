package com.highkeen.commons.api.v1.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DataWrapper<T> {

	private final T data;

}
