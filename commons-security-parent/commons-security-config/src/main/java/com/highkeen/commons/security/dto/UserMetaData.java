package com.highkeen.commons.security.dto;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class UserMetaData {

	private UserType userType;
	private List<String> code;
	private String userName;
	private String firstName;
	private String lastName;
	private String email;
	private String referralCode;
	private String groupId;
	private String orgCode;
}