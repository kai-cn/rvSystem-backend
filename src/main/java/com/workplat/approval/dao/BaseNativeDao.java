package com.workplat.approval.dao;

import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

@Repository
public class BaseNativeDao{

	@PersistenceContext(unitName = "plat-persistence")
    protected EntityManager em;

	public void executeSave(String sql,Object...args) {
		Query query = em.createNativeQuery(sql);
		if(args!=null) {
			for(int i=0;i<args.length;i++) {
				query.setParameter(i+1, args[i]);
			}
		}
		query.executeUpdate();
	}

	public int executeUpdate(String sql,Object...args) {
		Query query = em.createNativeQuery(sql);
		if(args!=null) {
			for(int i=0;i<args.length;i++) {
				query.setParameter(i+1, args[i]);
			}
		}
		return query.executeUpdate();
	}

	public int executeDetete(String sql,Object...args) {
		Query query = em.createNativeQuery(sql);
		if(args!=null) {
			for(int i=0;i<args.length;i++) {
				query.setParameter(i+1, args[i]);
			}
		}
		return query.executeUpdate();
	}

}
