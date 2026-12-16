package com.highkeen.commons.coreapi.domain.api.model;

import java.util.HashMap;
import java.util.Map;

import com.highkeen.commons.api.v1.dto.constant.AddressType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class Address {
	private String id;
	private Map<String, Object> addressDetails = new HashMap<>();
	private AddressType addressType;

}
