package com.highkeen.commons.dao.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import com.highkeen.commons.dao.jpa.domain.AbstractBaseEntity;

@NoRepositoryBean
public interface AbstractBaseEntityRepository<T extends AbstractBaseEntity<ID>,ID>  extends JpaRepository<T, ID>{
	
	Page<T> findByActive(boolean status,Pageable pageable);
	Long countByActive(Boolean status);
	Page<T> findByIdInAndActive(List<ID> ids,boolean status,Pageable pageable);
	Optional<T> findByIdAndActive(ID id,boolean status);
	Page<T> findAll(Specification<T> specification,Pageable pageable);
	List<T> findAll(Specification<T> specification);

}

