package com.highkeen.commons.api.v1.dto;

import java.io.File;

import lombok.Getter;
@Getter
public class EmailAttachment {
	private EmailAttachment(String fileName, String contentType, File f) {
		this.contentType = contentType;
		this.name = fileName;
		this.file = f;
	}

	private  String contentType;
	private  String name;
	private  File file;

	public static EmailAttachment create(String fileName, String contentType, File f) {
		return new EmailAttachment(fileName, contentType, f);
	}
	
	

}
