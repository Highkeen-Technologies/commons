package com.highkeen.commons.file.storage.processor.impl;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;

import com.highkeen.commons.file.storage.processor.FileStorage;
import com.highkeen.commons.util.business.exception.HighkeenDataNotFoundException;
import com.highkeen.commons.util.business.exception.HighkeenException;

import lombok.Getter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Stores files under a base directory. Directory and file names are resolved inside that directory; names that
 * would escape it (e.g. {@code ../../etc/passwd}) are rejected.
 */
@Getter
public class FileSystemStorageImpl implements FileStorage {

	private static final int BUFFER_SIZE = 8192;

	private final String basePath;

	public FileSystemStorageImpl(String basePath) {
		this.basePath = basePath;
	}

	@Override
	public InputStream readAsInputStream(String directoryName, String fileName) {
		Path path = resolve(directoryName, fileName);
		try {
			return Files.newInputStream(path);
		} catch (java.nio.file.NoSuchFileException e) {
			throw new HighkeenDataNotFoundException("ERR-01", "File not found: " + fileName, e);
		} catch (IOException e) {
			throw new HighkeenException(e);
		}
	}

	@Override
	public void write(String directoryName, String fileName, InputStream is) {
		Path path = resolve(directoryName, fileName);
		try {
			Files.createDirectories(path.getParent());
			Files.copy(is, path, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new HighkeenException(e);
		}
	}

	/** Creates the directory (and any missing parents) when subscribed. */
	@Override
	public Mono<Void> create(String path) {
		return Mono.fromRunnable(() -> {
			try {
				Files.createDirectories(resolve(null, path));
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		});
	}

	/** Streams the file's content when subscribed; a missing file signals {@link HighkeenDataNotFoundException}. */
	@Override
	public Flux<DataBuffer> read(String directoryName, String fileName) {
		return Flux.defer(() -> {
			Path path = resolve(directoryName, fileName);
			if (!Files.isRegularFile(path)) {
				return Flux.error(new HighkeenDataNotFoundException("ERR-01", "File not found: " + fileName));
			}
			return DataBufferUtils.read(path, DefaultDataBufferFactory.sharedInstance, BUFFER_SIZE);
		});
	}

	@Override
	public OutputStream createOutputStream(String directoryName, String path) throws IOException {
		Path file = resolve(directoryName, path);
		Files.createDirectories(file.getParent());
		return Files.newOutputStream(file);
	}

	/** Resolves a name inside {@link #basePath}, refusing anything that points outside it. */
	Path resolve(String directoryName, String fileName) {
		Path base = Path.of(basePath).toAbsolutePath().normalize();
		Path path = (StringUtils.isEmpty(directoryName) ? base.resolve(fileName)
				: base.resolve(directoryName).resolve(fileName)).normalize();
		if (!path.startsWith(base) || path.equals(base)) {
			throw new HighkeenException("ERR-10", "Invalid file path: " + fileName);
		}
		return path;
	}
}
