package com.highkeen.commons.generator;

import com.highkeen.commons.util.DateUtil;

public class BillNumberGeneration {

	public static String getBillNumberGeneration(String delimiter,String orgCode,String type, String sequenceNumber) {

		String billType = String.join("-", type, sequenceNumber);

		return String.join(delimiter, orgCode, DateUtil.getYear(), DateUtil.getMonth(), billType);
	}
}
