package com.highkeen.commons.client.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AbstractOAuth2Token;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import com.highkeen.commons.security.HighkeenSecurityContext;
import com.highkeen.commons.security.HighkeenSecurityContext.IdentityType;
import com.highkeen.commons.security.config.SecurityConfigProperty;
import com.highkeen.commons.security.dto.AccessTokenResponse;

import feign.RequestInterceptor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration(enforceUniqueMethods = false)
@ConditionalOnClass(FeignClient.class)
@Order(1)
public class FeignClientConfiguration {
	
	private static final String B="Bearer ";
	
	@Autowired(required = false)
	private SecurityConfigProperty securityConfigProperty;

	private final ClientCredentialsTokenCache tokenCache = new ClientCredentialsTokenCache();

	@Bean
	@Order(1)
	@ConditionalOnMissingBean(value = {ClientRegistrationRepository.class})
	public RequestInterceptor requestInterceptor() {
		return template -> {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			 log.debug("no ClientRegistrationRepository.class");
			if (authentication != null && (authentication.getCredentials() instanceof AbstractOAuth2Token)) {
				template.header(HttpHeaders.AUTHORIZATION,B+
						((AbstractOAuth2Token) authentication.getCredentials()).getTokenValue());
			}
		};
	}

		
	@Bean
	@Order(1)
	@ConditionalOnBean(value = ClientRegistrationRepository.class)
	public RequestInterceptor requestInterceptor(ClientRegistrationRepository clientRegistrations) {
		if(securityConfigProperty==null || StringUtils.isEmpty(securityConfigProperty.getDefaultClientRegistrationId())){
			throw new IllegalStateException("com.highkeen.commons.security.config.default-client-registration-id is not set");
		}
		return template -> {
			String token="";
			if(HighkeenSecurityContext.getCurrentIdentityType()==IdentityType.SYSTEM) {
				log.debug("api called by service account {}",template.url());
				token=tokenCache.get(securityConfigProperty.getDefaultClientRegistrationId(),
						id -> fetchToken(clientRegistrations.findByRegistrationId(id)));
			}
			else {
				Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
				if (authentication != null && (authentication.getCredentials() instanceof AbstractOAuth2Token)) {
					token=((AbstractOAuth2Token) authentication.getCredentials()).getTokenValue();
				}
			}
			
			template.header(HttpHeaders.AUTHORIZATION,B+token);
			
		};
	}
	
	
	/** Requests a client-credentials token; the form body is URL-encoded, so secrets may contain any character. */
	private AccessTokenResponse fetchToken(ClientRegistration clientRegistration) {
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("grant_type", clientRegistration.getAuthorizationGrantType().getValue());
		form.add("client_id", clientRegistration.getClientId());
		form.add("client_secret", clientRegistration.getClientSecret());
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

		AccessTokenResponse response = new RestTemplate().postForObject(
				clientRegistration.getProviderDetails().getTokenUri(), new HttpEntity<>(form, headers),
				AccessTokenResponse.class);
		if (response == null || response.getToken() == null) {
			throw new IllegalStateException("No access token returned for client registration "
					+ clientRegistration.getRegistrationId());
		}
		return response;
	}

}
