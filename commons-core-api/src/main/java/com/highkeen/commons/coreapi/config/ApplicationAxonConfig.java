package com.highkeen.commons.coreapi.config;

import org.axonframework.commandhandling.CommandBus;
import org.axonframework.eventhandling.tokenstore.TokenStore;
import org.axonframework.extensions.mongo.DefaultMongoTemplate;
import org.axonframework.extensions.mongo.MongoTemplate;
import org.axonframework.extensions.mongo.eventhandling.saga.repository.MongoSagaStore;
import org.axonframework.extensions.mongo.eventsourcing.tokenstore.MongoTokenStore;
import org.axonframework.messaging.interceptors.BeanValidationInterceptor;
import org.axonframework.modelling.saga.repository.SagaStore;
import org.axonframework.serialization.Serializer;
import org.axonframework.spring.config.AxonConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mongodb.client.MongoClient;
import com.thoughtworks.xstream.XStream;

import jakarta.annotation.PostConstruct;

@Configuration
@ConditionalOnClass(AxonConfiguration.class)
public class ApplicationAxonConfig {
	
	@Autowired
	private XStream xStream;

	@Bean
	public MongoTemplate axonMongoTemplate(MongoClient client) {
		return DefaultMongoTemplate.builder().mongoDatabase(client).build();
	}

	@Bean
	public TokenStore tokenStore(Serializer serializer, MongoTemplate axonMongoTemplate) {
		return MongoTokenStore.builder().mongoTemplate(axonMongoTemplate).serializer(serializer).build();
	}

	@PostConstruct
	public void xStream() {
		//XStream xStream = new XStream();

		xStream.allowTypesByWildcard(new String[] { "org.springframework.**","com.highkeen.**"});
		
		//return xStream;
	}

//	@Qualifier("messageSerializer")
//	@Bean
//	@ConditionalOnProperty(name = "axon.serializer.messages",havingValue = "jackson",matchIfMissing = false)
//	public Serializer messageSerializer(ObjectMapper mapper) {
//        var newMapper=mapper.copy(); 
//        newMapper.activateDefaultTyping(newMapper.getPolymorphicTypeValidator(), ObjectMapper.DefaultTyping.OBJECT_AND_NON_CONCRETE);
//		return JacksonSerializer.builder()
//					.objectMapper(newMapper)
//					.lenientDeserialization()
//					.build();
//	}

//	@Qualifier("eventSerializer")
//	@Bean
//	@ConditionalOnProperty(name = "axon.serializer.events",havingValue = "jackson",matchIfMissing = false)
//	public Serializer eventSerializer(ObjectMapper mapper) {
//        var newMapper=mapper.copy(); 
//        newMapper.activateDefaultTyping(newMapper.getPolymorphicTypeValidator(), ObjectMapper.DefaultTyping.OBJECT_AND_NON_CONCRETE);
//		return JacksonSerializer.builder()
//					.objectMapper(newMapper)
//					.lenientDeserialization()
//					.build();
//	}

	@Autowired
	void commandBus(CommandBus commandBus, CommonMessageHandlerWrapperInterceptor exceptionWrappingHandlerInterceptor) {
		commandBus.registerHandlerInterceptor(exceptionWrappingHandlerInterceptor);
		commandBus.registerHandlerInterceptor(new BeanValidationInterceptor<>());
	}

	@Bean
	public SagaStore<?> sagaStore(Serializer serializer, MongoTemplate axonMongoTemplate) {
		return MongoSagaStore.builder().mongoTemplate(axonMongoTemplate).serializer(serializer).build();
	}

}
