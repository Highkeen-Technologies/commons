package com.highkeen.commons.dao.rdbms.reactive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.data.relational.core.query.Criteria.where;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.highkeen.commons.dao.rdbms.reactive.config.R2DBCConfig;
import com.highkeen.commons.dao.rdbms.reactive.testapp.Member;
import com.highkeen.commons.dao.rdbms.reactive.testapp.MemberRepository;
import com.highkeen.commons.dao.rdbms.reactive.testapp.R2dbcTestConfig;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

/** Runs the custom reactive repository methods and R2DBC auditing against an in-memory H2 database. */
@SpringJUnitConfig(R2dbcTestConfig.class)
class AbstractBaseEntityReactiveRepositoryTest {

	@Autowired
	MemberRepository repository;

	@Autowired
	DatabaseClient databaseClient;

	@BeforeEach
	void schema() {
		// explicit @Table/@Column names are quoted (case-sensitive); unannotated ones are upper-cased by H2
		databaseClient.sql("DROP TABLE IF EXISTS \"member\"").then()
				.then(databaseClient.sql("""
						CREATE TABLE "member" (
						  ID BIGINT AUTO_INCREMENT PRIMARY KEY,
						  NAME VARCHAR(100), CITY VARCHAR(100),
						  "active" BOOLEAN, "created_by" VARCHAR(100), "created_date" BIGINT,
						  "updated_by" VARCHAR(100), "updated_date" BIGINT,
						  "row_last_mod_proc_name" VARCHAR(200), "row_version_nbr" BIGINT)""").then())
				.block();
		Flux.just(new Member("Asha", "Kolkata"), new Member("Ravi", "Pune"), new Member("Meera", "Pune"))
				.concatMap(repository::insert).blockLast();
	}

	@Test
	void insertFillsIdVersionAndAuditColumns() {
		Member saved = repository.findAllByCriteriaWithFluxResponse(where("name").is("Asha")).blockFirst();

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getActive()).isTrue();
		assertThat(saved.getRowCreatedBy()).isEqualTo(R2DBCConfig.UNKNOWN_AUDITOR);
		assertThat(saved.getRowCreatedDate()).isPositive();
		assertThat(saved.getRowVersionNbr()).isPositive();
	}

	@Test
	void auditorIsTheAuthenticatedUser() {
		var auth = new TestingAuthenticationToken("asha", null, "MEMBER");

		Member saved = repository.insert(new Member("Kiran", "Delhi"))
				.contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)).block();

		assertThat(saved.getRowCreatedBy()).isEqualTo("asha");
		assertThat(saved.getRowLastUpdatedBy()).isEqualTo("asha");
	}

	@Test
	void updateBumpsVersion() {
		Member ravi = repository.findAllByCriteriaWithFluxResponse(where("name").is("Ravi")).blockFirst();
		long version = ravi.getRowVersionNbr();

		ravi.setCity("Mumbai");
		Member updated = repository.save(ravi).block();

		assertThat(updated.getRowVersionNbr()).isEqualTo(version + 1);
		assertThat(repository.findById(ravi.getId()).block().getCity()).isEqualTo("Mumbai");
	}

	@Test
	void findAllPaginatedWithoutCriteria() {
		StepVerifier.create(repository.findAllPaginated(PageRequest.of(0, 2, Sort.by("name"))))
				.assertNext(page -> {
					assertThat(page.getTotalElements()).isEqualTo(3);
					assertThat(page.getTotalPages()).isEqualTo(2);
					assertThat(page.getContent()).extracting(Member::getName).containsExactly("Asha", "Meera");
				})
				.verifyComplete();
	}

	@Test
	void findAllPaginatedWithCriteria() {
		Page<Member> page = repository.findAllPaginated(PageRequest.of(0, 10), where("city").is("Pune")).block();

		assertThat(page.getTotalElements()).isEqualTo(2);
		assertThat(page.getContent()).extracting(Member::getName).containsExactlyInAnyOrder("Ravi", "Meera");
	}

	@Test
	void findAllIds() {
		assertThat(repository.findAllIds(where("city").is("Pune")).collectList().block()).hasSize(2);
		assertThat(repository.findAllIds(null).collectList().block()).hasSize(3).doesNotContainNull();
	}
}
