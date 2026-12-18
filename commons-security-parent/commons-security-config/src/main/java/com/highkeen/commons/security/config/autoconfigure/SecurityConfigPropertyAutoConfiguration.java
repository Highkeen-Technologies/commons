package com.highkeen.commons.security.config.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.highkeen.commons.security.config.SecurityConfigProperty;

/** Binds {@code com.highkeen.commons.security.config.*} to {@link SecurityConfigProperty}. */
@AutoConfiguration
@EnableConfigurationProperties(SecurityConfigProperty.class)
public class SecurityConfigPropertyAutoConfiguration {
}
