package com.highkeen.commons.util;

import org.springframework.beans.factory.annotation.Value;

//@Configuration
public class VerificationURLConfiguration {

	@Value("${verificationUrl}")
	private String verificationUrl;

	@Value("${forgotPasswordUrl}")
	private String forgotPasswordUrl;

	public String getVerificationUrl() {
		return verificationUrl;
	}

	public void setVerificationUrl(String verificationUrl) {
		this.verificationUrl = verificationUrl;
	}

	public String getForgotPasswordUrl() {
		return forgotPasswordUrl;
	}

	public void setForgotPasswordUrl(String forgotPasswordUrl) {
		this.forgotPasswordUrl = forgotPasswordUrl;
	}

}
