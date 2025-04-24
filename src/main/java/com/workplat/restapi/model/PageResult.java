package com.workplat.restapi.model;

import java.util.List;
import java.util.Map;

public class PageResult extends SuccessResult {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private final static String PARAM_DATA_COUNT = "count";

	public static GenericResult create(long dataCount,List<Map<String,Object>> dataList) {
		return SuccessResult.create().setData(dataList).setAttr(PARAM_DATA_COUNT, dataCount);
	}
	
	public static GenericResult create(int dataCount,List<Map<String,Object>> dataList) {
		return SuccessResult.create().setData(dataList).setAttr(PARAM_DATA_COUNT, dataCount);
	}
}
