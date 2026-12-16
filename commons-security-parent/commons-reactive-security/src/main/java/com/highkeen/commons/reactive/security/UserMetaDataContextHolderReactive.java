package com.highkeen.commons.reactive.security;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.highkeen.commons.security.dto.UserMetaData;
import com.highkeen.commons.security.dto.UserType;

import reactor.core.publisher.Mono;

public class UserMetaDataContextHolderReactive {

	@SuppressWarnings({ "deprecation", "unchecked" })
	public static Mono<UserMetaData> getUserMetaData() {
		return ReactiveSecurityContextHolder.getContext().map(SecurityContext::getAuthentication)
				.cast(JwtAuthenticationToken.class).map(jwttoken -> {
					var builder = UserMetaData.builder();
					var client = jwttoken.getTokenAttributes().get("clientId");

					if (StringUtils.isEmpty(client)) {
						client = jwttoken.getTokenAttributes().get("client_id");
					}

					if (client != null && !StringUtils.isEmpty(client.toString())) {
						builder.userType(UserType.SYSTEM);
					} else {
						var userType = Optional.ofNullable(jwttoken.getTokenAttributes().get("userType"))
								.map(Object::toString).map(UserType::valueOf).orElse(null);
						builder.userType(userType);
					}

					builder.orgCode(Optional.ofNullable(jwttoken.getTokenAttributes().get("orgCode"))
							.map(Object::toString).orElse(null));

					builder.code(Optional.ofNullable(jwttoken.getTokenAttributes().get("code")).map(List.class::cast)
							.orElse(null));

					builder.userName(Optional.ofNullable(jwttoken.getTokenAttributes().get("preferred_username"))
							.map(Object::toString).orElse(""));

					builder.firstName(Optional.ofNullable(jwttoken.getTokenAttributes().get("given_name"))
							.map(Object::toString).orElse(""));

					builder.lastName(Optional.ofNullable(jwttoken.getTokenAttributes().get("family_name"))
							.map(Object::toString).orElse(""));

					builder.email(Optional.ofNullable(jwttoken.getTokenAttributes().get("email")).map(Object::toString)
							.orElse(""));

					builder.referralCode(Optional.ofNullable(jwttoken.getTokenAttributes().get("referralCode"))
							.map(Object::toString).orElse(""));

					builder.groupId(Optional.ofNullable(jwttoken.getTokenAttributes().get("groupId"))
							.map(Object::toString).orElse(""));

					return builder.build();
				});

	}

	public static Mono<List<String>> requestedUserOrganizationCode() {
		return getUserMetaData().filter(umd -> UserType.ORG.equals(umd.getUserType())).map(UserMetaData::getCode);
	}

	public static Mono<Boolean> checkUserTypeIn(UserType[] userTypes) {

		return getUserMetaData().map(um -> Arrays.asList(userTypes).contains(um.getUserType()));

	}

	public static Mono<Boolean> isASystemUser() {
		return checkUserTypeIn(new UserType[] { UserType.SYSTEM });
	}

	public static Mono<Boolean> isCurrentUserAllowedToExecuteOperationByUserType(UserType userType,
			List<String> codes) {
		return getUserMetaData().map(um -> {
			if (um.getUserType() == UserType.SYSTEM) {
				return true;
			} else {
				if (!CollectionUtils.isEmpty(codes)) {
					return userType == um.getUserType() && codes.stream().anyMatch(um.getCode()::contains);
				} else {
					return userType == um.getUserType() && userType == UserType.OSS;
				}

			}
		});

	}

}