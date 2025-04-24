package com.workplat.approval.security.web.service.impl;

import com.workplat.approval.security.web.dao.SsoUserDao;
import com.workplat.approval.security.web.service.SsoUserService;
import com.workplat.security.web.SsoUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class SsoUserServiceImpl implements SsoUserService {
	@Resource
	private SsoUserDao ssoUserDao;

	@Override
	public void save(SsoUser ssoUser) {
		ssoUserDao.save(ssoUser);
	}

	@Override
	public SsoUser loadById(String id) {
		return ssoUserDao.findLoad(id);
	}

	@Override
	public void update(SsoUser ssoUser) {
		ssoUserDao.update(ssoUser);
	}

	@Override
	public SsoUser loadByUuid(String uuid) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("uuid", uuid);
		SsoUser ssoUser = ssoUserDao.loadByParams(params);
		return ssoUser;
	}

	@Override
	public SsoUser loadByCardId(String cardId) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("cardId", cardId);
		params.put("sort(createDateTime)", "desc");

		List<SsoUser> ssoUsers = ssoUserDao.queryForList(params);
		if(!CollectionUtils.isEmpty(ssoUsers)){
			return ssoUsers.get(0);
		}
		return null;
	}

	@Override
	public List<SsoUser> loadByParams(Map<String,Object> map) {
		return ssoUserDao.queryForList(map);
	}
}
