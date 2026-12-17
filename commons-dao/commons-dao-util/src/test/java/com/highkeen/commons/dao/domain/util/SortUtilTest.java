package com.highkeen.commons.dao.domain.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;

class SortUtilTest {

	@Test
	void fieldWithoutDirectionSortsAscending() {
		Sort.Order order = SortUtil.buildOrder("name");

		assertThat(order.getProperty()).isEqualTo("name");
		assertThat(order.getDirection()).isEqualTo(Direction.ASC);
	}

	@Test
	void dscSortsDescending() {
		Sort.Order order = SortUtil.buildOrder("createdDate dsc");

		assertThat(order.getProperty()).isEqualTo("createdDate");
		assertThat(order.getDirection()).isEqualTo(Direction.DESC);
	}

	@Test
	void buildSortKeepsFieldOrder() {
		Sort sort = SortUtil.buildSort(List.of("lastName asc", "age dsc", "id"));

		assertThat(sort.toList()).extracting(Sort.Order::getProperty).containsExactly("lastName", "age", "id");
		assertThat(sort.toList()).extracting(Sort.Order::getDirection)
				.containsExactly(Direction.ASC, Direction.DESC, Direction.ASC);
	}

	@Test
	void unknownDirectionIsRejected() {
		assertThatThrownBy(() -> SortUtil.buildOrder("name desc")).isInstanceOf(IllegalArgumentException.class);
	}
}
