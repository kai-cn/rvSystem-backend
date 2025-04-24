package com.workplat.security.web;

import java.util.Set;

public interface WebUser {

	public String getId();

	public String getName();
	/**
	 * 用户类型1-个人，2-法人,3-银行,4-公积金，5-供电，6-供水，7-煤气,8-开发商,9-有线电视,10-宽带
	 * @return
	 */
	public String getUserType();

	public Set<String> getRoles();
}
