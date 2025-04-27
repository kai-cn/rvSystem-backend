package com.workplat.project.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.AgencyBase;
import org.springframework.stereotype.Repository;

@Repository
public class AgencyBaseDao extends BaseDao<AgencyBase> {
    public int updateIsLocalCompanyById(String id, Boolean isLocalCompany){
        String sql = " update imall_agency_base_info set is_local_company = ?1 where id = ?2";
        return em.createNativeQuery(sql).setParameter(2, id).setParameter(1,isLocalCompany).executeUpdate();

    }
}
