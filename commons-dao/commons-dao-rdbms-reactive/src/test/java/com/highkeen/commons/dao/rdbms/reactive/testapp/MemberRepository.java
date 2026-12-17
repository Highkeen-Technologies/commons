package com.highkeen.commons.dao.rdbms.reactive.testapp;

import com.highkeen.commons.dao.rdbms.reactive.AbstractBaseEntityReactiveRepository;

public interface MemberRepository extends AbstractBaseEntityReactiveRepository<Member, Long>, MemberRepositoryCustom {
}
