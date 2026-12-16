package com.highkeen.fettle.commons.util;

import java.io.File;

import org.junit.Test;

import com.highkeen.commons.util.ExcelUtil;

public class ExcelUtilTests {
	//@Test
	public void test() throws Exception{
		
		File file = new File("/home/samik/Documents/road_ftp/VNUM_WEEKLY_ARREARS_DATA_20201019134318.xlsx");
		//File file=new File("/media/samik/c7a0e7df-b16f-46ee-9ebb-aa23b76a253b/home/samik/projects/road/data/otherholdings.xls");
		ExcelUtil.getColumns(file,null).forEach(System.out::println);
	}

}
