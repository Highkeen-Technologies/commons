package com.highkeen.commons.file.storage.processor.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.AbortMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.CompleteMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.CompletedMultipartUpload;
import software.amazon.awssdk.services.s3.model.CompletedPart;
import software.amazon.awssdk.services.s3.model.CreateMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.UploadPartRequest;

/**
 * Uploads what is written to it. Content up to one part is sent with a single {@code PutObject} on
 * {@link #close()}; anything larger becomes a multipart upload, one part per {@code partSize} bytes, completed on
 * {@link #close()}. Memory use is bounded by one part.
 */
class S3UploadStream extends OutputStream {

	private final S3Client client;
	private final String bucket;
	private final String key;
	private final String contentType;
	private final int partSize;

	private final ByteArrayOutputStream buffer;
	private final List<CompletedPart> parts = new ArrayList<>();
	private String uploadId;
	private boolean closed;

	S3UploadStream(S3Client client, String bucket, String key, String contentType, int partSize) {
		this.client = client;
		this.bucket = bucket;
		this.key = key;
		this.contentType = contentType;
		this.partSize = partSize;
		this.buffer = new ByteArrayOutputStream(Math.min(partSize, 64 * 1024));
	}

	@Override
	public void write(int b) throws IOException {
		write(new byte[] { (byte) b }, 0, 1);
	}

	@Override
	public void write(byte[] bytes, int offset, int length) throws IOException {
		ensureOpen();
		while (length > 0) {
			int chunk = Math.min(length, partSize - buffer.size());
			buffer.write(bytes, offset, chunk);
			offset += chunk;
			length -= chunk;
			if (buffer.size() == partSize) {
				uploadPart();
			}
		}
	}

	@Override
	public void close() throws IOException {
		if (closed) {
			return;
		}
		closed = true;
		try {
			if (uploadId == null) {
				client.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(contentType).build(),
						RequestBody.fromBytes(buffer.toByteArray()));
				return;
			}
			if (buffer.size() > 0) {
				uploadPart();
			}
			client.completeMultipartUpload(CompleteMultipartUploadRequest.builder().bucket(bucket).key(key)
					.uploadId(uploadId).multipartUpload(CompletedMultipartUpload.builder().parts(parts).build())
					.build());
		} catch (SdkException e) {
			abort();
			throw new IOException("Upload of " + key + " failed: " + e.getMessage(), e);
		}
	}

	/** Cancels the upload; nothing is stored. Safe to call more than once. */
	void abort() {
		closed = true;
		if (uploadId != null) {
			String id = uploadId;
			uploadId = null;
			try {
				client.abortMultipartUpload(
						AbortMultipartUploadRequest.builder().bucket(bucket).key(key).uploadId(id).build());
			} catch (SdkException e) {
				// best effort; a bucket lifecycle rule should clean up incomplete uploads
			}
		}
	}

	private void uploadPart() throws IOException {
		try {
			if (uploadId == null) {
				uploadId = client.createMultipartUpload(CreateMultipartUploadRequest.builder().bucket(bucket).key(key)
						.contentType(contentType).build()).uploadId();
			}
			int partNumber = parts.size() + 1;
			String eTag = client.uploadPart(UploadPartRequest.builder().bucket(bucket).key(key).uploadId(uploadId)
					.partNumber(partNumber).build(), RequestBody.fromBytes(buffer.toByteArray())).eTag();
			parts.add(CompletedPart.builder().partNumber(partNumber).eTag(eTag).build());
			buffer.reset();
		} catch (SdkException e) {
			abort();
			throw new IOException("Upload of " + key + " failed: " + e.getMessage(), e);
		}
	}

	private void ensureOpen() throws IOException {
		if (closed) {
			throw new IOException("Stream closed");
		}
	}
}
