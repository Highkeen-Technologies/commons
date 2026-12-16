package com.highkeen.commons.generator;

import java.util.Random;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CodeGenerationUtil {

	public String getCode(String prefix) {
		return String.join("", prefix,generateCode(6));
	}

	private String generateCode(int len) {
		String numbers = "0123456789";
		Random rndm_method = new Random();
		char[] otp = new char[len];
		for (int i = 0; i < len; i++)
		{
			otp[i] =numbers.charAt(rndm_method.nextInt(numbers.length()));
		}
		return new String(otp);
	}

}
