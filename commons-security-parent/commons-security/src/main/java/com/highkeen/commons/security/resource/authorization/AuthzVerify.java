//package com.highkeen.fettle.commons.security.resource.authorization;
//
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//import org.keycloak.authorization.client.AuthzClient;
//import org.keycloak.authorization.client.representation.TokenIntrospectionResponse;
//import org.keycloak.representations.idm.authorization.AuthorizationRequest;
//import org.keycloak.representations.idm.authorization.AuthorizationResponse;
//import org.keycloak.representations.idm.authorization.Permission;
//import org.keycloak.representations.idm.authorization.PermissionTicketToken;
//import org.keycloak.representations.idm.authorization.ResourceRepresentation;
//import org.springframework.beans.BeansException;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.ApplicationContext;
//import org.springframework.context.ApplicationContextAware;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.oauth2.core.AbstractOAuth2Token;
//import org.springframework.stereotype.Component;
//import org.springframework.util.CollectionUtils;
//
//import com.highkeen.fettle.commons.security.HighkeenSecurityContext;
//import com.highkeen.fettle.commons.security.keycloak.config.KeyCloakSettings;
//import com.highkeen.fettle.commons.security.resource.authorization.constant.IdentityTeminologyPrefix;
//
//@Component
//public class AuthzVerify implements ApplicationContextAware{
//
//	
//	private ApplicationContext applicationContext = null;
//	
//	@Autowired
//	private KeyCloakSettings keyCloakSettings;
//	
//	public boolean hasAccess(String resourceType,String resourceID, String... scopes) {
//		resourceID=String.join(":", IdentityTeminologyPrefix.RESOURCE.prefix(),resourceType,resourceID);
//		try {
//			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//			if (authentication != null && (authentication.getCredentials() instanceof AbstractOAuth2Token)) {
//				AbstractOAuth2Token oauthToken = (AbstractOAuth2Token) authentication.getCredentials();
//				
//				/* Obtaining current state of requested user */
//			//	String currnetToken = applicationContext.getBean(AuthzClient.class).authorization(oauthToken.getTokenValue()).authorize().getToken();
//				
//				ResourceRepresentation rp=applicationContext.getBean(AuthzClient.class).protection().resource()
//						.findByName(resourceID, SecurityContextHolder.getContext().getAuthentication().getName());
//				
//				if(rp!=null){
//					return true;
//				}
//				
//				
//				String[] ids=applicationContext.getBean(AuthzClient.class).protection()
//						.resource()
//						.find(null, resourceID, null, null, null, null, false, true, false, null, 1);
//				
//				
//				Permission permission=new Permission();
//				permission.setResourceId(ids[0]);
//				//permission.setResourceName(applicationContext.getBean(AuthzClient.class).protection().resource().findByName(resourceID).getId());
//				permission.setScopes(Set.of(scopes));
//				PermissionTicketToken permissionTicketToken=new PermissionTicketToken(Arrays.asList(permission));
//				
//				
//				AuthorizationRequest request = new AuthorizationRequest();
//				request.setPermissions(permissionTicketToken);
//				
//			
//				
//				applicationContext.getBean(AuthzClient.class).authorization(oauthToken.getTokenValue()).authorize(request);
//				return true;
//			}
//		} catch (Exception e) {
//			return false;
//		}
//
//		return false;
//	}
//	
//	
//	public boolean hasAccessSkip(String skipiFRolePresent, String resourceType,String resourceID, String... scopes) {
//		
//		return hasRole(skipiFRolePresent) || hasAccess(resourceType, resourceID, scopes);
//	}
//	
//	public boolean hasRole(String role) {
//		
//		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//		
//		if(authentication ==null) {
//			return false;
//		}
//		boolean found=authentication.getAuthorities()
//		.stream()
//		.anyMatch(ga->ga.getAuthority().equalsIgnoreCase(role));
//		
//		return found;
//	}
//	
//	
//	
//	
//	public boolean hasAccessAndFound(String resourceType, String scope) {
//
//		try {
//			resourceType = String.join(":", IdentityTeminologyPrefix.RESOURCE_TYPE.prefix(), resourceType.toLowerCase());
//			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//			if (authentication != null && (authentication.getCredentials() instanceof AbstractOAuth2Token)) {
//				AbstractOAuth2Token oauthToken = (AbstractOAuth2Token) authentication.getCredentials();
//				String[] resourceIds = applicationContext.getBean(AuthzClient.class).protection().resource().find(null, null, null, null, resourceType, scope,
//						true, 0, 10000000);
//				List<Permission> permissions = Arrays.asList(resourceIds).stream().map(r -> {
//					Permission permission = new Permission();
//					permission.setResourceId(r);
//					permission.setScopes(Set.of(scope));
//					return permission;
//				}).collect(Collectors.toList());
//				
//				PermissionTicketToken permissionTicketToken = new PermissionTicketToken(permissions);
//				AuthorizationRequest request = new AuthorizationRequest();
//				request.setPermissions(permissionTicketToken);
//				
//				/* Obtaining current state token */
//				AuthorizationResponse authorizationResponse = applicationContext.getBean(AuthzClient.class)
//						.authorization(oauthToken.getTokenValue()).authorize(request);
//				
//				TokenIntrospectionResponse requestingPartyToken = applicationContext.getBean(AuthzClient.class).protection().introspectRequestingPartyToken(authorizationResponse.getToken());
//				
//				String resourceTypeIdentifier =  resourceType.concat(":");
//				List<String> resources=requestingPartyToken.getPermissions().stream().
//				filter(p-> p.getScopes().contains(scope))
//				.map(Permission::getResourceName)
//				.map(name-> name.replace(resourceTypeIdentifier, "").trim())
//				.collect(Collectors.toList());
//			
//				if(CollectionUtils.isEmpty(resources)) {
//					return false;
//				}
//				
//				Map<String, Object> map=new HashMap<>();
//				map.put("ids", resources);
//				HighkeenSecurityContext.storeData(map);
//				
//				return true;
//			}
//		} catch (Exception e) {
//			return false;
//		}
//
//		return false;
//	}
//	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException{
//		this.applicationContext = applicationContext;
//	}
//	
//	public boolean hasIdentity() {
//		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//		return authentication != null && (authentication.getCredentials() instanceof AbstractOAuth2Token);
//	}
//}
//package com;




