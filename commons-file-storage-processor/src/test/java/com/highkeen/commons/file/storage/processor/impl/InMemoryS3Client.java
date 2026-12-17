package com.highkeen.commons.file.storage.processor.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.AbortableInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.AbortMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.AbortMultipartUploadResponse;
import software.amazon.awssdk.services.s3.model.CompleteMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.CompleteMultipartUploadResponse;
import software.amazon.awssdk.services.s3.model.CompletedPart;
import software.amazon.awssdk.services.s3.model.CreateMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.CreateMultipartUploadResponse;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.model.UploadPartRequest;
import software.amazon.awssdk.services.s3.model.UploadPartResponse;

/** Just enough of S3 for the storage tests: objects, multipart uploads and a call log. */
class InMemoryS3Client implements S3Client {

	record StoredObject(byte[] content, String contentType) {
	}

	final Map<String, StoredObject> objects = new ConcurrentHashMap<>();
	final Map<String, TreeMap<Integer, byte[]>> uploads = new ConcurrentHashMap<>();
	final Map<String, String> uploadContentTypes = new ConcurrentHashMap<>();
	final List<String> calls = new ArrayList<>();
	boolean closed;

	@Override
	public PutObjectResponse putObject(PutObjectRequest request, RequestBody body) {
		calls.add("put " + request.key());
		objects.put(request.bucket() + "/" + request.key(), new StoredObject(bytes(body), request.contentType()));
		return PutObjectResponse.builder().build();
	}

	@Override
	public CreateMultipartUploadResponse createMultipartUpload(CreateMultipartUploadRequest request) {
		String id = "upload-" + (uploads.size() + 1);
		calls.add("create " + request.key());
		uploads.put(id, new TreeMap<>());
		uploadContentTypes.put(id, request.contentType());
		return CreateMultipartUploadResponse.builder().uploadId(id).build();
	}

	@Override
	public UploadPartResponse uploadPart(UploadPartRequest request, RequestBody body) {
		calls.add("part " + request.partNumber());
		uploads.get(request.uploadId()).put(request.partNumber(), bytes(body));
		return UploadPartResponse.builder().eTag("etag-" + request.partNumber()).build();
	}

	@Override
	public CompleteMultipartUploadResponse completeMultipartUpload(CompleteMultipartUploadRequest request) {
		calls.add("complete " + request.key());
		TreeMap<Integer, byte[]> parts = uploads.remove(request.uploadId());
		ByteArrayOutputStream all = new ByteArrayOutputStream();
		for (CompletedPart part : request.multipartUpload().parts()) {
			all.writeBytes(parts.get(part.partNumber()));
		}
		objects.put(request.bucket() + "/" + request.key(),
				new StoredObject(all.toByteArray(), uploadContentTypes.get(request.uploadId())));
		return CompleteMultipartUploadResponse.builder().build();
	}

	@Override
	public AbortMultipartUploadResponse abortMultipartUpload(AbortMultipartUploadRequest request) {
		calls.add("abort " + request.key());
		uploads.remove(request.uploadId());
		return AbortMultipartUploadResponse.builder().build();
	}

	@Override
	public ResponseInputStream<GetObjectResponse> getObject(GetObjectRequest request) {
		StoredObject object = objects.get(request.bucket() + "/" + request.key());
		if (object == null) {
			throw NoSuchKeyException.builder().message("The specified key does not exist.").statusCode(404).build();
		}
		return new ResponseInputStream<>(GetObjectResponse.builder().contentType(object.contentType()).build(),
				AbortableInputStream.create(new ByteArrayInputStream(object.content())));
	}

	@Override
	public String serviceName() {
		return "s3";
	}

	@Override
	public void close() {
		closed = true;
	}

	private static byte[] bytes(RequestBody body) {
		try (InputStream in = body.contentStreamProvider().newStream()) {
			return in.readAllBytes();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
