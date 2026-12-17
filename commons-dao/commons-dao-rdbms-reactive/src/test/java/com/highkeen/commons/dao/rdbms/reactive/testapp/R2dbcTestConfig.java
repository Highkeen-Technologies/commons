package com.highkeen.commons.dao.rdbms.reactive.testapp;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

import com.highkeen.commons.dao.rdbms.reactive.config.R2DBCConfig;

import io.r2dbc.spi.ConnectionFactories;
import io.r2dbc.spi.ConnectionFactory;

/** Plain Spring Data R2DBC on an in-memory H2 database, with the library's auditing config. */
@Configuration
@EnableR2dbcRepositories(basePackageClasses = MemberRepository.class)
@Import(R2DBCConfig.class)
public class R2dbcTestConfig extends AbstractR2dbcConfiguration {

	@Override
	public ConnectionFactory connectionFactory() {
		return ConnectionFactories.get("r2dbc:h2:mem:///highkeen-r2dbc-test;DB_CLOSE_DELAY=-1");
	}
}
