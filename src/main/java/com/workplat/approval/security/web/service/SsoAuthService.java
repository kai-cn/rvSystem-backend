package com.workplat.approval.security.web.service;

import com.alibaba.fastjson.JSONObject;
import com.workplat.security.web.SsoUser;
import com.workplat.security.web.WebUser;

public interface SsoAuthService {

	public String getTicket();
	
	public String getTokenByTicket(String ticket);
	
	public WebUser getUserByToken(String token);
	/**
	 * 调用省网接口根据用户名密码获取token
	 * @param username
	 * @param password
	 * @param usertype
	 * @return
	 */
	String getTokenByUserNameAndPassword(String username, String password,String usertype);

	public WebUser getUserByYwtb(JSONObject obj, JSONObject auth);

	public SsoUser querySystemAccount(String loginName,String cardId);

	public SsoUser queryById(String id);
}
