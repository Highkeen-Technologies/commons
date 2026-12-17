package com.highkeen.commons.dao.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.highkeen.commons.dao.domain.util.Criteria;
import com.highkeen.commons.dao.domain.util.Criteria.Operator;
import com.highkeen.commons.dao.domain.util.CriteriaListBuilder;
import com.highkeen.commons.dao.jpa.testapp.JpaTestConfig;
import com.highkeen.commons.dao.jpa.testapp.Member;
import com.highkeen.commons.dao.jpa.testapp.MemberAllSpecification;
import com.highkeen.commons.dao.jpa.testapp.MemberAnySpecification;
import com.highkeen.commons.dao.jpa.testapp.MemberRepository;
import com.highkeen.commons.dao.jpa.testapp.Team;
import com.highkeen.commons.util.AuditUtil;

/** Runs the base repository and the criteria specifications against Hibernate and an in-memory H2 database. */
@SpringJUnitConfig(JpaTestConfig.class)
class AbstractBaseEntityRepositoryTest {

	@Autowired
	MemberRepository repository;

	@BeforeEach
	void seed() {
		Team kolkata = new Team("Kolkata");
		Team pune = new Team("Pune");
		Member inactive = new Member("Old Account", null, 60L, kolkata);
		inactive.setActive(false);
		// one transaction, so the shared teams stay attached
		repository.saveAll(List.of(
				new Member("Asha Sen", "asha@example.com", 25L, kolkata, "admin", "billing"),
				new Member("Ravi Das", null, 35L, pune, "billing"),
				new Member("Meera Iyer", "meera@example.com", 45L, pune),
				inactive));
	}

	@AfterEach
	void clean() {
		repository.deleteAll();
		AuditUtil.clear();
	}

	// ---- base repository methods ----

	@Test
	void activeFlagQueries() {
		assertThat(repository.countByActive(true)).isEqualTo(3);
		assertThat(repository.countByActive(false)).isEqualTo(1);

		Page<Member> active = repository.findByActive(true, PageRequest.of(0, 2, Sort.by("name")));
		assertThat(active.getTotalElements()).isEqualTo(3);
		assertThat(active.getContent()).extracting(Member::getName).containsExactly("Asha Sen", "Meera Iyer");
	}

	@Test
	void findByIdAndActiveIgnoresInactiveRows() {
		Member inactive = byName("Old Account");
		Member active = byName("Ravi Das");

		assertThat(repository.findByIdAndActive(inactive.getId(), true)).isEmpty();
		assertThat(repository.findByIdAndActive(active.getId(), true)).contains(active);
	}

	@Test
	void findByIdInAndActive() {
		List<Long> ids = repository.findAll().stream().map(Member::getId).toList();

		Page<Member> page = repository.findByIdInAndActive(ids, false, PageRequest.of(0, 10));

		assertThat(page.getContent()).extracting(Member::getName).containsExactly("Old Account");
	}

	@Test
	void auditColumnsAreFilledOnInsertAndUpdate() {
		Member asha = byName("Asha Sen");
		assertThat(asha.getRowCreatedBy()).isEqualTo("NA");
		assertThat(asha.getRowCreatedDate()).isPositive();
		assertThat(asha.getRowLastModProcName()).isEqualTo("Manual");
		assertThat(asha.getRowVersionNbr()).isZero();

		AuditUtil.setCurrentUserId("batch-user");
		AuditUtil.setProcName("NightlyImport");
		asha.setEmail("asha.sen@example.com");
		repository.save(asha);

		Member updated = repository.findById(asha.getId()).orElseThrow();
		assertThat(updated.getRowCreatedBy()).isEqualTo("NA");
		assertThat(updated.getRowLastUpdatedBy()).isEqualTo("batch-user");
		assertThat(updated.getRowLastModProcName()).isEqualTo("NightlyImport");
		assertThat(updated.getRowVersionNbr()).isEqualTo(1);
	}

	// ---- OR specification ----

	@Test
	void orSpecificationMatchesAnyCriterion() {
		List<Criteria> criteria = CriteriaListBuilder.newInstance()
				.add(Operator.EQ, "name", "Asha Sen")
				.add(Operator.EQ, "name", "Ravi Das")
				.getFilterCriteria();

		assertThat(names(new MemberAnySpecification(criteria))).containsExactlyInAnyOrder("Asha Sen", "Ravi Das");
	}

	@Test
	void emptyOrNullCriteriaMatchEverything() {
		assertThat(repository.findAll(new MemberAnySpecification(null))).hasSize(4);
		assertThat(repository.findAll(new MemberAllSpecification(List.of()))).hasSize(4);
	}

	@Test
	void likeIsCaseInsensitiveContains() {
		assertThat(names(any(Operator.LIKE, "name", "IYER"))).containsExactly("Meera Iyer");
	}

	@Test
	void nullChecks() {
		assertThat(names(any(Operator.IS_NULL, "email", null))).containsExactlyInAnyOrder("Ravi Das", "Old Account");
		assertThat(names(any(Operator.NOT_NULL, "email", null))).containsExactlyInAnyOrder("Asha Sen", "Meera Iyer");
	}

	@Test
	void inAndNotIn() {
		List<String> wanted = List.of("Asha Sen", "Meera Iyer");

		assertThat(names(any(Operator.IN, "name", wanted))).containsExactlyInAnyOrder("Asha Sen", "Meera Iyer");
		assertThat(names(any(Operator.NOT_IN, "name", wanted))).containsExactlyInAnyOrder("Ravi Das", "Old Account");
	}

	@Test
	void numericComparisons() {
		assertThat(names(any(Operator.GT, "age", 40L))).containsExactlyInAnyOrder("Meera Iyer", "Old Account");
		assertThat(names(any(Operator.LT, "age", 30L))).containsExactly("Asha Sen");

		List<Criteria> between = CriteriaListBuilder.newInstance().add(Operator.BTWN, "age", 30L, 50L)
				.getFilterCriteria();
		assertThat(names(new MemberAnySpecification(between))).containsExactlyInAnyOrder("Ravi Das", "Meera Iyer");
	}

	@Test
	void dottedKeyFollowsManyToOne() {
		assertThat(names(any(Operator.EQ, "team.city", "Pune"))).containsExactlyInAnyOrder("Ravi Das", "Meera Iyer");
	}

	@Test
	void dottedKeyJoinsCollection() {
		assertThat(names(any(Operator.EQ, "tags.label", "admin"))).containsExactly("Asha Sen");
	}

	// ---- AND specification ----

	@Test
	void andSpecificationMatchesAllCriteria() {
		List<Criteria> criteria = CriteriaListBuilder.newInstance()
				.add(Operator.EQ, "team.city", "Pune")
				.add(Operator.LIKE, "name", "ravi")
				.getFilterCriteria();

		assertThat(names(new MemberAllSpecification(criteria))).containsExactly("Ravi Das");
	}

	@Test
	void specificationWithPaging() {
		List<Criteria> criteria = CriteriaListBuilder.newInstance().add(Operator.EQ, "active", true)
				.getFilterCriteria();

		Page<Member> page = repository.findAll(new MemberAllSpecification(criteria),
				PageRequest.of(1, 2, Sort.by("name")));

		assertThat(page.getTotalElements()).isEqualTo(3);
		assertThat(page.getContent()).extracting(Member::getName).containsExactly("Ravi Das");
	}

	private MemberAnySpecification any(Operator operator, String key, Object value) {
		return new MemberAnySpecification(CriteriaListBuilder.newInstance().add(operator, key, value).getFilterCriteria());
	}

	private List<String> names(org.springframework.data.jpa.domain.Specification<Member> specification) {
		return repository.findAll(specification).stream().map(Member::getName).distinct().toList();
	}

	private Member byName(String name) {
		return repository.findAll().stream().filter(m -> m.getName().equals(name)).findFirst().orElseThrow();
	}
}
