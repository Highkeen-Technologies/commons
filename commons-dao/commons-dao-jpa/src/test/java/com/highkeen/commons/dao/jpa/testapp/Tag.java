package com.highkeen.commons.dao.jpa.testapp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Tag {

	@Id
	@GeneratedValue
	private Long id;

	private String label;

	public Tag(String label) {
		this.label = label;
	}
}
