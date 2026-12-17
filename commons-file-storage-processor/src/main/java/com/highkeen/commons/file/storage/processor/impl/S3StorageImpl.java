package com.highkeen.commons.file.storage.processor.impl;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.util.StringUtils;

import com.highkeen.commons.file.storage.processor.FileStorage;
import com.highkeen.commons.file.storage.processor.config.FileStorageProviderConfig;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Exception;

/**
 * Stores files in an S3 bucket (or an S3-compatible store such as MinIO), under the key
 * {@code prefix/directoryName/fileName}.
 * <p>
 * Uploads are streamed in parts, so files of any size can be written without knowing their length up front; a
 * small file is sent in a single request. If {@link #write} fails part-way, the upload is aborted and nothing is
 * stored. S3 has no directories, so {@link #create} only checks the name.
 * <p>
 * Names that would escape the prefix (e.g. {@code ../other-service/file}) are rejected, as with
 * {@link FileSystemStorageImpl}.
 */
public class S3StorageImpl implements FileStorage, AutoCloseable {

	/** Size of each uploaded part; S3 requires at least 5 MiB for every part except the last. */
	static final int DEFAULT_PART_SIZE = 8 * 1024 * 1024;

	private static final int READ_BUFFER_SIZE = 8192;

	private final S3Client client;
	private final String bucket;
	private final List<String> prefix;
	private final int partSize;
	private final boolean ownsClient;

	/**
	 * Uses a client you configured yourself (custom credentials, retries, ...). The client is not closed by
	 * {@link #close()}.
	 *
	 * @param client the S3 client
	 * @param bucket the bucket
	 * @param prefix optional key prefix, may be {@code null}
	 */
	public S3StorageImpl(S3Client client, String bucket, String prefix) {
		this(client, bucket, prefix, DEFAULT_PART_SIZE, false);
	}

	S3StorageImpl(S3Client client, String bucket, String prefix, int partSize, boolean ownsClient) {
		if (!StringUtils.hasText(bucket)) {
			throw new IllegalArgumentException("bucket is required");
		}
		this.client = client;
		this.bucket = bucket;
		this.prefix = segments(prefix, true);
		this.partSize = partSize;
		this.ownsClient = ownsClient;
	}

	/**
	 * Creates a storage and its client from the {@code com.highkeen.commons.file.storage.s3.*} properties.
	 * Credentials come from the AWS default credentials chain.
	 *
	 * @param properties the S3 properties
	 * @return the storage; {@link #close()} closes its client
	 */
	public static S3StorageImpl create(FileStorageProviderConfig.S3 properties) {
		S3ClientBuilder builder = S3Client.builder().forcePathStyle(properties.isPathStyleAccess());
		if (StringUtils.hasText(properties.getRegion())) {
			builder.region(Region.of(properties.getRegion()));
		}
		if (StringUtils.hasText(properties.getEndpoint())) {
			builder.endpointOverride(URI.create(properties.getEndpoint()));
		}
		return new S3StorageImpl(builder.build(), properties.getBucket(), properties.getPrefix(), DEFAULT_PART_SIZE,
				true);
	}

	@Override
	public void write(String directoryName, String fileName, InputStream is) {
		S3UploadStream out = upload(directoryName, fileName);
		try {
			is.transferTo(out);
			out.close();
		} catch (IOException | RuntimeException e) {
			out.abort();
			throw e instanceof HighkeenException highkeen ? highkeen : new HighkeenException(e);
		}
	}

	/**
	 * Opens a stream whose content is uploaded as it is written and completed by {@code close()}. If writing fails,
	 * call {@code close()} anyway (e.g. try-with-resources): whatever was written is stored, as with a local file.
	 */
	@Override
	public OutputStream createOutputStream(String directoryName, String path) {
		return upload(directoryName, path);
	}

	@Override
	public InputStream readAsInputStream(String directoryName, String fileName) {
		String key = key(directoryName, fileName);
		try {
			return client.getObject(GetObjectRequest.builder().bucket(bucket).key(key).build());
		} catch (NoSuchKeyException e) {
			throw notFound(fileName, e);
		} catch (S3Exception e) {
			throw e.statusCode() == 404 ? notFound(fileName, e) : new HighkeenException(e);
		} catch (SdkException e) {
			throw new HighkeenException(e);
		}
	}

	/** Streams the object when subscribed, reading on a {@code boundedElastic} thread. */
	@Override
	public Flux<DataBuffer> read(String directoryName, String fileName) {
		return Flux.defer(() -> DataBufferUtils.readInputStream(() -> readAsInputStream(directoryName, fileName),
				DefaultDataBufferFactory.sharedInstance, READ_BUFFER_SIZE)).subscribeOn(Schedulers.boundedElastic());
	}

	/** S3 has no directories; this only checks that the name is valid. */
	@Override
	public Mono<Void> create(String path) {
		return Mono.fromRunnable(() -> segments(path, false));
	}

	/** Closes the S3 client if this storage created it. */
	@Override
	public void close() {
		if (ownsClient) {
			client.close();
		}
	}

	private S3UploadStream upload(String directoryName, String fileName) {
		String contentType = Optional.ofNullable(URLConnection.guessContentTypeFromName(fileName))
				.orElse("application/octet-stream");
		return new S3UploadStream(client, bucket, key(directoryName, fileName), contentType, partSize);
	}

	/** {@code prefix/directoryName/fileName}, refusing {@code ..} and empty file names. */
	String key(String directoryName, String fileName) {
		List<String> file = segments(fileName, false);
		if (file.isEmpty()) {
			throw invalid(fileName);
		}
		List<String> key = new ArrayList<>(prefix);
		key.addAll(segments(directoryName, true));
		key.addAll(file);
		return String.join("/", key);
	}

	private static List<String> segments(String path, boolean mayBeEmpty) {
		List<String> segments = new ArrayList<>();
		if (path == null) {
			return segments;
		}
		for (String segment : path.split("[/\\\\]")) {
			if (segment.equals("..")) {
				throw invalid(path);
			}
			if (!segment.isBlank() && !segment.equals(".")) {
				segments.add(segment);
			}
		}
		if (!mayBeEmpty && segments.isEmpty()) {
			throw invalid(path);
		}
		return segments;
	}

	private static HighkeenException invalid(String path) {
		return new HighkeenException("ERR-10", "Invalid file path: " + path);
	}

	private static HighkeenDataNotFoundException notFound(String fileName, Exception cause) {
		return new HighkeenDataNotFoundException("ERR-01", "File not found: " + fileName, cause);
	}
}
