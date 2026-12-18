package com.highkeen.commons.dao.mongodb.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.ReactiveMongoTransactionManager;

class MongoDBConfigTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(MongoDBConfig.class))
			.withBean(MongoDatabaseFactory.class, () -> mock(MongoDatabaseFactory.class));

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(MongoDBConfig.class.getName());
	}

	@Test
	void transactionsAreOffByDefault() {
		runner.run(context -> assertThat(context).doesNotHaveBean(MongoTransactionManager.class));
	}

	@Test
	void transactionManagerWhenEnabled() {
		runner.withPropertyValues("com.highkeen.commons.dao.mongodb.transactions.enabled=true")
				.run(context -> assertThat(context).hasSingleBean(MongoTransactionManager.class)
						.doesNotHaveBean(ReactiveMongoTransactionManager.class));
	}

	@Test
	void reactiveTransactionManagerWhenEnabled() {
		new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(MongoDBConfig.class))
				.withBean(ReactiveMongoDatabaseFactory.class, () -> mock(ReactiveMongoDatabaseFactory.class))
				.withPropertyValues("com.highkeen.commons.dao.mongodb.transactions.enabled=true")
				.run(context -> assertThat(context).hasSingleBean(ReactiveMongoTransactionManager.class)
						.doesNotHaveBean(MongoTransactionManager.class));
	}

	@Test
	void noTransactionManagerWithoutMongo() {
		new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(MongoDBConfig.class))
				.withPropertyValues("com.highkeen.commons.dao.mongodb.transactions.enabled=true")
				.run(context -> assertThat(context).doesNotHaveBean(MongoTransactionManager.class));
	}
}
