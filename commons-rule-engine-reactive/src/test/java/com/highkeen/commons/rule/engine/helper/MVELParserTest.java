package com.highkeen.commons.rule.engine.helper;

import org.junit.jupiter.api.Test;

import com.highkeen.commons.rule.engine.helper.MVELParser;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MVELParserTest {

	
	private MVELParser mVELParser=new MVELParser();
	
	@Test
	public void testParseMvelExpression() {
		var myObj= new MyObj("5","Female");
		String expression="gender=='Female' && (providerLevel=='3' || providerLevel=='4' || providerLevel=='5' || providerLevel=='6')";
		boolean result=mVELParser.parseMvelExpression(expression, myObj);
		log.info("result {}",result);
	}
	
	@Data
	@AllArgsConstructor
	class MyObj{
		private String providerLevel;
		private String gender;
	}
}
