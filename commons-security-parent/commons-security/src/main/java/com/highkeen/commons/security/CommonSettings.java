package com.highkeen.commons.security;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import com.highkeen.commons.security.resource.authorization.dto.ScopeVO;

@Configuration
public class CommonSettings {

    @Bean
    @ConditionalOnMissingBean(name = "scopeMap")
    @Order()
    Map<String, List<ScopeVO>> scopeMap(){
			Map<String, List<ScopeVO>> scopeMap = new HashMap<>();
			return scopeMap;
		}
}
