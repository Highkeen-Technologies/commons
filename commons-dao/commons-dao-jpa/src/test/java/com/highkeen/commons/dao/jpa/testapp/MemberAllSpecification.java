package com.highkeen.commons.dao.jpa.testapp;

import java.util.List;

import com.highkeen.commons.dao.domain.util.Criteria;
import com.highkeen.commons.dao.jpa.domain.util.AbstractSpecificationForAndOperationImpl;

/** Matches members that meet all of the criteria (AND). */
public class MemberAllSpecification extends AbstractSpecificationForAndOperationImpl<Member, Long> {

	private static final long serialVersionUID = 1L;

	public MemberAllSpecification(List<Criteria> criteria) {
		super(criteria);
	}
}
