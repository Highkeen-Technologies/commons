package com.highkeen.commons.dao.rdbms.reactive.testapp;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import com.highkeen.commons.dao.rdbms.reactive.entity.AbstractReactiveBaseEntity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table("member")
@Getter
@Setter
@NoArgsConstructor
public class Member extends AbstractReactiveBaseEntity<Long> {

	@Id
	private Long id;

	private String name;

	private String city;

	public Member(String name, String city) {
		this.name = name;
		this.city = city;
	}

	@Override
	public Long getKey() {
		return id;
	}
}
