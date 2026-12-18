package com.highkeen.commons.generator;

import java.security.SecureRandom;

import lombok.extern.slf4j.Slf4j;

/**
 * Generates codes such as {@code PL036172}: a prefix and six random digits from {@link SecureRandom}. Auto-configured
 * as a bean by {@code GeneratorAutoConfiguration}.
 */
@Slf4j
public class CodeGenerationUtil {

	private static final SecureRandom RANDOM = new SecureRandom();

	public String getCode(String prefix) {
		return String.join("", prefix,generateCode(6));
	}

	private String generateCode(int len) {
		String numbers = "0123456789";
		char[] otp = new char[len];
		for (int i = 0; i < len; i++)
		{
			otp[i] =numbers.charAt(RANDOM.nextInt(numbers.length()));
		}
		return new String(otp);
	}

}
