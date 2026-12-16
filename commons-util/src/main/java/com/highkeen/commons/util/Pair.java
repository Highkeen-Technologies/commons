package com.highkeen.commons.util;

import com.highkeen.commons.util.Pair;

public final class Pair<K,V> {

	private final K key;
	private final V Value;
	
	public Pair(K key, V value) {
		super();
		this.key = key;
		Value = value;
	}
	
	public static <K,V> Pair<K,V> of(K key,V value) {
		return new Pair<>(key, value);
	}
	

	public K getKey() {
		return key;
	}
	
	public V getValue() {
		return Value;
	}

	@Override
	public String toString() {
		return "Pair [key=" + key + ", Value=" + Value + "]";
	}	
	
	
}
