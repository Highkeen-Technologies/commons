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
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AbstractOAuth2Token;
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
	
	private static final String QUERY_PARAM="grant_type=%s&client_id=%s&client_secret=%s";
	
	private static final String B="Bearer ";
	
	@Autowired(required = false)
	private SecurityConfigProperty securityConfigProperty;

//	public OAuth2FeignRequestInterceptor oauth2FeignRequestInterceptor(OAuth2ClientContext oauth2ClientContext) {
//        return new OAuth2FeignRequestInterceptor(oauth2ClientContext, new ImplicitResourceDetails());
//    }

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
			throw new IllegalStateException("com.highkeen.commons.security.config.default-client-registration-id is not found");
		}
		return template -> {
			String token="";
			if(HighkeenSecurityContext.getCurrentIdentityType()==IdentityType.SYSTEM) {
				log.info("api called by servie account {}",template.url());
				token=fetchToken(clientRegistrations.findByRegistrationId(securityConfigProperty.getDefaultClientRegistrationId()));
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
	
	
	private String fetchToken(ClientRegistration clientRegistration) {
		String uri=clientRegistration.getProviderDetails().getTokenUri();
		String qp=String.format(QUERY_PARAM,
				clientRegistration.getAuthorizationGrantType().getValue().toLowerCase(),
				clientRegistration.getClientId(),
				clientRegistration.getClientSecret());
		HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/x-www-form-urlencoded");
        HttpEntity<String> entity = new HttpEntity<String>(qp, headers);
        
        ResponseEntity<AccessTokenResponse> response = new RestTemplate().exchange(uri, 
                HttpMethod.POST, entity, AccessTokenResponse.class);   
        
        if (response.getStatusCode().value() != HttpStatus.OK.value()) {
            log.error("Unauthorised access to protected resource", response.getStatusCode().value());
            throw new RuntimeException("Unauthorised access to protected resource");
        }
        String token=response.getBody().getToken();
        log.debug("feign client M2M uri: {},\n token: {}",uri,token);
        return token;
        
	}

}
