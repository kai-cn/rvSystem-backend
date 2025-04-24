package com.workplat.security.web;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
/**
 * 银行工作人员
 * @author xiaoqing.yan
 * @date 2017年9月7日 上午9:28:55
 *
 */
public class BankUser implements WebUser,Serializable{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private String id;
	private String name;
	private String bankType;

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
		return "3";
	}

	public String getBankType() {
		return bankType;
	}

	public void setBankType(String bankType) {
		this.bankType = bankType;
	}

	@Override
	public Set<String> getRoles() {
		Set<String> roles = new HashSet<String>();
		roles.add("bank");
		return roles;
	}

}
