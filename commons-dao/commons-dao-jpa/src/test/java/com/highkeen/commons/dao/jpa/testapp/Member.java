package com.highkeen.commons.dao.jpa.testapp;

import java.util.ArrayList;
import java.util.List;

import com.highkeen.commons.dao.jpa.domain.AbstractBaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Member extends AbstractBaseEntity<Long> {

	@Id
	@GeneratedValue
	private Long id;

	private String name;

	private String email;

	private Long age;

	@ManyToOne(cascade = CascadeType.ALL)
	private Team team;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "member_id")
	private List<Tag> tags = new ArrayList<>();

	public Member(String name, String email, Long age, Team team, String... tags) {
		this.name = name;
		this.email = email;
		this.age = age;
		this.team = team;
		for (String tag : tags) {
			this.tags.add(new Tag(tag));
		}
	}

	@Override
	public Long getKey() {
		return id;
	}
}
