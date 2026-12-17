package com.highkeen.commons.dao.jpa.testapp;

import java.util.List;

import com.highkeen.commons.dao.domain.util.Criteria;
import com.highkeen.commons.dao.jpa.domain.util.AbstractSpecificationImpl;

/** Matches members that meet any of the criteria (OR). */
public class MemberAnySpecification extends AbstractSpecificationImpl<Member, Long> {

	private static final long serialVersionUID = 1L;

	public MemberAnySpecification(List<Criteria> criteria) {
		super(criteria);
	}
}
