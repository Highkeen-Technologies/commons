package com.highkeen.commons.api.v1.dto;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
@AllArgsConstructor
@Builder
public class SendMailRequestDto {

	private String templeteId;
	private String language;
	private String[] recipientEmails;
	private String mailSubjectArgs[];
	private String mailSubject;
	@Builder.Default
	private Map<String, Object> mailBodyArgMap = new HashMap<String, Object>();
	@Builder.Default
	private List<EmailAttachment> attachments = new ArrayList<EmailAttachment>();
	@Builder.Default
	private Boolean deleteAttachedFile = Boolean.TRUE;
	private String attachedLink;
	
	public SendMailRequestDto() {}

	public SendMailRequestDto(String language, String[] recipientEmails, String mailCode) {
		this.language = language;
		this.recipientEmails = recipientEmails;
		this.templeteId = mailCode;
	}

	@Override
	public String toString() {
		return "SendMailDto [mailCode=" + templeteId + ", language=" + language + ", recipientEmails="
				+ Arrays.toString(recipientEmails) + ", mailSubjectArgs=" + Arrays.toString(mailSubjectArgs)
				+ ", mailSubject=" + mailSubject + ", mailBodyArgMap=" + mailBodyArgMap + ", attachments=" + attachments
				+ ", deleteAttachedFile=" + deleteAttachedFile + ", attachedLink=" + attachedLink + "]";
	}
}