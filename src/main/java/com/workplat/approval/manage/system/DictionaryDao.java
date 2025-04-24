package com.workplat.approval.manage.system;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.entity.GlobalDictionary;
import com.workplat.common.Page;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-20 10:57
 **/
@Repository
public class DictionaryDao extends BaseDao<GlobalDictionary> {

    public List<GlobalDictionary> getDictList(){
        String hql = "from GlobalDictionary dict ";

        List<GlobalDictionary> dicts = em.createQuery(hql).getResultList();

        return dicts;
    }

    public List<GlobalDictionary> getDictList(Page page){

        String hql = "from GlobalDictionary dict ";

        List<GlobalDictionary> dicts = em.createQuery(hql).
                setFirstResult((page.getCurPage()-1) * page.getPer()).
                setMaxResults(page.getPer())
                .getResultList();

        return dicts;
    }

    public int countDicts(){

        String hql = "select count(*) from GlobalDictionary";

        Object result = em.createQuery(hql).getSingleResult();

        return Integer.valueOf(result.toString());
    }

    public GlobalDictionary findDictByCode(String code){

        String hql = "from GlobalDictionary d where d.dictCode = :code";

        GlobalDictionary dict = (GlobalDictionary) em.createQuery(hql).setParameter("code",code).getSingleResult();

        return dict;
    }

    /**
     * 字典排序
     *
     * @param id
     * @param sort
     */
    public void sort(String id, Integer sort) {
        String sql = "update GlobalDictionary x set x.sort=:sort where id = :id";
        em.createQuery(sql).setParameter("sort", sort).setParameter("id", id).executeUpdate();
    }
}
