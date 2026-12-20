package com.highkeen.commons.util.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.domain.Page;

import com.highkeen.commons.util.JsonUtil;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

class HighkeenJacksonAutoConfigurationTest {

	/** An element type, to check the page content is read as that type and not as maps. */
	record Member(String id, String name) {
	}

	private final ApplicationContextRunner runner = new ApplicationContextRunner().withConfiguration(
			AutoConfigurations.of(JacksonAutoConfiguration.class, HighkeenJacksonAutoConfiguration.class));

	@Test
	void isRegistered() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
				.contains(HighkeenJacksonAutoConfiguration.class.getName());
	}

	@Test
	void applicationJsonMapperReadsPages() {
		runner.run(context -> {
			JsonMapper mapper = context.getBean(JsonMapper.class);

			Page<Member> page = mapper.readValue("""
					{"content":[{"id":"m-1","name":"Asha"},{"id":"m-2","name":"Ravi"}],
					 "number":1,"size":2,"totalElements":5,"sort":{"sorted":false},"pageable":{}}""",
					new TypeReference<Page<Member>>() {
					});

			assertThat(page.getContent()).containsExactly(new Member("m-1", "Asha"), new Member("m-2", "Ravi"));
			assertThat(page.getNumber()).isEqualTo(1);
			assertThat(page.getSize()).isEqualTo(2);
			assertThat(page.getTotalElements()).isEqualTo(5);
		});
	}

	@Test
	void pageWithoutSizeCanBeRead() {
		runner.run(context -> {
			Page<Member> page = context.getBean(JsonMapper.class).readValue("{\"content\":[],\"totalElements\":0}",
					new TypeReference<Page<Member>>() {
					});

			assertThat(page.getContent()).isEmpty();
		});
	}

	@Test
	void jsonUtilUsesTheApplicationMapper() {
		runner.run(context -> {
			JsonUtil jsonUtil = context.getBean(JsonUtil.class);

			assertThat(jsonUtil.convertHierarchyToJSON(Map.of("a", List.of(1, 2)))).isEqualTo("{\"a\":[1,2]}");
			assertThat(jsonUtil.convertHierarchyToJSON("{\"id\":\"m-1\",\"name\":\"Asha\"}", Member.class))
					.isEqualTo(new Member("m-1", "Asha"));
			assertThat(jsonUtil.convertHierarchyToJSON("not json", Member.class)).isNull();
		});
	}

	@Test
	void noJsonUtilWithoutJsonMapper() {
		new ApplicationContextRunner()
				.withConfiguration(AutoConfigurations.of(HighkeenJacksonAutoConfiguration.class))
				.run(context -> assertThat(context).doesNotHaveBean(JsonUtil.class));
	}
}
