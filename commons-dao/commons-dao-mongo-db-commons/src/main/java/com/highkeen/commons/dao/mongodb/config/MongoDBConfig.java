package com.highkeen.commons.dao.mongodb.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.ReactiveMongoTransactionManager;

/**
 * Auto-configuration that declares a MongoDB transaction manager so {@code @Transactional} works:
 * {@link MongoTransactionManager} with the blocking driver, {@link ReactiveMongoTransactionManager} with the reactive
 * driver. Opt-in with {@code com.highkeen.commons.dao.mongodb.transactions.enabled=true}: MongoDB transactions need a
 * replica set, and a standalone server rejects them.
 */
@AutoConfiguration(afterName = {
		"org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration",
		"org.springframework.boot.data.mongodb.autoconfigure.DataMongoReactiveAutoConfiguration" },
		beforeName = "org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration")
@ConditionalOnProperty(prefix = "com.highkeen.commons.dao.mongodb.transactions", name = "enabled", havingValue = "true")
public class MongoDBConfig {

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "com.mongodb.client.MongoDatabase")
	static class Blocking {

		@Bean
		@ConditionalOnBean(MongoDatabaseFactory.class)
		@ConditionalOnMissingBean(MongoTransactionManager.class)
		MongoTransactionManager mongoTransactionManager(MongoDatabaseFactory dbFactory) {
			return new MongoTransactionManager(dbFactory);
		}
	}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "com.mongodb.reactivestreams.client.MongoDatabase")
	static class Reactive {

		@Bean
		@ConditionalOnBean(ReactiveMongoDatabaseFactory.class)
		@ConditionalOnMissingBean(ReactiveMongoTransactionManager.class)
		ReactiveMongoTransactionManager reactiveMongoTransactionManager(ReactiveMongoDatabaseFactory dbFactory) {
			return new ReactiveMongoTransactionManager(dbFactory);
		}
	}
}
