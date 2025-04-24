package com.workplat.imall.dao.projectmanage;

import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.vo.projectmanage.ProjectInviteVO;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ProjectInviteDao extends BaseDao<ProjectInvite> {

    public List<ProjectInviteVO> queryForProjectInviteSql(String projectId){
        String sql = " select a.id as id, " +
                " b.name as name " +
                " from imall_project_invite a " +
                " left join imall_agency_base_info b on b.id = a.agency_id " +
                " where a.is_deleted='0' and a.enrollment_status='1' ";
        sql+=" and a.project_public_id = '"+projectId+"'";
        List list = em.createNativeQuery(sql).getResultList();
        List<ProjectInviteVO> projectInviteVOS = new ArrayList<>();
        for(Object o : list){
            ProjectInviteVO projectInviteVO = new ProjectInviteVO();
            Object[] objs = (Object[]) o;
            projectInviteVO.setId(objs[0] == null ? "" : objs[0].toString());
            projectInviteVO.setAgencyName(objs[1] == null ? "" : objs[1].toString());
            projectInviteVOS.add(projectInviteVO);
        }
        return projectInviteVOS;
    }

    /**
     * 查询最少竞价的报名信息
     * @param projectId
     * @return
     */
    public List<String> minPriceInvite(String projectId){

        String sql = " select a.id " +
                " from imall_project_invite a " +
                " left JOIN imall_project_public b ON  a.project_public_id = b.id " +
                " where a.is_deleted='0' and a.quoted_price is not null  ";
        sql+=   " and a.project_public_id = '"+projectId+"'" +
                " ORDER BY CAST( a.quoted_price AS INTEGER ) asc, a.apply_time ASC  ";
        List list = em.createNativeQuery(sql).getResultList();
        List<String> ids = new ArrayList<>();
        if(!CollectionUtils.isEmpty(list)){
            for(Object o : list){
                ids.add(o.toString());
            }
        }
        return ids;
    }

}
