package com.workplat.approval.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.AgencyBase;
import org.springframework.stereotype.Repository;

@Repository
public class AgencyBaseYsDao extends BaseDao<AgencyBase> {
    public int updateIsLocalCompanyById(String id, Boolean isLocalCompany){
        String sql = " update imall_agency_base_info set is_local_company = ?1 where id = ?2";
        return em.createNativeQuery(sql).setParameter(2, id).setParameter(1,isLocalCompany).executeUpdate();

    }

    public int updateIsRecordedCompanyById(String id, Boolean isRecordedCompany){
        String sql = " update imall_agency_base_info set is_recorded_company = ?1 where id = ?2";
        return em.createNativeQuery(sql).setParameter(2, id).setParameter(1,isRecordedCompany).executeUpdate();

    }
}
