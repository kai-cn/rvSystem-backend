package com.workplat.approval.security.web.service.impl;

import com.workplat.approval.security.web.dao.SsoEntUserDao;
import com.workplat.approval.security.web.service.SsoEntUserService;
import com.workplat.security.web.SsoEntUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
@Service
@Transactional
public class SsoEntUserServiceImpl implements SsoEntUserService {
	@Resource
	private SsoEntUserDao ssoEntUserDao;
	@Override
	public void save(SsoEntUser ssoEntUser) {
		ssoEntUserDao.save(ssoEntUser);
	}

	@Override
	public SsoEntUser loadById(String id) {
		return ssoEntUserDao.findLoad(id);
	}

	@Override
	public void update(SsoEntUser ssoEntUser) {
		ssoEntUserDao.update(ssoEntUser);
	}

	@Override
	public SsoEntUser loadByLoginName(String loginName) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("loginName", loginName);
		return ssoEntUserDao.queryForList(params).size() > 0 ? ssoEntUserDao.queryForList(params).get(0) : null;
	}

}
