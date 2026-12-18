package com.highkeen.commons.util;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;

import lombok.extern.slf4j.Slf4j;

/**
 * Writes Base64 content to files in the directory set by {@code value.from.file}, and reads files back as Base64.
 * Auto-configured as a bean when that property is set.
 */
@Slf4j
public class FileUploadUtil {

	@Value("${value.from.file}")
	private String fileUploadPath;

	public String convertBase64ToFile(String base64Doc, String fileType) {
		String filePath = null;
		try {
			byte[] decodedImg = Base64.getDecoder().decode(base64Doc.getBytes(StandardCharsets.UTF_8));
			filePath = String.join("/", fileUploadPath,
					String.join(".", UUID.randomUUID().toString(), fileType.split("/")[1]));
			Path destinationFile = Paths.get(filePath);

			Files.write(destinationFile, decodedImg);
		} catch (Exception e) {
			log.error("Unable to write file : {}", filePath, e);
		}
		return filePath;
	}

	public String convertFileToBase64(String filePath) {
		String base64 = null;
		try {
			File file = new File(filePath);
			byte[] allBytes = Files.readAllBytes(file.toPath());
			base64 = Base64.getEncoder().encodeToString(allBytes);
		} catch (Exception e) {
			log.error("Unable to read file : {}", filePath, e);
		}
		return base64;
	}

}
