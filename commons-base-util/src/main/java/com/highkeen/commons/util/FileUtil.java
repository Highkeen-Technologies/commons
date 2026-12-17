package com.highkeen.commons.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class FileUtil {

	public static List<Pair<String, String>> getFilesRecursively(String root, String... fileExtensions)
			throws IOException {
		List<Pair<String, String>> list = new ArrayList<>();
		try (Stream<Path> paths = Files.walk(Paths.get(root))) {
			Stream<Path> p = paths.filter(Files::isRegularFile);

			if (fileExtensions != null && fileExtensions.length > 0) {
				p = p.filter(f -> hasExtensionAny(f.getFileName().toString(), fileExtensions));
			}

			p.map(f -> Pair.of(f.toAbsolutePath().toString(), f.getFileName().toString())).forEach(list::add);

		}

		return list;
	}

	public static boolean hasExtensionAny(String fileName, String[] extensions) {
		return Arrays.asList(extensions).stream().anyMatch(extension -> fileName.endsWith(extension));
	}

}
