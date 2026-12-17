package com.highkeen.commons.util.rest.api.model;

import com.highkeen.commons.exception.message.ExceptionMessage;

import lombok.Getter;

@Getter
public class ResponseMessage extends MessageWrapper {
	
	private long timestamp;
	private String code;
	private ResponseMessage(Builder builder) {
		super(builder.message);
		this.timestamp = builder.timestamp;
		this.code = builder.code;
	}
	/**
	 * Creates builder to build {@link ResponseMessage}.
	 * @return created builder
	 */
	public static Builder builder() {
		return new Builder();
	}
	/**
	 * Builder to build {@link ResponseMessage}.
	 */
	public static final class Builder {
		private String message;
		private long timestamp;
		private String code;

		private Builder() {
		}

		public Builder withMessage(String message) {
			this.message = message;
			return this;
		}

		public Builder withTimestamp(long timestamp) {
			this.timestamp = timestamp;
			return this;
		}

		public Builder withCode(String code) {
			this.code = code;
			return this;
		}

		public ResponseMessage build() {
			return new ResponseMessage(this);
		}
	}

	public static final ResponseMessage BLANK_TOKEN=ResponseMessage.builder()
	.withCode("TL-UNAUTH")
	.withMessage("Blank token")
	.build();
	
	public static final ResponseMessage INVALID_TOKEN=ResponseMessage.builder()
			.withCode("TL-UNAUTH")
			.withMessage("Invalid token")
			.build();
	public static final ResponseMessage INVALID_CREDENTIAL = ResponseMessage.builder()
			.withCode("TL-UNAUTH")
			.withMessage("Invalid credential")
			.build();
	public static final ResponseMessage JWT_TOKEN_EXPIRED = ResponseMessage.builder()
			.withCode("TL-UNAUTH")
			.withMessage("Token expired")
			.build();
	public static final ResponseMessage USER_ACCESS_DENIED = ResponseMessage.builder()
			.withCode("TL-UNAUTH")
			.withMessage("Access denied")
			.build();
	public static final ResponseMessage UNAUTHORIZED = ResponseMessage.builder()
			.withCode("TL-UNAUTH")
			.withMessage("Unauthorized")
			.build();
	
	public static final ResponseMessage ACCOUNT_INACTIVE = ResponseMessage.builder()
			.withCode("TL-UNAUTH")
			.withMessage("Account not active")
			.build();
	
	public static final ResponseMessage DATA_NOT_FOUND = ResponseMessage.builder()
			.withCode(ExceptionMessage.INVALID_DATA.getErrorCd())
			.withMessage(ExceptionMessage.INVALID_DATA.getErrorDesc())
			.build();
	
	
}
