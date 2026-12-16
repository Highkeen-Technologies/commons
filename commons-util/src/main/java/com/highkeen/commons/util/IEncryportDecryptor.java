package com.highkeen.commons.util;

public interface IEncryportDecryptor {

	String encrypt(String message);

	String decrypt(String encryptedMessage);
	
	String encryptToBase64(String message) throws Exception;
	
	String decryptToBase64(String encryptedMessage) throws Exception;

	public String encryptText(String text);

	public String decryptText(String text);
}
