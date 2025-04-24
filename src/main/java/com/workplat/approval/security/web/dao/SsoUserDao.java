package com.workplat.approval.security.web.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.security.web.SsoUser;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
@Repository
public class SsoUserDao extends BaseDao<SsoUser> {

	public SsoUser loadByParams(Map<String, Object> params){
		SsoUser ssoUser = null;
		String hql = "from SsoUser where 1=1";
		Map<String,Object> map = new HashMap<String, Object>();
		if(params!=null&&!params.isEmpty()){
			if(params.containsKey("uuid")){
				hql += " and uuid=:uuid";
				map.put("uuid", params.get("uuid"));
			}
		}
		Query query = em.createQuery(hql);
		for(Entry<String, Object> entry:map.entrySet()){
			query.setParameter(entry.getKey(), entry.getValue());
		}
		List<SsoUser> list = query.getResultList();
		if(list!=null&&list.size()==1){
			ssoUser = list.get(0);
		}
		return ssoUser;
	}
}
