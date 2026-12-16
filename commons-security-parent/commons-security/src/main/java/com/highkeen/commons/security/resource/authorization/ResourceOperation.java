//package com.highkeen.fettle.commons.security.resource.authorization;
//
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//import org.keycloak.authorization.client.AuthzClient;
//import org.keycloak.authorization.client.resource.PolicyResource;
//import org.keycloak.authorization.client.resource.ProtectedResource;
//import org.keycloak.representations.idm.authorization.DecisionStrategy;
//import org.keycloak.representations.idm.authorization.Logic;
//import org.keycloak.representations.idm.authorization.ResourceRepresentation;
//import org.keycloak.representations.idm.authorization.ScopeRepresentation;
//import org.keycloak.representations.idm.authorization.UmaPermissionRepresentation;
//import org.springframework.beans.BeansException;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.ApplicationContext;
//import org.springframework.context.ApplicationContextAware;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.oauth2.core.AbstractOAuth2Token;
//import org.springframework.stereotype.Component;
//import org.springframework.util.CollectionUtils;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.client.RestTemplate;
//
//import com.highkeen.fettle.commons.api.v1.dto.PairDto;
//import com.highkeen.fettle.commons.security.keycloak.config.KeyCloakSettings;
//import com.highkeen.fettle.commons.security.resource.authorization.constant.IdentityTeminologyPrefix;
//import com.highkeen.fettle.commons.security.resource.authorization.dto.ResourceOpsDTO;
//import com.highkeen.fettle.commons.security.resource.authorization.dto.ScopeVO;
//
//@Component
//public class ResourceOperation implements ApplicationContextAware {
//
//	@Autowired
//	private KeyCloakSettings keyCloakSettings;
//
//	@Autowired
//	private Map<String, List<ScopeVO>> scopeMap;
//
//	private ApplicationContext applicationContext = null;
//	
//	private RestTemplate restTemplate;
//	
//	private static final String TOKEN_URLPATTERN="%s/realms/%s/protocol/openid-connect/token";
//	
//	public ResourceOperation() {
//		restTemplate=new RestTemplate();
//	}
//
//	public void apply(ResourceOpsDTO resourceOpsDTO) {
//
//		apply(resourceOpsDTO, false);
//
//	}
//
//	public void apply(ResourceOpsDTO resourceOpsDTO, boolean isCurrentUser) {
//
//		String userName = isCurrentUser ? SecurityContextHolder.getContext().getAuthentication().getName()
//				: keyCloakSettings.getUsername();
//
//		String resourceName = String.join(":", IdentityTeminologyPrefix.RESOURCE.prefix(),
//				resourceOpsDTO.getResourceType().toLowerCase(), resourceOpsDTO.getResourceId());
//		
//		
//		List<PairDto<String, List<String>>> rmp=
//				!CollectionUtils.isEmpty(resourceOpsDTO.getPermissionRoleMapping())?resourceOpsDTO.getPermissionRoleMapping():
//		resourceOpsDTO.getPermissionUserMapping();
//		
//		
//		List<String> optedActions = rmp.stream().map(PairDto::getKey)
//				.collect(Collectors.toList());
//		ProtectedResource protectedResource = applicationContext.getBean(AuthzClient.class).protection().resource();
//
//		Set<ScopeRepresentation> optedScopes = new HashSet<>();
//		scopeMap.get(resourceOpsDTO.getResourceType()).stream()
//				.filter(scopeVo -> optedActions.contains(scopeVo.getDisplayName()))
//				.forEach(scopeVo -> {
//					optedScopes.add(new ScopeRepresentation(scopeVo.getName()));
//					optedScopes.addAll(scopeVo.getDerievedScopes().stream()
//							.map(scopeName -> new ScopeRepresentation(scopeName)).collect(Collectors.toSet()));
//				});
//
//		switch (resourceOpsDTO.getActionType()) {
//		case CREATE:
//
//			createResource(resourceOpsDTO, resourceName, protectedResource, optedScopes, isCurrentUser);
//			break;
//		case UPDATE:
//			try {
//				ResourceRepresentation resourceToBeUpdated = protectedResource.findByName(resourceName, userName);
//				protectedResource.delete(resourceToBeUpdated.getId());
//			} catch (Exception e) {
//			}
//
//			createResource(resourceOpsDTO, resourceName, protectedResource, optedScopes, isCurrentUser);
//			break;
//		case DELETE:
//			try {
//				ResourceRepresentation resourceToBeDeleted = protectedResource.findByName(resourceName, userName);
//				protectedResource.delete(resourceToBeDeleted.getId());
//			} catch (Exception e) {
//			}
//
//		}
//
//	}
//
//	private void createResource(ResourceOpsDTO resourceOpsDTO, String resourceName, ProtectedResource protectedResource,
//			Set<ScopeRepresentation> optedScopes, boolean isCurrentUser) {
//		String resourceType = String.join(":", IdentityTeminologyPrefix.RESOURCE_TYPE.prefix(),
//				resourceOpsDTO.getResourceType().toLowerCase());
//
//		ResourceRepresentation resource = new ResourceRepresentation();
//		String userName = isCurrentUser ? SecurityContextHolder.getContext().getAuthentication().getName()
//				: keyCloakSettings.getUsername();
//
//		resource.setName(resourceName);
//		resource.setType(resourceType);
//		resource.setScopes(optedScopes);
//		resource.setOwner(userName);
//		resource.setOwnerManagedAccess(Boolean.TRUE);
//
//		ResourceRepresentation resourceCreated = protectedResource.create(resource);
//
//		PolicyResource policyResource = createPolicyResource(resourceCreated.getId(), isCurrentUser);
//
//		if (!CollectionUtils.isEmpty(resourceOpsDTO.getPermissionRoleMapping())) {
//			resourceOpsDTO.getPermissionRoleMapping().stream().forEach(entry -> {
//
//				UmaPermissionRepresentation umaPermissionRepresentation = new UmaPermissionRepresentation();
//
//				String policyName = String.join(":", IdentityTeminologyPrefix.POLICY.prefix(),
//						entry.getKey().toLowerCase(), resourceOpsDTO.getResourceType().toLowerCase(),
//						resourceOpsDTO.getResourceId().toLowerCase());
//
//				umaPermissionRepresentation.setName(policyName);
//				umaPermissionRepresentation.setOwner(userName);
//				umaPermissionRepresentation.setDecisionStrategy(DecisionStrategy.AFFIRMATIVE);
//				umaPermissionRepresentation.setLogic(Logic.POSITIVE);
//				Set<String> policySepcficScopeSet = new HashSet<>();
//				scopeMap.get(resourceOpsDTO.getResourceType()).forEach(action -> {
//					if (action.getDisplayName().equalsIgnoreCase(entry.getKey())) {
//						policySepcficScopeSet.add(action.getName());
//						policySepcficScopeSet.addAll(action.getDerievedScopes());
//					}
//				});
//				umaPermissionRepresentation.setScopes(policySepcficScopeSet);
//				umaPermissionRepresentation.setRoles(new HashSet<>(entry.getValue()));
//				policyResource.create(umaPermissionRepresentation);
//			});
//		}
//
//		if (!CollectionUtils.isEmpty(resourceOpsDTO.getPermissionUserMapping())) {
//			resourceOpsDTO.getPermissionUserMapping().stream().forEach(entry -> {
//
//				UmaPermissionRepresentation umaPermissionRepresentation = new UmaPermissionRepresentation();
//
//				String policyName = String.join(":", IdentityTeminologyPrefix.POLICY.prefix(),
//						entry.getKey().toLowerCase(), resourceOpsDTO.getResourceType().toLowerCase(),
//						resourceOpsDTO.getResourceId().toLowerCase());
//
//				umaPermissionRepresentation.setName(policyName);
//				umaPermissionRepresentation.setOwner(userName);
//				umaPermissionRepresentation.setDecisionStrategy(DecisionStrategy.AFFIRMATIVE);
//				umaPermissionRepresentation.setLogic(Logic.POSITIVE);
//				Set<String> policySepcficScopeSet = new HashSet<>();
//				scopeMap.get(resourceOpsDTO.getResourceType()).forEach(action -> {
//					if (action.getDisplayName().equalsIgnoreCase(entry.getKey())) {
//						policySepcficScopeSet.add(action.getName());
//						policySepcficScopeSet.addAll(action.getDerievedScopes());
//					}
//				});
//				umaPermissionRepresentation.setScopes(policySepcficScopeSet);
//				umaPermissionRepresentation.setUsers(new HashSet<>(entry.getValue()));
//				policyResource.create(umaPermissionRepresentation);
//			});
//		}
//
//	}
//
//	@Override
//	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
//		this.applicationContext = applicationContext;
//	}
//
//	private PolicyResource createPolicyResource(String resourceId, boolean isCurrentUser) {
//		PolicyResource policyResource = null;
//		AuthzClient authzClient = applicationContext.getBean(AuthzClient.class);
//		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//		if (isCurrentUser && (authentication != null && (authentication.getCredentials() instanceof AbstractOAuth2Token))) {
//			
//			String exchangeToekn=getExchangeToken(((AbstractOAuth2Token) authentication.getCredentials()).getTokenValue(),SecurityContextHolder.getContext().getAuthentication().getName());
////				policyResource = authzClient.protection(
////						((AbstractOAuth2Token) authentication.getCredentials()).getTokenValue()).policy(resourceId);
//				
//				policyResource = authzClient.protection(exchangeToekn)
//						.policy(resourceId);
//				
//
//		} else {
//			policyResource = authzClient.protection(keyCloakSettings.getUsername(), keyCloakSettings.getPassword())
//					.policy(resourceId);
//		}
//		//policyResource=authzClient.protection().policy(resourceId);
//		return policyResource;
//	}
//	
//	
//	private String getExchangeToken(String token,String userName) {
//		
//		HttpHeaders headers = new HttpHeaders();
//		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//		
//		MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
//		map.add("client_id",keyCloakSettings.getClientId());
//		map.add("client_secret",keyCloakSettings.getClientSecret());
//		map.add("subject_token", token);
//		map.add("grant_type", "urn:ietf:params:oauth:grant-type:token-exchange");
//		
//		HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(map, headers);
//		
//		@SuppressWarnings("rawtypes")
//		ResponseEntity<Map> response =
//			    restTemplate.exchange(String.format(TOKEN_URLPATTERN,keyCloakSettings.getHost(),keyCloakSettings.getRealm()),
//			                          HttpMethod.POST,
//			                          entity,
//			                          Map.class);
//		
//		return response.getBody().get("access_token").toString();
//	}
//
//}
//package com;




