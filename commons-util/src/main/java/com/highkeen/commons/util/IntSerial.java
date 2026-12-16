package com.highkeen.commons.util;

import java.util.concurrent.atomic.AtomicInteger;

public class IntSerial {
	private AtomicInteger atomicInteger;

	public IntSerial() {
		this(0);
	}
	
	public IntSerial(int initial) {
		atomicInteger=new AtomicInteger(initial);
	}
	
	public int getNext() {
		return atomicInteger.incrementAndGet();
	}
	
	
	
	
}
