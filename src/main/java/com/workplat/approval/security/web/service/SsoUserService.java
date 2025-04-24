package com.workplat.approval.security.web.service;

import com.workplat.security.web.SsoUser;

import java.util.List;
import java.util.Map;

public interface SsoUserService {

	public void save(SsoUser ssoUser);
	
	public void update(SsoUser ssoUser);
	
	public SsoUser loadById(String id);
	
	public SsoUser loadByUuid(String uuid);

	public SsoUser loadByCardId(String cardId);

	public List<SsoUser> loadByParams(Map<String,Object> map);
}
