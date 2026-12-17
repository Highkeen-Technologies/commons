package com.highkeen.commons.dao.mongodb.reactive.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import com.highkeen.commons.dao.mongodb.domain.AbstractBaseDocument;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class AbstractBaseDocumentReactiveRepositoryCustomImplTest {

	static class Member extends AbstractBaseDocument<String> {
		String id;

		Member(String id) {
			this.id = id;
		}

		@Override
		public String getKey() {
			return id;
		}
	}

	static class MemberRepositoryCustomImpl extends AbstractBaseDocumentReactiveRepositoryCustomImpl<Member, String> {
		MemberRepositoryCustomImpl(ReactiveMongoTemplate template) {
			this.mongoTemplate = template;
		}
	}

	@Test
	void findAllPaginatedCombinesPageAndTotal() {
		ReactiveMongoTemplate template = mock(ReactiveMongoTemplate.class);
		when(template.count(any(Query.class), eq(Member.class))).thenReturn(Mono.just(5L));
		when(template.find(any(Query.class), eq(Member.class)))
				.thenReturn(Flux.just(new Member("m-3"), new Member("m-4")));
		var repository = new MemberRepositoryCustomImpl(template);
		var pageable = PageRequest.of(1, 2, Sort.by("name"));

		StepVerifier.create(repository.findAllPaginated(pageable))
				.assertNext(page -> {
					assertThat(page.getContent()).extracting(Member::getKey).containsExactly("m-3", "m-4");
					assertThat(page.getTotalElements()).isEqualTo(5);
					assertThat(page.getTotalPages()).isEqualTo(3);
					assertThat(page.getPageable()).isEqualTo(pageable);
				})
				.verifyComplete();

		ArgumentCaptor<Query> query = ArgumentCaptor.forClass(Query.class);
		verify(template).find(query.capture(), eq(Member.class));
		assertThat(query.getValue().getSkip()).isEqualTo(2);
		assertThat(query.getValue().getLimit()).isEqualTo(2);
		assertThat(query.getValue().getSortObject().toJson()).contains("\"name\": 1");
	}
}
