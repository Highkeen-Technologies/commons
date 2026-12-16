package com.highkeen.commons.util;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.crypto.KeyGenerator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;

public abstract class CommonUtil {

	private static final Logger __LOGGER = LoggerFactory.getLogger(CommonUtil.class);
	public static String RESET_PASSWORD_LINK_SEPARATOR_STR = "####&&&&~&&&&####";
	public static int RESET_PASSWORD_LINK_EXPIRE_DURATION = 2; // in hours
	public static final List<com.highkeen.commons.api.v1.dto.TimeZone> TIMEZONES;
	public static final String UTC_TIMEZONE = "UTC";

	static {
		TIMEZONES = Collections.unmodifiableList(Arrays.asList(TimeZone.getAvailableIDs())).stream()
				.map(TimeZone::getTimeZone).map(tz -> {
					String offset = calculateOffset(tz.getRawOffset());
					return new com.highkeen.commons.api.v1.dto.TimeZone(tz.getID(),
							String.format("%s(%s)", tz.getID(), offset));
				}).collect(Collectors.toList());
	}

	public static enum DomainStatus {
		NONE, ACTIVE, INACTIVE;
	}

	private static final ThreadLocal<DomainStatus> DOMAIN_STATUS = new InheritableThreadLocal<>();

	public static void setDomainStatus(DomainStatus domainStatus) {
		Assert.notNull(domainStatus, "Domain status cannot be null");
		DOMAIN_STATUS.set(domainStatus);
	}

	public static DomainStatus getDomainStatus() {
		return DOMAIN_STATUS.get();
	}

	public static boolean isNullOrEmpty(String value) {

		return value == null || value.trim().isEmpty();
	}

	public static String exceptionToString(Throwable ex) {
		StringWriter errors = new StringWriter();
		ex.printStackTrace(new PrintWriter(errors));
		return errors.toString();
	}

	public static String getCurrentTimeStamp() {
		return new SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
	}

	public static String randomAlphaNumericGenerator(int range) {
		String randString = "";
		if (range <= 0) {
			return randString;
		}
		StringBuffer sb = new StringBuffer();
		String block = "abcdefghijklmnopqrstuvwxyz1234567890ABCDEFIJKLMNOPQRSTUVWXYZ";
		sb.append(block).append(block.toUpperCase()).append("0123456789");
		block = sb.toString();
		sb = new StringBuffer();
		Random random = new SecureRandom();
		try {
			for (int i = 0; i < range; i++) {
				sb.append(Character.toString(block.charAt(random.nextInt(block.length() - 1))));
			}
			randString = sb.toString();
		} catch (ArrayIndexOutOfBoundsException e) {

		} catch (NumberFormatException e) {

		} catch (Exception e) {
		}
		return randString;
	}

	public static String nextId() {
		return UUID.randomUUID().toString().toUpperCase();
	}

	public static Boolean isLongValEqual(Long val1, Long Val2) {
		if (val1 != null && Val2 != null) {
			return Long.compare(val1, Val2) == 0;
		}

		return Boolean.FALSE;
	}

	public static byte[] generateSymPubKey() {

		KeyGenerator rijndaelKeyGenerator = null;
		try {
			rijndaelKeyGenerator = KeyGenerator.getInstance("Rijndael");
		} catch (NoSuchAlgorithmException ex) {
			__LOGGER.error("GenerateSymmetricKey Called ->{}", CommonUtil.exceptionToString(ex));
			return null;
		}
		rijndaelKeyGenerator.init(128);
		Key rijndaelKey = rijndaelKeyGenerator.generateKey();

		return rijndaelKey.getEncoded();
	}

	/**
	 * Creates a 1024 bit RSA key and stores it to
	 */
	public static byte[] generateAsymPubKey() {
		// Create an RSA key
		KeyPairGenerator keyPairGenerator = null;
		try {
			keyPairGenerator = KeyPairGenerator.getInstance("RSA");
		} catch (NoSuchAlgorithmException ex) {
			__LOGGER.error("GenerateAsymPubKey Called ->{}", CommonUtil.exceptionToString(ex));
			return null;
		}
		keyPairGenerator.initialize(1024);
		KeyPair keyPair = keyPairGenerator.genKeyPair();
		return keyPair.getPublic().getEncoded();

	}

	private static String calculateOffset(int rawOffset) {
		if (rawOffset == 0) {
			return "+00:00";
		}
		long hours = TimeUnit.MILLISECONDS.toHours(rawOffset);
		long minutes = TimeUnit.MILLISECONDS.toMinutes(rawOffset);
		minutes = Math.abs(minutes - TimeUnit.HOURS.toMinutes(hours));

		return String.format("%+03d:%02d", hours, Math.abs(minutes));
	}

	@SafeVarargs
	public static Optional<String> concatStrings(Optional<String>... inputs) {
		return Arrays.stream(inputs)
				.reduce((left, right) -> left.flatMap(leftValue -> right.map(rightValue -> leftValue + rightValue)))
				.get();
	}

	public static boolean isValidTimeZone(String timeZone) {
		return TIMEZONES.stream().map(com.highkeen.commons.api.v1.dto.TimeZone::getId)
				.anyMatch(id -> Objects.equals(id, timeZone));
	}

	public static String getCommaSeparatedValue(ArrayList<String> values, String delimiter) {
		String str = String.join(delimiter, values);
		return str;
	}
	
	public static ArrayList<String> getArrayOfStringFromStringValueByDelimiter(String value,String delimiter){
		
		if(CommonUtil.isNullOrEmpty(value)) {
			return null;
		}
		
		String[] values = value.split(delimiter);
		
		ArrayList<String>  arrayList =new ArrayList<>();
		for(String s:values) {
			arrayList.add(s);
		}
		
		return arrayList;
	}
	
}
