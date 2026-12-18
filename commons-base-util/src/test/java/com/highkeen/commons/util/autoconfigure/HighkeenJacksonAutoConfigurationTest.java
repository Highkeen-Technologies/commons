package com.highkeen.commons.util.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.jackson2.autoconfigure.Jackson2AutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.domain.Page;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.highkeen.commons.util.JsonUtil;

@SuppressWarnings("removal")
class HighkeenJacksonAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner().withConfiguration(
			AutoConfigurations.of(Jackson2AutoConfiguration.class, HighkeenJacksonAutoConfiguration.class));

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(HighkeenJacksonAutoConfiguration.class.getName());
	}

	@Test
	void applicationObjectMapperReadsPages() {
		runner.run(context -> {
			ObjectMapper mapper = context.getBean(ObjectMapper.class);

			Page<Map<String, Object>> page = mapper.readValue(
					"{\"content\":[{\"id\":1},{\"id\":2}],\"number\":1,\"size\":2,\"totalElements\":5}",
					new TypeReference<Page<Map<String, Object>>>() {
					});

			assertThat(page.getContent()).hasSize(2);
			assertThat(page.getNumber()).isEqualTo(1);
			assertThat(page.getTotalElements()).isEqualTo(5);
			assertThat(context.getBean(JsonUtil.class).convertHierarchyToJSON(Map.of("a", 1))).isEqualTo("{\"a\":1}");
		});
	}

	@Test
	void noJsonUtilWithoutObjectMapper() {
		new ApplicationContextRunner()
				.withConfiguration(AutoConfigurations.of(HighkeenJacksonAutoConfiguration.class))
				.run(context -> assertThat(context).doesNotHaveBean(JsonUtil.class));
	}
}
