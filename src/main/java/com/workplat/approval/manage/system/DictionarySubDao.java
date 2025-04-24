package com.workplat.approval.manage.system;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.entity.GlobalDictionarySub;
import org.springframework.stereotype.Repository;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-20 10:58
 **/
@Repository
public class DictionarySubDao extends BaseDao<GlobalDictionarySub> {

    public void deleteById(String id) {
        String hql="delete from GlobalDictionarySub x where x.id = :id";
        em.createQuery(hql).setParameter("id",id).executeUpdate();
    }

}
