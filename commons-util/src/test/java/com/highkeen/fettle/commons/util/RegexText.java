package com.highkeen.fettle.commons.util;

import org.junit.Test;

import lombok.extern.slf4j.Slf4j;
@Slf4j
public class RegexText {

	
	@Test
	public void test() {
		String query ="Select *   from    schema.table";
		
		boolean r=query.matches(".*\\s+from\\s+schema\\..*");
		log.info("result {}",r);
	}
}
