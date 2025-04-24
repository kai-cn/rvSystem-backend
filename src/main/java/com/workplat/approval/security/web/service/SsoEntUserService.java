package com.workplat.approval.security.web.service;

import com.workplat.security.web.SsoEntUser;

public interface SsoEntUserService {

	public void save(SsoEntUser ssoEntUser);
	
	public void update(SsoEntUser ssoEntUser);
	
	public SsoEntUser loadById(String id);
	
	public SsoEntUser loadByLoginName(String loginName);

}
