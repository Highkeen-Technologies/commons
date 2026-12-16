package com.highkeen.commons.api.v1.dto;

import lombok.Data;

@Data
public class PairDto<K,V> {
	K key;
	V value;
	
	public static <K,V> PairDto<K,V> of(K k,V v){
		return new PairDto<>(k,v);
	}

	public PairDto(K key, V value) {
		super();
		this.key = key;
		this.value = value;
	}

	public PairDto() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	
}
