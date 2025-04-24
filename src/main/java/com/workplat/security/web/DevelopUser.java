package com.workplat.security.web;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
/**
 * 开发商人员
 * @author xiaoqing.yan
 * @date   2017-10-30 17:18:14
 *
 */
public class DevelopUser implements WebUser,Serializable{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private String id;
	private String name;
	/**
	 * 开发商房产公司UNITID
	 */
	private String unitId;

	private String companyName;

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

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
		return "4";
	}

	@Override
	public Set<String> getRoles() {
		Set<String> roles = new HashSet<String>();
		roles.add("develop");
		return roles;
	}

	public String getUnitId() {
		return unitId;
	}

	public void setUnitId(String unitId) {
		this.unitId = unitId;
	}

}
