package com.highkeen.commons.api.v1.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder()

public class FtpConnectionParameters {

	private String host;
	private String workingDirectory;
	private String username;
	private String password;
	private String hostKey;
	private String passPhrase;
	private boolean pullOnStartup;
}
