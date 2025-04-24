package com.workplat.approval.manage.system;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.entity.Bureau;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-14 16:20
 **/
@Repository
public class BureauDao extends BaseDao<Bureau>{

    public List<Bureau> getBureaus(){
        String hql = "from Bureau x where x.disabled = false order by x.sortId asc";

        List<Bureau> bureaus = em.createQuery(hql).getResultList();

        return bureaus;
    }

    public List<Bureau> getBureausFromCatalog(String catalogCode) {
        String sql = " SELECT * " +
                "FROM CONF_BUREAU " +
                "WHERE IDORG IN (SELECT DISTINCT DEPT_ID " +
                "                FROM CONF_DEPT_QL_INF CDQI " +
                "                         RIGHT JOIN CONF_POWER_CATALOG_MAPPER CPCM ON CDQI.IDDEPT_QL_INF = CPCM.ITEM_ID " +
                "                WHERE CPCM.CATALOG_CODE = ?) ORDER BY ORD ";
        List<Bureau> bureaus = em.createNativeQuery(sql, Bureau.class).setParameter(1, catalogCode).getResultList();
        return bureaus;
    }

    public List<Bureau> getBureaus(int curPage,int pageSize){
        String hql = "from Bureau x where x.disabled = false order by x.sortId asc";

        List<Bureau> bureaus = em.createQuery(hql).setFirstResult((curPage-1)*pageSize).setMaxResults(pageSize).getResultList();

        return bureaus;
    }
    public Bureau getBureauByBureauCode(String code){
        String hql = "from Bureau x where x.id =:code and x.disabled = false order by x.sortId asc";

        List<Bureau> bureaus = em.createQuery(hql).setParameter("code",code).getResultList();

        if (bureaus.size()>0){
            return bureaus.get(0);
        }
        return null;
    }

    public List<Bureau> getTaiCangBureaus(){
        String hql = "from Bureau x where x.disabled = false and x.id not in ('320585SX','320585','320585YW1','320585SP','320585WW','320585JG') and x.parentId = '320585' order by x.sortId asc";

        List<Bureau> bureaus = em.createQuery(hql).getResultList();

        return bureaus;
    }

    public List<Bureau> getTaiCangBureaus(int curPage,int pageSize){
        String hql = "from Bureau x where x.disabled = false and x.parentId='320585' and x.id not in ('320585SX','320585') order by x.sortId asc";

        List<Bureau> bureaus = em.createQuery(hql).setFirstResult((curPage-1)*pageSize).setMaxResults(pageSize).getResultList();

        return bureaus;
    }

}
