package com.highkeen.commons.dao.rdbms.reactive.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProcessRequest extends AbstractReactiveBaseEntity<String>{
	@Id
	private String id;
	
	@Column("PROSPECT_ID")
	private String prospectId;
	
	@Column
	private String payload;
	
	@Override
	public String getKey() {
		return this.id;
	}

}
