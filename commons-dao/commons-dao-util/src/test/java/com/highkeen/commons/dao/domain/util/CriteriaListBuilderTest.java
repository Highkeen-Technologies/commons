package com.highkeen.commons.dao.domain.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.highkeen.commons.dao.domain.util.Criteria.Operator;

class CriteriaListBuilderTest {

	@Test
	void collectsCriteriaInOrder() {
		List<Criteria> criteria = CriteriaListBuilder.newInstance()
				.add(Operator.EQ, "name", "Asha")
				.add(Operator.BTWN, "age", 18L, 30L)
				.add(Operator.NOT_NULL, "email")
				.getFilterCriteria();

		assertThat(criteria).hasSize(3);

		assertThat(criteria.get(0).getOperator()).isEqualTo(Operator.EQ);
		assertThat(criteria.get(0).getKey()).isEqualTo("name");
		assertThat(criteria.get(0).getValue()).isEqualTo("Asha");
		assertThat(criteria.get(0).getValue1()).isNull();

		assertThat(criteria.get(1).getValue()).isEqualTo(18L);
		assertThat(criteria.get(1).getValue1()).isEqualTo(30L);

		assertThat(criteria.get(2).getOperator()).isEqualTo(Operator.NOT_NULL);
		assertThat(criteria.get(2).getValue()).isNull();
	}

	@Test
	void eachInstanceHasItsOwnList() {
		CriteriaListBuilder first = CriteriaListBuilder.newInstance().add(Operator.EQ, "a", 1);
		CriteriaListBuilder second = CriteriaListBuilder.newInstance();

		assertThat(first.getFilterCriteria()).hasSize(1);
		assertThat(second.getFilterCriteria()).isEmpty();
	}

	@Test
	void likePatternWrapsValueInWildcards() {
		assertThat(String.format(CriteriaConstant.LIKE_PRE_POST, "ash")).isEqualTo("%ash%");
	}
}
