package com.workplat.security.web;

import com.workplat.immov.Constants;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
/**
 * 银行工作人员
 * @author xiaoqing.yan
 * @date 2017年9月7日 上午9:28:55
 *
 */
public class RmcUser implements WebUser,Serializable{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private String id;
	private String name;
	private String orgId;
	private String userType;

	public void setId(String id) {
		this.id = id;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String getId() {
		return id;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getOrgId() {
		return orgId;
	}

	public void setOrgId(String orgId) {
		this.orgId = orgId;
		if(Constants.DEVELOPORGID.equals(orgId)) {
			setUserType("8");
		}else if(Constants.BANKORGID.equals(orgId)) {
			setUserType("3");
		}else if(Constants.GJJORGID.equals(orgId)) {
			setUserType("4");
		}else if(Constants.ELECTRICITYORGID.equals(orgId)) {
			setUserType("5");
		}else if(Constants.WATERORGID.equals(orgId)) {
			setUserType("6");
		}else if(Constants.GASORGID.equals(orgId)) {
			setUserType("7");
		}
	}

	@Override
	public Set<String> getRoles() {
		Set<String> roles = new HashSet<String>();
		if(Constants.DEVELOPORGID.equals(orgId)) {
			roles.add("develop");
		}else if(Constants.BANKORGID.equals(orgId)) {
			roles.add("bank");
		}else if(Constants.GJJORGID.equals(orgId)) {
			roles.add("gjj");
		}else if(Constants.ELECTRICITYORGID.equals(orgId)) {
			roles.add("electricity");
		}else if(Constants.WATERORGID.equals(orgId)) {
			roles.add("water");
		}else if(Constants.GASORGID.equals(orgId)) {
			roles.add("gas");
		}
		return roles;
	}

}
