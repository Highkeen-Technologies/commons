package com.highkeen.commons.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import com.highkeen.commons.exception.message.ExceptionMessage;
import com.highkeen.commons.util.business.exception.HighkeenInvalidOperationException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DateUtil {

	public static long getUtcTime() {
		ZonedDateTime utc = ZonedDateTime.now(ZoneOffset.UTC);
		return utc.toEpochSecond() * 1000;
	}

	/**
	 * Make an int Month from a date
	 */
	public static String getMonth() {

		SimpleDateFormat dateFormat = new SimpleDateFormat("MM");
		return String.valueOf(dateFormat.format(new Date()));
	}

	/**
	 * Make an int Year from a date
	 */
	public static String getYear() {

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy");
		return String.valueOf(dateFormat.format(new Date()));
	}

	public static long get100YearsFromCurrentTime() {
		ZonedDateTime utc = ZonedDateTime.now(ZoneOffset.UTC);
		return utc.plusYears(100).toEpochSecond() * 1000;
	}

	public static Date fromString(String date) {
		log.info("fromString {} ",date);
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		try {
			return simpleDateFormat.parse(date);
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}

	public static int numberOfYearsToCurrentDate(Date date) {
		LocalDate now = LocalDate.now();

		var dateFrom = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

		return Period.between(dateFrom, now).getYears();
	}

	public static long durationInDays(long startDate, long endDate) {
		long timeDiff = Math.abs(endDate - startDate);
		long daysDiff = TimeUnit.DAYS.convert(timeDiff, TimeUnit.MILLISECONDS);
		return daysDiff;
	}

	public static long milisOfStartOfTheDay(long miliSecond) {
		LocalDateTime dateTime = Instant.ofEpochMilli(miliSecond).atZone(ZoneId.of("UTC")).toLocalDateTime();

		long sec = dateTime.toLocalDate().atTime(LocalTime.MIN).toEpochSecond(ZoneOffset.UTC);

		return sec * 1000;
	}

	public static long milisOfEndOfTheDay(long miliSecond) {
		LocalDateTime dateTime = Instant.ofEpochMilli(miliSecond).atZone(ZoneId.of("UTC")).toLocalDateTime();

		long sec = dateTime.toLocalDate().atTime(LocalTime.MAX).toEpochSecond(ZoneOffset.UTC);

		return sec * 1000;
	}

	public static boolean checkBothDateAreSame(long milis1, long milis2) {
		LocalDate date1 = Instant.ofEpochMilli(milis1).atZone(ZoneId.of("UTC")).toLocalDate();

		LocalDate date2 = Instant.ofEpochMilli(milis2).atZone(ZoneId.of("UTC")).toLocalDate();

		return date1.isEqual(date2);
	}

	public static int compareDate(long milis1, long milis2) {
		LocalDate date1 = Instant.ofEpochMilli(milis1).atZone(ZoneId.of("UTC")).toLocalDate();

		LocalDate date2 = Instant.ofEpochMilli(milis2).atZone(ZoneId.of("UTC")).toLocalDate();

		return date1.compareTo(date2);
	}

	public static long convertDateToMilliSec(Date date) {
		return date.toInstant().toEpochMilli();
	}

	public static Date fromStringFromExcel(String date) {
		
		log.info("fromStringFromExcel {} ",date);

		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd");
		try {
			return simpleDateFormat.parse(date);
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}
	
	public static long differenceInHours(long timestamp1, long timestamp2) {
        long timeDiff = timestamp2 - timestamp1;
        // Convert milliseconds to hours
        return  timeDiff / (1000 * 60 * 60);
    }
	
	public static int getMonth(long timestamp){
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        return cal.get(java.util.Calendar.MONTH);
    }
	
	public static long getWeekFromDate(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek()); // Setting to start of the week
        cal.set(Calendar.HOUR_OF_DAY, 0); // Setting to start of the day
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

	public static long getPastDateByDurationCount(int durationCount, DurationUnit unit) {
		LocalDate todayDate = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(ZoneId.of("UTC")).toLocalDate();
		LocalDate date = null;
		
		switch (unit) {
		case year:
			 date = todayDate.minusYears(durationCount);
			break;
		case month:
			 date = todayDate.minusMonths(durationCount);
			break;
		case week:
			 date = todayDate.minusWeeks(durationCount);
			break;

		default:
			throw new HighkeenInvalidOperationException(ExceptionMessage.INVALID_OPERATION.getErrorCd(), "Invalid duration type");
		}

		return date.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli();
	}

}
