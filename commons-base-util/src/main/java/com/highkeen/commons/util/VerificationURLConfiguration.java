package com.highkeen.commons.util;

import org.springframework.beans.factory.annotation.Value;

//@Configuration
public class VerificationURLConfiguration {

	@Value("${verficationUrl}")
	private String verficationUrl;

	@Value("${forgotPasswordUrl}")
	private String forgotPasswordUrl;

	public String getVerficationUrl() {
		return verficationUrl;
	}

	public void setVerficationUrl(String verficationUrl) {
		this.verficationUrl = verficationUrl;
	}

	public String getForgotPasswordUrl() {
		return forgotPasswordUrl;
	}

	public void setForgotPasswordUrl(String forgotPasswordUrl) {
		this.forgotPasswordUrl = forgotPasswordUrl;
	}

}
