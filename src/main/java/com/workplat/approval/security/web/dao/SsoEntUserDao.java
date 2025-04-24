package com.workplat.approval.security.web.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.security.web.SsoEntUser;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
@Repository
public class SsoEntUserDao extends BaseDao<SsoEntUser> {

	public SsoEntUser loadByParams(Map<String, Object> params){
		SsoEntUser ssoEntUser = null;
		String hql = "from SsoEntUser where 1=1";
		Map<String,Object> map = new HashMap<String, Object>();
		if(params!=null&&!params.isEmpty()){
			if(params.containsKey("loginName")){
				hql += " and login_name=:loginname";
				map.put("loginname", params.get("loginName"));
			}
		}
		Query query = em.createQuery(hql);
		for(Entry<String, Object> entry:map.entrySet()){
			query.setParameter(entry.getKey(), entry.getValue());
		}
		List<SsoEntUser> list = query.getResultList();
		if(list!=null&&list.size()==1){
			ssoEntUser = list.get(0);
		}
		return ssoEntUser;
	}

}
