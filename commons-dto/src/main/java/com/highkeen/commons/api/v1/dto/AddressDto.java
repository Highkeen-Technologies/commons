package com.highkeen.commons.api.v1.dto;

import java.util.Map;

import com.highkeen.commons.api.v1.dto.constant.AddressType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class AddressDto {

	private String id;
	private Map<String, Object> addressDetails;
	//private String addressType;
	
	private AddressType addressType;
	
}
