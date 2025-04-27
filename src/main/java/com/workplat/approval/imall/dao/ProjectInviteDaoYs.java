package com.workplat.approval.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import org.springframework.stereotype.Repository;

@Repository
public class ProjectInviteDaoYs extends BaseDao<ProjectInvite> {


    public void updateStatusByProjectIdAndAgencyId(String projectId, Integer status) {
        String sql = " update imall_project_invite set is_deleted = ?1 " +
                " where PROJECT_PUBLIC_ID = ?2 ";
        em.createNativeQuery(sql)
                .setParameter(1,status)
                .setParameter(2,projectId)
                .executeUpdate();
    }

    public void updateStatusByAgencyId(String agencyId, Integer status) {
        String sql = " update imall_project_invite set is_deleted = ?2 " +
                " where AGENCY_ID = ?1 ";
        em.createNativeQuery(sql)
                .setParameter(2,status)
                .setParameter(1,agencyId)
                .executeUpdate();
    }

}
