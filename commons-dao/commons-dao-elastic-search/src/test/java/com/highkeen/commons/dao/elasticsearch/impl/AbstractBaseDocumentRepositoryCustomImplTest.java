package com.highkeen.commons.dao.elasticsearch.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ReactiveElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;

import com.highkeen.commons.dao.elasticsearch.domain.AbstractBaseDocument;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class AbstractBaseDocumentRepositoryCustomImplTest {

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

	static class MemberRepositoryCustomImpl extends AbstractBaseDocumentRepositoryCustomImpl<Member, String> {
		MemberRepositoryCustomImpl(ReactiveElasticsearchOperations operations) {
			this.operations = operations;
		}
	}

	@SuppressWarnings("unchecked")
	private static SearchHit<Member> hit(Member member) {
		SearchHit<Member> hit = mock(SearchHit.class);
		when(hit.getContent()).thenReturn(member);
		return hit;
	}

	@Test
	void findAllUnwrapsHitsAndAddsTotal() {
		ReactiveElasticsearchOperations operations = mock(ReactiveElasticsearchOperations.class);
		when(operations.count(any(Query.class), eq(Member.class))).thenReturn(Mono.just(7L));
		SearchHit<Member> first = hit(new Member("d-1"));
		SearchHit<Member> second = hit(new Member("d-2"));
		when(operations.search(any(Query.class), eq(Member.class))).thenReturn(Flux.just(first, second));
		var repository = new MemberRepositoryCustomImpl(operations);
		var pageable = PageRequest.of(0, 2);

		StepVerifier.create(repository.findAll(pageable))
				.assertNext(page -> {
					assertThat(page.getContent()).extracting(Member::getKey).containsExactly("d-1", "d-2");
					assertThat(page.getTotalElements()).isEqualTo(7);
					assertThat(page.getTotalPages()).isEqualTo(4);
				})
				.verifyComplete();

		ArgumentCaptor<Query> query = ArgumentCaptor.forClass(Query.class);
		verify(operations).search(query.capture(), eq(Member.class));
		assertThat(query.getValue().getPageable()).isEqualTo(pageable);
	}
}
