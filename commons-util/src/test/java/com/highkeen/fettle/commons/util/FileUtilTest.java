package com.highkeen.fettle.commons.util;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.Test;

import com.highkeen.commons.util.FileUtil;

import lombok.extern.slf4j.Slf4j;
@Slf4j
public class FileUtilTest {

	
	//@Test
	public void test() throws IOException {
		FileUtil.getFilesRecursively("/home",".java").forEach(System.out::println);
	}
	
	
	@Test
	public void testPath() {
		//Path p=Path.of("/", "/123/");
		//log.info(p.toString());
	}
}
