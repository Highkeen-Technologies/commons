package com.highkeen.commons.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;

import org.junit.Test;

import com.highkeen.commons.util.DateUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DateUtilTest {

	@Test
	public void durationTest() {
		
		var time1=LocalDate.now().atTime(LocalTime.MAX).toEpochSecond(ZoneOffset.UTC)*1000;
		var time2=LocalDate.now().plusYears(1).atTime(LocalTime.MAX).toEpochSecond(ZoneOffset.UTC)*1000;
		
		System.out.println(LocalDate.now());
		System.out.println(LocalDate.now().plusYears(2));
		
		System.out.println(DateUtil.durationInDays(time1, time2));
	}
	
	@Test
	public void durationFindTest() {
		
		var dayDuration=DateUtil.durationInDays(1728419696761L, 1728592496761L);
		log.info("duration {}",dayDuration);
	}
}
