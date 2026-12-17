package com.highkeen.commons.file.storage.processor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

/**
 * Properties under {@code com.highkeen.commons.file.storage}:
 *
 * <pre>
 * com.highkeen.commons.file.storage:
 *   provider: FILESYSTEM          # or S3
 *   uri: /var/data/highkeen       # FILESYSTEM: base directory
 *   s3:                           # S3 (needs software.amazon.awssdk:s3 on the classpath)
 *     bucket: highkeen-documents
 *     prefix: member-service      # optional key prefix
 *     region: ap-south-1          # optional; default from the AWS environment
 *     endpoint: http://localhost:9000   # optional, for MinIO / LocalStack
 *     path-style-access: true     # optional, usually needed with endpoint
 * </pre>
 *
 * S3 credentials come from the AWS default chain (IAM role, environment variables, profile), never from these
 * properties.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "com.highkeen.commons.file.storage")
@Configuration
public class FileStorageProviderConfig {

	private Provider provider;

	/** {@code FILESYSTEM}: the base directory. */
	private String uri;

	/** {@code S3} settings. */
	private S3 s3 = new S3();

	public enum Provider {
		FILESYSTEM, S3
	}

	@Getter
	@Setter
	public static class S3 {

		/** Bucket name. Required for provider {@code S3}. */
		private String bucket;

		/** Optional key prefix, e.g. the service name; files are stored under {@code prefix/directory/fileName}. */
		private String prefix;

		/** AWS region, e.g. {@code ap-south-1}; when empty the AWS default region lookup is used. */
		private String region;

		/** Endpoint for S3-compatible stores such as MinIO or LocalStack; empty for AWS. */
		private String endpoint;

		/** Use path-style URLs ({@code endpoint/bucket/key}); usually needed with {@link #endpoint}. */
		private boolean pathStyleAccess;
	}
}
